package lab.nordesteia.workbench;

import java.net.URI;
import java.util.List;
import java.util.UUID;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.stereotype.Repository;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.NOT_FOUND;

@SpringBootApplication
public class WorkbenchApplication {
    public static void main(String[] args) { SpringApplication.run(WorkbenchApplication.class, args); }
}

@Configuration
class LabSecurity {
    // Local-only transport: use the loopback interface and synthetic accounts.
    @Bean SecurityFilterChain security(HttpSecurity http) throws Exception {
        return http
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .csrf(c -> c.disable()) // Explicit JSON requests, no session cookies. Not a production browser-auth design.
            .authorizeHttpRequests(a -> a
                .requestMatchers(HttpMethod.GET, "/api/session", "/api/risks", "/api/risks/*").hasAnyRole("EDITOR", "VIEWER")
                .requestMatchers(HttpMethod.POST, "/api/risks").hasRole("EDITOR")
                .anyRequest().denyAll())
            .httpBasic(Customizer.withDefaults()).build();
    }

    @Bean InMemoryUserDetailsManager users(
        @Value("${lab.alpha-editor-password}") String alphaEditor,
        @Value("${lab.alpha-viewer-password}") String alphaViewer,
        @Value("${lab.beta-editor-password}") String betaEditor
    ) {
        var encoder = PasswordEncoderFactories.createDelegatingPasswordEncoder();
        return new InMemoryUserDetailsManager(
            User.withUsername("alpha-editor").password(encoder.encode(requirePassword(alphaEditor))).authorities("ROLE_EDITOR", "TENANT_ALPHA").build(),
            User.withUsername("alpha-viewer").password(encoder.encode(requirePassword(alphaViewer))).authorities("ROLE_VIEWER", "TENANT_ALPHA").build(),
            User.withUsername("beta-editor").password(encoder.encode(requirePassword(betaEditor))).authorities("ROLE_EDITOR", "TENANT_BETA").build());
    }
    private static String requirePassword(String password) {
        if (password.length() < 12) throw new IllegalArgumentException("Lab passwords must have at least 12 characters");
        return password;
    }
}

record AccessScope(String tenant, boolean canWrite) {
    static AccessScope from(Authentication auth) {
        var names = auth.getAuthorities().stream().map(a -> a.getAuthority()).toList();
        var alpha = names.contains("TENANT_ALPHA");
        var beta = names.contains("TENANT_BETA");
        if (alpha == beta) throw new org.springframework.security.access.AccessDeniedException("Exactly one tenant is required");
        return new AccessScope(alpha ? "alpha" : "beta", names.contains("ROLE_EDITOR"));
    }
}

enum Severity { LOW, MEDIUM, HIGH }
enum RiskStatus { OPEN, MITIGATED }
record Risk(UUID id, String title, Severity severity, RiskStatus status) {}
record CreateRisk(@NotBlank @Size(max=120) String title, @NotNull Severity severity) {}

@Repository
class RiskRepository {
    private final JdbcTemplate db;
    private static final RowMapper<Risk> MAPPER = (rs, n) -> new Risk(
        rs.getObject("id", UUID.class), rs.getString("title"),
        Severity.valueOf(rs.getString("severity")), RiskStatus.valueOf(rs.getString("status")));
    RiskRepository(JdbcTemplate db) { this.db = db; }

    List<Risk> list(String tenant) {
        return db.query("select id, title, severity, status from risks where tenant_id=? order by title,id", MAPPER, tenant);
    }
    Risk find(String tenant, UUID id) {
        return db.query("select id,title,severity,status from risks where tenant_id=? and id=?", MAPPER, tenant, id)
            .stream().findFirst().orElseThrow(() -> new ResponseStatusException(NOT_FOUND));
    }
    Risk create(String tenant, CreateRisk request) {
        var risk = new Risk(UUID.randomUUID(), request.title().strip(), request.severity(), RiskStatus.OPEN);
        db.update("insert into risks (tenant_id,id,title,severity,status) values (?,?,?,?,?)",
            tenant, risk.id(), risk.title(), risk.severity().name(), risk.status().name());
        return risk;
    }
}

@RestController
@RequestMapping("/api")
class RiskController {
    private final RiskRepository repository;
    RiskController(RiskRepository repository) { this.repository = repository; }

    @GetMapping("/session") AccessScope session(Authentication auth) { return AccessScope.from(auth); }
    @GetMapping("/risks") List<Risk> list(Authentication auth) { return repository.list(AccessScope.from(auth).tenant()); }
    @GetMapping("/risks/{id}") Risk find(Authentication auth, @PathVariable UUID id) {
        return repository.find(AccessScope.from(auth).tenant(), id);
    }
    @PostMapping(value="/risks", consumes=MediaType.APPLICATION_JSON_VALUE)
    ResponseEntity<Risk> create(Authentication auth, @Valid @RequestBody CreateRisk request) {
        var scope = AccessScope.from(auth);
        if (!scope.canWrite()) throw new org.springframework.security.access.AccessDeniedException("Write denied");
        var risk = repository.create(scope.tenant(), request);
        return ResponseEntity.created(URI.create("/api/risks/" + risk.id())).body(risk);
    }
}

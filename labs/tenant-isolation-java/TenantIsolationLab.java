import java.util.*;

// In-memory demonstration. In production, trusted authentication must establish Identity.
public class TenantIsolationLab {
    enum Role { VIEWER, EDITOR }
    record Identity(String tenant, String user, Role role) {
        Identity {
            Objects.requireNonNull(role);
            if (tenant == null || tenant.isBlank() || user == null || user.isBlank())
                throw new IllegalArgumentException("Tenant and user are required");
        }
    }
    record Risk(String id, String title) {}
    record Key(String tenant, String id) {}
    record Audit(String tenant, String user, String action, String id) {}

    static final class RiskService {
        private final Map<Key, Risk> risks = new LinkedHashMap<>();
        private final List<Audit> audit = new ArrayList<>();

        void create(Identity actor, String id, String title) {
            Objects.requireNonNull(actor);
            if (actor.role() != Role.EDITOR) throw new SecurityException("Write denied");
            if (id == null || id.isBlank() || title == null || title.isBlank())
                throw new IllegalArgumentException("ID and title are required");
            var key = new Key(actor.tenant(), id);
            if (risks.putIfAbsent(key, new Risk(id, title)) != null)
                throw new IllegalStateException("Duplicate ID within tenant");
            audit.add(new Audit(actor.tenant(), actor.user(), "CREATE", id));
        }
        Optional<Risk> find(Identity actor, String id) {
            return Optional.ofNullable(risks.get(new Key(actor.tenant(), id)));
        }
        List<Risk> list(Identity actor) {
            return risks.entrySet().stream()
                .filter(entry -> entry.getKey().tenant().equals(actor.tenant()))
                .map(Map.Entry::getValue).toList();
        }
        List<Audit> auditForTenant(Identity actor) {
            if (actor.role() != Role.EDITOR) throw new SecurityException("Audit access denied");
            return audit.stream().filter(event -> event.tenant().equals(actor.tenant())).toList();
        }
    }

    static int passed = 0;
    static void check(String label, boolean result) {
        if (!result) throw new AssertionError(label);
        passed++;
        System.out.println("PASS: " + label);
    }
    static void fails(String label, Class<? extends Throwable> type, Runnable task) {
        try { task.run(); } catch (Throwable error) {
            check(label, type.isInstance(error));
            return;
        }
        throw new AssertionError(label + " did not fail");
    }
    public static void main(String[] args) {
        var service = new RiskService();
        var a = new Identity("company-a", "editor-a", Role.EDITOR);
        var b = new Identity("company-b", "editor-b", Role.EDITOR);
        var viewer = new Identity("company-a", "viewer-a", Role.VIEWER);
        service.create(a, "R-01", "Synthetic risk A");
        check("authorized editor can read own record", service.find(a, "R-01").isPresent());
        check("guessed ID cannot cross tenant", service.find(b, "R-01").isEmpty());
        check("list cannot expose other tenant", service.list(b).isEmpty());
        fails("viewer cannot write", SecurityException.class, () -> service.create(viewer, "R-02", "Invalid"));
        check("viewer can read own tenant", service.find(viewer, "R-01").isPresent());
        service.create(b, "R-01", "Synthetic risk B");
        check("same ID is scoped to tenant", service.find(b, "R-01").orElseThrow().title().equals("Synthetic risk B"));
        check("tenant A remains unchanged", service.find(a, "R-01").orElseThrow().title().equals("Synthetic risk A"));
        fails("duplicate within tenant rejected", IllegalStateException.class, () -> service.create(a, "R-01", "Duplicate"));
        fails("empty title rejected", IllegalArgumentException.class, () -> service.create(a, "R-02", " "));
        check("failed writes create no successful audit", service.auditForTenant(a).size() == 1);
        check("audit is tenant scoped", service.auditForTenant(b).stream().allMatch(event -> event.tenant().equals("company-b")));
        fails("viewer cannot read audit", SecurityException.class, () -> service.auditForTenant(viewer));
        System.out.println(passed + " checks passed");
    }
}

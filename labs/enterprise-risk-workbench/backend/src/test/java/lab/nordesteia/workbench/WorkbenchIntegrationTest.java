package lab.nordesteia.workbench;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import static org.hamcrest.Matchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
    "lab.alpha-editor-password=synthetic-alpha-editor",
    "lab.alpha-viewer-password=synthetic-alpha-viewer",
    "lab.beta-editor-password=synthetic-beta-editor"
})
@AutoConfigureMockMvc
class WorkbenchIntegrationTest {
    @Autowired MockMvc mvc;

    @Test void unauthenticatedRequestIsDenied() throws Exception {
        mvc.perform(get("/api/risks")).andExpect(status().isUnauthorized());
    }
    @Test void tenantComesFromIdentityNotRequest() throws Exception {
        mvc.perform(get("/api/risks").header("X-Tenant", "beta").with(httpBasic("alpha-viewer","synthetic-alpha-viewer")))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[*].title", hasItem("Synthetic ventilation review")))
            .andExpect(jsonPath("$[*].title", not(hasItem("Synthetic equipment inspection"))));
    }
    @Test void identicalIdsAreScopedToTenant() throws Exception {
        mvc.perform(get("/api/risks/00000000-0000-4000-8000-000000000001")
            .with(httpBasic("beta-editor","synthetic-beta-editor")))
            .andExpect(status().isOk()).andExpect(jsonPath("$.title").value("Synthetic equipment inspection"));
    }
    @Test void inaccessibleRecordLooksMissing() throws Exception {
        mvc.perform(get("/api/risks/00000000-0000-4000-8000-000000000002")
            .with(httpBasic("beta-editor","synthetic-beta-editor"))).andExpect(status().isNotFound());
    }
    @Test void viewerCannotWrite() throws Exception {
        mvc.perform(post("/api/risks").contentType("application/json").content("{\"title\":\"Denied\",\"severity\":\"LOW\"}")
            .with(httpBasic("alpha-viewer","synthetic-alpha-viewer"))).andExpect(status().isForbidden());
    }
    @Test void writerCreatesTenantScopedRecord() throws Exception {
        var created = mvc.perform(post("/api/risks").contentType("application/json")
            .content("{\"title\":\"Synthetic " + UUID.randomUUID() + "\",\"severity\":\"HIGH\"}")
            .with(httpBasic("alpha-editor","synthetic-alpha-editor"))).andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("OPEN")).andReturn().getResponse().getHeader("Location");
        mvc.perform(get(created).with(httpBasic("alpha-viewer","synthetic-alpha-viewer"))).andExpect(status().isOk());
        mvc.perform(get(created).with(httpBasic("beta-editor","synthetic-beta-editor"))).andExpect(status().isNotFound());
    }
    @Test void rejectsTenantInjectionInPayload() throws Exception {
        mvc.perform(post("/api/risks").contentType("application/json").content("{\"title\":\"Invalid\",\"severity\":\"LOW\",\"tenantId\":\"beta\"}")
            .with(httpBasic("alpha-editor","synthetic-alpha-editor"))).andExpect(status().isBadRequest());
    }
    @Test void invalidTitleRejected() throws Exception {
        mvc.perform(post("/api/risks").contentType("application/json").content("{\"title\":\" \",\"severity\":\"LOW\"}")
            .with(httpBasic("alpha-editor","synthetic-alpha-editor"))).andExpect(status().isBadRequest());
    }
}

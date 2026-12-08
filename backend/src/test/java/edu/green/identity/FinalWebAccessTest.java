package edu.green.identity;
import edu.green.TestSupport;
import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
class FinalWebAccessTest extends TestSupport {
    @Test void knownUiPathsForwardWithoutWeakeningApiSecurity()throws Exception {
        for(String path:new String[]{"/","/login","/help","/wallet","/workspace"})mvc.perform(get(path)).andExpect(status().isOk()).andExpect(forwardedUrl("/index.html"));
        mvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
        mvc.perform(get("/assets/not-found.js")).andExpect(status().isNotFound());
    }
    @Test void unknownApiDoesNotReturnSpaHtml()throws Exception {
        var s=login("citizen");
        var response=mvc.perform(get("/api/does-not-exist").session(s.http())).andExpect(status().isNotFound()).andReturn().getResponse();
        assertThat(response.getContentAsString()).doesNotContain("<!doctype html>");
    }
    @Test void versionIsExplicitAndIdentityWorksForEveryRole()throws Exception {
        mvc.perform(get("/api/health")).andExpect(jsonPath("$.data.version").value("1.0.0"));
        for(String name:new String[]{"operator","citizen","merchant"}){
            var s=login(name);mvc.perform(get("/api/me").session(s.http())).andExpect(status().isOk()).andExpect(jsonPath("$.data.username").value(name));
        }
    }
}

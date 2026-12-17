package com.unlearnarc.collaboration;

import com.unlearnarc.common.GlobalExceptionHandler;
import com.unlearnarc.collaboration.CollaborationModels.*;
import org.junit.jupiter.api.*;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class CollaborationControllerTest {
    final CollaborationService service = mock(CollaborationService.class);
    MockMvc mvc;
    final UsernamePasswordAuthenticationToken principal = new UsernamePasswordAuthenticationToken("student@test.local", "unused");
    @BeforeEach void setup() {
        mvc = MockMvcBuilders.standaloneSetup(new CollaborationController(service)).setControllerAdvice(new GlobalExceptionHandler()).build();
    }
    @Test void rejectsInvalidIdeasAndUnknownMindsets() throws Exception {
        for (String body : new String[]{"{}", "{\"title\":\"x\",\"description\":\"y\",\"goal\":\"OTHER\",\"skillIds\":[\"skill\"]}", "{\"title\":\"x\",\"description\":\"y\",\"goal\":\"LEARNING\",\"skillIds\":[]}"}) {
            mvc.perform(post("/api/v1/collaborate/ideas").principal(principal).contentType(MediaType.APPLICATION_JSON).content(body)).andExpect(status().isBadRequest());
        }
        verifyNoInteractions(service);
    }
    @Test void joinAndReadUseAuthenticatedPrincipal() throws Exception {
        mvc.perform(post("/api/v1/collaborate/ideas/idea/requests?userId=someone-else").principal(principal)
            .contentType(MediaType.APPLICATION_JSON).content("{\"message\":\"I can help\"}")).andExpect(status().isOk());
        verify(service).join("student@test.local", "idea", new JoinInput("I can help"));
        mvc.perform(put("/api/v1/collaborate/notifications/notice/read").principal(principal)).andExpect(status().isOk());
        verify(service).read("student@test.local", "notice");
    }
    @Test void validatesDecisionStatusAndBlankUpdates() throws Exception {
        mvc.perform(put("/api/v1/collaborate/ideas/idea/requests/member").principal(principal)
            .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"OWNER\"}")).andExpect(status().isBadRequest());
        mvc.perform(post("/api/v1/collaborate/ideas/idea/updates").principal(principal)
            .contentType(MediaType.APPLICATION_JSON).content("{\"body\":\"   \"}")).andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }
}

package com.unlearnarc.user;

import com.unlearnarc.user.controller.LearningPreferencesController;
import com.unlearnarc.user.service.LearningPreferencesService;
import org.junit.jupiter.api.*;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.*;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import java.security.Principal;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class LearningPreferencesControllerTest {
    private final LearningPreferencesService service = mock(LearningPreferencesService.class);
    private final Principal principal = new UsernamePasswordAuthenticationToken("learner@example.test", "unused");
    private MockMvc mvc;
    @BeforeEach void setup() { mvc = MockMvcBuilders.standaloneSetup(new LearningPreferencesController(service)).build(); }
    @Test void savesPreferenceForAuthenticatedIdentityOnly() throws Exception {
        when(service.setFocus("learner@example.test", true)).thenReturn(true);
        mvc.perform(put("/api/v1/user-auth/me/learning-preferences").principal(principal)
                .contentType(MediaType.APPLICATION_JSON).content("{\"focusOwnProgress\":true}"))
                .andExpect(status().isOk()).andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.data.focusOwnProgress").value(true));
        verify(service).setFocus("learner@example.test", true);
    }
    @Test void rejectsMissingFlagsAndOversizedReflection() throws Exception {
        mvc.perform(put("/api/v1/user-auth/me/learning-preferences").principal(principal)
                .contentType(MediaType.APPLICATION_JSON).content("{}" )).andExpect(status().isBadRequest());
        mvc.perform(put("/api/v1/user-auth/me/learning-days/today").principal(principal)
                .contentType(MediaType.APPLICATION_JSON).content("{\"restDay\":false,\"reflection\":\"" + "x".repeat(501) + "\"}"))
                .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }
}

package com.innovativeintelli.configurationmgmt.config;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;

import com.innovativeintelli.configurationmgmt.controller.ConfigurationController;
import com.innovativeintelli.configurationmgmt.security.JwtAuthenticationEntryPoint;

/**
 * auth.type=both : both filters are in the chain (order ApiKey -> JWT). Either credential
 * authenticates; when both are present JWT wins because the JWT filter runs last and overwrites.
 *
 * The JWT user lookup ({@code loadUserById}) is the tell-tale that the JWT filter authenticated:
 * present for JWT requests, absent for API-key-only requests.
 */
@RunWith(SpringRunner.class)
@WebMvcTest(ConfigurationController.class)
@Import({ SecurityConfig.class, JwtAuthenticationEntryPoint.class })
@TestPropertySource(properties = { "auth.type=both", "app.apiKey=secret-key" })
public class BothModeAuthTest extends AbstractApiAuthTest {

    @Test
    public void apiKeyAloneAuthenticates() throws Exception {
        mockMvc.perform(get("/api/uploadconfig").param("configid", "c1")
                        .header("X-API-Key", VALID_API_KEY))
                .andExpect(status().isOk())
                .andExpect(content().string("c1 UPLOADED SUCCESSFULLY"));
        // API key path used, not JWT.
        verify(userDetailsService, never()).loadUserById(anyLong());
    }

    @Test
    public void jwtAloneAuthenticates() throws Exception {
        stubValidJwt();
        mockMvc.perform(get("/api/uploadconfig").param("configid", "c1")
                        .header("Authorization", "Bearer " + VALID_JWT))
                .andExpect(status().isOk())
                .andExpect(content().string("c1 UPLOADED SUCCESSFULLY"));
        verify(userDetailsService).loadUserById(1L);
    }

    @Test
    public void whenBothCredentialsPresentJwtWins() throws Exception {
        stubValidJwt();
        mockMvc.perform(get("/api/uploadconfig").param("configid", "c1")
                        .header("Authorization", "Bearer " + VALID_JWT)
                        .header("X-API-Key", VALID_API_KEY))
                .andExpect(status().isOk())
                .andExpect(content().string("c1 UPLOADED SUCCESSFULLY"));
        // JWT filter ran and, being last in the chain, set the final principal -> JWT wins.
        verify(userDetailsService).loadUserById(1L);
    }

    @Test
    public void noCredentialsAreRejected() throws Exception {
        mockMvc.perform(get("/api/uploadconfig").param("configid", "c1"))
                .andExpect(status().isUnauthorized())
                .andExpect(unauthenticated());
    }
}

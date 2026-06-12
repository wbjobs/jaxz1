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
 * auth.type=apikey : only the API key filter is in the chain. JWT must be inactive.
 *
 * For the API key path a 200 plus "JWT user lookup never invoked" shows authentication came from
 * the key, not a token.
 */
@RunWith(SpringRunner.class)
@WebMvcTest(ConfigurationController.class)
@Import({ SecurityConfig.class, JwtAuthenticationEntryPoint.class })
@TestPropertySource(properties = { "auth.type=apikey", "app.apiKey=secret-key" })
public class ApiKeyModeAuthTest extends AbstractApiAuthTest {

    @Test
    public void validApiKeyAuthenticates() throws Exception {
        mockMvc.perform(get("/api/uploadconfig").param("configid", "c1")
                        .header("X-API-Key", VALID_API_KEY))
                .andExpect(status().isOk())
                .andExpect(content().string("c1 UPLOADED SUCCESSFULLY"));
        verify(userDetailsService, never()).loadUserById(anyLong());
    }

    @Test
    public void jwtIsIgnoredInApiKeyMode() throws Exception {
        stubValidJwt();
        mockMvc.perform(get("/api/uploadconfig").param("configid", "c1")
                        .header("Authorization", "Bearer " + VALID_JWT))
                .andExpect(status().isUnauthorized())
                .andExpect(unauthenticated());
        verify(userDetailsService, never()).loadUserById(anyLong());
    }

    @Test
    public void wrongApiKeyIsRejected() throws Exception {
        mockMvc.perform(get("/api/uploadconfig").param("configid", "c1")
                        .header("X-API-Key", "wrong-key"))
                .andExpect(status().isUnauthorized())
                .andExpect(unauthenticated());
    }

    @Test
    public void noCredentialsAreRejected() throws Exception {
        mockMvc.perform(get("/api/uploadconfig").param("configid", "c1"))
                .andExpect(status().isUnauthorized())
                .andExpect(unauthenticated());
    }
}

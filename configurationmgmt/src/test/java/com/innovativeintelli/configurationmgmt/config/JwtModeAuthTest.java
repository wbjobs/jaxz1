package com.innovativeintelli.configurationmgmt.config;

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
 * auth.type=jwt : only the JWT filter is in the chain (original behavior). The API key path must
 * be inactive.
 *
 * A 200 response proves the request was authenticated (anyRequest().authenticated()); which
 * mechanism authenticated is checked by whether the JWT user lookup was invoked.
 */
@RunWith(SpringRunner.class)
@WebMvcTest(ConfigurationController.class)
@Import({ SecurityConfig.class, JwtAuthenticationEntryPoint.class })
@TestPropertySource(properties = { "auth.type=jwt", "app.apiKey=secret-key" })
public class JwtModeAuthTest extends AbstractApiAuthTest {

    @Test
    public void validJwtAuthenticates() throws Exception {
        stubValidJwt();
        mockMvc.perform(get("/api/uploadconfig").param("configid", "c1")
                        .header("Authorization", "Bearer " + VALID_JWT))
                .andExpect(status().isOk())
                .andExpect(content().string("c1 UPLOADED SUCCESSFULLY"));
        verify(userDetailsService).loadUserById(1L);
    }

    @Test
    public void apiKeyIsIgnoredInJwtMode() throws Exception {
        mockMvc.perform(get("/api/uploadconfig").param("configid", "c1")
                        .header("X-API-Key", VALID_API_KEY))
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

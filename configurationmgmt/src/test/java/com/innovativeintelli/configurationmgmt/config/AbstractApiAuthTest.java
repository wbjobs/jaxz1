package com.innovativeintelli.configurationmgmt.config;

import static org.mockito.BDDMockito.given;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;

import org.junit.Before;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.innovativeintelli.configurationmgmt.security.CustomUserDetailsService;
import com.innovativeintelli.configurationmgmt.security.JwtTokenProvider;

/**
 * Shared fixtures for the auth.type mode tests.
 *
 * Each concrete subclass boots a {@code @WebMvcTest} context with a specific {@code auth.type} and
 * drives the REAL Spring Security filter chain (built via {@code springSecurity()}), so assertions
 * reflect exactly which filters SecurityConfig wires in for that mode. The JWT collaborators are
 * mocked, so no token signing or remote user lookup happens.
 */
abstract class AbstractApiAuthTest {

    static final String VALID_API_KEY = "secret-key";
    static final String VALID_JWT = "valid.jwt.token";

    @Autowired
    protected WebApplicationContext context;

    @MockBean
    protected JwtTokenProvider tokenProvider;

    @MockBean
    protected CustomUserDetailsService userDetailsService;

    protected MockMvc mockMvc;

    @Before
    public void setUpMockMvc() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    /** Make {@link #VALID_JWT} resolve to an authenticated user named "jwt-user". */
    protected void stubValidJwt() {
        UserDetails user = User.withUsername("jwt-user").password("x").authorities("ROLE_USER").build();
        given(tokenProvider.validateToken(VALID_JWT)).willReturn(true);
        given(tokenProvider.getUserIdFromJWT(VALID_JWT)).willReturn(1L);
        given(userDetailsService.loadUserById(1L)).willReturn(user);
    }
}

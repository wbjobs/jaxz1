package com.innovativeintelli.configurationmgmt.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableGlobalMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.client.RestTemplate;

import com.innovativeintelli.configurationmgmt.security.ApiKeyAuthFilter;
import com.innovativeintelli.configurationmgmt.security.JwtAuthenticationEntryPoint;
import com.innovativeintelli.configurationmgmt.security.JwtAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableGlobalMethodSecurity(
        securedEnabled = true,
        jsr250Enabled = true,
        prePostEnabled = true
)
public class SecurityConfig extends WebSecurityConfigurerAdapter {

    @Autowired
    private JwtAuthenticationEntryPoint unauthorizedHandler;

    @Value("${auth.type:jwt}")
    private String authType;

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter();
    }

    @Bean
    public ApiKeyAuthFilter apiKeyAuthFilter() {
        return new ApiKeyAuthFilter();
    }

    @Bean
    public RestTemplate restTemplate() {
    	return new RestTemplate();
    }


    @Override
    protected void configure(HttpSecurity http) throws Exception {
        http
                .cors()
                    .and()
                .csrf()
                    .disable()
                .exceptionHandling()
                    .authenticationEntryPoint(unauthorizedHandler)
                    .and()
                .sessionManagement()
                    .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                    .and()
                .authorizeRequests()
                    .antMatchers("/",
                        "/favicon.ico",
                        "/**/*.png",
                        "/**/*.gif",
                        "/**/*.svg",
                        "/**/*.jpg",
                        "/**/*.html",
                        "/**/*.css",
                        "/**/*.js")
                        .permitAll()
                    .anyRequest()
                        .authenticated();

        // Register filters based on auth.type configuration:
        //   "jwt"    - only JWT filter (default, backward compatible)
        //   "apikey" - only API Key filter
        //   "both"   - API Key filter first, then JWT filter as fallback
        //
        // Filter chain order (both mode):
        //   ApiKeyAuthFilter -> JwtAuthenticationFilter -> UsernamePasswordAuthenticationFilter
        //
        // When both filters are active, ApiKeyAuthFilter runs first. If the request
        // carries a valid X-API-Key header, authentication is set immediately.
        // JwtAuthenticationFilter runs next: it checks for an Authorization header,
        // and only sets JWT-based auth when SecurityContext is not yet authenticated.
        if ("both".equalsIgnoreCase(authType) || "jwt".equalsIgnoreCase(authType)) {
            http.addFilterBefore(jwtAuthenticationFilter(),
                    UsernamePasswordAuthenticationFilter.class);
        }
        if ("both".equalsIgnoreCase(authType) || "apikey".equalsIgnoreCase(authType)) {
            // ApiKeyAuthFilter is always registered before JwtAuthenticationFilter
            // so that machine-to-machine API Key auth is tried first.
            if ("both".equalsIgnoreCase(authType)) {
                http.addFilterBefore(apiKeyAuthFilter(),
                        JwtAuthenticationFilter.class);
            } else {
                http.addFilterBefore(apiKeyAuthFilter(),
                        UsernamePasswordAuthenticationFilter.class);
            }
        }
    }
}
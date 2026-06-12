package com.innovativeintelli.configurationmgmt.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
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

    // Selects the active authentication mechanism: "jwt" (default), "apikey", or "both".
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

    // Keep the custom filters out of the global servlet filter chain so they run ONLY where they
    // are explicitly added below per auth.type. A plain Filter @Bean is otherwise auto-registered
    // for every request, which would let a filter authenticate even in a mode where it isn't selected.
    @Bean
    public FilterRegistrationBean<JwtAuthenticationFilter> jwtAuthenticationFilterRegistration(JwtAuthenticationFilter filter) {
        FilterRegistrationBean<JwtAuthenticationFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }

    @Bean
    public FilterRegistrationBean<ApiKeyAuthFilter> apiKeyAuthFilterRegistration(ApiKeyAuthFilter filter) {
        FilterRegistrationBean<ApiKeyAuthFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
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

        // Register authentication filters according to auth.type.
        // Default ("jwt") keeps the original chain so the existing path is unchanged.
        if ("apikey".equalsIgnoreCase(authType)) {
            http.addFilterBefore(apiKeyAuthFilter(), UsernamePasswordAuthenticationFilter.class);
        } else if ("both".equalsIgnoreCase(authType)) {
            // Chain order: ApiKey -> JWT -> UsernamePasswordAuthenticationFilter.
            // JWT runs after ApiKey, so a valid JWT takes precedence when a request carries both credentials.
            http.addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);
            http.addFilterBefore(apiKeyAuthFilter(), JwtAuthenticationFilter.class);
        } else {
            // "jwt" or any unrecognized value -> original JWT-only behavior.
            http.addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class);
        }

    }
}
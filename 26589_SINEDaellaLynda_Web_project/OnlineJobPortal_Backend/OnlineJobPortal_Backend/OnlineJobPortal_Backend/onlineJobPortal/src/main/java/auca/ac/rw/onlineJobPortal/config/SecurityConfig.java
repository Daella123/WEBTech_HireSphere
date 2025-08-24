package auca.ac.rw.onlineJobPortal.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf().disable()
                .cors().and()
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/**").permitAll() // Allow access to authentication endpoints
                        .requestMatchers("/recruiter/recruiter_profile/**").permitAll()
                        .requestMatchers("/recruiter/jobs/**").permitAll()
                        .requestMatchers("/categories/**").permitAll()
                        .requestMatchers("/recruiter/getjobs/**").permitAll()
                        .requestMatchers("/jobseeker/jobs/**").permitAll()
                        .requestMatchers("/jobseeker/applications/**").permitAll()
                        .requestMatchers("/jobseeker/getuser/**").permitAll()
                        .requestMatchers("/jobseeker/profile/**").permitAll()
                        .requestMatchers("/recruiter/applications/**").permitAll()
                        // .requestMatchers("/recruiter/{applicationId}/status").permitAll()
                        .requestMatchers("/recruiter/*/status").permitAll()
                        .requestMatchers("/files/**").permitAll()
                        .requestMatchers("/search/global/**").permitAll()
                        .anyRequest().authenticated() // Protect all other endpoints
                )
                .httpBasic(); // You can replace this with formLogin() or other authentication methods as needed
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    

    
}


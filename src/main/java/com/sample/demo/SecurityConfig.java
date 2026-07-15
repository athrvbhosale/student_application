package com.sample.demo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

	    http
	        .csrf(csrf -> csrf.disable())

	        .headers(headers ->
	            headers.frameOptions(
	                frame -> frame.disable()
	            )
	        )

	        .authorizeHttpRequests(auth -> auth
	            .requestMatchers("/h2-console/**").permitAll()
	            
	            .requestMatchers("/assign").permitAll()
	            
	            .requestMatchers("/students/*/teacher/*").hasRole("ADMIN")
	            
	            .requestMatchers("/students/add/**").hasRole("ADMIN")
	            .requestMatchers("/students/edit/**").hasRole("ADMIN")
	            .requestMatchers("/students/delete/**").hasRole("ADMIN")

	            .requestMatchers("/students/**").hasAnyRole("ADMIN", "USER")
	            
	            .requestMatchers("/teachers/**").permitAll()
	            
	            .anyRequest().authenticated()
	        )
	        .formLogin(Customizer.withDefaults());

	    return http.build();
	}
    
    @Bean
    UserDetailsService userDetailsService() {

        UserDetails admin = User.builder()
                .username("admin")
                .password("{noop}admin1234")
                .roles("ADMIN")
                .build();

        UserDetails user = User.builder()
                .username("athrv")
                .password("{noop}1234")
                .roles("USER")
                .build();

        return new InMemoryUserDetailsManager(admin, user);
    }
}
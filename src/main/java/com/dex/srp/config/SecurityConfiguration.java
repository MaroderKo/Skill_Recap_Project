package com.dex.srp.config;

import com.dex.srp.exception.handler.RestAuthenticationEntryPoint;
import com.dex.srp.security.JwtAuthenticationFilter;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
@Profile("security")
public class SecurityConfiguration {

    @Bean
    SecurityFilterChain springSecurityFilterChainConfig(HttpSecurity http, JwtAuthenticationFilter jwtAuthenticationFilter, RestAuthenticationEntryPoint restAuthenticationEntryPoint) {
        return http
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(matcher ->
                        matcher
                                .requestMatchers("/login/**").permitAll()
                                .requestMatchers("/error").permitAll()
                                .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .exceptionHandling(cnfg ->
                        cnfg.authenticationEntryPoint(restAuthenticationEntryPoint)
                )
                .build();
    }

    @Bean
    JwtAuthenticationFilter jwtAuthenticationFilter(RestAuthenticationEntryPoint restAuthenticationEntryPoint,
                                                    AuthenticationConfiguration authenticationConfiguration) {
        return new JwtAuthenticationFilter(authenticationConfiguration.getAuthenticationManager(), restAuthenticationEntryPoint);
    }

}

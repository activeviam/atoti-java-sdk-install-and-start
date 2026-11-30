/*
 * (C) ActiveViam 2026
 * ALL RIGHTS RESERVED. This material is the CONFIDENTIAL and PROPRIETARY
 * property of ActiveViam. Any unauthorized use,
 * reproduction or transfer of this material is strictly prohibited
 *
 */

package com.activeviam.sample.datastore;

import com.activeviam.springboot.atoti.server.starter.api.AtotiSecurityProperties;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.EnableGlobalAuthentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

/** Declares two in-memory users, {@code admin} and {@code user}, whose password is their name. */
@EnableGlobalAuthentication
@Configuration
@RequiredArgsConstructor
public class SecurityConfig {

  public static final String USER_ADMIN = "admin";
  public static final String USER_USER = "user";

  @Bean
  public UserDetailsService userDetailsService(final PasswordEncoder passwordEncoder) {
    final UserDetails userAdmin =
        User.withUsername(USER_ADMIN)
            .password(passwordEncoder.encode(USER_ADMIN))
            .authorities(AtotiSecurityProperties.ROLE_ADMIN, AtotiSecurityProperties.ROLE_USER)
            .build();
    final UserDetails commonUser =
        User.withUsername(USER_USER)
            .password(passwordEncoder.encode(USER_USER))
            .authorities(AtotiSecurityProperties.ROLE_USER)
            .build();

    return new InMemoryUserDetailsManager(List.of(userAdmin, commonUser));
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  public AuthenticationManager globalAuthenticationManager(
      final List<AuthenticationProvider> authenticationProviders) {
    return new ProviderManager(authenticationProviders);
  }

  @Bean
  public AuthenticationProvider inMemoryAuthenticationProvider(
      final UserDetailsService userDetailsService, final PasswordEncoder passwordEncoder) {
    final var authenticationProvider = new DaoAuthenticationProvider(userDetailsService);
    authenticationProvider.setPasswordEncoder(passwordEncoder);
    return authenticationProvider;
  }
}

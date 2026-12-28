package com.leandrosnazareth.sistema;

import java.util.Collection;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.authority.mapping.GrantedAuthoritiesMapper;
import org.springframework.security.oauth2.core.oidc.user.OidcUserAuthority;
import org.springframework.security.web.SecurityFilterChain;

import com.leandrosnazareth.sistema.collaborator.EmployeeLoginSuccessHandler;
import com.leandrosnazareth.sistema.collaborator.LocalDevLoginSuccessHandler;

@Configuration
public class PortalSecurityConfig {

	@Bean
	SecurityFilterChain portalSecurityFilterChain(
			HttpSecurity http,
			ObjectProvider<ClientRegistrationRepository> registrations,
			EmployeeLoginSuccessHandler employeeLoginSuccessHandler,
			LocalDevLoginSuccessHandler localDevLoginSuccessHandler,
			Environment environment) throws Exception {
		if (registrations.getIfAvailable() == null) {
			if (environment.acceptsProfiles(Profiles.of("dev-login"))) {
				http.authorizeHttpRequests(authorize -> authorize
					.requestMatchers("/mgs/**", "/marca.svg", "/error").permitAll()
					.requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
					.anyRequest().authenticated())
					.formLogin(form -> form
						.loginPage("/login")
						.successHandler(localDevLoginSuccessHandler)
						.permitAll())
					.httpBasic(basic -> basic.disable());
				return http.build();
			}
			http.authorizeHttpRequests(authorize -> authorize
				.requestMatchers("/mgs/**", "/marca.svg", "/error").permitAll()
				.anyRequest().denyAll())
				.formLogin(form -> form.disable())
				.httpBasic(basic -> basic.disable());
			return http.build();
		}

		http.authorizeHttpRequests(authorize -> authorize
				.requestMatchers("/mgs/**", "/marca.svg", "/error").permitAll()
				.requestMatchers("/admin", "/admin/**").hasRole("ADMIN")
				.anyRequest().authenticated())
			.oauth2Login(oauth2 -> oauth2
				.userInfoEndpoint(userInfo ->
					userInfo.userAuthoritiesMapper(oidcRoleAuthoritiesMapper()))
				.successHandler(employeeLoginSuccessHandler))
			.formLogin(form -> form.disable())
			.httpBasic(basic -> basic.disable());
		return http.build();
	}

	@Bean
	GrantedAuthoritiesMapper oidcRoleAuthoritiesMapper() {
		return authorities -> {
			Set<GrantedAuthority> mapped = new HashSet<>(authorities);
			for (GrantedAuthority authority : authorities) {
				if (authority instanceof OidcUserAuthority oidcAuthority) {
					Map<String, Object> claims = oidcAuthority.getAttributes();
					addRoles(mapped, claims.get("roles"));
					Object realmAccess = claims.get("realm_access");
					if (realmAccess instanceof Map<?, ?> realmClaims) {
						addRoles(mapped, realmClaims.get("roles"));
					}
				}
			}
			return mapped;
		};
	}

	private static void addRoles(Set<GrantedAuthority> authorities, Object claim) {
		if (claim instanceof Collection<?> roles) {
			for (Object role : roles) {
				if (role instanceof String name && name.matches("[A-Za-z0-9_-]+")) {
					authorities.add(new SimpleGrantedAuthority("ROLE_" + name.toUpperCase(Locale.ROOT)));
				}
			}
		}
	}
}

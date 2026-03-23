package com.ssafy.fintech.common.auth.config;

import static org.springframework.security.config.Customizer.withDefaults;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ssafy.fintech.common.auth.filter.JwtAuthenticationFilter;
import com.ssafy.fintech.common.auth.handler.JwtAccessDeniedHandler;
import com.ssafy.fintech.common.auth.handler.JwtAuthenticationEntryPoint;
import com.ssafy.fintech.common.auth.handler.OAuth2LoginFailureHandler;
import com.ssafy.fintech.common.auth.handler.OAuth2LoginSuccessHandler;
import com.ssafy.fintech.common.auth.service.CustomOAuth2UserService;
import com.ssafy.fintech.common.auth.util.HttpCookieOAuth2AuthorizationRequestRepository;
import com.ssafy.fintech.common.auth.util.JwtProvider;
import com.ssafy.fintech.domain.auth.repository.AuthRedisRepository;

import lombok.RequiredArgsConstructor;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

	private final CustomOAuth2UserService customOAuth2UserService;
	private final OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;
	private final OAuth2LoginFailureHandler oAuth2LoginFailureHandler;
	private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
	private final JwtAccessDeniedHandler jwtAccessDeniedHandler;
	private final JwtProvider jwtProvider;
	private final ObjectMapper objectMapper;
	private final AuthRedisRepository authRedisRepository;
	private final HttpCookieOAuth2AuthorizationRequestRepository cookieAuthorizationRequestRepository;

	@Bean
	public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
		return http
			.cors(withDefaults())
			.csrf(AbstractHttpConfigurer::disable)
			.formLogin(AbstractHttpConfigurer::disable)
			.httpBasic(AbstractHttpConfigurer::disable)
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
			.securityContext(context -> context.requireExplicitSave(false))
			.exceptionHandling(ex -> ex
				.authenticationEntryPoint(jwtAuthenticationEntryPoint)
				.accessDeniedHandler(jwtAccessDeniedHandler))
			.oauth2Login(oauth2 -> oauth2
				.authorizationEndpoint(endpoint -> endpoint
					.authorizationRequestRepository(cookieAuthorizationRequestRepository))
				.userInfoEndpoint(userInfo -> userInfo.userService(customOAuth2UserService))
				.successHandler(oAuth2LoginSuccessHandler)
				.failureHandler(oAuth2LoginFailureHandler))
			.authorizeHttpRequests(auth -> auth
				.requestMatchers(
					"/swagger-ui/**",
					"/v3/api-docs/**",
					"/h2-console/**",
					"/error",
					"/oauth2/authorization/**",
					"/login/oauth2/**",
					"/auth/token",
					"/auth/reissue")
				.permitAll()
				.anyRequest().authenticated())
			.addFilterBefore(new JwtAuthenticationFilter(jwtProvider, objectMapper, authRedisRepository),
				UsernamePasswordAuthenticationFilter.class)
			.build();
	}
}

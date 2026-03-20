package com.ssafy.fintech.common.auth.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {

	private Token access = new Token();
	private Token refresh = new Token();
	private Cookie cookie = new Cookie();

	@Getter
	@Setter
	public static class Token {
		private String secret;
		private long expiration;
	}

	@Getter
	@Setter
	public static class Cookie {
		private boolean secure;
		private String sameSite;
	}
}

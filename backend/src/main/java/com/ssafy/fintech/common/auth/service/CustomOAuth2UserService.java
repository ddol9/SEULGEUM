package com.ssafy.fintech.common.auth.service;

import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ssafy.fintech.common.auth.model.CustomOAuth2User;
import com.ssafy.fintech.common.auth.service.oauth2.GoogleOAuth2UserInfo;
import com.ssafy.fintech.common.auth.service.oauth2.OAuth2UserInfo;
import com.ssafy.fintech.domain.member.entity.Member;
import com.ssafy.fintech.domain.member.entity.enums.Provider;
import com.ssafy.fintech.domain.member.repository.MemberRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomOAuth2UserService extends DefaultOAuth2UserService {

	private final MemberRepository memberRepository;

	@Override
	@Transactional
	public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
		OAuth2User oAuth2User = super.loadUser(userRequest);
		String registrationId = userRequest.getClientRegistration().getRegistrationId();
		OAuth2UserInfo userInfo = extractUserInfo(registrationId, oAuth2User.getAttributes());

		Provider provider = Provider.valueOf(registrationId.toUpperCase());
		Member member = memberRepository.findByProviderAndProviderId(provider, userInfo.getProviderId())
			.map(existing -> syncProfile(existing, userInfo))
			.orElseGet(() -> createMember(provider, userInfo));

		return new CustomOAuth2User(member.getId(), oAuth2User.getAttributes());
	}

	private OAuth2UserInfo extractUserInfo(String registrationId, java.util.Map<String, Object> attributes) {
		return switch (registrationId.toLowerCase()) {
			case "google" -> new GoogleOAuth2UserInfo(attributes);
			default -> throw new OAuth2AuthenticationException("지원하지 않는 소셜 로그인 제공자: " + registrationId);
		};
	}

	private Member syncProfile(Member member, OAuth2UserInfo userInfo) {
		member.changeName(userInfo.getName());
		member.changeEmail(userInfo.getEmail());
		return member;
	}

	private Member createMember(Provider provider, OAuth2UserInfo userInfo) {
		Member member = Member.builder()
			.provider(provider)
			.providerId(userInfo.getProviderId())
			.name(userInfo.getName())
			.email(userInfo.getEmail())
			.build();
		return memberRepository.save(member);
	}
}

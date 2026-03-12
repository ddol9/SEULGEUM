package com.ssafy.fintech.domain.member.entity;

import com.ssafy.fintech.common.entity.BaseEntity;
import com.ssafy.fintech.domain.member.entity.enums.Provider;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
    name = "members",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_members_provider_provider_id",
            columnNames = {"provider", "provider_id"}
        )
    }
)
public class Member extends BaseEntity {

    @Id
    @GeneratedValue
    @UuidGenerator
    @JdbcTypeCode(SqlTypes.BINARY)
    @Column(name = "id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "provider", nullable = false, length = 20)
    private Provider provider;

    @Column(name = "provider_id", nullable = false)
    private String providerId;

    @Column(name = "email")
    private String email;

    @Column(name = "name")
    private String name;

    @Builder
    private Member(Provider provider, String providerId, String email, String name) {
        this.provider = requireProvider(provider);
        this.providerId = requireText(providerId, "providerId");
        this.email = normalizeOptionalText(email);
        this.name = normalizeOptionalText(name);
    }

    public void changeName(String name) {
        this.name = normalizeOptionalText(name);
    }

    public void changeEmail(String email) {
        this.email = normalizeOptionalText(email);
    }

    public void changeProviderId(String providerId) {
        this.providerId = requireText(providerId, "providerId");
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }

    private static Provider requireProvider(Provider provider) {
        if (provider == null) {
            throw new IllegalArgumentException("provider must not be null");
        }
        return provider;
    }

    private static String normalizeOptionalText(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }
}

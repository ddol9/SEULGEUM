package com.ssafy.fintech.domain.episode.entity;

import java.util.Objects;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UuidGenerator;
import org.hibernate.type.SqlTypes;

import com.ssafy.fintech.common.entity.BaseEntity;

import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(name = "seminar_slide_items", indexes = {
	@Index(name = "idx_seminar_slide_items_point", columnList = "slide_point_id")
})
public class SeminarSlideItem extends BaseEntity {

	@Id
	@GeneratedValue
	@UuidGenerator
	@JdbcTypeCode(SqlTypes.BINARY)
	@Column(name = "id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "slide_point_id", nullable = false, updatable = false)
	private SeminarSlidePoint slidePoint;

	@Column(name = "display_order", nullable = false, columnDefinition = "TINYINT")
	private int displayOrder;

	@Column(name = "content", nullable = false, length = 255)
	private String content;

	@Builder
	private SeminarSlideItem(SeminarSlidePoint slidePoint, int displayOrder, String content) {
		this.slidePoint = Objects.requireNonNull(slidePoint, "slidePoint must not be null");
		this.displayOrder = displayOrder;
		this.content = requireText(content, "content");
	}

	private static String requireText(String value, String fieldName) {
		if (value == null) {
			throw new IllegalArgumentException(fieldName + " must not be null");
		}
		String normalized = value.trim();
		if (normalized.isEmpty()) {
			throw new IllegalArgumentException(fieldName + " must not be blank");
		}
		return normalized;
	}
}

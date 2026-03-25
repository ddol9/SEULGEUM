package com.ssafy.fintech.domain.episode.entity;

import java.util.ArrayList;
import java.util.List;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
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
@Table(name = "seminar_slide_points", indexes = {
	@Index(name = "idx_seminar_slide_points_section", columnList = "section_id")
})
public class SeminarSlidePoint extends BaseEntity {

	@Id
	@GeneratedValue
	@UuidGenerator
	@JdbcTypeCode(SqlTypes.BINARY)
	@Column(name = "id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "section_id", nullable = false, updatable = false)
	private SeminarSection section;

	@Column(name = "display_order", nullable = false, columnDefinition = "TINYINT")
	private int displayOrder;

	@Column(name = "header", nullable = false, length = 255)
	private String header;

	@Column(name = "description", length = 255)
	private String description;

	@OneToMany(mappedBy = "slidePoint", fetch = FetchType.LAZY)
	@OrderBy("displayOrder ASC")
	private List<SeminarSlideItem> slideItems = new ArrayList<>();

	@Builder
	private SeminarSlidePoint(SeminarSection section, int displayOrder, String header, String description) {
		this.section = Objects.requireNonNull(section, "section must not be null");
		this.displayOrder = displayOrder;
		this.header = requireText(header, "header");
		this.description = normalizeOptionalText(description);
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

	private static String normalizeOptionalText(String value) {
		if (value == null) {
			return null;
		}
		String normalized = value.trim();
		return normalized.isEmpty() ? null : normalized;
	}
}

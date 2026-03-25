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
@Table(name = "seminar_sections", indexes = {
	@Index(name = "idx_seminar_sections_episode", columnList = "episode_id")
})
public class SeminarSection extends BaseEntity {

	@Id
	@GeneratedValue
	@UuidGenerator
	@JdbcTypeCode(SqlTypes.BINARY)
	@Column(name = "id", nullable = false, updatable = false, columnDefinition = "BINARY(16)")
	private UUID id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "episode_id", nullable = false, updatable = false)
	private Seminar seminar;

	@Column(name = "display_order", nullable = false, columnDefinition = "TINYINT")
	private int displayOrder;

	@Column(name = "title", nullable = false, length = 100)
	private String title;

	@OneToMany(mappedBy = "section", fetch = FetchType.LAZY)
	@OrderBy("displayOrder ASC")
	private List<SeminarSlidePoint> slidePoints = new ArrayList<>();

	@Builder
	private SeminarSection(Seminar seminar, int displayOrder, String title) {
		this.seminar = Objects.requireNonNull(seminar, "seminar must not be null");
		this.displayOrder = displayOrder;
		this.title = requireText(title, "title");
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

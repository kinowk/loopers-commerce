package com.loopers.domain;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * 생성/수정 시각에 더해 deleted_at 기반 소프트 삭제를 제공한다.
 */
@MappedSuperclass
@Getter
public abstract class SoftDeleteEntity extends BaseTimeEntity {

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    public boolean isDeleted() {
        return this.deletedAt != null;
    }

    /**
     * 멱등하게 동작한다. 이미 삭제된 경우 최초 삭제 시각을 유지한다.
     */
    public void delete() {
        if (this.deletedAt == null) {
            this.deletedAt = LocalDateTime.now();
        }
    }
}

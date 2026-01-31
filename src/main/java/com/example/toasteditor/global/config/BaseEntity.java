package com.example.toasteditor.global.config;

import jakarta.persistence.*;
import lombok.Getter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * BaseEntity - 모든 엔티티의 공통 필드를 정의하는 추상 클래스
 *
 * 추상 클래스(abstract class)란?
 * - 직접 객체를 생성할 수 없고, 상속받아 사용해야 하는 클래스
 * - 공통 기능을 모아두고 자식 클래스에서 재사용
 *
 * @MappedSuperclass: JPA에서 이 클래스는 테이블로 생성하지 않고,
 *                    상속받는 클래스에 필드만 물려줌
 *
 * @EntityListeners(AuditingEntityListener.class):
 * - JPA Auditing 기능 활성화
 * - 엔티티 저장/수정 시 자동으로 날짜 필드 갱신
 */
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
@Getter
public abstract class BaseEntity {

    /**
     * 기본 키 (Primary Key)
     *
     * @Id: 이 필드가 기본 키임을 나타냄
     * @GeneratedValue(strategy = GenerationType.IDENTITY):
     * - 데이터베이스가 자동으로 ID 값을 증가시켜 부여
     * - MySQL의 AUTO_INCREMENT, H2의 IDENTITY와 동일
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 생성 일시
     *
     * @CreatedDate: 엔티티가 처음 저장될 때 자동으로 현재 시간 저장
     * @Column(updatable = false): 한 번 저장되면 수정 불가
     */
    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdDttm;

    /**
     * 수정 일시
     *
     * @LastModifiedDate: 엔티티가 수정될 때마다 자동으로 현재 시간 저장
     */
    @LastModifiedDate
    private LocalDateTime updatedDttm;
}

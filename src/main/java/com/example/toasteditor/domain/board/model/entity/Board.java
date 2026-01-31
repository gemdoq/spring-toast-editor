package com.example.toasteditor.domain.board.model.entity;

import com.example.toasteditor.global.config.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * Board 엔티티 - 게시글 정보를 저장하는 테이블과 매핑
 *
 * @Entity: 이 클래스가 JPA 엔티티임을 나타냄 (데이터베이스 테이블과 매핑)
 * @Table(name = "tb_board"): 매핑될 테이블 이름 지정
 * @Getter: Lombok이 모든 필드의 getter 메서드 자동 생성
 * @NoArgsConstructor: 기본 생성자 자동 생성 (JPA는 기본 생성자 필수)
 *   - AccessLevel.PROTECTED: 외부에서 직접 new Board() 호출 방지
 *   - 객체 생성은 아래의 생성자나 빌더를 통해서만 하도록 유도
 */
@Entity
@Table(name = "tb_board")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Board extends BaseEntity {

    /**
     * 게시글 제목
     *
     * @Column: 컬럼 속성 지정
     * - nullable = false: NOT NULL 제약조건
     * - length = 100: VARCHAR(100)
     */
    @Column(nullable = false, length = 100)
    private String title;

    /**
     * 게시글 내용 (HTML 형식)
     *
     * columnDefinition = "TEXT": 긴 텍스트 저장을 위한 TEXT 타입
     * - VARCHAR는 최대 길이 제한이 있음 (보통 255자 또는 65535바이트)
     * - TEXT는 대용량 텍스트 저장 가능 (최대 65535바이트)
     * - Toast UI Editor의 HTML 출력은 길이가 길 수 있어 TEXT 사용
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    /**
     * 작성자
     */
    @Column(nullable = false, length = 50)
    private String author;

    /**
     * 생성자: 새 게시글 생성 시 사용
     *
     * @param title   게시글 제목
     * @param content 게시글 내용 (Sanitize된 HTML)
     * @param author  작성자
     */
    public Board(String title, String content, String author) {
        this.title = title;
        this.content = content;
        this.author = author;
    }

    /**
     * 게시글 수정 메서드
     *
     * Setter 대신 명시적인 메서드를 사용하는 이유:
     * 1. 의도가 명확함 (update라는 행위를 표현)
     * 2. 필요한 필드만 수정 가능 (author는 수정 불가)
     * 3. 비즈니스 로직을 추가하기 쉬움 (예: 수정 이력 기록)
     *
     * @param title   새 제목
     * @param content 새 내용 (Sanitize된 HTML)
     */
    public void update(String title, String content) {
        this.title = title;
        this.content = content;
    }
}

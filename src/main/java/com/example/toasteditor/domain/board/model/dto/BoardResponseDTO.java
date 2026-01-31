package com.example.toasteditor.domain.board.model.dto;

import com.example.toasteditor.domain.board.model.entity.Board;
import lombok.Getter;

import java.time.LocalDateTime;

/**
 * BoardResponseDTO - 게시글 조회 응답 데이터
 *
 * Response DTO를 사용하는 이유:
 * 1. 엔티티의 모든 필드를 노출하지 않음 (보안)
 * 2. 클라이언트에 필요한 형태로 데이터 가공 가능
 * 3. 순환 참조 방지 (엔티티 간 연관관계가 있을 때)
 * 4. API 응답 형식을 일관성 있게 유지
 *
 * @Getter: Lombok이 getter 메서드 자동 생성
 * - JSON 직렬화(객체 → JSON 변환) 시 getter 사용
 */
@Getter
public class BoardResponseDTO {

    private final Long id;
    private final String title;
    private final String content;      // Sanitize된 안전한 HTML
    private final String author;
    private final LocalDateTime createdDttm;
    private final LocalDateTime updatedDttm;

    /**
     * 생성자: 엔티티를 DTO로 변환
     *
     * 정적 팩토리 메서드(from) 대신 생성자를 사용한 간단한 방식
     * - 엔티티의 필요한 필드만 추출하여 DTO 생성
     *
     * @param board Board 엔티티
     */
    public BoardResponseDTO(Board board) {
        this.id = board.getId();
        this.title = board.getTitle();
        this.content = board.getContent();
        this.author = board.getAuthor();
        this.createdDttm = board.getCreatedDttm();
        this.updatedDttm = board.getUpdatedDttm();
    }
}

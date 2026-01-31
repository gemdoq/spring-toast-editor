package com.example.toasteditor.domain.board.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/**
 * BoardRequestDTO - 게시글 생성/수정 요청 데이터
 *
 * DTO(Data Transfer Object)란?
 * - 계층 간 데이터 전달을 위한 객체
 * - 클라이언트 → 서버로 데이터를 전달할 때 사용
 * - 엔티티와 분리하여 API 스펙 변경에 유연하게 대응
 *
 * Request DTO vs Entity 분리 이유:
 * 1. 클라이언트가 보내는 데이터와 DB 저장 데이터가 다를 수 있음
 * 2. 검증 로직을 DTO에 집중시킬 수 있음
 * 3. API 변경 시 엔티티에 영향을 주지 않음
 *
 * @Getter, @Setter: Lombok이 getter/setter 메서드 자동 생성
 * - JSON 역직렬화(JSON → 객체 변환) 시 setter 필요
 */
@Getter
@Setter
public class BoardRequestDTO {

    /**
     * 게시글 제목
     *
     * @NotBlank: null, 빈 문자열(""), 공백만 있는 문자열("   ") 모두 허용 안 함
     * - @NotNull: null만 체크
     * - @NotEmpty: null과 빈 문자열 체크
     * - @NotBlank: null, 빈 문자열, 공백 문자열 모두 체크
     *
     * @Size(max = 100): 최대 100자까지만 허용
     * - message: 검증 실패 시 반환할 에러 메시지
     */
    @NotBlank(message = "제목은 필수입니다.")
    @Size(max = 100, message = "제목은 100자 이내여야 합니다.")
    private String title;

    /**
     * 게시글 내용 (HTML 형식)
     *
     * Toast UI Editor에서 생성된 HTML이 여기에 담김
     * 서버에서 HtmlSanitizer로 정화(sanitize) 처리됨
     */
    @NotBlank(message = "내용은 필수입니다.")
    private String content;
}

package com.example.toasteditor.global.exception;

/**
 * BoardNotFoundException - 게시글을 찾을 수 없을 때 발생하는 예외
 *
 * RuntimeException을 상속받는 이유:
 * - Checked Exception: 반드시 try-catch로 처리해야 함 (IOException 등)
 * - Unchecked Exception (RuntimeException): 처리를 강제하지 않음
 * - 스프링에서는 RuntimeException을 던지고 @ExceptionHandler로 처리하는 패턴 선호
 *
 * 커스텀 예외를 만드는 이유:
 * 1. 예외 이름만 봐도 무슨 문제인지 파악 가능
 * 2. 예외별로 다른 HTTP 상태 코드 반환 가능
 * 3. 예외에 추가 정보를 담을 수 있음
 */
public class BoardNotFoundException extends RuntimeException {

    /**
     * 기본 생성자
     *
     * @param message 에러 메시지
     */
    public BoardNotFoundException(String message) {
        super(message);  // 부모 클래스(RuntimeException)의 생성자 호출
    }

    /**
     * ID로 게시글을 찾지 못했을 때 사용하는 정적 팩토리 메서드
     *
     * 정적 팩토리 메서드의 장점:
     * 1. 메서드 이름으로 의도 표현 가능 (withId)
     * 2. 메시지 형식 일관성 유지
     *
     * @param id 찾으려던 게시글 ID
     * @return BoardNotFoundException 인스턴스
     */
    public static BoardNotFoundException withId(Long id) {
        return new BoardNotFoundException("게시글을 찾을 수 없습니다. ID: " + id);
    }
}

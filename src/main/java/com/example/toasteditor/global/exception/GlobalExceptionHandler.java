package com.example.toasteditor.global.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

/**
 * GlobalExceptionHandler - 전역 예외 처리 클래스
 *
 * @RestControllerAdvice: 모든 @RestController에서 발생하는 예외를 처리
 * - @ControllerAdvice + @ResponseBody 조합과 동일
 * - 예외가 발생하면 여기서 잡아서 적절한 응답으로 변환
 *
 * 전역 예외 처리의 장점:
 * 1. 각 컨트롤러에서 try-catch 코드 제거 (코드 간결화)
 * 2. 에러 응답 형식 일관성 유지
 * 3. 에러 처리 로직 중앙 집중화
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 게시글을 찾을 수 없을 때 예외 처리
     *
     * @ExceptionHandler: 특정 예외가 발생하면 이 메서드가 처리
     *
     * @param e BoardNotFoundException
     * @return 404 Not Found 응답
     */
    @ExceptionHandler(BoardNotFoundException.class)
    public ResponseEntity<Map<String, String>> handleBoardNotFound(BoardNotFoundException e) {
        Map<String, String> error = new HashMap<>();
        error.put("error", e.getMessage());

        // ResponseEntity: HTTP 응답을 세밀하게 제어
        // - status(HttpStatus.NOT_FOUND): 404 상태 코드
        // - body(error): 응답 본문
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    /**
     * 유효성 검증 실패 시 예외 처리
     *
     * @Valid 어노테이션으로 검증 실패 시 MethodArgumentNotValidException 발생
     * 예: @NotBlank, @Size 등의 검증 실패
     *
     * @param e MethodArgumentNotValidException
     * @return 400 Bad Request 응답 (어떤 필드가 왜 실패했는지 포함)
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationErrors(MethodArgumentNotValidException e) {
        Map<String, String> errors = new HashMap<>();

        // 모든 필드 에러를 순회하며 필드명: 에러메시지 형태로 수집
        e.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }

    /**
     * 그 외 모든 예외 처리 (안전망)
     *
     * 예상치 못한 예외가 발생해도 적절한 에러 응답 반환
     * 실제 운영에서는 로깅을 추가하는 것이 좋음
     *
     * @param e Exception
     * @return 500 Internal Server Error 응답
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGenericException(Exception e) {
        Map<String, String> error = new HashMap<>();
        error.put("error", "서버 내부 오류가 발생했습니다.");
        error.put("message", e.getMessage());

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}

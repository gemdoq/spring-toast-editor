package com.example.toasteditor.global.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * HtmlSanitizer 단위 테스트
 *
 * XSS 공격 방지 기능이 올바르게 동작하는지 검증
 *
 * 테스트 항목:
 * 1. 위험한 태그/속성 제거 (script, onclick 등)
 * 2. 안전한 태그 허용 (p, strong, table 등)
 * 3. 상대 경로 이미지 보존
 * 4. 빈 입력 처리
 */
class HtmlSanitizerTest {

    private HtmlSanitizer htmlSanitizer;

    /**
     * 각 테스트 전에 실행
     * 새로운 HtmlSanitizer 인스턴스 생성
     */
    @BeforeEach
    void setUp() {
        htmlSanitizer = new HtmlSanitizer();
    }

    // ========================================
    // XSS 공격 방지 테스트
    // ========================================

    @Test
    @DisplayName("script 태그 제거")
    void shouldRemoveScriptTag() {
        // given: XSS 공격 시도 - script 태그
        String maliciousHtml = "<p>안녕하세요</p><script>alert('해킹!')</script>";

        // when: sanitize 실행
        String result = htmlSanitizer.sanitize(maliciousHtml);

        // then: script 태그가 제거되고 안전한 내용만 남음
        assertFalse(result.contains("<script>"));
        assertFalse(result.contains("alert"));
        assertTrue(result.contains("<p>안녕하세요</p>"));
    }

    @Test
    @DisplayName("onclick 이벤트 핸들러 제거")
    void shouldRemoveOnclickHandler() {
        // given: XSS 공격 시도 - onclick 이벤트
        String maliciousHtml = "<button onclick=\"alert('해킹!')\">클릭</button>";

        // when
        String result = htmlSanitizer.sanitize(maliciousHtml);

        // then: onclick 속성이 제거됨
        assertFalse(result.contains("onclick"));
        assertFalse(result.contains("alert"));
    }

    @Test
    @DisplayName("onerror 이벤트 핸들러 제거")
    void shouldRemoveOnerrorHandler() {
        // given: XSS 공격 시도 - 이미지 로드 실패 시 스크립트 실행
        String maliciousHtml = "<img src=\"invalid.jpg\" onerror=\"alert('해킹!')\">";

        // when
        String result = htmlSanitizer.sanitize(maliciousHtml);

        // then
        assertFalse(result.contains("onerror"));
        assertFalse(result.contains("alert"));
    }

    @Test
    @DisplayName("javascript: URL 스킴 제거")
    void shouldRemoveJavascriptUrl() {
        // given: XSS 공격 시도 - javascript: 프로토콜
        String maliciousHtml = "<a href=\"javascript:alert('해킹!')\">링크</a>";

        // when
        String result = htmlSanitizer.sanitize(maliciousHtml);

        // then: javascript: URL이 제거됨
        assertFalse(result.contains("javascript:"));
    }

    @Test
    @DisplayName("iframe 태그 제거")
    void shouldRemoveIframeTag() {
        // given: 외부 페이지 삽입 시도
        String maliciousHtml = "<iframe src=\"https://malicious-site.com\"></iframe>";

        // when
        String result = htmlSanitizer.sanitize(maliciousHtml);

        // then
        assertFalse(result.contains("<iframe"));
        assertFalse(result.contains("malicious-site"));
    }

    // ========================================
    // 허용 태그 테스트
    // ========================================

    @Test
    @DisplayName("기본 서식 태그 허용")
    void shouldAllowBasicFormattingTags() {
        // given
        String html = "<p><strong>굵게</strong> <em>기울임</em> <u>밑줄</u></p>";

        // when
        String result = htmlSanitizer.sanitize(html);

        // then: 기본 서식 태그들이 유지됨
        assertTrue(result.contains("<strong>"));
        assertTrue(result.contains("<em>"));
        assertTrue(result.contains("<u>"));
    }

    @Test
    @DisplayName("테이블 태그 허용")
    void shouldAllowTableTags() {
        // given
        String html = "<table><thead><tr><th>제목</th></tr></thead><tbody><tr><td>내용</td></tr></tbody></table>";

        // when
        String result = htmlSanitizer.sanitize(html);

        // then
        assertTrue(result.contains("<table>"));
        assertTrue(result.contains("<thead>"));
        assertTrue(result.contains("<tbody>"));
        assertTrue(result.contains("<th>"));
        assertTrue(result.contains("<td>"));
    }

    @Test
    @DisplayName("코드 블록 태그 허용")
    void shouldAllowCodeTags() {
        // given
        String html = "<pre class=\"language-java\"><code>System.out.println(\"Hello\");</code></pre>";

        // when
        String result = htmlSanitizer.sanitize(html);

        // then
        assertTrue(result.contains("<pre"));
        assertTrue(result.contains("<code>"));
        assertTrue(result.contains("class=\"language-java\""));
    }

    @Test
    @DisplayName("안전한 링크 허용")
    void shouldAllowSafeLinks() {
        // given: http, https 링크
        String html = "<a href=\"https://example.com\" target=\"_blank\" rel=\"noopener\">링크</a>";

        // when
        String result = htmlSanitizer.sanitize(html);

        // then
        assertTrue(result.contains("href=\"https://example.com\""));
        assertTrue(result.contains("target=\"_blank\""));
    }

    @Test
    @DisplayName("이미지 태그 허용 (https)")
    void shouldAllowImageTagWithHttps() {
        // given
        String html = "<img src=\"https://example.com/image.jpg\" alt=\"이미지\">";

        // when
        String result = htmlSanitizer.sanitize(html);

        // then
        assertTrue(result.contains("<img"));
        assertTrue(result.contains("src=\"https://example.com/image.jpg\""));
        assertTrue(result.contains("alt=\"이미지\""));
    }

    // ========================================
    // 상대 경로 처리 테스트
    // ========================================

    @Test
    @DisplayName("상대 경로 이미지 보존")
    void shouldPreserveRelativePathImages() {
        // given: 서버에 업로드된 이미지의 상대 경로
        String html = "<img src=\"/api/files/download/123\" alt=\"업로드 이미지\">";

        // when
        String result = htmlSanitizer.sanitize(html);

        // then: 상대 경로가 보존됨
        assertTrue(result.contains("src=\"/api/files/download/123\""));
    }

    // ========================================
    // 빈 입력 처리 테스트
    // ========================================

    @Test
    @DisplayName("null 입력 처리")
    void shouldHandleNullInput() {
        // given
        String html = null;

        // when
        String result = htmlSanitizer.sanitize(html);

        // then
        assertNull(result);
    }

    @Test
    @DisplayName("빈 문자열 입력 처리")
    void shouldHandleEmptyString() {
        // given
        String html = "";

        // when
        String result = htmlSanitizer.sanitize(html);

        // then
        assertEquals("", result);
    }

    @Test
    @DisplayName("공백만 있는 입력 처리")
    void shouldHandleWhitespaceOnly() {
        // given
        String html = "   ";

        // when
        String result = htmlSanitizer.sanitize(html);

        // then
        assertEquals("   ", result);
    }

    // ========================================
    // 체크리스트 테스트 (Toast UI Editor 기능)
    // ========================================

    @Test
    @DisplayName("체크박스 input 허용")
    void shouldAllowCheckboxInput() {
        // given: Toast UI Editor의 Task List 출력
        String html = "<input type=\"checkbox\" checked=\"checked\" disabled=\"disabled\"> 할 일";

        // when
        String result = htmlSanitizer.sanitize(html);

        // then
        assertTrue(result.contains("<input"));
        assertTrue(result.contains("type=\"checkbox\""));
        assertTrue(result.contains("checked"));
    }
}

package com.example.toasteditor.global.util;

import org.jsoup.Jsoup;
import org.jsoup.safety.Safelist;
import org.springframework.stereotype.Component;

/**
 * HTML Sanitizer - XSS(Cross-Site Scripting) 공격 방지 유틸리티
 *
 * XSS 공격이란?
 * - 악의적인 사용자가 게시글에 <script>alert('해킹!')</script> 같은 코드를 삽입
 * - 다른 사용자가 그 게시글을 볼 때 스크립트가 실행되어 피해 발생
 * - 쿠키 탈취, 피싱, 악성코드 배포 등에 악용될 수 있음
 *
 * Sanitizer의 역할:
 * - 허용된 HTML 태그만 통과시키고 나머지는 제거
 * - <script>, onclick 등 위험한 요소를 차단
 * - Toast UI Editor의 출력물에서 안전한 태그만 허용
 *
 * JSoup 라이브러리:
 * - Java에서 가장 많이 사용되는 HTML 파서
 * - Safelist(화이트리스트) 방식으로 허용 태그 지정
 */
@Component  // 스프링 빈으로 등록 (다른 클래스에서 @Autowired로 주입 가능)
public class HtmlSanitizer {

    // Safelist: 허용할 HTML 태그와 속성 목록
    private final Safelist safelist;

    /**
     * 생성자: Sanitizer 규칙 설정
     *
     * Safelist.relaxed()는 기본적으로 안전한 태그들을 허용:
     * - a, b, blockquote, br, caption, cite, code, col, colgroup
     * - dd, div, dl, dt, em, h1-h6, i, img, li, ol, p, pre, q
     * - small, span, strike, strong, sub, sup, table, tbody, td
     * - tfoot, th, thead, tr, u, ul
     */
    public HtmlSanitizer() {
        this.safelist = Safelist.relaxed()
                // 상대 경로 링크 허용 (예: /api/files/download/123)
                .preserveRelativeLinks(true)

                // ===== 추가 태그 허용 =====

                // 기본 레이아웃 태그
                .addTags("div", "span", "br", "hr")

                // 코드 블록 (Toast UI Editor의 코드 하이라이팅용)
                .addTags("pre", "code")
                .addAttributes("pre", "class")    // 언어별 스타일 클래스
                .addAttributes("code", "class")

                // 테이블 관련 태그
                .addTags("table", "thead", "tbody", "tr", "th", "td")
                .addAttributes("table", "class")
                .addAttributes("th", "class", "colspan", "rowspan")
                .addAttributes("td", "class", "colspan", "rowspan")

                // 체크리스트 (Toast UI Editor의 Task List 기능)
                .addTags("input")
                .addAttributes("input", "type", "checked", "disabled")

                // ===== 링크(a 태그) 설정 =====
                .addAttributes("a", "href", "target", "rel")
                // 허용되는 링크 프로토콜 (javascript: 등은 차단됨)
                .addProtocols("a", "href", "http", "https", "mailto")

                // ===== 이미지(img 태그) 설정 =====
                .addAttributes("img", "src", "alt", "title", "width", "height")
                // data: - Base64 인코딩 이미지
                // relpath: - 상대 경로 (내부에서 변환용으로 사용)
                .addProtocols("img", "src", "http", "https", "data", "relpath")

                // ===== 전역 속성 (모든 태그에 허용) =====
                .addAttributes(":all", "class", "id", "style");
    }

    /**
     * HTML 문자열을 정화(sanitize)하는 메서드
     *
     * @param html 사용자가 입력한 HTML (Toast UI Editor 출력물)
     * @return 안전하게 정화된 HTML
     *
     * 동작 과정:
     * 1. null 또는 빈 문자열 체크
     * 2. 상대 경로 전처리 (JSoup이 상대 경로를 제거하지 않도록)
     * 3. JSoup.clean()으로 허용되지 않은 태그/속성 제거
     * 4. 상대 경로 복원
     */
    public String sanitize(String html) {
        // null이나 빈 문자열은 그대로 반환
        if (html == null || html.isBlank()) {
            return html;
        }

        // 상대 경로 전처리
        // JSoup은 기본적으로 상대 경로를 제거할 수 있음
        // src="/api/files/..." 형태를 임시로 src="relpath:///api/files/..."로 변환
        String preprocessed = html.replace("src=\"/", "src=\"relpath:///");

        // JSoup.clean(): 화이트리스트에 없는 태그/속성 제거
        // 두 번째 인자 ""는 baseUri (상대 경로 해석 기준, 여기선 빈 문자열)
        String cleaned = Jsoup.clean(preprocessed, "", safelist);

        // 상대 경로 복원
        return cleaned.replace("src=\"relpath:///", "src=\"/");
    }
}

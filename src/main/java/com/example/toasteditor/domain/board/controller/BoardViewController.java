package com.example.toasteditor.domain.board.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * BoardViewController - 화면(View) 반환용 컨트롤러
 *
 * @Controller: View(HTML)를 반환하는 컨트롤러
 * - @RestController와 달리 문자열 반환 시 View 이름으로 해석
 * - Thymeleaf가 해당 이름의 HTML 파일을 찾아 렌더링
 *
 * MVC(Model-View-Controller) 패턴:
 * - Model: 데이터 (서비스에서 처리)
 * - View: 화면 (Thymeleaf 템플릿)
 * - Controller: 요청 처리 및 연결 (이 클래스)
 */
@Controller
public class BoardViewController {

    /**
     * 게시글 목록 페이지
     *
     * @return "board/board-list" → templates/board/board-list.html
     */
    @GetMapping("/boards")
    public String boardList() {
        // 문자열을 반환하면 Thymeleaf가 해당 경로의 HTML 파일을 찾음
        // "board/board-list" → src/main/resources/templates/board/board-list.html
        return "board/board-list";
    }

    /**
     * 게시글 작성 페이지
     *
     * Model: 컨트롤러에서 View로 데이터를 전달하는 객체
     * - model.addAttribute("key", value): View에서 ${key}로 접근 가능
     *
     * @param model Thymeleaf로 전달할 데이터
     * @return "board/board-form" → templates/board/board-form.html
     */
    @GetMapping("/boards/new")
    public String boardForm(Model model) {
        // boardId가 null이면 "새 글 작성" 모드
        // boardId가 있으면 "수정" 모드
        model.addAttribute("boardId", null);
        return "board/board-form";
    }

    /**
     * 게시글 수정 페이지
     *
     * @param id    수정할 게시글 ID
     * @param model Thymeleaf로 전달할 데이터
     * @return "board/board-form" → 작성 페이지와 동일한 템플릿 재사용
     */
    @GetMapping("/boards/{id}/edit")
    public String boardEditForm(@PathVariable Long id, Model model) {
        // boardId를 전달하여 수정 모드임을 알림
        // JavaScript에서 이 값을 보고 기존 데이터를 불러옴
        model.addAttribute("boardId", id);
        return "board/board-form";
    }

    /**
     * 게시글 상세 보기 페이지
     *
     * @param id    조회할 게시글 ID
     * @param model Thymeleaf로 전달할 데이터
     * @return "board/board-view" → templates/board/board-view.html
     */
    @GetMapping("/boards/{id}")
    public String boardView(@PathVariable Long id, Model model) {
        model.addAttribute("boardId", id);
        return "board/board-view";
    }

    /**
     * 메인 페이지 (게시글 목록으로 리다이렉트)
     *
     * redirect: 브라우저를 다른 URL로 이동시킴
     * - 클라이언트가 새 URL로 다시 요청을 보냄
     * - URL이 변경됨
     *
     * @return 게시글 목록 페이지로 리다이렉트
     */
    @GetMapping("/")
    public String home() {
        return "redirect:/boards";
    }
}

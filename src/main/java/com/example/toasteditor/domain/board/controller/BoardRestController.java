package com.example.toasteditor.domain.board.controller;

import com.example.toasteditor.domain.board.model.dto.BoardRequestDTO;
import com.example.toasteditor.domain.board.model.dto.BoardResponseDTO;
import com.example.toasteditor.domain.board.service.BoardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * BoardRestController - 게시글 REST API 엔드포인트
 *
 * @RestController: @Controller + @ResponseBody 조합
 * - 모든 메서드의 반환값이 JSON으로 변환됨
 * - View(HTML)를 반환하지 않고 데이터를 반환
 *
 * @RequestMapping("/api/boards"): 이 컨트롤러의 기본 URL 경로
 * - 모든 메서드의 URL 앞에 /api/boards가 붙음
 *
 * RESTful API 설계 원칙:
 * - GET    /api/boards      : 목록 조회
 * - GET    /api/boards/{id} : 단건 조회
 * - POST   /api/boards      : 생성
 * - PUT    /api/boards/{id} : 수정
 * - DELETE /api/boards/{id} : 삭제
 *
 * @Tag: Swagger UI에서 API 그룹 이름 지정
 */
@RestController
@RequestMapping("/api/boards")
@RequiredArgsConstructor
@Tag(name = "Board", description = "게시글 API")
public class BoardRestController {

    private final BoardService boardService;

    /**
     * 게시글 목록 조회 (페이징)
     *
     * @GetMapping: HTTP GET 요청 처리
     * @RequestParam: URL 쿼리 파라미터를 받음
     * - 예: /api/boards?page=0&size=10
     * - defaultValue: 파라미터가 없을 때 기본값
     *
     * @Operation: Swagger 문서에 API 설명 추가
     *
     * @param page 페이지 번호 (0부터 시작)
     * @param size 페이지 크기 (한 페이지에 보여줄 개수)
     * @return 페이징된 게시글 목록
     */
    @GetMapping
    @Operation(summary = "게시글 목록 조회", description = "페이징된 게시글 목록을 조회합니다.")
    public ResponseEntity<Page<BoardResponseDTO>> getAllBoards(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        // PageRequest.of(page, size): Pageable 객체 생성
        Page<BoardResponseDTO> boards = boardService.getAllBoards(PageRequest.of(page, size));

        // ResponseEntity.ok(): 200 OK 응답
        return ResponseEntity.ok(boards);
    }

    /**
     * 게시글 단건 조회
     *
     * @PathVariable: URL 경로의 변수를 받음
     * - 예: /api/boards/1 에서 1을 id로 받음
     * - {id}와 파라미터 이름이 같으면 name 생략 가능
     *
     * @param id 조회할 게시글 ID
     * @return 게시글 정보
     */
    @GetMapping("/{id}")
    @Operation(summary = "게시글 조회", description = "ID로 게시글을 조회합니다.")
    public ResponseEntity<BoardResponseDTO> getBoard(@PathVariable Long id) {
        BoardResponseDTO board = boardService.getBoard(id);
        return ResponseEntity.ok(board);
    }

    /**
     * 게시글 생성
     *
     * @PostMapping: HTTP POST 요청 처리
     * @RequestBody: HTTP 요청 본문(JSON)을 객체로 변환
     * @Valid: BoardRequestDTO의 유효성 검증 어노테이션 활성화
     * - @NotBlank, @Size 등이 검증됨
     * - 검증 실패 시 MethodArgumentNotValidException 발생
     *
     * @param requestDTO 생성할 게시글 데이터 (JSON)
     * @return 생성된 게시글 정보
     */
    @PostMapping
    @Operation(summary = "게시글 생성", description = "새 게시글을 생성합니다.")
    public ResponseEntity<BoardResponseDTO> createBoard(
            @Valid @RequestBody BoardRequestDTO requestDTO) {

        // 실제 서비스에서는 로그인한 사용자 정보를 사용
        // 튜토리얼에서는 임시로 "작성자" 하드코딩
        BoardResponseDTO created = boardService.createBoard(requestDTO, "작성자");

        // ResponseEntity.status(HttpStatus.CREATED): 201 Created 응답
        // POST로 리소스 생성 시 201 반환이 REST 표준
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * 게시글 수정
     *
     * @PutMapping: HTTP PUT 요청 처리
     * - PUT: 리소스 전체 수정 (모든 필드 전송)
     * - PATCH: 리소스 일부 수정 (변경할 필드만 전송)
     *
     * @param id         수정할 게시글 ID
     * @param requestDTO 수정할 데이터
     * @return 수정된 게시글 정보
     */
    @PutMapping("/{id}")
    @Operation(summary = "게시글 수정", description = "게시글을 수정합니다.")
    public ResponseEntity<BoardResponseDTO> updateBoard(
            @PathVariable Long id,
            @Valid @RequestBody BoardRequestDTO requestDTO) {

        BoardResponseDTO updated = boardService.updateBoard(id, requestDTO);
        return ResponseEntity.ok(updated);
    }

    /**
     * 게시글 삭제
     *
     * @DeleteMapping: HTTP DELETE 요청 처리
     *
     * @param id 삭제할 게시글 ID
     * @return 204 No Content (본문 없이 성공 응답)
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "게시글 삭제", description = "게시글을 삭제합니다.")
    public ResponseEntity<Void> deleteBoard(@PathVariable Long id) {
        boardService.deleteBoard(id);

        // ResponseEntity.noContent(): 204 No Content 응답
        // DELETE 성공 시 본문 없이 상태 코드만 반환하는 것이 일반적
        return ResponseEntity.noContent().build();
    }
}

package com.example.toasteditor.domain.board.service;

import com.example.toasteditor.domain.board.model.dto.BoardRequestDTO;
import com.example.toasteditor.domain.board.model.dto.BoardResponseDTO;
import com.example.toasteditor.domain.board.model.entity.Board;
import com.example.toasteditor.domain.board.repository.BoardRepository;
import com.example.toasteditor.global.exception.BoardNotFoundException;
import com.example.toasteditor.global.util.HtmlSanitizer;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * BoardService - 게시글 비즈니스 로직 처리
 *
 * @Service: 이 클래스가 서비스 계층임을 나타냄
 * - 스프링이 자동으로 빈으로 등록
 * - 비즈니스 로직을 담당하는 계층
 *
 * @RequiredArgsConstructor: Lombok이 final 필드를 인자로 받는 생성자 자동 생성
 * - 생성자 주입(Constructor Injection) 방식
 * - @Autowired 없이도 의존성 주입 가능
 *
 * @Transactional(readOnly = true): 클래스 레벨 트랜잭션 설정
 * - 모든 메서드에 기본적으로 읽기 전용 트랜잭션 적용
 * - 성능 최적화 (Hibernate의 더티 체킹 비활성화)
 * - 쓰기 작업이 필요한 메서드에는 별도로 @Transactional 추가
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class BoardService {

    // final: 한 번 주입되면 변경 불가 (불변성 보장)
    private final BoardRepository boardRepository;
    private final HtmlSanitizer htmlSanitizer;

    /**
     * 게시글 생성
     *
     * @Transactional: 쓰기 작업이므로 readOnly = false (기본값)
     * - 메서드 실행 중 예외 발생 시 자동 롤백
     * - 메서드 성공 시 자동 커밋
     *
     * @param requestDTO 게시글 생성 요청 데이터
     * @param author     작성자 (실제 서비스에서는 로그인 사용자 정보 사용)
     * @return 생성된 게시글 정보
     */
    @Transactional
    public BoardResponseDTO createBoard(BoardRequestDTO requestDTO, String author) {
        // ★★★ 핵심: Toast UI Editor의 HTML 출력을 Sanitize ★★★
        // 사용자가 입력한 HTML에서 위험한 태그/속성 제거
        String sanitizedContent = htmlSanitizer.sanitize(requestDTO.getContent());

        // 엔티티 생성 (Sanitize된 내용으로)
        Board board = new Board(
                requestDTO.getTitle(),
                sanitizedContent,  // 정화된 HTML
                author
        );

        // 저장 후 응답 DTO 반환
        Board savedBoard = boardRepository.save(board);
        return new BoardResponseDTO(savedBoard);
    }

    /**
     * 게시글 단건 조회
     *
     * @param id 게시글 ID
     * @return 게시글 정보
     * @throws BoardNotFoundException 게시글이 없을 경우
     */
    public BoardResponseDTO getBoard(Long id) {
        // findById: Optional<Board> 반환
        // orElseThrow: 값이 없으면 예외 발생
        Board board = boardRepository.findById(id)
                .orElseThrow(() -> BoardNotFoundException.withId(id));

        return new BoardResponseDTO(board);
    }

    /**
     * 게시글 목록 조회 (페이징)
     *
     * @param pageable 페이징 정보
     * @return 페이징된 게시글 목록
     */
    public Page<BoardResponseDTO> getAllBoards(Pageable pageable) {
        // Page의 map 메서드: 각 요소를 변환
        // Board → BoardResponseDTO로 변환
        return boardRepository.findAllByOrderByCreatedDttmDesc(pageable)
                .map(BoardResponseDTO::new);  // 메서드 레퍼런스 (람다의 축약형)
        // 위 코드는 .map(board -> new BoardResponseDTO(board))와 동일
    }

    /**
     * 게시글 수정
     *
     * @param id         수정할 게시글 ID
     * @param requestDTO 수정 데이터
     * @return 수정된 게시글 정보
     */
    @Transactional
    public BoardResponseDTO updateBoard(Long id, BoardRequestDTO requestDTO) {
        // 기존 게시글 조회
        Board board = boardRepository.findById(id)
                .orElseThrow(() -> BoardNotFoundException.withId(id));

        // ★★★ 수정 시에도 반드시 Sanitize 적용 ★★★
        String sanitizedContent = htmlSanitizer.sanitize(requestDTO.getContent());

        // 엔티티 수정 (JPA 더티 체킹으로 자동 UPDATE)
        // 트랜잭션 내에서 엔티티를 수정하면 별도의 save() 호출 없이 자동 반영
        board.update(requestDTO.getTitle(), sanitizedContent);

        return new BoardResponseDTO(board);
    }

    /**
     * 게시글 삭제
     *
     * @param id 삭제할 게시글 ID
     */
    @Transactional
    public void deleteBoard(Long id) {
        // 존재 여부 확인
        if (!boardRepository.existsById(id)) {
            throw BoardNotFoundException.withId(id);
        }

        boardRepository.deleteById(id);
    }
}

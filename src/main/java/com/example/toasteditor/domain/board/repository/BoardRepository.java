package com.example.toasteditor.domain.board.repository;

import com.example.toasteditor.domain.board.model.entity.Board;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

/**
 * BoardRepository - 게시글 데이터 접근 레이어
 *
 * JpaRepository를 상속받으면 기본적인 CRUD 메서드가 자동으로 제공됨:
 * - save(entity): 저장 또는 수정
 * - findById(id): ID로 조회
 * - findAll(): 전체 조회
 * - delete(entity): 삭제
 * - count(): 개수 조회
 * - existsById(id): 존재 여부 확인
 *
 * JpaRepository<Board, Long>에서:
 * - Board: 다룰 엔티티 타입
 * - Long: 엔티티의 ID(기본키) 타입
 *
 * @Repository: 이 인터페이스가 데이터 접근 계층임을 나타냄
 *             (스프링이 자동으로 구현체를 생성해줌)
 */
@Repository
public interface BoardRepository extends JpaRepository<Board, Long> {

    /**
     * 전체 게시글을 페이징하여 조회
     *
     * 메서드 이름 규칙 (Spring Data JPA Query Method):
     * - findAllByOrderByCreatedDttmDesc: 생성일시 기준 내림차순 정렬
     * - findBy + 필드명 + OrderBy + 정렬필드 + Desc/Asc
     *
     * Page<Board>: 페이징 정보를 포함한 결과
     * - getContent(): 실제 데이터 목록
     * - getTotalElements(): 전체 데이터 개수
     * - getTotalPages(): 전체 페이지 수
     * - getNumber(): 현재 페이지 번호 (0부터 시작)
     *
     * Pageable: 페이징 요청 정보
     * - PageRequest.of(page, size): 페이지 번호와 크기 지정
     *
     * @param pageable 페이징 정보 (페이지 번호, 페이지 크기)
     * @return 페이징된 게시글 목록
     */
    Page<Board> findAllByOrderByCreatedDttmDesc(Pageable pageable);
}

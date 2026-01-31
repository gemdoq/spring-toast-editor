package com.example.toasteditor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Spring Boot 메인 애플리케이션 클래스
 *
 * @SpringBootApplication: 스프링 부트 자동 설정을 활성화하는 어노테이션
 * - @Configuration: 이 클래스가 설정 클래스임을 나타냄
 * - @EnableAutoConfiguration: 스프링 부트가 자동으로 설정을 구성
 * - @ComponentScan: 현재 패키지 하위의 컴포넌트들을 자동으로 스캔
 *
 * @EnableJpaAuditing: JPA Auditing 기능 활성화
 * - 엔티티의 생성일시, 수정일시를 자동으로 관리
 */
@SpringBootApplication
@EnableJpaAuditing
public class ToastEditorApplication {

    public static void main(String[] args) {
        // Spring Boot 애플리케이션 실행
        SpringApplication.run(ToastEditorApplication.class, args);
    }
}

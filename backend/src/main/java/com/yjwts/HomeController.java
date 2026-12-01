package com.yjwts;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 서버 살아있는지 확인하는 API. React(web/)가 처음 붙여볼 엔드포인트.
 *
 * @RestController : @Controller + 모든 메서드 반환값을 JSON으로 직렬화 (뷰를 찾지 않는다)
 * @RequestMapping : 이 클래스의 모든 경로 앞에 /api/v1 을 붙인다 (SPEC 9장 API 경로 규칙)
 * 반환 Map        : Jackson 이 {"status":"UP","time":"..."} 형태의 JSON으로 바꿔 준다
 */
@RestController
@RequestMapping("/api/v1")
public class HomeController {

    @GetMapping("/health")
    public Map<String, Object> health() {
        return Map.of(
                "status", "UP",
                "time", LocalDateTime.now().toString()
        );
    }
}

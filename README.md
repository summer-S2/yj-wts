# yj-wts

개인 프로젝트. 실시간 시세를 보고 모의 주문을 넣으면 체결·잔고가 갱신되는 웹 트레이딩 서비스(WTS).
Java/Spring을 익히면서 만들고, 나중에 모바일 앱으로 확장할 수 있는 구조로 짠다.

## 왜 만드나

- Java/Spring 백엔드 실무 공백을 메운다. 주문·잔고 정합성과 실시간 데이터 처리를 직접 구현해 본다
- 지금까지 React/TypeScript 프론트엔드만 해 왔고 Java/Spring 실무가 없어서, 작은 서비스를 끝까지 만들어 본다

## 기술 스택

| 영역 | 기술 |
|---|---|
| 서버 | Java 21, Spring Boot 4 (MVC, Security, WebSocket/STOMP) |
| DB 접근 | MyBatis |
| 빌드 | Maven |
| 데이터베이스 | MySQL |
| 화면 | React + TypeScript |
| 시세 데이터 | 한국투자증권 Open API (KIS Developers, 모의투자) |

## 구조

```
yj-wts/
├── backend/   # Spring Boot (REST + WebSocket). 도메인 로직은 전부 여기
├── web/       # React + TypeScript 클라이언트
└── app/       # (나중에) 모바일 앱. backend API를 그대로 쓴다
```

앱으로 확장하기 위한 원칙: **화면은 얇게, 규칙은 서버에.** 주문 검증, 체결, 잔고 계산은 backend에만 있고, web과 app은 같은 API를 호출한다.

## 실행

```bash
# backend — backend/.env 에 DB·KIS 설정 필요 (저장소에 없음)
cd backend && ./run.sh        # http://localhost:8080/api/v1/health

# web
cd web && npm install && npm run dev
```

## 문서

- `docs/SPEC.md` — 확정된 SPEC (작성 중인 초안은 이 저장소에 올리지 않는다)

SPEC에 없는 기능은 만들지 않는다. 필요하면 SPEC부터 고친다.

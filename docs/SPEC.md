# yj-wts SPEC

> 확정된 스펙만 적는다. 여기에 없는 기능은 만들지 않는다. 바꾸려면 이 문서를 먼저 고친다.
> 버전: 1.0 (2026-12-07)
> 원칙: 용어·숫자 형식·주문 규칙은 국내 주식시장(KRX) 규정과 증권사 일반 관행을 따른다. 임의로 단순화한 곳은 그 사실을 적는다

## 1. 한 줄 정의

국내 주식 실시간 시세를 보고 모의 주문을 넣으면, 서버가 시세에 맞춰 체결하고 잔고·예수금을 갱신하는 웹 트레이딩 서비스.

## 2. 범위

### 만드는 것

| 영역 | 기능 |
|---|---|
| 계정 | 회원가입, 로그인/로그아웃(세션), 권한(회원/관리자), 마이페이지(비밀번호 변경) |
| 공지 | 목록(페이징)·상세, 관리자 작성·수정·삭제 |
| 종목 | 종목 검색(이름·코드), 종목 상세(현재가·호가·체결 실시간) |
| 주문 | 지정가/시장가 매수·매도, 취소, 주문 내역(상태 필터) |
| 체결 | 시세 수신 시 미체결 주문 대조 → 체결(부분 체결 허용), 체결 내역 |
| 자산 | 잔고(보유종목), 예수금, 관리자의 모의 예수금 지급 |

### 만들지 않는 것

실계좌 연동·실제 매매 / 해외주식·파생 / 차트 / 관심종목 / 주문 정정(취소 후 재주문으로 대체) / 지수·랭킹·홈 대시보드 / 실현손익 화면 / 고급 주문유형(조건부·IOC·FOK·예약·스톱) / D+2 결제 / 인증서·QR 로그인 / 알림 / 네이티브 앱(API만 앱에서 쓸 수 있게 설계)

## 3. 사용자와 역할

| 역할 | 할 수 있는 것 |
|---|---|
| 회원 | 시세 조회, 모의 주문·취소, 주문·체결 내역, 잔고·예수금 조회, 공지 읽기 |
| 관리자 | 회원 권한 + 공지 작성·수정·삭제, 회원 목록 조회, 회원에게 모의 예수금 지급 |

회원가입 시 계좌 1개가 자동 생성되고 초기 예수금 100,000,000원이 들어간다 (국내 모의투자 기본값 관행). 계좌번호는 국내 형식 `12345678-01`(8자리-상품코드 2자리, 01=위탁). 회원 1 : 계좌 1.

## 4. 화면

종목 상세 한 화면 안에서 시세를 보고 주문한다 (화면을 떠나지 않는다).

| # | 화면 | 구성 | 데이터 출처 |
|---|---|---|---|
| S1 | 로그인 / 회원가입 | 아이디·비밀번호 폼 | REST |
| S2 | 공지 목록 / 상세 / (관리자) 작성·수정 | 목록 페이징, 상세 본문 | REST |
| S3 | 마이페이지 | 아이디, 가입일, 계좌번호, 비밀번호 변경 | REST |
| S4 | 종목 검색 | 검색창 + 결과 목록(종목명·코드·시장) → S5로 이동 | REST |
| S5 | 종목 상세 | **헤더**(종목명, 현재가, 전일대비, 등락률, 거래량) + **탭**(호가 10단 / 체결 틱 목록) + **우측 주문 패널**(S6) | 헤더·호가·체결 WS, 주문 패널 REST |
| S6 | 주문 패널 | 매수/매도 탭, 지정가/시장가, 가격(호가 클릭 시 자동 입력), 수량, 주문가능금액 또는 매도가능수량, 주문금액 미리보기, 주문 버튼 → 확인 → 접수 결과 | REST + 결과는 WS(/user/queue/orders) |
| S7 | 주문·체결 내역 | 탭: 주문 내역(필터 전체/미체결/체결/취소) · 체결 내역. 미체결 행에 취소 버튼 | REST, 상태 변경은 WS |
| S8 | 잔고·예수금 | 예수금·주문가능금액 / 보유종목 표(종목, 수량, 평균단가, 현재가, 평가금액, 평가손익, 수익률) | REST + 현재가 WS. 평가금액·손익은 **클라이언트 계산** |
| S9 | (관리자) 회원 목록 | 회원 목록, 예수금 지급 입력 | REST |

## 5. 핵심 흐름

### F1. 종목 검색 → 시세 보기 → 주문 접수

```mermaid
flowchart TD
    A[S4 종목 검색어 입력] --> B[GET /stocks?q=]
    B --> C[결과 클릭 → S5 종목 상세]
    C --> D[WS 구독: quote/orderbook/trade/{code}]
    D --> E[호가 클릭 → 주문 패널 가격 입력]
    E --> F[수량 입력, 주문 버튼]
    F --> G{클라이언트 1차 검증<br/>수량>0, 가격>0}
    G -- 실패 --> E
    G -- 통과 --> H[POST /orders<br/>clientRequestId 포함]
    H --> I{서버 검증}
    I -- 거부 --> J[400/409 + 오류코드<br/>패널에 메시지]
    I -- 통과 --> K[주문 저장 + 예수금/수량 잠금<br/>한 트랜잭션]
    K --> L[201 + 주문 정보]
    K --> M[WS /user/queue/orders<br/>상태 ACCEPTED]
```

서버 검증 순서: 세션 → 장 운영 시간 → 종목 존재 → 호가단위 → 멱등(clientRequestId) → 예수금/보유수량.

### F2. 시세 수신 → 체결 → 잔고 반영

```mermaid
flowchart TD
    A[KIS 웹소켓 체결가 수신<br/>code, price, time] --> B[브라우저로 중계<br/>/topic/trade/{code}]
    A --> C{해당 종목에<br/>미체결 주문 있나?}
    C -- 없음 --> Z[끝]
    C -- 있음 --> D[계좌 행 잠금<br/>SELECT ... FOR UPDATE]
    D --> E{체결 조건}
    E -- "매수 지정가: price ≤ 주문가<br/>매도 지정가: price ≥ 주문가<br/>시장가: 즉시" --> F[체결 수량 결정<br/>부분 체결 허용]
    E -- 불충족 --> Z
    F --> G[execution 저장]
    G --> H[order.filled_qty 증가<br/>status PARTIAL 또는 FILLED]
    H --> I[매수: 잠금 예수금 → 차감, holding 수량·평균단가 갱신<br/>매도: 잠금 수량 → 차감, 예수금 증가]
    I --> J[커밋]
    J --> K[WS /user/queue/orders 상태 변경<br/>WS /user/queue/account 잔고 변경]
```

- 체결가는 **시세의 체결가 그대로** 쓴다 (지정가보다 유리해도 시세가로 체결).
- 체결 수량 = **min(주문 잔량, 해당 틱의 시세 체결량)**. 실제 시장에서 내 주문이 가져갈 수 있는 양은 그 시점 거래량을 넘지 못한다는 점을 따른다. 따라서 거래량이 적은 종목은 여러 틱에 걸쳐 부분 체결된다
- 같은 종목·같은 가격의 미체결 주문이 여럿이면 **접수 시각 순**(가격-시간 우선 원칙)으로 체결한다
- 장 마감(15:30) 시 남은 미체결 주문은 **자동 취소**하고 잠금을 해제한다.

### F3. 로그인 → 세션 유지 → 로그아웃

```mermaid
flowchart LR
    A[S1 아이디·비밀번호] --> B[POST /auth/login]
    B -- 실패 --> C[401 AUTH_FAILED]
    B -- 성공 --> D[세션 생성, Set-Cookie]
    D --> E[GET /auth/me 로 로그인 상태 확인]
    E --> F[보호된 API 호출 시 세션 검사]
    F -- 세션 없음/만료 --> G[401 → 로그인 화면으로]
    F --> H[POST /auth/logout → 세션 무효화]
```

세션 만료 30분(활동 시 연장). 앱 확장 시 토큰 방식을 붙일 수 있게 Spring Security 설정을 분리해 둔다.

## 6. 도메인 규칙

| # | 규칙 |
|---|---|
| R1 | 주문 접수 시 **매수는 주문금액(가격×수량)만큼 예수금 잠금**, **매도는 수량만큼 보유수량 잠금**. 주문 저장과 잠금은 한 트랜잭션 |
| R2 | 같은 `clientRequestId`로 두 번 들어오면 두 번째는 **기존 주문을 그대로 반환**(200), 새로 만들지 않는다. DB unique 제약으로 보장 |
| R3 | **부분 체결 허용.** `filled_qty < qty`면 PARTIAL, 같아지면 FILLED |
| R4 | 장 운영 시간(평일 09:00~15:30, KST) 밖 주문은 **거부**(MARKET_CLOSED). 개발 환경에서는 설정(`trading.market-hours.enabled=false`)으로 검사를 끌 수 있다 |
| R5 | 장 마감 시 미체결 주문 자동 취소(CANCELLED, 사유 EXPIRED), 잠금 해제 |
| R6 | 거부 사유: 예수금 부족(INSUFFICIENT_DEPOSIT), 보유수량 초과(INSUFFICIENT_HOLDING), 호가단위 위반(INVALID_TICK), 없는 종목(STOCK_NOT_FOUND), 장외(MARKET_CLOSED) |
| R7 | 호가단위(KRX): 2,000원 미만 1 / 5,000 미만 5 / 20,000 미만 10 / 50,000 미만 50 / 200,000 미만 100 / 500,000 미만 500 / 이상 1,000 |
| R8 | 시장가 주문은 가격 없이 접수. 매수 시 잠금 금액은 **상한가 × 수량**(국내 증권사의 시장가 주문가능금액 산정 방식), 체결 후 차액 해제. 상한가 = 전일종가 × 1.3을 호가단위로 내림 |
| R9 | 취소는 미체결 수량 전부만(일부 취소 없음). PARTIAL 주문 취소 시 남은 수량만 취소되고 체결분은 유지 |
| R10 | 계좌 변경(예수금·보유수량)은 항상 **account 행을 `SELECT ... FOR UPDATE`로 잠근 뒤** 수행. 주문 접수 스레드와 체결 스레드가 동시에 같은 계좌를 건드려도 정합성 유지 |
| R11 | 보유 평균단가 = (기존 수량×기존 평균 + 체결 수량×체결가) / 합계 수량. 매도 시 평균단가 불변 |
| R12 | 모든 금액은 원 단위 정수(`BIGINT`), 수량은 정수 |
| R13 | 수수료·증권거래세는 1차 범위에서 0으로 둔다 (계산 지점은 체결 처리에 남겨 두어 2차에 붙일 수 있게) |

## 7. 데이터 모델

```mermaid
erDiagram
    MEMBER ||--|| ACCOUNT : owns
    ACCOUNT ||--o{ ORDERS : places
    ACCOUNT ||--o{ HOLDING : has
    ORDERS ||--o{ EXECUTION : fills
    STOCK ||--o{ ORDERS : of
    STOCK ||--o{ HOLDING : of
    MEMBER ||--o{ NOTICE : writes
```

| 테이블 | 컬럼 | 메모 |
|---|---|---|
| member | id PK, login_id UNIQUE, password_hash, role(MEMBER/ADMIN), created_at | |
| account | id PK, member_id UNIQUE FK, account_no UNIQUE(`########-01`), deposit, locked_deposit, created_at | deposit=예수금, locked=미체결 매수 잠금. 주문가능금액 = deposit − locked_deposit |
| stock | code PK(6자리), name, market(KOSPI/KOSDAQ), prev_close | 종목 마스터. KIS 종목 파일로 초기 적재. prev_close는 장 시작 전 갱신(상·하한가 계산용) |
| orders | id PK, account_id FK, stock_code FK, side(BUY/SELL), type(LIMIT/MARKET), price(NULL if MARKET), qty, filled_qty, status, client_request_id, cancel_reason, created_at, updated_at | UNIQUE(account_id, client_request_id). `order`는 예약어라 `orders` |
| execution | id PK, order_id FK, price, qty, executed_at | 체결 1건 = 1행 |
| holding | account_id FK, stock_code FK, qty, locked_qty, avg_price | PK(account_id, stock_code). locked=미체결 매도 잠금 |
| notice | id PK, title, body, author_id FK, created_at, updated_at | |

주문 상태(status): `ACCEPTED`(접수, 미체결) → `PARTIAL`(일부 체결) → `FILLED`(전량 체결) / `CANCELLED`(취소: 사용자 USER, 장마감 EXPIRED) / `REJECTED`는 저장하지 않고 400으로만 응답.

## 8. API

### 공통

- 경로 접두 `/api/v1`. 인증은 세션 쿠키. 미인증 401, 권한 없음 403
- 성공: `{"data": ...}` / 실패: `{"error": {"code": "INSUFFICIENT_DEPOSIT", "message": "주문가능금액이 부족합니다"}}`
- 목록은 `?page=0&size=20` → `{"data": {"items": [...], "page": 0, "size": 20, "total": 123}}`
- 시각은 ISO-8601 KST (`2026-12-07T10:30:00+09:00`)

### REST

| 메서드 | 경로 | 설명 | 권한 |
|---|---|---|---|
| POST | /auth/signup | 회원가입 (계좌 자동 생성) | 공개 |
| POST | /auth/login | 로그인 | 공개 |
| POST | /auth/logout | 로그아웃 | 회원 |
| GET | /auth/me | 내 정보(아이디·권한·계좌번호) | 회원 |
| PATCH | /members/me/password | 비밀번호 변경 | 회원 |
| GET | /notices | 공지 목록(페이징) | 공개 |
| GET | /notices/{id} | 공지 상세 | 공개 |
| POST | /notices | 작성 | 관리자 |
| PUT | /notices/{id} | 수정 | 관리자 |
| DELETE | /notices/{id} | 삭제 | 관리자 |
| GET | /stocks?q= | 종목 검색(이름·코드, 최대 20) | 회원 |
| GET | /stocks/{code} | 종목 기본 정보 + 현재가 스냅샷 | 회원 |
| GET | /stocks/{code}/orderbook | 호가 스냅샷(WS 연결 전 초기값) | 회원 |
| GET | /stocks/{code}/trades?size=50 | 최근 체결 틱(초기값) | 회원 |
| POST | /orders | 주문 접수 `{clientRequestId, stockCode, side, type, price?, qty}` | 회원 |
| DELETE | /orders/{id} | 취소 | 회원 |
| GET | /orders?status=&page= | 주문 내역 | 회원 |
| GET | /executions?page= | 체결 내역 | 회원 |
| GET | /account | 예수금·주문가능금액 | 회원 |
| GET | /account/holdings | 보유종목 | 회원 |
| GET | /admin/members | 회원 목록 | 관리자 |
| POST | /admin/members/{id}/deposit | 모의 예수금 지급 `{amount}` | 관리자 |

### WebSocket (STOMP, 엔드포인트 `/ws`)

| 채널 | 내용 | 비고 |
|---|---|---|
| /topic/quote/{code} | 현재가, 전일대비, 등락률, 거래량 | KIS 실시간 체결가에서 가공 |
| /topic/orderbook/{code} | 매도/매수 호가 10단 + 잔량 | KIS 실시간 호가 |
| /topic/trade/{code} | 체결 틱(시각, 가격, 수량, 매수/매도) | |
| /user/queue/orders | 내 주문 상태 변경 `{orderId, status, filledQty}` | 로그인 사용자 전용 |
| /user/queue/account | 내 예수금·보유 변경 | 체결·취소 후 |

서버가 KIS 웹소켓을 **종목별로 구독/해제**한다: 브라우저 구독자가 0→1이면 KIS 구독, 1→0이면 해제. 미체결 주문이 있는 종목은 구독자가 없어도 유지(체결 처리를 위해).

## 9. 비기능

| 항목 | 기준 |
|---|---|
| 실시간 렌더링 | 호가·체결이 초당 10회 이상 들어와도 프레임 드랍 없이 표시. 배치 렌더링(requestAnimationFrame), 체결 목록 가상 스크롤. **적용 전후 수치 기록** |
| 외부 연결 | KIS 웹소켓 끊김 시 지수 백오프 재연결, 끊긴 동안 화면 상단에 "시세 지연" 표시 |
| 정합성 | 주문 접수·체결·취소 동시 실행 테스트(JUnit)에서 예수금·보유수량 음수 없음, 합계 보존 |
| 보안 | 비밀번호 BCrypt. 비밀값은 환경변수. 앱키는 서버에만 |
| 테스트 | 주문·체결·잔고 서비스 계층 단위 테스트 + 동시성 테스트 |

## 10. 마일스톤

| M | 내용 | 완료 기준 |
|---|---|---|
| M1 | 공지 CRUD, 회원가입·로그인·권한, 종목 마스터 적재·검색 | S1~S4 동작. 관리자만 공지 작성 가능 |
| M2 | KIS 시세 수신 → STOMP 중계, 종목 상세 화면 | S5에서 호가·체결이 실시간으로 움직임. 재연결 동작 |
| M3 | 주문 접수·취소·체결 엔진, 주문·체결 내역 | F1·F2 전체 동작. 멱등·동시성 테스트 통과 |
| M4 | 잔고·예수금, 관리자 예수금 지급, 프론트 최적화, README | S7~S9 동작. 최적화 전후 수치 기록 |

GitHub 이슈는 마일스톤별로 만들고, 이슈 하나 = 학습 단위 하나.

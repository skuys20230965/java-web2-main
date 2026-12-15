# 자바웹프로그래밍(2) 실습 결과물

스프링 부트로 개인 포트폴리오 사이트를 만들고, 그 위에 회원·게시판·모집 신청·실시간 알림·동시성 제어 기능을 한 주씩 쌓아 올린 프로젝트입니다.

| 구분 | 내용 |
| --- | --- |
| 언어 / 프레임워크 | Java 25, Spring Boot 4.1 (Maven) |
| 화면 | Thymeleaf, Bootstrap 5 (포트폴리오 템플릿) |
| DB | MySQL + Spring Data JPA (테스트는 H2) |
| 보안 | Spring Security (폼 로그인, BCrypt, remember-me, Basic 인증) |
| 실시간 | WebSocket + STOMP |
| 개발 도구 | VS Code (Java / Spring Boot Extension Pack, MySQL 확장) |

> 수업 자료를 기준으로 한 주차별 이론 정리는 [학습정리/](학습정리/README.md) 폴더에 따로 있습니다. 이 README는 **이 프로젝트에서 실제로 구현한 풀이**를 중심으로 정리했습니다.

## 목차

| 주차 | 주제 | 연습문제 |
| --- | --- | --- |
| [2주차](#2주차--개발환경-설정-및-테스트) | 개발환경 설정, URL 매핑과 컨트롤러 | `/hello2` 페이지 만들기 |
| [3주차](#3주차--포트폴리오-작성하기---프론트) | 포트폴리오 템플릿, 상세 페이지 | 기술 영역 4개 상세 페이지 완성 |
| [4주차](#4주차--데이터베이스-연동-및-테스트) | MySQL 연동, 계층 구조(MVC) | 나이·성별 컬럼 추가 |
| [5주차](#5주차--로그인-로그아웃-및-암호화) | Spring Security, BCrypt | 로그인 유지, 비밀번호 확인 |
| [6주차](#6주차--권한-관리-및-관리자-페이지) | 권한(ROLE), 관리자 페이지 | 자기 자신 권한 변경·삭제 막기, MANAGER 권한 추가 |
| [7주차](#7주차--rest-api와-json) | REST API, fetch, 예외 처리 | 회원 검색 API, 오류를 JSON으로 |
| [9주차](#9주차--게시판-crud와-본인-확인) | 게시판 CRUD, 본인 확인 | 조회수, 내가 쓴 글 |
| [10주차](#10주차--페이징-검색과-댓글) | 페이징, 검색, 댓글 | 내 글 페이징, 작성자 검색 |
| [11주차](#11주차--신청-바구니와-트랜잭션) | 파일 업로드, 세션 바구니, 트랜잭션 | 신청 취소, 신청자 있는 글 삭제 막기 |
| [12주차](#12주차--websocket-실시간-알림) | WebSocket 실시간 알림 | 취소 실시간 반영, 댓글 알림 |
| [13주차](#13주차--동시성-제어와-선착순-신청) | 동시성 제어, 선착순 신청 | 잠그는 순서 통일(교착 상태 해결) |

---

## 2주차 — 개발환경 설정 및 테스트

### 배운 내용
- **스프링 부트**: 스프링 프레임워크의 복잡한 XML 설정을 자동 설정으로 줄인 프레임워크. 톰캣(WAS)이 내장되어 있어 `DemoApplication`의 `main`만 실행하면 `localhost:8080`에서 서버가 뜬다.
- **개발환경**: VS Code + Extension Pack for Java + Spring Boot Extension Pack, JDK 25, Maven 프로젝트 생성 (`Ctrl+Shift+P` → Spring Initializr).
- **동작 과정**: 요청 → `DispatcherServlet`(프론트 컨트롤러) → `@Controller` → `Model`에 값 담기 → Thymeleaf가 `templates/뷰이름.html`을 서버에서 렌더링해 응답.
- **MVC 패턴**: Model(데이터), View(화면, Thymeleaf), Controller(흐름 제어).
- **Thymeleaf 기본 문법**: `xmlns:th` 선언, `th:text="${data}"`로 모델 값 출력.

### 연습문제 — URL 매핑과 컨트롤러 추가하기
> `/hello2` 매핑을 추가하고, 속성 5개를 모델에 담아 `hello2.html`에 출력하기

**풀이**
1. [DemoController.java](src/main/java/com/example/demo/DemoController.java)에 `@GetMapping("/hello2")` 메서드를 추가했다.
2. `model.addAttribute()`로 이름·학번·과목·주차·메시지 5개 속성을 담고 `"hello2"`를 반환했다.
3. [hello2.html](src/main/resources/templates/hello2.html)에서 `th:text`로 5개 값을 출력하고, `hello.html`의 링크를 `/hello2`로 연결했다.

```java
@GetMapping("/hello2")
public String hello2(Model model) {
    model.addAttribute("name", "...");
    model.addAttribute("studentId", "...");
    model.addAttribute("subject", "자바웹프로그래밍(2)");
    model.addAttribute("week", "2주차");
    model.addAttribute("message", "스프링 부트 URL 매핑과 컨트롤러 연습문제 완료");
    return "hello2";   // templates/hello2.html
}
```

![2주차 hello2](docs/images/weeks/week02-hello2.png)

### 주의할 점
- DB 설정 전에는 `spring-boot-starter-data-jpa` 의존성 때문에 서버가 안 켜진다 → 처음엔 `pom.xml`에서 주석 처리.
- 컨트롤러가 반환한 이름과 html 파일 이름이 다르면 404(또는 템플릿 오류)가 난다. 대소문자까지 맞춰야 한다.

---

## 3주차 — 포트폴리오 작성하기 - 프론트

### 배운 내용
- **부트스트랩**: 그리드(행·열), 컴포넌트, 반응형 레이아웃. 템플릿은 `bootstrap.min.css`, `bootstrap-icons.css`, `magnific-popup.css`, `templatemo-first-portfolio-style.css`를 사용.
- **네비게이션 바**: `#section_1~5` 앵커 링크 + `click-scroll.js`로 같은 페이지 안에서 부드럽게 스크롤 (페이지 이동이 아님).
- **정적 자원 위치**: `static/`(css, js, 이미지)와 `templates/`(Thymeleaf 화면)의 차이, `public/`의 상세 페이지.
- **반응형 확인**: F12 → 기기 툴바(`Ctrl+Shift+M`)로 모바일 화면 확인.
- **깃허브 연동**: README 수정 → Commit → Push.

### 연습문제 — 프로필 수정하기
> 기술(Services) 영역의 4가지 분야를 정하고, 아이콘을 바꾸고, 웹을 제외한 나머지 상세 페이지 완성하기

**풀이**
1. [index.html](src/main/resources/templates/index.html)의 메뉴를 한글(홈페이지·소개·기술·프로젝트·연락처)로 바꾸고 프로필 정보를 수정했다.
2. 기술 영역을 **웹 / AI / 보안 / 게임** 4가지로 정하고 `bootstrap-icons`의 아이콘으로 교체했다.
3. 각 분야의 상세 페이지를 만들고 메인에서 링크로 연결했다.
   - [detailed_web.html](src/main/resources/public/detailed_web.html) · [detailed_ai.html](src/main/resources/public/detailed_ai.html) · [detailed_security.html](src/main/resources/public/detailed_security.html) · [detailed_game.html](src/main/resources/public/detailed_game.html)
4. 로그인 없이 볼 수 있도록 이후(5주차) 시큐리티 설정에서 상세 페이지 주소를 `permitAll()`에 넣었다.

| 메인(포트폴리오) | 소개 | 게임 상세 |
| --- | --- | --- |
| ![](docs/images/weeks/week03-portfolio.png) | ![](docs/images/weeks/week03-about.png) | ![](docs/images/weeks/week03-game.png) |

---

## 4주차 — 데이터베이스 연동 및 테스트

### 배운 내용
- **RDBMS와 MySQL**: 테이블·행·열, PK. VS Code MySQL 확장으로 직접 SQL 실행.
- **JPA / 엔티티**: `@Entity`, `@Table`, `@Id`, `@GeneratedValue(IDENTITY)`, `@Column`. `ddl-auto=update`로 엔티티에 맞춰 테이블이 자동 생성·수정된다.
- **계층별 패키지 구조**: 한 폴더에 다 두지 않고 역할별로 분리했다.
  - `controller`(요청/응답) → `service`(로직) → `repository`(DB 접근) → `domain`(엔티티)
- **Repository**: `JpaRepository<엔티티, ID타입>`만 상속하면 `save`, `findAll`, `findById`, `delete`가 이미 있다. `findByName` 같은 메서드 이름 조회.
- **의존성 주입(DI)**: 생성자 주입으로 서비스·리포지토리를 받아 쓴다.

### 연습문제 — 사용자 정보 추가 및 출력하기
> 엔티티에 나이·성별 컬럼을 추가하고, INSERT로 데이터를 넣고, `testdb.html`에서 출력하기

**풀이**
1. [TestDB.java](src/main/java/com/example/demo/model/domain/TestDB.java)에 `age`(Integer), `gender`(String) 필드와 getter/setter를 추가했다.
   - 이미 있던 행에는 값이 없으므로 `nullable = true`로 두고, `int`가 아니라 `Integer`를 써서 null을 허용했다.
2. 서버를 재시작해 `testdb` 테이블에 컬럼이 생긴 것을 확인하고, MySQL 확장에서 `INSERT`로 사용자를 추가했다.
3. [testdb.html](src/main/resources/templates/testdb.html)에서 `th:each`로 전체 사용자의 이름·이메일·주소·나이·성별을 표로 출력했다.

```java
// [4주차 연습문제] 나이 · 성별 컬럼 추가 (기존 행은 값이 없으므로 null 허용)
@Column(nullable = true)
private Integer age;

@Column(nullable = true, length = 10)
private String gender;
```

![4주차 DB 연동](docs/images/weeks/week04-database.png)

---

## 5주차 — 로그인 로그아웃 및 암호화

### 배운 내용
- **OWASP Top 10**: A01 접근 제어 실패, A07 인증 실패. 직접 만든 로그인은 위험하므로 Spring Security에 맡긴다.
- **SecurityFilterChain**: 누구나 접근 가능한 주소(`permitAll`)와 로그인이 필요한 주소(`authenticated`)를 나눈다. 정적 자원(`/css/**` 등)도 열어야 디자인이 안 깨진다.
- **BCrypt 암호화**: 비밀번호는 평문이 아니라 `passwordEncoder.encode()`로 저장. 비교는 `matches()`(끝까지 비교하는 고정 시간 비교).
- **UserDetailsService**: 개발자는 `loadUserByUsername()`으로 회원 조회만 구현하고, 비교·실패 처리·세션 저장은 시큐리티가 한다.
- **CSRF**: 폼에 `action`이 아니라 `th:action`을 써야 CSRF 토큰이 자동으로 들어간다. 로그아웃도 POST 폼으로만 가능.
- **DTO(`MemberForm`)**: 화면에서 받는 값만 정의 → 권한(`role`)은 받지 않아 권한 조작을 막는다.
- **thymeleaf-extras-springsecurity**: `sec:authorize`로 로그인 상태에 따라 메뉴를 다르게 보여 준다.
- **비밀 정보 분리**: DB 계정을 `application-secret.properties`로 옮기고 `.gitignore`에 추가해 깃허브에 올라가지 않게 했다.

### 연습문제 — 로그인 기능 개선하기
> ① 로그인 상태 유지(remember-me) ② 회원가입 시 비밀번호 확인 검증

**풀이**
1. **로그인 상태 유지** — [SecurityConfig.java](src/main/java/com/example/demo/config/SecurityConfig.java)의 로그아웃 설정 뒤에 `.rememberMe()`를 추가했다. 로그아웃할 때는 `remember-me` 쿠키도 함께 지운다.
   ```java
   .rememberMe(remember -> remember
       .key("비밀키")
       .tokenValiditySeconds(60 * 60 * 24 * 7))   // 7일
   ```
   → 브라우저를 껐다 켜도 로그인이 유지되는 것을 확인했다.
2. **비밀번호 확인** — [MemberService.java](src/main/java/com/example/demo/model/service/MemberService.java)의 `validateSignupForm()`에서 `password`와 `passwordConfirm`을 비교하고, 다르면 예외를 던진다. 컨트롤러가 예외를 잡아 가입 화면에 메시지를 다시 보여 주므로 DB에는 저장되지 않는다.
   ```java
   if (!form.getPassword().equals(form.getPasswordConfirm())) {
       throw new IllegalArgumentException("비밀번호가 일치하지 않습니다.");
   }
   ```

| 회원가입 | 로그인 | 마이페이지 |
| --- | --- | --- |
| ![](docs/images/weeks/week05-signup.png) | ![](docs/images/weeks/week05-login.png) | ![](docs/images/weeks/week05-mypage.png) |

### 오류 해결
| 증상 | 원인 → 해결 |
| --- | --- |
| 메인 디자인이 깨짐 | `/css/**`, `/js/**` 등 `permitAll` 누락 → 추가 |
| 로그인 화면으로 무한 이동 | `/login`을 `permitAll`에 넣지 않음 |
| 가입/로그인 시 403 | `action=` 사용 → `th:action`으로 바꿔 CSRF 토큰 포함 |
| `There is no PasswordEncoder mapped for the id "null"` | DB에 평문 비밀번호가 남아 있음 → 가입 기능으로 회원을 다시 생성 |
| 로그인·로그아웃 버튼이 둘 다 보임 | `thymeleaf-extras-springsecurity` 의존성 누락 → `pom.xml` 확인 |

---

## 6주차 — 권한 관리 및 관리자 페이지

### 배운 내용
- **권한(ROLE)**: 회원마다 `USER` / `MANAGER` / `ADMIN` 권한을 두고, 시큐리티는 `ROLE_` 접두사를 붙여 관리한다.
- **URL 규칙으로 막기**: `/admin/**`은 `hasRole("ADMIN")`, `/testdb`는 `hasAnyRole("ADMIN", "MANAGER")`.
- **메서드 보안**: `@EnableMethodSecurity` + `@PreAuthorize("hasRole('ADMIN')")`로 서비스 메서드에도 한 번 더 검사 (URL 규칙이 빠져도 안전).
- **화면 숨김 ≠ 보안**: 관리자 메뉴를 숨겨도 주소를 직접 입력하면 들어올 수 있다 → 서버에서 반드시 검사하고, 실패하면 `error/403.html`.
- **PRG 패턴 + Flash 메시지**: POST 처리 후 `redirect`하고 `RedirectAttributes.addFlashAttribute()`로 결과 메시지를 한 번만 보여 준다.

### 연습문제 ① — 관리자 자기 보호
> 관리자가 자기 자신의 권한을 바꾸거나 자기 계정을 삭제하지 못하게 하기 (관리자가 0명이 되는 상황 방지)

**풀이**
- [MemberService.java](src/main/java/com/example/demo/model/service/MemberService.java)에 `preventSelfManagement()`를 만들어 `changeRole()`과 `deleteMember()`에서 먼저 호출했다.
- 현재 로그인한 사람은 `SecurityContextHolder`로 꺼내고, 대상 회원과 같으면 예외를 던진다.
- 허용되지 않는 권한 문자열(`USER`/`MANAGER`/`ADMIN` 외)도 막았다.

```java
private void preventSelfManagement(Member member) {
    String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
    if (member.getUsername().equals(currentUsername)) {
        throw new IllegalArgumentException("자기 자신의 권한 변경·삭제는 할 수 없습니다.");
    }
}
```

| 관리자 회원 목록 | 자기 자신 변경 차단 |
| --- | --- |
| ![](docs/images/weeks/week06-admin.png) | ![](docs/images/weeks/week06-self-protection.png) |

### 연습문제 ② — 매니저(MANAGER) 권한 추가
> 회원 관리에서 MANAGER 권한을 줄 수 있게 하고, `/testdb`는 ADMIN·MANAGER만 접근 (USER는 403)

**풀이**
- [MemberService.java](src/main/java/com/example/demo/model/service/MemberService.java)의 허용 권한 목록을 `List.of("USER", "MANAGER", "ADMIN")`으로 늘렸다.
- 회원 관리 화면([members.html](src/main/resources/templates/admin/members.html), [members-api.html](src/main/resources/templates/admin/members-api.html))의 권한 선택 상자에 MANAGER를 추가했다.
- [SecurityConfig.java](src/main/java/com/example/demo/config/SecurityConfig.java)에 URL 규칙을 추가했다.

```java
.requestMatchers("/admin/**", "/api/admin/**").hasRole("ADMIN")
.requestMatchers("/testdb").hasAnyRole("ADMIN", "MANAGER")
```

| 주소 | USER | MANAGER | ADMIN |
| --- | --- | --- | --- |
| `/mypage` | ✓ | ✓ | ✓ |
| `/testdb` | 403 | ✓ | ✓ |
| `/admin/**` | 403 | 403 | ✓ |

> 권한을 바꾼 회원은 **다시 로그인**해야 새 권한이 적용된다 (권한은 로그인할 때 읽어 온다).

### 추가 도전 — 회원목록 메뉴를 USER에게 숨기기
- [index.html](src/main/resources/templates/index.html) 메뉴에 `sec:authorize`를 붙여 ADMIN·MANAGER에게만 보이게 했다.
- [mypage.html](src/main/resources/templates/mypage.html)의 "접근 권한 테스트"에서도 `/testdb` 항목이 내 권한에 따라 "접근 OK" / "ADMIN·MANAGER 전용"으로 표시된다.

```html
<li class="nav-item" sec:authorize="hasAnyRole('ADMIN','MANAGER')">
    <a class="nav-link" th:href="@{/testdb}">회원목록</a>
</li>
```

메뉴를 숨기는 것은 화면 편의일 뿐이고, 실제 차단은 `SecurityConfig`의 URL 규칙이 한다.

**검증** — [MemberApiTests.java](src/test/java/com/example/demo/MemberApiTests.java)
- `authenticationAndAuthorization`: USER로 `/testdb`에 접근하면 403, ADMIN·MANAGER는 200
- `updateDeleteAndSelfProtection`: 본인 권한 변경·삭제는 400 오류, 다른 회원은 MANAGER로 변경 성공

---

## 7주차 — REST API와 JSON

### 배운 내용
- **`@RestController`**: 화면(html) 대신 데이터(JSON)를 돌려준다.
- **HTTP 메서드 = 동작**: `GET` 조회, `POST` 생성(201 Created), `PATCH` 일부 수정, `DELETE` 삭제(204 No Content).
- **응답 DTO(`MemberResponse`)**: 엔티티를 그대로 내보내면 비밀번호까지 나가므로 필요한 값만 담은 DTO로 변환.
- **`ResponseEntity`**: 상태 코드(200/201/204/404)를 직접 정한다.
- **화면 + fetch**: [members-api.html](src/main/resources/templates/admin/members-api.html)은 HTML 껍데기만 두고, JavaScript `fetch`로 `/api/admin/members`를 불러 목록을 그린다.
- **API 인증**: Postman 같은 도구는 `httpBasic()`(Basic 인증)으로 로그인. API는 CSRF 예외, 로그인 안 했을 때는 로그인 화면이 아니라 **401**을 응답하도록 분기.

### 연습문제
> ① 회원 목록 API에 검색어(`keyword`) 기능 추가 ② API 오류를 서버 오류 화면이 아닌 JSON으로 응답하기

**풀이**
1. **검색 API** — [AdminApiController.java](src/main/java/com/example/demo/controller/AdminApiController.java)의 `list()`에 `@RequestParam(required = false) String keyword`를 추가했다. 검색어가 없으면 전체, 있으면 아이디나 이름에 포함된 회원을 대소문자 구분 없이 찾는다.
   ```java
   memberRepository.findByUsernameContainingIgnoreCaseOrNameContainingIgnoreCase(search, search, Sort.by("id"));
   ```
2. **오류를 JSON으로** — [ApiExceptionHandler.java](src/main/java/com/example/demo/controller/ApiExceptionHandler.java)를 `@RestControllerAdvice`로 만들어 API 컨트롤러에서 나는 예외를 `{"error": "메시지"}` + **400**으로 바꿨다.
   - `IllegalArgumentException` (없는 회원, 잘못된 권한 등)
   - `HttpMessageNotReadableException` (JSON 본문 형식 오류)
   - `MethodArgumentTypeMismatchException` (`/api/admin/members/abc`처럼 번호가 숫자가 아님)
   - 그래서 [AdminApiController.java](src/main/java/com/example/demo/controller/AdminApiController.java)의 등록·수정·삭제 메서드에는 **try-catch가 하나도 없다**. 서비스가 던진 예외는 Advice가 한 곳에서 받아 처리하므로, 반복되던 try-catch를 지워도 응답(400 + `{"error": ...}`)이 그대로다.
   ```java
   @DeleteMapping("/{id}")
   public ResponseEntity<Void> delete(@PathVariable Long id) {
       memberService.deleteMember(id);          // 실패하면 예외 → ApiExceptionHandler 가 400 JSON
       return ResponseEntity.noContent().build();
   }
   ```

**검증** — [MemberApiTests.java](src/test/java/com/example/demo/MemberApiTests.java)
- `listSearchAndNotFound`: `" STUDENT "`(공백·대문자), `"예성"`(이름)으로 검색하면 1명, 빈 검색어는 전체, 없는 검색어는 0명
- `sharedErrorHandlerAndProvidedPage`: 잘못된 JSON 본문과 `/abc` 같은 잘못된 번호에 400과 `error` 필드를 응답하고, 스택 트레이스는 노출하지 않음

| 검색 API | 오류 JSON 응답 |
| --- | --- |
| ![](docs/images/weeks/week07-api-search.png) | ![](docs/images/weeks/week07-api-error.png) |

---

## 8주차 — 중간고사

---

## 9주차 — 게시판 CRUD와 본인 확인

### 배운 내용
- **CRUD**: Create(글쓰기) · Read(목록·상세) · Update(수정) · Delete(삭제).
  | 동작 | SQL | JPA | 화면 주소 |
  | --- | --- | --- | --- |
  | 쓰기 | INSERT | `save()` | `POST /board/write` |
  | 목록 | SELECT | `findAll(Sort)` | `GET /board` |
  | 상세 | SELECT … WHERE id | `findById()` | `GET /board/{id}` |
  | 수정 | UPDATE | 변경 감지 / `save()` | `POST /board/{id}/edit` |
  | 삭제 | DELETE | `delete()` | `POST /board/{id}/delete` |
- **연관관계**: 회원 1 : 글 N → `Post`에 `@ManyToOne(fetch = LAZY)` + `@JoinColumn(name = "member_id")`. DB에서는 외래 키(FK)가 된다.
- **작성자는 서버가 정한다**: `PostForm`에는 작성자 필드가 없고, `Principal`(로그인 정보)로 작성자를 넣는다 → 남의 이름으로 글쓰기 방지.
- **`save()`와 변경 감지**: `save()`는 id가 null이면 INSERT, 있으면 UPDATE. 트랜잭션 안에서 조회한 엔티티는 값만 바꿔도 커밋할 때 UPDATE된다 (**변경 감지, Dirty Checking**).
- **404 / 403 / 500**: 없는 글은 `ResponseStatusException(NOT_FOUND)` → `error/404.html`, 권한 없음은 `AccessDeniedException` → 403.
- **본인 확인(OWASP A01)**: 버튼을 숨겨도 주소창에 `/board/2/edit`를 직접 치면 남의 글이 수정됐다. 글의 주인은 DB를 봐야 알 수 있어서 URL 규칙이 아니라 **서비스 코드**에서 검사해야 한다.

### 핵심 풀이 — 본인 확인 (`checkWriter`)
[PostService.java](src/main/java/com/example/demo/model/service/PostService.java)
- 수정은 **본인만**, 삭제는 **본인 또는 관리자**.
- `edit()`는 `findForEdit()`를 거치므로 자동으로 본인 확인이 된다.

```java
private void checkWriter(Post post) {
    if (!post.getAuthor().getUsername().equals(currentAuthentication().getName())) {
        throw new AccessDeniedException("본인이 쓴 글만 수정·삭제할 수 있습니다.");
    }
}
```

화면(버튼 숨김) + 서비스(본인 확인)로 **이중 확인**.

### 연습문제 — 조회수 & 내가 쓴 글
> ① 상세를 열 때마다 조회수 1 증가 ② `GET /board/my`에서 로그인한 사람의 글만 최신순으로

**풀이**
1. **조회수** — `PostService.read(id)`를 만들어 컨트롤러 `detail()`에서 호출했다.
   - 처음엔 `post.setViewCount(post.getViewCount() + 1)`로 할 수 있지만, 여러 명이 동시에 열면 둘 다 같은 옛날 값을 읽어 증가분이 사라진다.
   - 그래서 DB에서 직접 더하는 UPDATE 쿼리로 바꿨다. 영향받은 행이 0이면 없는 글이므로 404.
   ```java
   @Modifying(flushAutomatically = true, clearAutomatically = true)
   @Query("update Post p set p.viewCount = p.viewCount + 1 where p.id = :id")
   int incrementViewCount(@Param("id") Long id);
   ```
2. **내가 쓴 글** — 리포지토리에 메서드 이름만 추가했다.
   - `findBy` + `Author_Username`(작성자의 username으로, JOIN member) + `OrderByIdDesc`(최신순)
   - 목록 화면(`board/list.html`)을 재사용하고 `listTitle`을 `"내가 쓴 글"`로 넘겨 제목만 바꿨다.
   - `/board/my`는 `permitAll`에 없으므로 로그인 안 하면 로그인 화면으로 이동한다.

| 목록 | 상세 | 내가 쓴 글 |
| --- | --- | --- |
| ![](docs/images/weeks/week09-list.png) | ![](docs/images/weeks/week09-detail.png) | ![](docs/images/weeks/week09-my-posts.png) |

| 입력값 검증 | 없는 글(404) | 모바일 |
| --- | --- | --- |
| ![](docs/images/weeks/week09-validation.png) | ![](docs/images/weeks/week09-not-found.png) | ![](docs/images/weeks/week09-mobile.png) |

### 오류 해결
| 증상 | 원인 → 해결 |
| --- | --- |
| 비로그인 시 게시판 목록이 로그인 화면으로 감 | `/board` `permitAll` 누락 |
| 글쓰기 저장 시 403 | 폼에 `th:action` 대신 `action` 사용 → CSRF 토큰 빠짐 |
| `/board/write`가 누구에게나 열림 | `/board/**`로 너무 넓게 허용 → `/board/{id:\\d+}`(숫자만)로 좁힘 |
| 남의 글이 수정됨 | `checkWriter()` 누락 |
| 글 쓴 회원을 관리자가 삭제하면 500 | 외래 키 때문에 DB가 삭제를 거부 → 10주차에서 해결 |

---

## 10주차 — 페이징 검색과 댓글

### 배운 내용
- **페이징**: `Pageable`(요청: 몇 페이지, 몇 개, 정렬) → `Page`(결과: 글 목록 + 전체 개수). SQL로는 `LIMIT 10 OFFSET page*10` + `count(*)` 2번 실행.
  - `PageRequest.of(Math.max(page, 0), 10, Sort.by(DESC, "id"))` — page는 **0부터**, 음수는 0으로 보정.
  - `getTotalPages()`, `getTotalElements()`, `isFirst()`, `isLast()`로 페이지 번호·이전/다음 버튼 구성.
- **검색(JPQL)**: `@Query`에서 테이블(`posts`)이 아니라 **엔티티 이름(`Post`)**을 쓴다. 검색어는 `:keyword`로 **바인딩**되므로 `' OR 1=1 --` 같은 SQL 인젝션이 통하지 않는다.
- **`@RequestParam`**: `defaultValue = "0"`(없으면 0), `required = false`(없으면 null).
- **댓글**: 댓글 → 글(N:1), 댓글 → 회원(N:1) 외래 키 2개. 글 쪽은 `@OneToMany(mappedBy = "post")` (외래 키를 가진 Comment가 주인).
- **삭제 정리**: 글을 지우면 댓글은? → `cascade = CascadeType.REMOVE`(함께 삭제). 회원을 지우면? → 글·댓글이 있으면 **막기** (`existsByAuthor`).
- **N+1 문제**: 글 N개마다 작성자/댓글을 따로 조회 → `@EntityGraph`(fetch join), `@BatchSize`로 줄였다.
- **PRG 패턴**: 댓글 작성(POST) → redirect(302) → 상세(GET) + `#comments`로 댓글 위치 이동.

### 핵심 풀이
- [PostRepository.java](src/main/java/com/example/demo/model/repository/PostRepository.java) — 제목·내용 검색
  ```java
  @Query("select p from Post p where p.title like %:keyword% or p.content like %:keyword%")
  Page<Post> search(@Param("keyword") String keyword, Pageable pageable);
  ```
- [CommentController.java](src/main/java/com/example/demo/controller/CommentController.java) / [CommentService.java](src/main/java/com/example/demo/model/service/CommentService.java) — 댓글 쓰기·삭제. 삭제는 본인 또는 관리자만, 다른 글의 댓글 번호로 지우려 하면 404.
- [MemberService.java](src/main/java/com/example/demo/model/service/MemberService.java) — 9주차의 "글 쓴 회원 삭제 시 500" 문제를 `existsByAuthor`로 먼저 검사해 **안내 메시지**로 바꿨다 (DB가 거부하기 전에 서비스가 막음).

### 연습문제 — 내 글 페이징 & 작성자 검색
> ① "내가 쓴 글"에도 페이지 번호 ② 작성자 이름으로 검색

**풀이**
1. **내 글 페이징** — 메서드 이름 조회의 마지막 인자로 `Pageable`만 넣으면 `Page`가 된다.
   ```java
   Page<Post> findByAuthor_Username(String username, Pageable pageable);
   ```
   목록 화면의 페이지 링크가 `/board/my`를 유지하도록 `pageUrl`을 넘겼다.
2. **작성자 검색** — JPQL에서 `p.author.name`처럼 연관 엔티티를 따라가면 JOIN이 자동으로 된다.
   ```java
   @Query("select p from Post p where p.author.name like %:name%")
   Page<Post> searchByWriter(@Param("name") String name, Pageable pageable);
   ```
   컨트롤러가 `type`(`all` / `writer`)을 받아 어떤 검색을 쓸지 고르고, 목록 화면에 검색 범위 선택 상자를 추가했다.

| 페이징 | 검색 | 작성자 검색 |
| --- | --- | --- |
| ![](docs/images/weeks/week10-paging.png) | ![](docs/images/weeks/week10-search.png) | ![](docs/images/weeks/week10-writer-search.png) |

| 댓글 | 내 글 페이징 | 모바일 |
| --- | --- | --- |
| ![](docs/images/weeks/week10-comments.png) | ![](docs/images/weeks/week10-my-paging.png) | ![](docs/images/weeks/week10-mobile.png) |

### 오류 해결
| 증상 | 원인 → 해결 |
| --- | --- |
| 서버가 안 켜짐 `Could not resolve root entity 'posts'` | JPQL에 테이블명 사용 → 엔티티 이름 `Post`로 |
| 2페이지를 눌러도 같은 글 | 컨트롤러에서 `page`를 안 넘김 / page가 0부터인 것 확인 |
| 댓글 쓸 때 403 | 폼에 `th:action` 대신 `action` → CSRF |
| 댓글 있는 글 삭제 시 500 | `cascade = CascadeType.REMOVE` 누락 |

---

## 11주차 — 신청 바구니와 트랜잭션

### 배운 내용
- **모집글**: 게시글에 정원(`capacity`)과 신청 인원(`appliedCount`)을 추가. Thymeleaf에서 `${post.recruit}` → `isRecruit()`, `${post.full}` → `isFull()`, `${post.remaining}` → `getRemaining()` (get/is 생략 규칙).
- **파일 업로드 4원칙** ([FileStore.java](src/main/java/com/example/demo/model/service/FileStore.java))
  1. **확장자**: 허용 목록(jpg, png, gif, webp)만
  2. **내용**: 확장자·Content-Type은 바꿀 수 있으므로 파일 앞 12바이트 **시그니처(매직 넘버)** 확인 (PNG = `89 50 4E 47`)
  3. **이름**: 서버가 `UUID`로 새로 만든다 (덮어쓰기, `../` 경로 공격 방지)
  4. **폴더**: `static/`이 아닌 프로젝트 밖 `uploads/`에 저장하고 `WebConfig`로 `/uploads/**` 연결, `.gitignore`에 추가
- **업로드 크기 제한**: `max-file-size=5MB`, `max-request-size=10MB`, 넘으면 413 화면. 폼에는 `enctype="multipart/form-data"`.
- **세션 바구니**: `HttpSession`에 모집글 번호만 `Set<Long>`으로 담는다 (DB 저장 X, 로그아웃/만료 시 사라짐).
- **트랜잭션(ACID)**: 신청 확정은 "신청 내역 INSERT + 인원 UPDATE"를 여러 개 한 번에 → 하나라도 실패하면 **전부 취소**되어야 한다 → `@Transactional`. 기본적으로 `RuntimeException`에서 롤백.

### 핵심 풀이 — 신청 확정 ([EnrollmentService.java](src/main/java/com/example/demo/model/service/EnrollmentService.java))
- 바구니에 B, C를 담고 확정했는데 C가 마감이면, B만 신청되고 남으면 안 된다.
- `confirm()`에 `@Transactional`을 붙여 C에서 `IllegalStateException`이 나면 B의 INSERT/UPDATE까지 롤백되게 했다.
- 컨트롤러는 예외를 잡아 Flash 메시지로 보여 준다.

### 연습문제 — 신청 취소 & 모집글 삭제 정리
> ① 내 신청 취소 ② 신청자가 있는 모집글 삭제 처리, 글 삭제 시 포스터 파일 삭제

**풀이**
1. **신청 취소** — `cancel(id)`에서 신청 내역 삭제 + 인원 -1을 **한 트랜잭션**으로 처리했다. 인원은 `save()` 없이 변경 감지로 줄이고, 남의 신청이면 `AccessDeniedException`(403).
2. **신청자 있는 모집글 삭제** — cascade로 같이 지우면 신청한 사람의 내역이 몰래 사라지므로 **막기**를 선택했다. `existsByPost(post)`로 검사해 안내 메시지를 띄운다. 회원 삭제도 신청 내역이 있으면 막는다.
3. **포스터 파일 삭제** — 파일은 DB 롤백에 포함되지 않는다. 그래서 글 삭제·포스터 교체 시 **커밋이 성공한 뒤에만** 파일을 지우고(`afterCommit`), 글 저장이 실패하면 방금 올린 파일을 지우도록(`afterCompletion`) 했다.

| 모집글 | 바구니 | 신청 확정 |
| --- | --- | --- |
| ![](docs/images/weeks/week11-recruit.png) | ![](docs/images/weeks/week11-cart.png) | ![](docs/images/weeks/week11-confirm.png) |

| 롤백(마감 포함 시 전부 취소) | 신청 취소 | 모바일 |
| --- | --- | --- |
| ![](docs/images/weeks/week11-rollback.png) | ![](docs/images/weeks/week11-cancel.png) | ![](docs/images/weeks/week11-mobile.png) |

### 오류 해결
| 증상 | 원인 → 해결 |
| --- | --- |
| 목록 500 `Property or field 'recruit' cannot be found` | `Post`를 고치기 전에 화면부터 덮어씀 → 엔티티 먼저 |
| 파일이 안 올라감 | form에 `enctype="multipart/form-data"` 누락 |
| 업로드한 이미지가 안 보임 | `WebConfig` 누락 또는 시큐리티 `/uploads/**` 허용 누락 |
| 3MB 파일이 413 | `max-file-size` 설정 누락 (기본 1MB) |
| 마감된 글이 있어도 일부만 신청됨 | `@Transactional` 누락 |

---

## 12주차 — WebSocket 실시간 알림

### 배운 내용
- **HTTP vs WebSocket**: HTTP는 브라우저가 물어봐야만 응답. WebSocket은 한 번 연결(`101 Switching Protocols`)하면 **서버가 먼저** 보낼 수 있다. (폴링 / 롱 폴링 / SSE와 비교)
- **STOMP**: WebSocket 위의 메시지 규칙. 구독(SUBSCRIBE)과 발행(SEND).
  - `/topic/seats` — 여러 명에게 (남은 자리)
  - `/user/queue/notifications` — 특정 한 사람에게 (내 글에 신청·댓글 알림)
- **설정** ([WebSocketConfig.java](src/main/java/com/example/demo/config/WebSocketConfig.java)): `@EnableWebSocketMessageBroker`, 연결 주소 `/ws`, `enableSimpleBroker("/topic", "/queue")`. `setAllowedOrigins("*")`는 쓰지 않는다 (다른 사이트에서 연결 방지).
- **보내기**: `SimpMessagingTemplate.convertAndSend()` / `convertAndSendToUser()`.
- **언제 보내느냐가 핵심**: 트랜잭션 안에서 바로 보내면, 나중에 롤백돼도 "신청됨" 알림은 이미 나가 버린다 → **이벤트 발행 + `@TransactionalEventListener`(기본 AFTER_COMMIT)**로 **커밋된 뒤에만** 보낸다.
- **record**: `SeatMessage`, `Notification`은 Java record로 만든 불변 메시지.

### 핵심 풀이
- [EnrollmentService.java](src/main/java/com/example/demo/model/service/EnrollmentService.java)에서는 `eventPublisher.publishEvent()`로 이벤트만 발행하고,
- [RealtimeNotifier.java](src/main/java/com/example/demo/model/service/RealtimeNotifier.java)가 커밋 후에 실제로 전송한다.
- 브라우저는 [realtime.js](src/main/resources/static/js/realtime.js)에서 구독해 남은 자리와 알림을 화면에 띄운다.
- 추가로, 브라우저가 직접 메시지를 발행(SEND)하거나 허용되지 않은 주소를 구독하지 못하도록 인바운드 채널에 인터셉터를 달았다.

```java
@TransactionalEventListener            // 커밋 성공 후에만 실행
public void sendSeats(SeatMessage message) {
    messaging.convertAndSend("/topic/seats", message);
}
```

### 연습문제 — 취소도 실시간 & 댓글 알림
> ① 신청 취소 시에도 남은 자리 실시간 반영 ② 내 글에 댓글이 달리면 작성자에게 알림

**풀이**
1. **취소 실시간** — `cancel()`은 이미 `@Transactional`이라 `SeatMessage`와 `Notification` 이벤트 발행 두 줄만 추가했다.
2. **댓글 알림** — `CommentService.write()`에서 글쓴이와 댓글 작성자가 다르면 `Notification`을 발행했다.
   - **함정**: 10주차의 `write()`에는 `@Transactional`이 없었는데, `@TransactionalEventListener`는 트랜잭션이 없으면 **실행되지 않는다.** → `write()`에 `@Transactional`을 붙여 해결했다.

| 실시간 연결 | 남은 자리 갱신 | 취소 반영 | 모바일 |
| --- | --- | --- | --- |
| ![](docs/images/weeks/week12-connected.png) | ![](docs/images/weeks/week12-seats.png) | ![](docs/images/weeks/week12-cancel.png) | ![](docs/images/weeks/week12-mobile.png) |

### 오류 해결
| 증상 | 원인 → 해결 |
| --- | --- |
| "○ 실시간 연결 안 됨" | `spring-boot-starter-websocket` 의존성 누락 / `WebSocketConfig` 미복사 / 시큐리티 `/ws` 허용 누락 → `pom.xml` 저장 후 Maven 다시 불러오기 |
| 댓글 알림이 안 옴 | 서비스 메서드에 `@Transactional`이 없어 리스너가 실행되지 않음 |

---

## 13주차 — 동시성 제어와 선착순 신청

### 배운 내용
- **선착순 서비스**: 티켓팅·수강신청처럼 같은 순간 요청이 몰린다. 톰캣은 요청마다 스레드를 하나씩(기본 최대 200) 써서 **동시에** 처리한다.
- **동시성 문제는 "읽기 → 검사 → 저장" 사이의 틈에서 생긴다.**
  | 용어 | 뜻 |
  | --- | --- |
  | 경쟁 상태 | 검사와 저장 사이에 다른 요청이 끼어든다 (정원 5에 8명 성공) |
  | 갱신 분실 | 둘 다 옛날 값으로 고쳐서 한 번이 사라진다 |
  | 교착 상태 | 서로의 잠금을 기다리다 멈춘다 → MySQL이 하나를 롤백(500) |
  | 낙관적 잠금 | `@Version`, 저장할 때 버전 비교, 늦은 사람은 실패 |
  | 비관적 잠금 | `SELECT … FOR UPDATE`, 읽을 때 잠금, 늦은 사람은 기다림 |
  | 스냅숏 읽기 | 보통 SELECT는 첫 조회 때의 사진을 본다 (REPEATABLE READ) |
  | UNIQUE 제약 | 같은 줄은 DB가 두 번 거절 — 마지막 방어선 |
- **API 응답 정리**: 200 성공, **409 Conflict** 정원 마감·이미 신청(정상적인 거절), 500 서버 오류, 401 로그인 안 함.
- **실험 도구**: [rush.html](src/main/resources/static/rush.html)에서 `Promise.all`로 30명이 "같은 순간" 신청 API를 호출하고, [13주차_동시성테스트.sql](13주차_동시성테스트.sql)로 테스트 회원(user01~30)과 모집글 D(정원 1)·E(정원 5)·F·G(정원 30)를 만들어 확인했다.

### 풀이 단계

| 단계 | 문제 | 해결 | 파일 |
| --- | --- | --- | --- |
| 1 | 실험할 API가 없음 | `POST /api/enrollments?postIds=3` 추가 (11주차 `confirm()` 재사용), 마감·중복은 409로 | [EnrollmentApiController.java](src/main/java/com/example/demo/controller/EnrollmentApiController.java), [ApiExceptionHandler.java](src/main/java/com/example/demo/controller/ApiExceptionHandler.java) |
| 2 | 정원 5에 30명이 동시에 → 정원보다 많이 성공 | (원인 확인) 모두가 "아직 자리 있음"을 동시에 읽음 | — |
| 3 | 정원 초과 | 모집글을 **잠그고 읽기** (`FOR UPDATE`) → 다른 신청은 줄 서서 기다린 뒤 최신 인원을 본다 | [PostRepository.java](src/main/java/com/example/demo/model/repository/PostRepository.java) |
| 4 | 같은 사람이 5번 동시에 → 중복 신청 | `existsByMemberAndPost`도 동시에 통과함 → DB에 `UNIQUE(member_id, post_id)` 추가, 위반 예외를 409로 변환 | [Enrollment.java](src/main/java/com/example/demo/model/domain/Enrollment.java), [EnrollmentService.java](src/main/java/com/example/demo/model/service/EnrollmentService.java) |

```java
// 단계 3 : 비관적 잠금
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("select p from Post p where p.id = :id")
Optional<Post> findByIdForUpdate(@Param("id") Long id);

// 단계 4 : UNIQUE 위반 → 500이 아니라 409
try {
    enrollmentRepository.save(enrollment);
} catch (DataIntegrityViolationException e) {
    throw new IllegalStateException("이미 신청한 모집글입니다 : " + post.getTitle());
}
```

### 연습문제 — 잠그는 순서
> 모집글 F, G를 함께 신청하는데 짝수 번째 회원은 G, F 순서로 신청 → 정원 30으로 넉넉한데도 10명 안팎이 500 (교착 상태)

**원인**: A는 F를 잠그고 G를 기다리고, B는 G를 잠그고 F를 기다려 서로 영원히 기다린다 → MySQL이 한쪽을 강제로 롤백 (`Deadlock found when trying to get lock`).

**풀이**: 요청 순서와 상관없이 **모두 같은 순서(번호 오름차순)로 잠그면** 교착이 생기지 않는다. 받은 번호를 `TreeSet`에 넣어 정렬한 뒤 차례로 잠갔다.

```java
var ids = new TreeSet<Long>();   // 번호 순 정렬 + 중복 제거
postIds.stream().filter(Objects::nonNull).forEach(ids::add);
for (Long id : ids) {
    Post post = postRepository.findByIdForUpdate(id) ...
}
```

| 실험 | 기대 결과 |
| --- | --- |
| 고치기 전, 거꾸로 섞기 30명 | 성공 20 · 서버 오류(500) 10 안팎 |
| 고친 뒤 같은 실험 | 30명 모두 성공, 500 없음, F·G 신청인원 30 = 실제 30 |

**실행 화면** (`/rush.html`, 모집글 3번(F, 정원 30)에 user01 혼자 5번 동시 신청): 1번만 성공(200)하고 나머지 4번은 "이미 신청한 모집글입니다"로 거절(409)되며, 서버 오류(500)는 0입니다.

![13주차 동시 신청 실험 화면](docs/images/weeks/week13-rush.png)

추가로 **신청 취소**도 같은 모집글 행을 잠그고 최신 인원을 다시 읽도록(`entityManager.refresh(post, PESSIMISTIC_WRITE)`) 해서, 신청과 취소가 겹쳐도 인원이 어긋나지 않게 했다.

### 오류 해결
| 증상 | 원인 → 해결 |
| --- | --- |
| 실험 결과가 모두 404·405 | 신청 API 주소 확인 (`/api/enrollments`, POST) |
| 모두 401 | `13주차_동시성테스트.sql` ① 미실행 (user01~30 없음) |
| 거절인데 500 | `ApiExceptionHandler`에 `IllegalStateException` → 409 처리 누락 |
| 여전히 정원 초과 | `confirm()`이 아직 `findById` 사용, 또는 `@Transactional` 누락 |
| UNIQUE를 넣었는데 중복 | 중복 행이 남은 채 재시작해서 제약이 조용히 안 생김 → 초기화 후 재시작 |

> 동시성 버그는 동시에 보내 봐야 보인다 — **잠금으로 줄 세우고, 제약으로 마지막을 막는다.**

---

## 테스트 코드

`src/test`에 주차별 기능을 확인하는 테스트가 있습니다. 테스트는 MySQL 대신 메모리 DB(H2)를 쓰므로 DB 설정 없이 `./mvnw test`로 바로 실행할 수 있습니다.

| 파일 | 확인 내용 |
| --- | --- |
| [MemberApiTests.java](src/test/java/com/example/demo/MemberApiTests.java) | 6주차 권한(USER·MANAGER·ADMIN), 관리자 본인 보호 / 7주차 REST API, 검색, 오류 응답 |
| [BoardTests.java](src/test/java/com/example/demo/BoardTests.java) | 9주차 게시판 CRUD, 본인 확인 |
| [BoardPagingCommentTests.java](src/test/java/com/example/demo/BoardPagingCommentTests.java) | 10주차 페이징, 검색, 댓글 |
| [EnrollmentUploadTests.java](src/test/java/com/example/demo/EnrollmentUploadTests.java) | 11주차 업로드, 바구니, 트랜잭션 |
| [RealtimeTests.java](src/test/java/com/example/demo/RealtimeTests.java) | 12주차 실시간 알림 |
| [ConcurrencyTests.java](src/test/java/com/example/demo/ConcurrencyTests.java) | 13주차 동시 신청 (정원·중복·교착) |

## 실행 방법

1. MySQL에 DB를 만들고 [database-setup.sql](database-setup.sql)을 실행합니다.
2. `src/main/resources/application-secret.properties`를 만들고 DB 계정을 적습니다 (깃에는 올라가지 않음).
   ```properties
   spring.datasource.username=계정
   spring.datasource.password=비밀번호
   ```
3. `DemoApplication.java`를 실행하고(또는 `./mvnw spring-boot:run`) `http://localhost:8080`에 접속합니다.
4. 관리자 계정이 필요하면 `/signup`에서 가입한 뒤 [관리자_권한_부여.sql](관리자_권한_부여.sql)로 권한을 ADMIN으로 바꾸고 **다시 로그인**합니다.
5. 13주차 동시 신청 실험은 [13주차_동시성테스트.sql](13주차_동시성테스트.sql)로 테스트 회원과 모집글을 만든 뒤 `/rush.html`에서 진행합니다.

# 💰 MONEY LENS

### 청년 맞춤형 금융정보 서비스

금융상품부터 청년정책, 경제 뉴스까지 흩어져 있는 금융정보를 한곳에서 탐색할 수 있는 웹 서비스입니다.

사용자가 다양한 금융정보를 쉽게 비교하고 자신에게 필요한 정보를 찾을 수 있도록 Java와 Spring Boot를 활용해 구현했습니다.

### money-lens-1bg6.onrender.com
---

## 1. 프로젝트 소개

**MONEY LENS**는 청년층의 금융정보 접근성을 높이기 위해 금융상품 및 청년정책 정보를 통합 제공하는 서비스입니다.

공공 API와 RSS를 연동하여 최신 금융정보를 수집하고, 검색 및 필터링 기능을 통해 사용자가 원하는 정보를 효율적으로 탐색할 수 있도록 구성했습니다.

## 2. 주요 기능

### ① 예금·적금 상품 비교

- 금융감독원 금융상품통합비교공시 API 연동
- 예금 및 적금 상품 구분 조회
- 상품명 및 은행명 검색
- 가입 기간별 필터링
- 최소 금리 조건 설정
- 최고 금리 기준 정렬

### ② 청년정책 정보 검색

- 온통청년 청년정책 API 연동
- 정책명 검색
- 정책 분야별 필터링
- 대상 연령별 검색
- 정책 지원 내용 및 신청 기간 확인
- 정책 신청 페이지 연결
- 페이지네이션 및 데이터 캐싱 적용

### ③ 경제·증권 뉴스

- 한국경제 RSS 연동
- 경제 및 증권 뉴스 분류
- 기사 제목 및 요약 정보 제공
- 최신 뉴스 정렬
- 원문 기사 연결

## 3. 기술 스택

| 구분 | 기술 |
|---|---|
| Language | Java 21 |
| Backend | Spring Boot |
| Frontend | Thymeleaf, HTML, CSS |
| Build Tool | Gradle |
| HTTP Client | Spring RestClient |
| JSON Processing | Jackson |
| External API | 금융감독원 금융상품 API, 온통청년 API |
| News | RSS |

## 4. 프로젝트 구조

```text
MoneyLens/
├── gradle/
├── src/
│   ├── main/
│   │   ├── java/moneylens/
│   │   │   ├── MoneylensApplication.java
│   │   │   ├── HomeController.java
│   │   │   ├── DepositProduct.java
│   │   │   ├── DepositService.java
│   │   │   ├── YouthPolicy.java
│   │   │   ├── YouthPolicyService.java
│   │   │   ├── NewsArticle.java
│   │   │   └── NewsService.java
│   │   └── resources/
│   │       ├── static/css/
│   │       ├── templates/
│   │       │   ├── home.html
│   │       │   ├── deposits.html
│   │       │   ├── youth-policies.html
│   │       │   └── news.html
│   │       └── application.properties
│   └── test/
└── build.gradle
```

## 5. 실행 방법

### 1) 프로젝트 클론

```bash
git clone https://github.com/chaelim29/moneylens.git
cd moneylens
```

### 2) API 키 발급

서비스 이용을 위해 다음 API 키가 필요합니다.

- 금융감독원 금융상품통합비교공시 API
- 온통청년 청년정책 API

### 3) API 키 설정

`src/main/resources/` 경로에 `application-secret.properties` 파일을 생성하고 발급받은 API 키를 설정합니다.

```properties
fss.api.key=발급받은_금융상품_API_KEY
youth.api.key=발급받은_청년정책_API_KEY
```

실제 API 키가 포함된 설정 파일은 GitHub에 업로드하지 않습니다.

### 4) 애플리케이션 실행

Windows:

```bash
gradlew.bat bootRun
```

Mac / Linux:

```bash
./gradlew bootRun
```

브라우저에서 `http://localhost:8080`으로 접속합니다.

---

## 6. 프로젝트를 통해 경험한 것

- Java와 Spring Boot 기반 웹 애플리케이션 개발
- 외부 공공 API 연동 및 JSON 데이터 처리
- RestClient를 활용한 HTTP 통신
- 금융상품 데이터 조회 및 검색 조건 구현
- 서버 측 데이터 필터링과 페이지네이션
- RSS를 활용한 외부 뉴스 데이터 수집
- Thymeleaf를 활용한 동적 웹 페이지 구현

---

## 7. 향후 개선 방향

- 사용자 금융 조건 기반 맞춤형 금융상품 추천
- 청년정책 개인화 검색 기능 고도화
- 금융정보 기반 AI 챗봇 도입
- API 호출 최적화 및 예외 처리 강화


# DayMate

**DayMate**는 할 일을 효율적으로 관리할 수 있도록 만든 개인용 Todo 플래너 웹 애플리케이션입니다.

할 일 등록부터 수정, 완료 상태 관리, 우선순위 설정, 마감일 지정까지 하나의 화면에서 관리할 수 있습니다.

## 주요 기능

- **할 일 관리**
  - 할 일 등록 및 수정
  - 할 일 삭제
  - 완료 및 미완료 상태 전환
  - 할 일별 상세 설명 작성
- **우선순위 관리**
  - 높음(High), 중간(Medium), 낮음(Low) 설정
  - 새 할 일 등록 시 기본 우선순위 적용
- **마감일 관리**
  - 할 일별 마감일 지정
  - 달력 UI를 통한 날짜 선택
- **검색 및 필터**
  - 할 일 검색
  - 완료 상태별 필터링
  - 우선순위별 필터링
- **숨김 및 복원**
  - 할 일 숨기기
  - 숨긴 할 일 복원
- **데이터 저장**
  - SQLite 데이터베이스 사용
  - 서버 재시작 후에도 데이터 유지
- **기타**
  - 오늘의 할 일 및 진행 상황 표시
  - 시간대에 따른 인사말
  - 기본 우선순위 설정 저장

## 기술 스택

| 구분 | 기술 |
|---|---|
| Frontend | HTML, CSS, Vanilla JavaScript |
| Backend | Java 25 |
| Web Framework | Javalin 7.3.0 |
| Database | SQLite |
| JSON Processing | Jackson |
| Logging | SLF4J |

## 프로젝트 구조

```text
DayMate/
├── backup/
├── data/
│   └── todos.db
├── java/
│   ├── Main.java
│   ├── Todo.java
│   ├── TodoService.java
│   ├── TodoRepository.java
│   └── Priority.java
├── test/
└── public/
    ├── css/
    │   └── style.css
    ├── js/
    │   └── script.js
    └── index.html
```

## 실행 방법

### 1. 프로젝트 다운로드

GitHub 저장소를 Clone하거나 ZIP 파일로 다운로드합니다.

git clone https://github.com/kim-ys-1/daymate.git

### 2. 개발 환경 준비

- Java 25
- SQLite JDBC
- Javalin 7.3.0
- Jackson
- SLF4J

프로젝트에 필요한 라이브러리를 IntelliJ IDEA의 Project Structure에서 추가합니다.

### 3. 서버 실행

IntelliJ IDEA에서 `Main.java`의 `main()` 메서드를 실행합니다.

서버가 정상적으로 실행되면 다음 주소로 접속합니다.

http://localhost:8080


## API

| Method | Endpoint | 설명 |
|---|---|---|
| GET | `/api/todos` | 전체 할 일 조회 |
| GET | `/api/todos/{id}` | 특정 할 일 조회 |
| POST | `/api/todos` | 할 일 등록 |
| PATCH | `/api/todos/{id}` | 할 일 정보 수정 |
| PATCH | `/api/todos/{id}/toggle` | 완료 상태 변경 |
| PATCH | `/api/todos/{id}/hide` | 할 일 숨기기 |
| PATCH | `/api/todos/{id}/restore` | 숨긴 할 일 복원 |
| DELETE | `/api/todos/{id}` | 특정 할 일 삭제 |
| DELETE | `/api/todos` | 전체 할 일 초기화 |

## 데이터 저장

DayMate는 SQLite를 사용하여 할 일 데이터를 로컬 데이터베이스에 저장합니다.

할 일 등록, 수정, 완료 상태 변경, 삭제 등의 작업은 데이터베이스에 즉시 반영됩니다.

## 개발 진행 상황

- [x] 기본 Todo 데이터 모델 구현
- [x] SQLite 데이터 저장 및 조회
- [x] Java 백엔드 API 구현
- [x] HTML 및 CSS 화면 구성
- [x] JavaScript와 API 연동
- [x] 할 일 등록 및 수정
- [x] 완료 상태 변경
- [x] 검색 및 필터링
- [x] 우선순위 및 마감일 관리
- [x] 숨김 및 복원 기능
- [x] 데이터 영속성 테스트

## 향후 개발 계획

- [ ] GitHub 저장소 정리 및 실행 환경 검증
- [ ] 데이터 백업 및 복원 기능
- [ ] 서버 및 API 오류 처리 보완
- [ ] 캘린더 보기 기능
- [ ] 추가적인 Todo 관리 기능

## 참고

DayMate는 개인적인 학습과 웹 애플리케이션 개발 경험을 위해 제작한 프로젝트입니다.

현재는 단일 사용자 환경을 기준으로 개발되어 있으며, 별도의 회원가입 및 로그인 기능은 구현되어 있지 않습니다.

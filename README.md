# 그룹웨어 API

직원 · 휴가 · 공지를 관리하는 사내 그룹웨어의 서버 API입니다.

## 주요 기능

| 영역 | 관리자 | 직원 |
|---|---|---|
| 직원 | 등록, 부서 · 이름 · 직급별 조회, 권한 변경, 퇴사 처리 | 내 정보 조회 · 수정, 비밀번호 변경 |
| 휴가 | 연차 지급 · 차감, 휴가 결재 | 휴가 신청, 연도별 사용 내역 |
| 공지 · 배너 | 등록, 배너 수정 · 삭제 | |

출결 관리는 일부만 만들었습니다.

## 사용 기술

Java 17, Spring Boot, JPA, PostgreSQL, Swagger

## 실행

```bash
cp .env.example .env    # DB 정보를 채웁니다
./gradlew bootRun
```

## API 문서 화면

![직원 관리 API 목록](images/swagger2.png)

[로그인](images/swagger1.png) · [출결](images/swagger3.png) · [휴가](images/swagger4.png) · [공지](images/swagger5.png) · [배너](images/swagger6.png)

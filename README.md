# Java HTTP API CI 실습

Java_CICD_HTTP_API.pdf 기준 Level1~1. Java25/Gradle9.9.2/JUnit6.0.2/Jackson2.20.1/JaCoCo0.8.14.
각 level 폴더는 독립적인 Gradle 프로젝트입니다. PDF 클래스/프로젝트 구조를 유지하여5개 폴더를 한 저장소에 모았습니다.

| 폴더 | PDF | 기능 |
|---|---|---|
| level-01-get | 14~21 | StudentServer/HelloClient, GET /hello, UTF-8, 자원종료 |
| level-02-json | 22~31 | GET /api/students, StudentApi, Jackson/Student record |
| level-03-post | 32~39 | POST, JSON·크기·중복 검증, 201 및 실제 저장 |
| level-04-status | 40~47 | 400/404/405/409/413/415와 클라이언트 IOException |
| level-05-network-ci | 48~60 | 로컬503 stub, 요청300ms/지연2초 Timeout, OS matrix/보고서 |

## 실행
JDK25 JAVA_HOME 설정 후 원하는 폴더에서 실행:
```powershell
cd level-05-network-ci
.\gradlew.bat clean build
.\gradlew.bat run
# 다른 터미널
curl.exe -i http://127.0.0.1:8080/hello
curl.exe -i http://127.0.0.1:8080/api/students
```
Linux/macOS는 `./gradlew`. 서버종료 Ctrl+C. ServerMain은 기본8080, 첫 인자로 포트 지정 가능.
기본CI는 실제 외부API·키 없이127.0.0.1의동적포트0 서버로 HTTP 통신합니다.
테스트마다 새 서버/클라이언트를 만들고 try-with-resources/finally로 종료합니다.
초기학생은 강의의 가상데이터001/김학생/90이며 POST상태는 서버메모리에만 저장됩니다.
선택 API_KEY/smokeTest 예제는 PDF에서 기본실습 제외라고 명시하여 구현하지 않았습니다.

## 실패 재현
hello응답변경/초기점수변경/POST저장생략/중복코드변경/상태검사생략을
각각 실제 테스트로 검출하고 원상복구한 커밋을 남겼습니다. 검증 기준과 테스트를 유지합니다.
실제 CI·테스트수·실패 원인은 VALIDATION.md에서 확인합니다.

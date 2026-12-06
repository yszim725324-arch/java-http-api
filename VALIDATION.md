# 실제 검증 결과

2026-12-07 (Asia/Seoul). Java25, Gradle9.9.2, JUnit6.0.2. 각 level은 독립 프로젝트입니다.

| Level | 기능 | 로컬 테스트 | 정상 CI | 의도적 실패 CI | 복구 CI |
|---|---|---|---|---|---|
| 1 | GET/UTF-8/정확한경로 | 3 PASS | [성공](https://github.com/yszim725324-arch/java-http-api/actions/runs/47714818564) | [hello 응답 변경 검출](https://github.com/yszim725324-arch/java-http-api/actions/runs/47714818632) | [성공](https://github.com/yszim725324-arch/java-http-api/actions/runs/47714819329) |
| 2 | JSON 학생목록 | 4 PASS | [성공](https://github.com/yszim725324-arch/java-http-api/actions/runs/47714863771) | [초기 학생점수 변경 검출](https://github.com/yszim725324-arch/java-http-api/actions/runs/47714866947) | [성공](https://github.com/yszim725324-arch/java-http-api/actions/runs/47714871085) |
| 3 | POST/201/실제 저장 | 6 PASS | [성공](https://github.com/yszim725324-arch/java-http-api/actions/runs/47714911196) | [POST 저장 생략 검출](https://github.com/yszim725324-arch/java-http-api/actions/runs/47714914530) | [성공](https://github.com/yszim725324-arch/java-http-api/actions/runs/47714918114) |
| 4 | 400/404/405/409/413/415 | 18 PASS | [성공](https://github.com/yszim725324-arch/java-http-api/actions/runs/47714963537) | [중복 응답409→400 검출](https://github.com/yszim725324-arch/java-http-api/actions/runs/47714967605) | [성공](https://github.com/yszim725324-arch/java-http-api/actions/runs/47714971192) |
| 5 | 503 stub/300ms Timeout/matrix | 20 PASS | [성공](https://github.com/yszim725324-arch/java-http-api/actions/runs/47715030625) | [클라이언트 상태검사 생략 검출](https://github.com/yszim725324-arch/java-http-api/actions/runs/47715034004) | [성공](https://github.com/yszim725324-arch/java-http-api/actions/runs/47715037332) |

## 최종 CI 및 보고서 확인
- [최종5레벨 × Ubuntu/Windows 전체10개job 성공](https://github.com/yszim725324-arch/java-http-api/actions/runs/47715037332).
- artifact10개가 각각 고유한level/OS 이름으로 실제 저장됨(보관7일).
- 최종Level5 Ubuntu artifact를 다시 내려받아JUnit XML 20개테스트/실패0/오류0과JaCoCo HTML/XML 존재를 확인했습니다.
- 표의 테스트수는 독립프로젝트별 수이며 앞레벨의 회귀테스트가 다음레벨에 포함됩니다.
- 모든 실패는 실제 로컬빌드에서exit1을확인하고커밋/푸시했으며, 복구후동일검사exit0과CI성공을확인했습니다.
- 테스트삭제·기준완화로통과시키지않았습니다. 최종각프로젝트의테스트를모두유지합니다.

## 강의자료와의 차이
- PDF의각레벨독립프로젝트구조를유지하며5개폴더를한공개저장소에모았습니다. CI는working-directory로각폴더를검증합니다.
- Wrapper는동일Gradle9.9.2에서생성한4파일과공식SHA256을각폴더에포함했습니다.
- PDF코드에필요한import/클래스외곽/실행진입점을보충하고추가경계·오류테스트를작성했습니다.
- 원본강의소스프로젝트는확보하지못해PDF예제를재구성했습니다. 원본PDF는재배포하지않습니다.
- PDF53~55쪽의API_KEY/smokeTest는선택설명으로기본실습제외입니다. 실제외부API없이loopback동적포트와stub만사용합니다.

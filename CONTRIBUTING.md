# 기여 안내

이 저장소는 2024년 과목 프로젝트를 학습·열람용으로 보관한 것입니다. 기능을 계속 개발하지 않습니다.

## 받는 것

- **이슈**: 실행 오류 제보와 코드·문서에 대한 질문을 받습니다. [이슈 템플릿](.github/ISSUE_TEMPLATE)을 써 주세요.
- **보안 문제**: 공개 이슈 대신 [SECURITY.md](SECURITY.md)의 비공개 신고 경로를 써 주세요.

## 받지 않는 것

- **Pull Request**: 이 저장소에는 오픈소스 라이선스가 없습니다([README](README.md#라이선스)). 그래서 외부 기여를 받아 함께 배포할 수 있는 조건이 없어 PR은 받지 않습니다. 고치고 싶은 점은 이슈로 알려 주세요.

## 저장소 관리자가 커밋할 때의 규칙

- **커밋 메시지**: [Conventional Commits](https://www.conventionalcommits.org/ko/v1.0.0/) 형식을 씁니다. 타입 접두(`feat:`, `fix:`, `docs:`, `refactor:`, `test:`, `chore:`, `ci:`)는 영어로, 설명은 한국어로 씁니다.
- **커밋하지 않는 것**: 개인 저장 파일(`scores`, `recent`, `currency`, `*.properties` 저장본), `log`, 빌드 결과물, IDE 설정, 비밀값, 출처나 재배포 조건이 불분명한 에셋
- **에셋**: 소리와 배경은 `tools/assetgen`을 고친 뒤 `./gradlew generateAssets`로 다시 만듭니다. 생성 결과는 바이트 단위로 같아야 하므로, 두 번 실행해 차이가 없는지 확인합니다.
- **테스트**: 커밋 전에 `./gradlew clean test`를 통과시킵니다.
- **다이어그램**: 구조를 바꾸면 `docs/diagrams/src/*.dot`과 `docs/diagrams/CLAIMS.md`를 함께 고치고 `docs/diagrams/render.sh`로 다시 렌더링합니다.
- **문서 언어**: 문서는 한국어로 씁니다. 코드 식별자와 코드 주석은 영어를 유지합니다.

## 행동 강령

참여하는 모든 사람은 [행동 강령](CODE_OF_CONDUCT.md)을 따릅니다.

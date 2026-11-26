# 변경 기록

이 문서는 [Keep a Changelog](https://keepachangelog.com/ko/1.1.0/) 형식을 따르고, 버전은 [Semantic Versioning](https://semver.org/lang/ko/)을 따릅니다.

## [1.0.0] - 2026-11-26

2024년 과목 프로젝트를 학습·열람용으로 처음 공개한 판입니다. 과목 종료 시점의 코드(정리 전 마지막 커밋 `fe8a54b`)와 비교해 달라진 점을 적습니다.

### 추가
- `tools/assetgen`: 효과음 16종, BGM 3곡, 레벨 배경 7장을 고정 시드로 생성하는 도구와 `./gradlew generateAssets` 태스크
- 번들 폰트 Press Start 2P(SIL OFL 1.1)와 라이선스 문서
- `AssetSmokeTest`: 모든 소리·배경·폰트가 추가 디코더 없이 읽히는지 확인
- `SoundManagerConcurrencyTest`: 여러 스레드가 동시에 처음 호출해도 소리 표가 온전한지 확인
- 문서: README, NOTICE, AUTHORS, CONTRIBUTING, CODE_OF_CONDUCT, SECURITY, `docs/`(구조, 기능, 에셋, 트러블슈팅, 설계 결정)
- 다이어그램: 시스템 구조, 화면 전환, 게임 루프(라이트·다크, 원본·SVG·PNG, 근거표)
- GitHub 이슈 템플릿, PR 템플릿, CI(JDK 21·22에서 테스트와 빌드)

### 변경
- 게임 이름을 ARCADE SHOOTER로 바꿨습니다(창 제목, 타이틀 화면).
- 빌드 메타데이터를 바꿨습니다: `group = io.github.ryujemu`, `version = 1.0.0`, `rootProject.name = arcade-shooter-sdp`
- 소리 파일 형식을 mp3에서 44.1kHz 16-bit WAV로 바꾸고, 경로를 `res/audio/{bgm,sfx}`로 옮겼습니다.
- 배경을 JPG에서 PNG로 바꾸고, 파일 이름을 `res/backgrounds/level-<n>.png`로 바꿨습니다.
- 폰트가 없을 때 Serif 대신 Monospaced를 쓰게 했습니다. 일반 글자 크기는 14에서 12로 줄였습니다.
- `DrawManagerImpl.drawScore2`를 `drawScore`로 바꿨습니다.
- 주석의 팀·개인 태그를 지우고 설명만 남겼습니다.

### 수정
- 게임 시작 직후 통계 스케줄러 스레드와 메인 스레드가 `SoundManager`를 동시에 만들면서 게임 BGM이 빠지거나 예외가 나던 문제를 고쳤습니다(`getInstance()` 동기화, 회귀 테스트 추가).

### 삭제
- 재배포 허락을 확인할 수 없는 제3자 에셋(효과음·BGM·배경·폰트)
- mp3 디코딩용 의존성 `ffsampledsp`
- 쓰이지 않는 코드: `EncryptionSupport`, `BulletPool`, `AddSign`, 디버그용 그리기·출력 메서드, 주석 처리된 코드 블록
- 과목 운영 파일: 팀 요구사항 문서(`requirements/`), CODEOWNERS, Slack 알림 워크플로, 커밋 메시지 템플릿
- 옛 CI 워크플로 `build.yml`(Oracle JDK 22로 Windows exe를 만들어 올리던 것). 테스트와 빌드는 `ci.yml`이 맡습니다.

### 히스토리 정리 안내
공개 전에 커밋 이력을 다음과 같이 다시 썼습니다. 그래서 과거 커밋의 해시는 원래 저장소와 다릅니다.

- 커밋 작성자 이메일을 각자의 GitHub noreply 주소로 바꿨습니다. 이름은 원래 표기 그대로 두었습니다.
- 제3자 에셋, 빌드 산출물, IDE 설정, 팀 내부 문서(개인정보 포함)를 모든 커밋에서 지웠습니다.
- 커밋 메시지의 이슈 트래커 번호(`KAN-n`), PR 번호(`#n`), 내부 조직·브랜치 이름을 중립 표현으로 바꿨습니다.

그래서 과거 커밋의 코드와 메시지 속 이름은 현재 이름과 다를 수 있습니다. 이 저장소는 같은 주소(`Ryu-Jemu/invader-sdp`)에서 정리 전 이력을 정리된 이력으로 바꿔 올렸고, 기본 브랜치를 `develop`에서 `main`으로 바꿨습니다. 정리 전의 `develop`·`master` 브랜치와 `1.0` 태그는 지웠습니다.

[1.0.0]: https://github.com/Ryu-Jemu/invader-sdp/releases/tag/v1.0.0

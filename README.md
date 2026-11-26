# arcade-shooter-sdp

Java Swing으로 만든 2D 레트로 슈팅 게임입니다. 2024년 2학기 대학 과목 「소프트웨어개발실습(CES2024)」에서 9개 팀이 한 코드베이스에 기능을 나눠 더한 결과물이며, 학습·열람용으로 공개합니다.

> **라이선스 없음.** 이 저장소에는 오픈소스 라이선스가 없습니다. 코드를 읽고 내려받아 실행해 볼 수는 있지만, 복제·수정·재배포할 권리는 주어지지 않습니다. 자세한 내용은 [라이선스](#라이선스) 절과 [NOTICE](NOTICE)를 보세요.

## 관련 저장소

| 저장소 | 설명 |
|---|---|
| **Ryu-Jemu/invader-sdp** (이 저장소) | 공개용으로 정리한 최종본 |
| [RobertoIA/Invaders](https://github.com/RobertoIA/Invaders) | 2013년 원작. 이 코드의 출발점 |
| [dev-jjjjjeong-bin/Invaders-SDP](https://github.com/dev-jjjjjeong-bin/Invaders-SDP) | 과목에서 쓴 공통 원본 저장소 |

## 이름의 뜻

- `arcade-shooter-sdp`는 "아케이드 슈팅 게임 + SDP(Software Development Practices, 소프트웨어개발실습)"라는 뜻입니다. 특정 상용 게임의 이름이나 상표를 쓰지 않으려고 장르 이름을 붙였습니다. 프로젝트·빌드 이름(`rootProject.name`)과 게임 화면 제목(ARCADE SHOOTER)이 이 이름을 따릅니다.
- 저장소 주소 `invader-sdp`는 이 프로젝트를 개인 계정에 처음 올릴 때 만든 주소입니다. 기존 링크가 깨지지 않도록 그대로 두었습니다.

## 개요

- 원작은 화면 위의 적 편대를 쏘아 맞히는 고전 슈팅 게임 클론입니다(2013, Java).
- 과목의 각 팀이 아이템, 적 종류, 메인 메뉴, 2인 모드, HUD, 사운드, 기록·업적, 재화·상점, 레벨 디자인을 하나씩 맡아 같은 코드베이스에 더했습니다.
- 공개본에서는 다음을 정리했습니다.
  - 재배포 허락이 확인되지 않은 소리·이미지·폰트를 지우고, 코드로 생성한 에셋과 OFL 폰트로 바꿨습니다.
  - 죽은 코드와 팀 내부 표기를 지웠습니다.
  - 문서와 다이어그램을 새로 썼습니다.
  - 자세한 내용은 [CHANGELOG](CHANGELOG.md)에 있습니다.

## 아키텍처

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/diagrams/out/architecture-dark.svg">
  <img alt="시스템 구조: Core가 Frame에 화면을 넘기고, 화면은 Globals로 매니저를 불러 그리기·입력·소리·파일 저장을 맡긴다" src="docs/diagrams/out/architecture-light.svg">
</picture>

- `engine.Core`가 `returnCode`에 따라 다음 화면을 만들고 `Frame.setScreen()`으로 넘깁니다.
- 각 화면(`screen.Screen`의 하위 클래스)은 60fps 루프에서 `update()`와 `draw()`를 반복합니다.
- 그리기, 입력, 소리, 재화, 업그레이드, 통계, 업적, 저장은 싱글턴 매니저가 맡습니다. 화면은 `Globals.getXxx()`로 매니저를 부릅니다.

화면 전환과 한 화면의 실행 순서는 [docs/architecture.md](docs/architecture.md)에 그림과 함께 있습니다. 그림의 근거(파일:줄)는 [docs/diagrams/CLAIMS.md](docs/diagrams/CLAIMS.md)에 있습니다.

## 기능

| 영역 | 내용 |
|---|---|
| 기본 플레이 | 적 편대를 쏘아 맞히는 7개 레벨. 레벨마다 웨이브 수와 장애물이 다르다 |
| 아이템 | 폭탄탄, 관통탄, 보호막, 체력 회복, 피버 타임, 속도 증가·감소, 코인 |
| 적 다양화 | 체력이 다른 적, 폭발형 적, 아이템을 떨어뜨리는 적 |
| 메인 메뉴 | 1인·2인 선택, 최고 점수·최근 기록, 상점, 컬렉션, 종료 |
| 2인 모드 | 같은 키보드로 두 명이 함께 플레이 |
| HUD | 체력(하트), 점수, 코인·젬, 플레이 시간, 이동 거리 |
| 사운드 | 메뉴·게임·점수 화면 BGM 3곡과 효과음 16종 |
| 기록·업적 | 최고 점수, 최근 기록, 누적 통계, 업적 22종, 컬렉션 화면 |
| 재화·상점 | 코인·젬 획득, 라운드 정산 화면, 이동 속도·탄 수·공격 속도·코인 보너스 업그레이드 |
| 순간이동 | 좌우 키를 두 번 빠르게 누르면 화면 끝으로 이동(쿨다운 표시) |

기능별 설명은 [docs/features.md](docs/features.md)에 있습니다.

## 빠른 시작

필요한 것은 JDK 21 이상입니다. Gradle은 래퍼(`gradlew`)가 내려받으므로 따로 설치하지 않아도 됩니다. 외부 서비스, API 키, 비용도 필요 없습니다.

```bash
git clone https://github.com/Ryu-Jemu/invader-sdp.git
cd invader-sdp
./gradlew run
```

Windows에서는 `gradlew.bat run`을 씁니다.

### 조작법

| 동작 | 1P | 2P (2인 모드) |
|---|---|---|
| 이동 | ← → | A D |
| 발사 | Enter | Space |
| 순간이동 | ← 또는 →를 두 번 빠르게 | |
| 일시정지 메뉴 | Esc | Esc |
| 메뉴 이동 · 선택 | 방향키 또는 W/S, Space | |

## 저장 파일

게임은 진행 상황을 평문 파일로 저장합니다. 저장 위치는 컴파일된 클래스가 있는 폴더의 상위 폴더입니다. `./gradlew run`으로 실행하면 `build/classes/java/`가 됩니다.

- `scores`: 최고 점수
- `recent`: 최근 기록
- `currency`: 코인·젬
- `upgrade_status.properties`: 상점 업그레이드
- `Statistic.properties`: 누적 통계
- `Collections.properties`: 컬렉션

`Collections.properties`는 게임을 실행한 작업 폴더에도 한 벌 더 저장되고, 로그는 작업 폴더의 `log` 파일에 남습니다. 저장을 초기화하려면 `./gradlew clean`을 실행합니다.

## 설정

설정 파일이나 환경 변수는 없습니다. 난이도와 화면 크기는 `src/engine/Globals.java`에, 아이템 확률과 상점 가격은 `res/StatusConfig.properties`에 있습니다.

## 에셋

소리, 배경, 폰트는 모두 저장소 안에 있어서 clone하면 바로 실행됩니다.

- 효과음 16종, BGM 3곡, 레벨 배경 7장은 [`tools/assetgen`](tools/assetgen/src/assetgen/AssetGen.java)이 코드로 만든 것입니다. `./gradlew generateAssets`로 다시 만들 수 있고, 결과는 바이트 단위로 같습니다.
- 폰트는 SIL Open Font License 1.1인 Press Start 2P입니다([res/fonts/OFL.txt](res/fonts/OFL.txt)).
- 과목 진행 중에는 외부 사이트의 소리·이미지를 썼습니다. 재배포 허락을 확인할 수 없어 공개본에서는 모두 뺐습니다. 원래 목록과 직접 준비하는 방법은 [docs/assets.md](docs/assets.md)에 있습니다.

## 폴더 구조

```text
src/
  engine/        Core(진입점), Frame, 매니저들, 업적(Achievement/)
  entity/        Ship, 적, 탄, 아이템, 장애물
  screen/        타이틀·게임·정산·점수·기록·컬렉션 화면
test/            JUnit 5 테스트
res/             스프라이트(graphics), 소리 목록(sound), audio/, backgrounds/, fonts/, 기본 설정
tools/assetgen/  소리·배경 생성기
docs/            구조, 기능, 에셋, 트러블슈팅, 설계 결정(ADR), 다이어그램
```

## 테스트

```bash
./gradlew clean test
```

- 테스트는 32개이고, 네트워크나 화면 없이 돌아갑니다.
- 게임을 실행한 뒤에는 꼭 `clean`을 붙입니다. 업적 테스트가 `build/` 아래 저장 파일을 함께 읽기 때문입니다([트러블슈팅](docs/troubleshooting.md) 참조).

## 트러블슈팅과 설계 결정

- [docs/troubleshooting.md](docs/troubleshooting.md): 개발 중 실제로 겪은 문제와 해결 과정(증상 → 원인 → 해결 → 검증 → 교훈)
- [docs/decisions/](docs/decisions/): 설계 결정 기록(ADR)

## 한계

- 학습용 결과물이라 유지보수나 지원을 약속하지 않습니다.
- 여러 팀의 코드가 합쳐져 있어 스타일이 고르지 않고, 매니저 싱글턴과 정적 상태에 많이 의존합니다.
- 저장 파일은 암호화나 검증 없이 평문으로 저장됩니다.
- 보스 스프라이트는 있지만 보스 스테이지는 구현되지 않았습니다.
- 생성한 칩튠과 별 배경은 과목 당시 쓰던 에셋보다 단순합니다.

## 감사의 말

- 원작: Roberto Izquierdo Amo의 [Invaders](https://github.com/RobertoIA/Invaders)(2013)
- 과목 강사·조교와 9개 팀의 기여자. 명단은 [AUTHORS](AUTHORS)에 있습니다.
- 폰트: Press Start 2P (CodeMan38, SIL OFL 1.1)
- 다이어그램 폰트: Pretendard (SIL OFL 1.1, 저장소에는 포함하지 않음)
- 공개 정리 작업(에셋 생성기, 문서, 다이어그램, 이력 정리)에는 AI 도구(Claude)의 도움을 받았습니다. 해당 커밋에는 `Co-Authored-By` 표기가 있습니다.

## 고지

- 이 프로젝트는 TAITO와 관련이 없으며, TAITO의 승인이나 후원을 받지 않았습니다. "SPACE INVADERS"는 해당 권리자의 상표입니다.
- 원작자나 과목 운영 측과도 공식적인 관계가 없습니다. 이 저장소는 기여자 한 명이 개인 계정으로 공개한 사본입니다.
- 제3자의 소리·이미지 파일은 포함하지 않습니다. 폰트는 SIL OFL 1.1인 Press Start 2P 하나만 라이선스 문서와 함께 포함합니다.

## 라이선스

이 저장소에는 오픈소스 라이선스가 없습니다.

- 원작 [RobertoIA/Invaders](https://github.com/RobertoIA/Invaders)에 라이선스가 없어서, 그 파생물에 다른 라이선스를 붙일 수 없습니다.
- 과목 기여자들이 쓴 코드도 각 기여자에게 저작권이 있습니다.
- 그래서 모든 권리는 각 저작자에게 있습니다. GitHub 이용약관이 허용하는 범위(열람, fork)를 넘어 복제·수정·재배포하려면 해당 저작자의 허락이 필요합니다.
- 공개 정리 때 새로 만든 파일(에셋 생성기와 그 생성물, 문서, 다이어그램)도 같은 조건입니다.
- 번들 폰트만 예외로 [SIL OFL 1.1](res/fonts/OFL.txt)을 따릅니다.

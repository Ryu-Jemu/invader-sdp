# 구조 설명

이 문서는 게임이 어떤 순서로 돌아가는지와 각 모듈의 역할을 설명합니다. 그림의 근거(파일:줄)는 [diagrams/CLAIMS.md](diagrams/CLAIMS.md)에 있습니다.

## 전체 구조

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="diagrams/out/architecture-dark.svg">
  <img alt="시스템 구조도" src="diagrams/out/architecture-light.svg">
</picture>

| 패키지 | 주요 클래스 | 역할 |
|---|---|---|
| `engine` | `Core` | 진입점(`main`). 매니저를 초기화한 뒤 `returnCode`에 따라 화면을 만들고 바꾼다 |
| | `Frame` | `JFrame`(630×720). 화면을 받아 `initialize()`와 `run()`을 호출한다 |
| | `Globals` | 화면 크기, FPS, 레벨 설정 같은 상수와 매니저 싱글턴 접근자(`getXxx()`) |
| | `DrawManager`, `DrawManagerImpl` | 백 버퍼에 스프라이트·글자·HUD를 그리고 창에 복사한다 |
| | `InputManager` | `KeyListener`. 키가 눌렸는지와 막 눌렸는지를 알려 준다 |
| | `SoundManager` | `res/sound` 목록대로 BGM을 미리 읽고, 효과음은 재생할 때 읽는다 |
| | `FileManager` | 스프라이트·폰트를 읽고, 저장 파일을 읽고 쓴다 |
| | `CurrencyManager`, `ShipUpgradeManager` | 코인·젬과 상점 업그레이드 |
| | `Statistics`, `Achievement/*`, `CollectionManager` | 누적 통계, 업적 22종, 컬렉션(아이템·업적·적 수집) |
| `screen` | `Screen`과 하위 클래스 8개 | 화면마다 입력 처리, 엔티티 갱신, 그리기 |
| `entity` | `Ship`, `EnemyShipFormation`, `EnemyShip`, `Bullet` 계열, `Item`, `Obstacle` | 화면 위의 게임 객체 |

## 화면 전환

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="diagrams/out/screen-flow-dark.svg">
  <img alt="화면 전환 상태도" src="diagrams/out/screen-flow-light.svg">
</picture>

`Core.main`은 `do { switch (returnCode) ... } while (returnCode != 0)` 구조입니다. 각 화면의 `run()`이 돌려준 값이 다음 화면을 정합니다.

| returnCode | 다음 화면 | 비고 |
|---|---|---|
| 1 | `TitleScreen` | 메뉴, 상점(Merchant) 업그레이드 |
| 2 | `GameScreen` → `ReceiptScreen` 반복 → `ScoreScreen` | 1인 플레이. 레벨 7까지, 목숨이 남아 있는 동안 |
| 3 | `HighScoreScreen` 또는 `RecordScreen` | 타이틀에서 고른 `scoreOption`(0: 최고 점수, 1: 최근 기록) |
| 4 | `TwoPlayerGameScreen` → `ReceiptScreen` 반복 → `ScoreScreen` | 2인 플레이. 두 플레이어 중 한 명이라도 목숨이 남아 있는 동안 |
| 5 | `CollectionsScreen` | 수집·업적 |
| 0 | 종료 | 로그를 닫고 `System.exit(0)` |

## 한 화면의 실행 순서

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="diagrams/out/game-loop-dark.svg">
  <img alt="게임 루프" src="diagrams/out/game-loop-light.svg">
</picture>

1. `Frame.setScreen(screen)`이 `initialize()`를 부른 뒤 `run()`을 부릅니다.
2. `Screen.run()`은 `isRunning`이 참인 동안 다음을 반복합니다.
   - `update()`: 입력을 처리하고 엔티티를 움직이며 충돌과 점수를 계산합니다.
   - `DrawManager.initDrawing()`으로 백 버퍼를 준비합니다.
   - `draw()`: 엔티티를 레이어 0(배경), 1(HUD), 2(객체) 순서로 그립니다.
   - `DrawManager.completeDrawing()`으로 백 버퍼를 창에 복사합니다.
   - 프레임 시간(1000/60ms)에서 남은 만큼 잠듭니다.
3. 화면이 `isRunning = false`로 끝나면 `returnCode`를 돌려줍니다.

`Screen.run()`의 `if(update());`에는 세미콜론이 붙어 있습니다. 그래서 `update()`의 반환값과 관계없이 그리기 블록이 매 프레임 실행됩니다. 원래 코드의 동작이고, 바꾸면 그리기가 멈추므로 그대로 두었습니다.

## 외부 의존성

| 의존성 | 용도 |
|---|---|
| JDK 21 이상 | Swing(화면), Java Sound(WAV 재생), ImageIO(PNG) |
| Lombok 1.18.34 | 일부 클래스의 getter·setter 생성(컴파일 시에만) |
| JUnit 5, Mockito | 테스트 |
| launch4j Gradle 플러그인 | Windows 실행 파일(`./gradlew createExe`, 선택) |

네트워크를 쓰는 코드는 없습니다(`java.net`은 경로 디코딩용 `URLDecoder`만 씁니다).

## 시간과 한도

| 항목 | 값 | 위치 |
|---|---|---|
| 화면 크기 | 630×720 | `Globals.WIDTH`, `Globals.HEIGHT` |
| 프레임 | 60fps | `Globals.FPS` |
| 레벨 수 | 7 | `Globals.NUM_LEVELS`, `Globals.SETTINGS_LEVEL_1..7` |
| 최대 목숨 | 3 | `Globals.MAX_LIVES` |
| 게임 시작 전 입력 대기 | 6초 | `Globals.GAME_SCREEN_INPUT_DELAY` |
| 아이템 확률·상점 가격 | 설정 파일 | `res/StatusConfig.properties` |

## 저장 파일

`FileManager`는 컴파일된 클래스가 있는 위치(`getProtectionDomain().getCodeSource()`)의 상위 폴더에 저장 파일을 씁니다. 파일이 없으면 클래스패스의 기본값(`res/scores`, `res/recent`, `res/*.properties`)을 읽습니다. 저장 형식은 모두 평문입니다. 파일 목록은 [README](../README.md#저장-파일)에 있습니다.

# 다이어그램 근거표

그림의 노드와 엣지가 코드의 어디에 근거하는지 적은 표입니다. 줄 번호는 `v1.0.0` 기준입니다.
코드를 바꿔 그림이 달라지면 `src/*.dot`을 고치고 `./render.sh`로 다시 렌더링한 뒤, 이 표도 함께 고칩니다.

확인 방법: 줄 번호가 적힌 파일을 열어 해당 줄을 읽습니다. 동작으로 확인하려면 `./gradlew run`으로 게임을 실행해 메뉴를 따라가 봅니다.

## architecture (시스템 구조)

| 그림 요소 | 근거 (파일:줄) | 내용 |
|---|---|---|
| `engine.Core` 진입점 · 화면 전환 | `src/engine/Core.java:45`, `:105-313` | `main`이 `returnCode` 값에 따라 다음 화면을 만든다 |
| Core → Frame `setScreen()` | `src/engine/Core.java:110` | `returnCode = frame.setScreen(currentScreen)` |
| `engine.Frame` JFrame 630×720 | `src/engine/Frame.java:16`, `src/engine/Globals.java:15-17` | `Frame extends JFrame`, `WIDTH = 630`, `HEIGHT = 720` |
| Frame → Screen `initialize()` · `run()` | `src/engine/Frame.java:56-59` | `currentScreen.initialize(); return currentScreen.run();` |
| `screen.Screen` update · draw 루프 (60fps) | `src/screen/Screen.java:88-110`, `src/engine/Globals.java:19` | `while (this.isRunning)` 루프, `FPS = 60` |
| Screen → 화면 8종 (상속) | 각 화면 클래스 선언부, 예: `src/screen/GameScreen.java:24`, `src/screen/TwoPlayerGameScreen.java:18` | `extends Screen` / `extends GameScreen` |
| 화면 → 게임 객체 생성 · update · draw | `src/screen/GameScreen.java:165`, `:199`, `:289`; `src/screen/Screen.java:117-136` | `new Ship(...)`, `new EnemyShipFormation(...)`, `new Obstacle(...)`; 엔티티 `update()`·`draw()` 호출 |
| 화면 → 매니저 `Globals.getXxx()` | `src/engine/Globals.java:74-105` | 매니저 싱글턴을 돌려주는 정적 메서드 |
| Frame → InputManager 키 이벤트 | `src/engine/Frame.java:46`, `src/engine/InputManager.java:12` | `addKeyListener(Globals.getInputManager())`, `implements KeyListener` |
| DrawManager → Frame `drawImage` | `src/engine/DrawManager.java:201-224` | `initDrawing`에서 백 버퍼를 준비하고 `completeDrawing`에서 창에 그린다 |
| DrawManager → res `graphics` · `fonts/` · `backgrounds/` | `src/engine/DrawManager.java:157-163`, `src/engine/FileManager.java:70-76`, `src/engine/Background.java` | `loadSprite`, `loadFont`, `getBackgroundImageStream` |
| SoundManager → res `sound` · `audio/` | `src/engine/SoundManager.java:32`, `:49`, `:53` | `getResourceAsStream("sound")`, `"audio/sfx/"`·`"audio/bgm/"` 접두 |
| 게임 상태 매니저 → FileManager | `src/engine/CurrencyManager.java:39-79`, `src/engine/ShipUpgradeManager.java:41`, `src/engine/Statistics.java:345`, `src/engine/CollectionManager.java:140` | `saveCoin`·`saveGem`·`saveUpgradeStatus`·`loadUserData`·`loadCollections` |
| FileManager → res 기본값 | `src/engine/FileManager.java:152`, `:300`, `:555`, `:710` | 저장 파일이 없을 때 클래스패스의 `scores`·`recent`·`Collections.properties`·`Statistic.properties`를 읽는다 |
| FileManager → 저장 파일 (클래스 위치 옆) | `src/engine/FileManager.java:190-196` 외 | `getProtectionDomain().getCodeSource()`의 부모 폴더에 쓴다 |

## screen-flow (화면 전환 상태도)

| 그림 요소 | 근거 (파일:줄) | 내용 |
|---|---|---|
| TitleScreen (1) | `src/engine/Core.java:105-112` | `case 1`에서 `new TitleScreen` |
| Play (1인) → GameScreen (2) | `src/screen/TitleScreen.java:80-87`, `src/engine/Core.java:114-125` | 메뉴가 2를 돌려주면 `case 2`에서 `new GameScreen` |
| Play (← →로 2인 선택) → TwoPlayerGameScreen (4) | `src/screen/TitleScreen.java:83-84`, `src/engine/Core.java:214-228` | `pnumSelectionCode == 1`이면 2 대신 4를 돌려준다 |
| GameScreen ↔ ReceiptScreen | `src/engine/Core.java:167-178` | 레벨 7 이하이고 목숨이 남았으면 `ReceiptScreen`을 보여 주고 다음 레벨로 간다 |
| 2인 GameScreen ↔ ReceiptScreen | `src/engine/Core.java:269-281` | 같은 구조, 두 플레이어 중 한 명이라도 목숨이 남으면 계속 |
| → ScoreScreen | `src/engine/Core.java:177-191`, `:279-294` | 루프가 끝나면 `new ScoreScreen` |
| ScoreScreen SPACE / ESC | `src/screen/ScoreScreen.java:151-168`, `src/engine/Core.java:295` | ESC는 1(타이틀), SPACE는 2(1인 다시). 2인에서는 2를 4로 바꾼다 |
| 일시정지 메뉴 → 타이틀 | `src/screen/GameScreen.java:271-274` | 확인 경고 뒤 `goToTitle = true`, `returnCode = 1` |
| HighScoreScreen / RecordScreen (3) | `src/engine/Core.java:198-210` | `scoreOption`이 0이면 최고 점수, 1이면 최근 기록 |
| 세 화면은 끝나면 타이틀로 | `src/screen/HighScoreScreen.java:35`, `src/screen/RecordScreen.java:31`, `src/screen/CollectionsScreen.java:40` | `returnCode = 1` |
| CollectionsScreen (5) | `src/engine/Core.java:302-306` | `case 5` |
| 종료 (0) | `src/engine/Core.java:313` | `while (returnCode != 0)` |

## game-loop (한 화면의 실행 순서)

| 그림 요소 | 근거 (파일:줄) | 내용 |
|---|---|---|
| Core.main → setScreen | `src/engine/Core.java:110` 등 | 화면을 만들 때마다 호출 |
| `initialize()` → `run()` | `src/engine/Frame.java:58-59` | |
| `update()` | `src/screen/Screen.java:94`, `:117-122` | 모든 엔티티의 `update()` |
| `initDrawing` → `draw()` → `completeDrawing` | `src/screen/Screen.java:96-98` | 백 버퍼에 그린 뒤 창으로 복사 |
| 레이어 0 → 1 → 2 순서 | `src/screen/Screen.java:128-135` | `findEntityByLayer(entity, 0..2)` |
| 남은 시간만큼 sleep | `src/screen/Screen.java:101-104` | `(1000 / fps) - 경과 시간` |
| `isRunning?` → returnCode 반환 | `src/screen/Screen.java:91`, 각 화면의 `run()` (예: `src/screen/GameScreen.java:227-233`) | |

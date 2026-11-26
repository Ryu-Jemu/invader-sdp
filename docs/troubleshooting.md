# 트러블슈팅과 교훈

과목 진행 중에 실제로 겪고 고친 문제를 포스트모템 형식(증상 → 원인 → 해결 → 검증 → 교훈)으로 정리했습니다. 커밋 링크는 이 저장소의 정리된 이력을 가리킵니다. 정리 과정에서 사라진 커밋은 설명으로 대신했습니다.

추정한 내용은 **(추정)**으로 표시했습니다.

## 1. 순간이동이 이동 거리로 계산됨

- **증상**: 더블탭으로 화면 끝까지 순간이동하면 누적 이동 거리가 한 번에 수백씩 뛰었습니다. HUD에는 거리에서 `689`를 빼는 임시 보정이 들어가 있었습니다.
- **원인**:
  - 이동 거리는 `GameScreen`이 프레임마다 직전 위치와의 거리를 더하는 방식이었습니다. 순간이동(`moveToEdgeLeft/Right`가 x를 0이나 화면 끝으로 바로 바꿈)도 한 프레임의 이동으로 계산됐습니다.
  - 직전 위치를 읽는 필드(Lombok `x`)와 실제 위치 필드(`positionX`)가 따로 있었습니다. 그래서 첫 프레임에 (0, 0)에서 시작 위치까지의 거리가 더해졌습니다. `689`는 이 첫 거리를 지우려던 값으로 보입니다 **(추정)**.
- **해결**:
  - 순간이동할 때 `activeDoubleTab` 플래그를 켜고, 거리 계산은 그 프레임에서 직전 위치만 새로 맞추고 거리를 더하지 않게 했습니다.
  - 위치를 쓰는 곳이 두 필드를 함께 갱신하게 하고, 임시 보정 `-689`를 지웠습니다.
- **검증**: `ShipTest`의 거리 계산 테스트(3-4-5, 5-12-13 직각삼각형)와 더블탭 조건 테스트. 순간이동 프레임을 건너뛰는 경로는 테스트가 없어 수동으로 확인했습니다.
- **교훈**: 위치의 출처는 하나로 두고, 순간이동은 이동이 아니라 별도의 사건으로 다룹니다. 원인을 모른 채 넣은 보정값은 다른 버그를 가립니다.
- **관련 커밋**: [`891f7db`](https://github.com/Ryu-Jemu/invader-sdp/commit/891f7db565ff4c7d1b79ea0445c55924f19770a4) 거리 계산 추가, [`500181d`](https://github.com/Ryu-Jemu/invader-sdp/commit/500181d4d1f3f9416ea5806f75b8645d725976ba) 더블탭 플래그 추가, [`0a1fc36`](https://github.com/Ryu-Jemu/invader-sdp/commit/0a1fc364791b739b78392fd6fd79bca41f96e4d2) 순간이동 프레임 건너뛰기, [`d4f8770`](https://github.com/Ryu-Jemu/invader-sdp/commit/d4f8770e8f9897cffe8682cf318e9e78fa04c3a9) 보정값 제거, [`a5ab0b0`](https://github.com/Ryu-Jemu/invader-sdp/commit/a5ab0b005b4a917ad73156b5c03521a3bf1e0b66) 거리 계산 테스트

## 2. 다른 방향키를 누른 채로도 더블탭이 동작함

- **증상**: 다른 방향키를 누르고 있는 상태에서도 순간이동이 일어났습니다.
- **원인**:
  - 더블탭 판정이 전역 싱글턴 `InputManager` 안에 있었고, ←·→ 키코드에 고정돼 있었습니다. 한 키를 떼고 누른 시간만 보고 다른 키 상태는 확인하지 않았습니다.
  - 메서드 이름도 뒤바뀌어 있어서 `moveToEdgeLeft`가 오른쪽 끝으로 보냈습니다.
- **해결**:
  - 먼저 방향키가 하나도 눌려 있지 않을 때만 더블탭을 판정하게 했습니다.
  - 이어서 팀원이 판정을 `InputManager`에서 각 `Ship`의 `update()`로 옮겼습니다. 이제 각 플레이어가 자기 이동 키로만 판정하고, 메서드 이름도 바로잡혔습니다.
- **검증**: 키 입력 순서를 재현하는 테스트는 없고, 직접 조작해 확인했습니다.
- **교훈**: 입력 제스처는 전역 입력 상태가 아니라 그 키를 쓰는 객체가 판정해야 합니다. 2인 모드처럼 키 배치가 다른 경우에도 그대로 동작합니다.
- **관련 커밋**: [`31b3b21`](https://github.com/Ryu-Jemu/invader-sdp/commit/31b3b213322ddfd32efa6dc7b664ef1a57732e4a) 다른 키 확인 추가, [`23f045f`](https://github.com/Ryu-Jemu/invader-sdp/commit/23f045f48daf5f73fd0001816c6ce8de6435b2b0) 판정을 Ship으로 이동

## 3. 업적을 통계 기반으로 바꾼 뒤 테스트 실패

- **증상**: `AchievementManagerTest.testCheckAchievementUnlock`가 실패했습니다.
- **원인**:
  - 업적 판정 `Achievement.checkValue`를 넘겨받은 값 대신 `Statistics` 싱글턴의 누적값으로 판정하도록 바꿨습니다(예: 격추 수는 `getTotalShipsDestroyed()`). 바뀐 판정 방식은 [ADR 0003](decisions/0003-achievements-on-statistics.md)에 있습니다.
  - 그런데 테스트는 여전히 `checkAchievement(KILLS, 15)`처럼 값을 넘기고 달성을 기대했습니다.
  - 결과가 저장 파일에서 읽은 전역 통계에 달려 있었습니다.
- **해결**: 테스트가 먼저 `Statistics.getInstance().updateStatistics(...)`로 격추 수를 15(달성)와 10(미달성)으로 넣은 뒤 판정하게 했습니다.
- **검증**: `./gradlew clean test`에서 통과합니다.
- **교훈**: 함수가 입력을 어디서 읽는지 바꾸면 테스트도 같은 변경에서 함께 고칩니다. 싱글턴처럼 숨은 입력이 있으면 테스트가 실행 환경에 따라 달라집니다.
- **관련 커밋**: [`5ee324f`](https://github.com/Ryu-Jemu/invader-sdp/commit/5ee324fc886f762301c015c37a1509ab1ce8cb26) 판정을 통계 기반으로 변경, [`d07ce89`](https://github.com/Ryu-Jemu/invader-sdp/commit/d07ce89aea9e9cbaf773ceabf7d4d68e9c51c26c) 테스트 수정

## 4. 업적이 완료될 때마다 22개씩 복제됨

- **증상**: 업적을 하나 달성할 때마다 업적 목록에 미완료 업적이 22개씩 늘어났습니다.
- **원인**:
  - `CollectionManager.getAchievementIndex`가 호출될 때마다 `new AchievementList()`를 만들었고, `AchievementList`는 인스턴스 필드로 업적 22개를 생성했습니다.
  - `Achievement` 생성자는 자기 자신을 전역 `AchievementManager`에 등록합니다. 그래서 "잠깐 비교용 객체를 만드는" 코드가 전역 상태를 바꾸고 있었습니다.
- **해결**: `AchievementList`의 업적을 `static final` 필드로 바꾸고, 호출하는 쪽은 정적 getter를 쓰게 했습니다.
- **검증**: 커밋 설명에 중복 현상이 기록돼 있습니다. 자동 테스트는 없습니다.
- **교훈**: 생성자에 전역 부작용이 있으면 임시 객체 생성이 곧 상태 변경이 됩니다. 등록은 생성자 밖에서 명시적으로 합니다.
- **관련 커밋**: [`6087231`](https://github.com/Ryu-Jemu/invader-sdp/commit/608723143efd7caea4e7141455a8004edbb97394) 정적 필드로 변경

## 5. 웨이브가 남아 있으면 플레이어가 죽어도 게임이 끝나지 않음

- **증상**: 웨이브가 여러 개인 레벨에서 앞 웨이브 중에 목숨을 모두 잃어도 레벨이 끝나지 않았습니다.
- **원인**:
  - 웨이브 기능을 넣을 때 레벨 종료 조건이 `(적 전멸 || 플레이어 사망) && 마지막 웨이브`로 묶였습니다.
  - 그래서 마지막 웨이브 전에는 죽어도 끝나지 않았습니다.
  - 2인 모드 화면에 같은 조건이 복사돼 있었습니다.
- **해결**:
  - 조건을 `clearRound`(마지막 웨이브에서 적 전멸)와 `shipDestroyed`(플레이어 사망)로 나눴습니다.
  - 2인 모드에서는 두 플레이어가 모두 죽었을 때를 확인하도록 따로 고쳤습니다.
- **검증**: 첫 웨이브에서 일부러 죽어 확인했습니다. 자동 테스트는 없습니다.
- **교훈**: 승리 조건과 패배 조건은 따로 씁니다. 복사해 둔 코드는 두 번 고쳐야 합니다. 이 버그는 약 두 달 동안 남아 있었습니다.
- **관련 커밋**: [`1614c9c`](https://github.com/Ryu-Jemu/invader-sdp/commit/1614c9c0cd3adfdcff4274e244fa2d3417815add) 웨이브 기능 추가(원인), [`86386e2`](https://github.com/Ryu-Jemu/invader-sdp/commit/86386e2caef36692f091e63217837650f43ebf3c) 1인 모드 수정, [`4c7d0d5`](https://github.com/Ryu-Jemu/invader-sdp/commit/4c7d0d5d39e5b396d741d250f1f9d3b8b44660ff) 2인 모드 수정

## 6. 소리 파이프라인: 패키징, 용량, 형식, CI

- **증상과 원인**:
  - 빌드한 JAR에서 소리가 나지 않았습니다. 코드가 작업 폴더 기준 경로(`new FileReader("res/sound")`, `new File("res/Sound.assets/ES")`)로 파일을 읽었기 때문입니다.
  - 원본 WAV 22개가 약 53MB였고, BGM 하나가 41MB였습니다.
- **해결**:
  - 파일 경로를 클래스패스 리소스(`getClassLoader().getResourceAsStream`)로 바꿔 JAR 안에서도 읽히게 했습니다.
  - WAV를 mp3로 바꿔 약 3.5MB로 줄였습니다(약 93% 감소). mp3를 읽으려고 `ffsampledsp` 의존성을 추가했습니다. 용량이 이유였다는 것은 파일 크기로 판단한 것입니다 **(추정)**.
  - 뒤이어 다음을 고쳤습니다.
    - 소리 목록의 확장자를 맞췄습니다.
    - `mark()`를 쓰려고 스트림을 `BufferedInputStream`으로 감쌌습니다.
    - GitHub Actions의 Ubuntu 러너에서 생기는 `IllegalArgumentException`을 처리했습니다. 오디오 장치가 없어서 생긴 것으로 보입니다 **(추정)**.
- **공개본의 변화**: mp3 원본은 재배포 조건을 확인할 수 없어 지웠습니다. 대신 44.1kHz 16-bit WAV를 코드로 생성해 디코더 의존성 없이 재생합니다([ADR 0002](decisions/0002-generated-assets.md)). 생성한 BGM은 짧은 루프라서 WAV로도 1MB를 넘지 않습니다.
- **검증**: 공개본에서는 `AssetSmokeTest`가 모든 소리를 추가 디코더 없이 여는지 확인합니다.
- **교훈**: 에셋 변경은 IDE뿐 아니라 패키징된 JAR과 화면·오디오 장치가 없는 CI에서도 확인합니다.
- **관련 커밋**: [`acf819b`](https://github.com/Ryu-Jemu/invader-sdp/commit/acf819b61eed1c76f424691540fec4e3c88a549c) 클래스패스 리소스로 변경, [`4d90463`](https://github.com/Ryu-Jemu/invader-sdp/commit/4d90463296c146d341a7d8314619149915585fb3) mp3 디코더 추가, (정리 과정에서 사라진 커밋: 에셋 파일만 바꾼 커밋) WAV를 mp3로 변환, [`993e5dc`](https://github.com/Ryu-Jemu/invader-sdp/commit/993e5dc7ec57d6eb40397c243ac57a6b4a6a9d08) CI 예외 처리

## 7. (공개 준비 중 발견) 테스트가 게임 저장 파일을 함께 읽음

- **증상**: 공개 정리 중 로컬에서 게임을 한 번 실행한 뒤 `./gradlew test`를 돌렸더니 업적 테스트 두 개가 실패했습니다. `./gradlew clean test`로는 통과했습니다.
- **원인**:
  - `FileManager`는 저장 파일을 컴파일된 클래스 위치의 상위 폴더에 씁니다. Gradle에서는 `build/classes/java/`입니다.
  - 게임을 실행하면 이 폴더에 `Statistic.properties`, `Collections.properties` 등이 생기고, 테스트가 같은 파일을 읽습니다.
  - 또 `Statistics`는 정적 초기화에서 100ms마다 파일을 다시 읽어 싱글턴에 덮어쓰는 스케줄러를 시작합니다. 그래서 테스트가 넣은 값이 덮어써질 수 있습니다.
  - 임의의 저장 파일로 재현해 보니 `CollectionManagerTest`는 매번, `AchievementTest`는 가끔 실패했습니다. 실제로 본 `IndexOutOfBoundsException`이 정확히 어느 줄에서 났는지는 재현하지 못했습니다 **(추정: `AchievementManager`의 목록 인덱스 접근)**.
- **해결(현재)**:
  - README와 CONTRIBUTING에 `./gradlew clean test`로 돌리라고 적었습니다.
  - CI는 항상 `clean`부터 시작합니다.
- **남은 일**: 저장 위치를 설정할 수 있게 하고, 테스트마다 임시 폴더와 새 싱글턴을 쓰게 해야 근본적으로 해결됩니다. 동작이 바뀌는 수정이라 공개본에는 넣지 않았습니다.
- **교훈**: 테스트는 게임과 가변 상태(파일, 싱글턴)를 공유하면 안 됩니다. 실행 순서나 이전 실행에 따라 결과가 바뀝니다.

## 8. (공개 준비 중 발견) 시작 직후 게임 BGM이 빠지는 경쟁 조건

- **증상**: 저장 파일이 없는 새 환경에서 게임을 시작했더니 로그에 `IndexOutOfBoundsException`이 찍혔습니다(`SoundManager.<init>`). 그 실행에서는 게임 화면의 BGM(`inGame_bgm`)이 등록되지 않았습니다. 같은 조건으로 앞서 세 번 실행했을 때는 나타나지 않아, 타이밍에 따라 생기는 문제였습니다.
- **원인**:
  - `Statistics`는 정적 초기화 때 100ms마다 업적을 확인하는 스케줄러 스레드를 시작합니다. 업적이 달성되면 `AchievementHud`가 효과음을 재생하려고 `SoundManager.getInstance()`를 부릅니다.
  - `getInstance()`는 동기화되지 않은 지연 초기화였습니다. 메인 스레드가 아직 생성자를 실행하는 동안 스케줄러 스레드도 생성자를 실행했습니다.
  - 생성자는 공유(`static`) 소리 표(`BGMs`, `BGMFiles`, `EffectSounds`, `ESFiles`)를 새로 만듭니다. 그래서 먼저 등록한 BGM이 사라지거나, 방금 넣은 항목을 읽다가 예외가 났습니다.
  - 정리 전 코드에도 같은 구조가 있었습니다. 공개본에서 바뀐 것은 파일 경로뿐입니다.
- **해결**: `getInstance()`를 `synchronized`로 바꿔 생성자가 한 번만 실행되게 했습니다.
- **검증**:
  - `SoundManagerConcurrencyTest`가 8개 스레드로 동시에 처음 호출해도 인스턴스가 하나이고 BGM 3개와 효과음 16개가 모두 등록되는지 5번 확인합니다.
  - 이 테스트는 수정 전 코드에서 3번 실행해 3번 모두 실패했고, 수정 후에는 5번 실행해 모두 통과했습니다.
- **교훈**: 지연 초기화 싱글턴은 다른 스레드(스케줄러, 사운드 재생 스레드)가 처음 부를 수 있으면 동기화해야 합니다. 생성자에서 정적 상태를 초기화하면 이런 경합이 데이터 손실로 이어집니다. 같은 지연 초기화 구조가 다른 매니저에도 있지만, 공개본에서는 실제로 문제가 확인된 `SoundManager`만 고쳤습니다.
- **관련 커밋**: [`389f724`](https://github.com/Ryu-Jemu/invader-sdp/commit/389f7240ff6519b8def3a6c62c2b5964967ab3c0) 동기화와 회귀 테스트

# 에셋 안내

## 지금 들어 있는 에셋

| 종류 | 위치 | 출처 | 조건 |
|---|---|---|---|
| 효과음 16종, BGM 3곡 | `res/audio/sfx`, `res/audio/bgm` | `tools/assetgen`이 코드로 합성 | 저장소와 같음(라이선스 없음, [NOTICE](../NOTICE)) |
| 레벨 배경 7장 | `res/backgrounds/level-1.png` ~ `level-7.png` | `tools/assetgen`이 코드로 생성 | 저장소와 같음 |
| 폰트 | `res/fonts/PressStart2P-Regular.ttf` | [google/fonts](https://github.com/google/fonts/tree/main/ofl/pressstart2p) (CodeMan38) | SIL OFL 1.1 ([OFL.txt](../res/fonts/OFL.txt)) |
| 스프라이트 | `res/graphics` | 원작의 0/1 비트맵과 과목 팀들이 추가한 비트맵 | 저장소와 같음 |

### 생성 방법

```bash
./gradlew generateAssets
```

- 생성기는 [`tools/assetgen/src/assetgen/AssetGen.java`](../tools/assetgen/src/assetgen/AssetGen.java) 하나입니다.
- 소리: 사각파·삼각파·노이즈에 엔벨로프를 입혀 44.1kHz 16-bit mono WAV로 씁니다. 게임의 `SoundManager`가 44.1kHz 16-bit로 변환해 재생하므로, 처음부터 그 형식으로 만들면 추가 디코더나 리샘플링이 필요 없습니다.
- BGM: 코드 진행 4마디를 아르페지오, 베이스, 하이햇으로 연주하는 짧은 루프입니다.
- 배경: 폭이 1890px(화면 630px의 세 배)입니다. 플레이어가 움직이는 방향으로 좌우로 흐를 수 있게 그렇게 했습니다.
- 결과는 고정 시드와 `StrictMath`, 픽셀 단위 계산만으로 만듭니다. 그래서 어느 플랫폼에서 다시 만들어도 바이트 단위로 같습니다. CI가 이를 확인합니다.

### 소리 별칭과 파일

코드는 별칭으로 소리를 부르고, `res/sound`가 별칭을 파일과 볼륨(dB)에 연결합니다.

| 별칭 | 파일 | 쓰이는 곳 |
|---|---|---|
| `mainMenu_bgm` | `bgm/main-menu.wav` | 타이틀 |
| `inGame_bgm` | `bgm/in-game.wav` | 게임 |
| `highScore_bgm` | `bgm/high-score.wav` | 점수 화면 |
| `menuSelect_es` | `sfx/menu-select.wav` | 메뉴 이동 |
| `start_button_ES` | `sfx/game-start.wav` | 게임 시작 |
| `My_Gun_Shot` | `sfx/player-shot.wav` | 플레이어 발사 |
| `Enemy_Gun_Shot_1_ES` | `sfx/enemy-shot.wav` | 적 발사 |
| `basic_enemy_die` | `sfx/enemy-hit.wav` | 일반 적 격추 |
| `enemy_explosion` | `sfx/enemy-explosion.wav` | 적 폭발, 폭탄탄 |
| `special_enemy_die` | `sfx/special-enemy-explosion.wav` | 보너스 적 격추 |
| `UFO_come_up` | `sfx/bonus-ship.wav` | 보너스 적 등장 |
| `obstacle_explosion` | `sfx/obstacle-explosion.wav` | 장애물 파괴 |
| `ally_airship_damage` | `sfx/player-hit.wav` | 플레이어 피격 |
| `ally_airship_destroy_explosion` | `sfx/player-explosion.wav` | 플레이어 격추(폭발) |
| `ally_airship_destroy_die` | `sfx/player-down.wav` | 플레이어 격추(추락) |
| `item_coin` | `sfx/coin.wav` | 코인 |
| `get_item` | `sfx/item-pickup.wav` | 아이템 획득 |
| `fever_time` | `sfx/fever-time.wav` | 피버 타임 시작 |
| `achievement` | `sfx/achievement.wav` | 업적 달성 |

## 공개본에서 뺀 에셋

과목 진행 중에는 아래 외부 에셋을 썼습니다. 각 사이트의 약관에서 이 저장소와 같은 형태(원본 파일을 그대로 공개 저장소에 두는 것)의 재배포가 허용되는지 확인할 수 없었습니다. 그래서 현재 트리와 커밋 이력에서 모두 지웠습니다. 출처 표기는 과목 당시 README에 적혀 있던 그대로입니다.

| 용도 | 제목 | 출처 사이트 | 당시 표기된 저작자 |
|---|---|---|---|
| 폰트 | Space Invaders Regular | fonts2u | kylemaoin (2010) |
| BGM | Pixelated Drive | Pixabay | Tim_Kulig |
| BGM | Retro Gaming Groove | Freesound | zagi2 |
| BGM | Retro Techno | Freesound | zagi2 |
| BGM | choatic arcade clash | Freesound(파일 이름으로 추정) | xcreenplay(파일 이름으로 추정) |
| 효과음 | Square Blip Non-Fade | Freesound | EtherAudio |
| 효과음 | Fast Collision | Freesound | qubodup |
| 효과음 | Blast | Mewpot | Mike Koenig |
| 효과음 | Hurt_C_08 | Freesound | cabled_mess |
| 효과음 | Explosion 4 8 Bit | Freesound | Mrthenoronha |
| 효과음 | 8-bit "failure" sound | Freesound | AceOfSpadesProduc100 |
| 효과음 | Retro, Laser Shot 02 | Freesound | MATRIXXX_ |
| 효과음 | Retro Gun Shot | Freesound | Jofae |
| 효과음 | Rocket Launch Game Futuristic Effect 4 | Storyblocks | 표기 없음 |
| 효과음 | Rocket Fly By | Freesound | 18hiltc |
| 효과음 | Laser blast x3 | Freesound | peridactyloptrix |
| 효과음 | coin recieved | Pixabay | RibhavAgrawal |
| 효과음 | 8bit medium explosion | ZapSplat | 표기 없음 |
| 효과음 | popchat (업적) | Freesound | olivertravian |
| 효과음 | 8bit music for game (피버 타임) | Pixabay | annoyedCactus |
| 효과음 | retro explode 2 | Pixabay | Driken5482 |
| 효과음 | coin collect retro 8-bit | Pixabay | Lesiakower |
| 배경 | 레벨 배경 7장 | 기록 없음 | 기록 없음 |

확인한 근거와 판단:

- **Pixabay**: 이용약관이 원본 그대로의 단독 배포를 금지합니다(2019-01-09 이전 게시물인 CC0 콘텐츠는 예외). [Pixabay Terms of Service](https://pixabay.com/service/terms/)
- **Freesound**: 소리마다 라이선스(CC0, CC BY, CC BY-NC 등)가 다릅니다. 파일별 라이선스 기록이 남아 있지 않아 하나씩 확인하지 못했습니다.
- **Storyblocks, ZapSplat, Mewpot**: 사이트 자체 라이선스로 제공되는데, 저장소 재배포가 허용되는지 확인하지 못했습니다.
- **폰트**: 라이선스 문서가 함께 있지 않았고, 이름에 제3자 상표가 들어 있습니다.
- **배경**: 출처 기록이 없습니다.

## 원래 에셋으로 직접 바꿔 보기

개인적으로 실행해 볼 때만 쓰고, 바꾼 파일은 다시 배포하지 마세요. 각 사이트의 약관을 직접 확인해야 합니다.

1. 원하는 파일을 받아 `res/audio/bgm`이나 `res/audio/sfx`에 넣습니다.
2. `res/sound`에서 해당 별칭의 파일 이름을 바꿉니다. 형식은 `종류;별칭;파일;볼륨dB`입니다.
3. 형식은 WAV(PCM)를 권장합니다. JDK는 mp3를 기본으로 읽지 못하므로, mp3를 쓰려면 Java Sound용 디코더 의존성을 추가해야 합니다. 과목 당시에는 `com.tagtraum:ffsampledsp-complete`를 썼습니다.
4. 배경은 폭 1890px, 높이 720px 이상의 이미지를 `res/backgrounds/level-<n>.png`로 넣습니다.
5. 폰트는 `res/fonts/`에 넣고 `FileManager.FONT_PATH`를 바꿉니다. 폰트가 없으면 Monospaced로 대체됩니다.
6. `./gradlew clean test`로 `AssetSmokeTest`가 통과하는지 확인합니다.

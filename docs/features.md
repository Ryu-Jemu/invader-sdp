# 기능 설명

과목에서 각 팀이 맡았던 영역별로, 공개본 코드에 실제로 남아 있는 동작을 정리했습니다. 괄호 안은 주로 볼 파일입니다.

## 기본 플레이 (원작)

- 화면 위의 적 편대가 좌우로 움직이며 내려오고, 플레이어는 아래에서 좌우로 움직이며 쏩니다(`entity/EnemyShipFormation.java`, `entity/Ship.java`).
- 7개 레벨이 있고, 레벨마다 편대 크기·이동 속도·사격 빈도가 다릅니다(`engine/Globals.java`의 `SETTINGS_LEVEL_1..7`).
- 가끔 화면 위를 지나가는 보너스 적이 나옵니다.

## 아이템 (Inventory 팀)

적을 쓰러뜨리면 확률에 따라 아이템이 떨어집니다. 확률은 `res/StatusConfig.properties`에 있습니다(`entity/Item.java`).

| 아이템 | 효과 |
|---|---|
| 폭탄(`ItemBomb`) | 다음 탄이 폭탄탄이 된다. 맞으면 반경 100px 안의 적 체력을 1씩 깎는다 |
| 관통(`ItemPierce`) | 탄이 뚫고 지나갈 수 있는 적 수와 탄 속도가 늘어난다 |
| 보호막(`ItemBarrier`) | 잠시 피해와 장애물 충돌을 막는다 |
| 하트(`ItemHeart`) | 체력이 최대(3)보다 적으면 1 회복한다 |
| 피버 타임(`ItemFeverTime`) | 5초 동안 적 격추 점수가 두 배가 된다 |
| 속도 증가·감소(`ItemSpeedUp`, `ItemSpeedSlow`) | 잠시 적 편대의 이동 속도가 빨라지거나 느려진다 |
| 코인(`ItemCoin`) | 코인을 얻는다 |

## 플레이어·적 다양화 (Enemy 팀)

- 체력이 2 이상인 적이 편대에 섞여 나옵니다(`entity/EnemyShipFormation.java`).
- 빨간색으로 깜빡이는 폭발형 적(`ExplosiveEnemyShip1·2`)은 점수가 50점으로 높습니다.
- 상점 업그레이드로 플레이어의 이동 속도, 탄 수, 공격 속도가 오릅니다(`entity/Ship.java`, `engine/ShipUpgradeManager.java`).
- 보스 스프라이트는 있지만 보스 스테이지는 구현되지 않았습니다.

## 메인 메뉴 (Starter 팀)

- 메뉴 항목: Play(← →로 1인·2인 선택), High scores(← →로 최고 점수·최근 기록 선택), Merchant, Collections, exit(`screen/TitleScreen.java`, `engine/DrawManager.java`의 `drawMenu`)
- 메뉴 위쪽에 보유한 코인과 젬을 보여 줍니다.

## 2인 모드 (whatever 팀)

- 같은 키보드로 두 명이 함께 합니다. 1P는 ← →와 Enter, 2P는 A D와 Space를 씁니다(`screen/TwoPlayerGameScreen.java`).
- 두 플레이어 중 한 명이라도 목숨이 남아 있으면 게임이 계속됩니다.

## 게임 HUD (Nice HUD 팀)

체력(하트), 점수, 코인·젬, 레벨, 플레이 시간, 이동 거리, 순간이동 쿨다운을 그립니다(`engine/DrawManager.java`, `engine/DrawManagerImpl.java`).

## 효과음·BGM (Sound Operator 팀)

- `res/sound` 목록에 별칭, 파일, 볼륨(dB)을 적고 코드에서는 별칭으로 부릅니다(`engine/SoundManager.java`). 예: `SoundManager.playES("get_item")`
- BGM은 메뉴, 게임, 점수 화면용 3곡입니다. 효과음은 16종입니다.
- 공개본의 소리는 모두 `tools/assetgen`이 생성한 것입니다([assets.md](assets.md)).

## 기록·업적 (Clove 팀)

- **최고 점수와 최근 기록**: 점수를 정렬해 저장하고, 최근 플레이 기록도 따로 남깁니다(`engine/FileManager.java`, `screen/HighScoreScreen.java`, `screen/RecordScreen.java`).
- **누적 통계**: 최고 레벨, 쏜 탄 수, 격추 수, 연속 격추, 플레이 횟수, 달성 업적 수, 총 플레이 시간, 명중률, 이동 거리를 저장합니다(`engine/Statistics.java`).
- **업적 22종**: 목숨, 격추 수, 플레이 횟수, 연속 격추, 명중률, 점수, 이동 거리, 최종 스테이지 클리어를 조건으로 하고, 나머지를 모두 달성하면 받는 업적이 있습니다. 달성하면 화면에 알림을 띄우고 젬을 줍니다(`engine/Achievement/`).
- **컬렉션**: 모은 아이템, 달성한 업적, 쓰러뜨린 적 종류를 보여 줍니다(`screen/CollectionsScreen.java`, `engine/CollectionManager.java`).
- **이동 거리와 순간이동**: 플레이어가 움직인 거리를 누적합니다. ← 또는 →를 빠르게 두 번 누르면 그 방향의 화면 끝으로 순간이동하고, 쿨다운은 3.5초입니다(`entity/Ship.java`).

## 재화·상점 (CtrlS 팀)

- 라운드 성적(점수, 코인 아이템)에 따라 코인을, 업적 달성으로 젬을 얻습니다(`engine/RoundState.java`, `engine/CurrencyManager.java`).
- 레벨이 끝나면 정산 화면에 라운드 코인과 보너스를 보여 줍니다(`screen/ReceiptScreen.java`, `engine/RoundState.java`).
  - 레벨 보너스: 기본 코인의 10% × 레벨
  - 명중률 보너스: 70%를 넘으면 10%, 80%를 넘으면 20%, 90%를 넘으면 30%
  - 시간 보너스: 50초 이내 +50, 80초 이내 +30, 100초 이내 +10
  - 게임 오버로 끝난 라운드에는 보너스가 없고, 상점의 코인 획득량 업그레이드가 전체에 곱해진다
- 타이틀의 Merchant에서 코인으로 업그레이드를 삽니다. 항목은 탄 수(bullet count), 이동 속도(ship speed), 공격 속도(attack speed), 코인 획득량(coin gain)이고, 가격과 증가량은 `res/StatusConfig.properties`에 있습니다.

## 레벨 디자인 (International 팀)

- 레벨마다 적 웨이브 수가 다르고, 화면에 웨이브 수를 표시합니다(`engine/GameSettings.java`).
- 위에서 떨어지는 장애물을 피하거나 쏘아 부숩니다. 보호막이 켜져 있으면 장애물과 부딪혀도 피해가 없습니다(`entity/Obstacle.java`).
- 배경이 레벨마다 바뀌고, 플레이어가 움직이는 방향으로 천천히 흐릅니다(`engine/Background.java`).

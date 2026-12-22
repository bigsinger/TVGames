# TV Games 电视游戏厅

在 Android 电视、盒子和横屏手机上离线游玩。只装 [TVGames 合集 APK](release/) 就能玩全部 29 款游戏。也可以按[游戏索引](docs/游戏索引.md)中的代号找到独立版。

![大厅中的坦克大战、俄罗斯方块和扫雷](docs/images/lobby49.jpg)

**左右选择，上下翻页，短按 OK 进入，长按 OK 看总览。** 手机点右上角「总览」可从一屏中选游戏。对局时在左下摇杆区按住并滑动，落指处就是原点，松手回中，右手点 OK 执行当前动作。存档按应用隔离，合集和独立版可以同时安装。详见[使用帮助](docs/使用帮助.md)。

**只想在桌面保留一个图标**　只安装文件名以 `TVGames-release-` 开头的合集。开发机可用 `.\tools\install-hub.ps1` 覆盖安装到雷电。独立版需要单独图标和数据空间。

**[手柄和本地双人](docs/使用帮助.md#手柄和本地双人)**　十字键或左摇杆选方向，A 确认，B 返回。两人可在[坦克大战](games/TVTank/使用帮助.md)选择「双人攻坚」，在[俄罗斯方块](games/TVTetris/使用帮助.md)选择「双人比分赛」，或在[极光乒乓](games/TVPong/使用帮助.md)选择「双人对打」。进入后两人依次按 A 加入。

## 从这里开始

| 想玩 | 游戏与操作 |
| --- | --- |
| 动作与射击 | [裂隙突击](games/TVRift/使用帮助.md) 自动跑射、解救人质、载具突击和八区机甲战，[飞机大战](games/TVPlane/使用帮助.md) 自动连射、[打砖块](games/TVBrick/使用帮助.md) 五类砖阵、[星轨弹珠](games/TVMarble/使用帮助.md) 长按寻找同色珠 |
| 休闲 | [倒瓶子](games/TVBottle/使用帮助.md) 分色装瓶、[2048](games/TVMerge/使用帮助.md) 选中单块、逐格合并、[连连看](games/TVLink/使用帮助.md) 两折配对、[消消乐](games/TVGem/使用帮助.md) 交换连锁 |
| 益智 | [推箱子](games/TVSokoban/使用帮助.md) 36 张新地图、[贪吃蛇](games/TVSnake/使用帮助.md) 五种规则、[数独](games/TVSudoku/使用帮助.md) 24 题 |
| 剧情与探索 | [魔塔 · 守灯人](games/TVTower/使用帮助.md) 十二层剧情、[弹弓拆堡](games/TVSling/使用帮助.md) 三种弹药 |
| 棋类 | [棋局雅集](games/TVBoard/使用帮助.md) 七个棋种、五档人机难度 |
| 原有游戏 | [坦克大战](games/TVTank/使用帮助.md) 支持电脑僚车与双巨车战役。[俄罗斯方块](games/TVTetris/使用帮助.md)有马拉松、练习、星标和双人赛。[扫雷](games/TVMinesweeper/使用帮助.md)有五种新玩法。两者都保留「原版与记录」 |

| 双巨车 | 协同破阵 | 魔塔工坊 |
| --- | --- | --- |
| ![绕过巨车装甲](docs/images/twins49.jpg) | ![电脑僚车拆塔](docs/images/team49.jpg) | ![兑换装备](docs/images/tower49.jpg) |

[全部游戏与模式](docs/游戏索引.md) · [雷电全模式试玩与修正](docs/雷电全模式试玩.md) · [横屏触控实测](docs/横屏触控实测.md) · [正式合集逐模式试玩](docs/合集实测.md) · [上版验证记录](docs/新版验证.md)

## 开发与发布

每款游戏在 `games/<ID>/game` 维护一份 Java 源码，独立应用与合集共用。每次发布子游戏都会更新合集，运行时不需要二次安装。使用 JDK 17 和 Android SDK 35，从根目录打开工程。发布扫雷独立版需保留外部签名配置。

```powershell
# 发布飞机大战及合集
.\tools\publish.ps1 TVPlane

# 发布所有独立版及一份合集
.\tools\publish.ps1 all

# 用已编译的 Release 类做输入和存档压力测试
.\tools\check-arcade.ps1
```

[文档索引](docs/README.md) · [接入与发布](docs/接入与发布.md) · [36 项候选与对应游戏](docs/电视游戏候选清单.md) · [设计手册](docs/设计手册.md)

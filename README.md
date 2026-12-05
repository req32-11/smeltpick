# Smelting Pick（熔炼附魔）

给稿子加一个 **熔炼（Auto Smelting）** 附魔：挖矿时，方块掉落的物品会直接替换成它的熔炉烧制产物。
只对有熔炉配方的物品生效，没有配方的方块保持原样。

## 效果

| 挖到的东西 | 正常掉落 | 带熔炼附魔后 |
|---|---|---|
| 铁矿 / 深层铁矿 | 粗铁 | 铁锭 |
| 金矿 / 深层金矿 | 粗金 | 金锭 |
| 铜矿 | 粗铜 | 铜锭 |
| 鹅卵石 | 鹅卵石 | 石头 |
| 沙子 | 沙子 | 玻璃（若高炉支持该配方） |
| 黏土块 | 黏土球 | 红砖 |
| 石头 | 石头 | **不变**（在 no_smelt 黑名单里） |
| 圆石以外的普通方块 | 原样 | 原样（没有熔炉配方） |

## 按哪套配方

## 按哪套配方

由设置界面里的开关决定：

- **熔炉模式（默认）**：查 `Smelting` 配方，范围最大（原木→木炭、仙人掌→染料也会生效）
- **高炉模式**：先查 `Blasting` 配方，只有矿物/金属/石类；没有高炉配方的物品，
  只有在 `smeltpick:furnace_fallback` 标签里（默认 `minecraft:ancient_debris`）才回退到熔炉

想给高炉模式补一个"只能熔炉烧"的物品，往
`data/smeltpick/tags/item/furnace_fallback.json` 里加它的 id 即可。

## 设置界面

按 **G** 打开（可在 选项 → 控制 → 按键绑定 里改键），界面里有配方模式开关、保存、重置、完成。

- **配方模式开关**：在熔炉（Smelting）和高炉（Blasting）之间切换，点一下切一次
- **保存**：写入 `config/smeltpick.json`
- **重置**：丢弃当前设置，用内置默认值重新生成配置文件
- **完成**：关闭界面（关之前也会自动存一次）

配置文件：

```json
{
  "useBlastFurnace": false
}
```

`false` = 熔炉模式（默认），`true` = 高炉模式。

单人游戏里改完立刻生效；专用服务器上客户端改的是本地文件，服务器需要自己那份配置。

## 规则细节

- 必须用**主手**拿镐子，且上面有该附魔
- 有**精准采集**时不生效（精准采集优先，保留原矿）
- 创造模式不掉落，所以自然不触发
- `minecraft:stone`、`minecraft:smooth_stone` 默认在黑名单，可在 `data/smeltpick/tags/block/no_smelt.json` 里增删
- 熔炉模式（默认）范围大：原木会变木炭、仙人掌会变染料，不想烧的往 `no_smelt` 标签里加方块
- 高炉模式更精准：只烧矿物/金属/石类，远古残骸靠 `furnace_fallback` 标签走熔炉兜底

## 创造栏与附魔台

- **创造模式「材料」页**里有一本带「熔炼」附魔的**附魔书**，直接拿
- **附魔台**可以刷出这个附魔：镐放上去能附，书放上去也能附（`supported_items` 里已含
  `#minecraft:pickaxes` 和 `minecraft:book`），并已加入 `in_enchanting_table` 与 `non_treasure`
- 附魔台权重 4、成本 base 18 / 封顶 52，大约十几到三十级就有机会出

## 怎么获得

- 附魔台可以刷出（已加入 `in_enchanting_table` 与 `non_treasure`）
- 直接给：`/enchant @s smeltpick:auto_smelt`
- 书+铁砧也行

## 构建

推到 GitHub 仓库后，`Actions` 会自动跑（`.github/workflows/build.yml`），
在 Artifacts 里下载 `smeltpick-jar` 即可，不需要在本机编译。

也可以手动：`./gradlew build`，产物在 `build/libs/smeltpick-1.0.0.jar`。

## 版本

- Minecraft `26.1.2`
- NeoForge `26.1.2.21-beta`
- 需要 Java 25（gradle toolchain 已配置）

## 结构

```
src/main/java/com/req32/smeltpick/
  SmeltPick.java              主类，注册事件
  SmeltPickEnchantments.java  附魔的 ResourceKey
  SmeltPickTags.java          no_smelt 标签
  event/SmeltDropHandler.java 掉落替换逻辑
src/main/resources/
  data/smeltpick/enchantment/auto_smelt.json      附魔定义
  data/smeltpick/tags/block/no_smelt.json         不熔炼黑名单
  data/minecraft/tags/enchantment/*.json          附魔台/非宝藏标签
```

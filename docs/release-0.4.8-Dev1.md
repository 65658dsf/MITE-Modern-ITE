# MITE: Modern ITE 0.4.8-Dev1

December 22, 2026. Developed by NingMeng123.

## Changes since 0.4.7

### Witch summons

- Wandering Witches and Witch Lords can summon **up to 4 bats, spiders or cave spiders in total per wave**. A successful wave starts a **7.5-second cooldown** (150 ticks at 20 TPS), even if only some of the creatures fit.
- Each witch can have up to **8 living minions** at a time. There is no lifetime cap on bats and spiders. When a minion dies, the witch can fill the vacancy once the cooldown ends and the summoning conditions are met.
- A Wandering Witch shares one cooldown between calling bats in retaliation and calling them while escaping at close range. She can still throw a potion while the summons are on cooldown.
- A Witch Lord can still call up to two Wandering Witches under the existing nearby-witch limit. This ability runs independently of the bat and spider cooldown. Ordinary witches keep their wolf summons.
- Saving and reloading preserves the remaining cooldown. Old cumulative counts are ignored, and a saved cooldown longer than 150 ticks is reduced to 150.

### Equipment upgrades

- Upgrading an item's material at a smithing table **preserves its quality without changing the upgrade time**. For the same recipe, table tier, player level and the Clumsiness curse still affect the duration. JEI now explains these factors.
- Upgraded equipment keeps its enchantments, progression and proportional wear. Crafting equipment at a regular workbench still uses the chosen quality to calculate crafting time.

### Trading with the updated core mod

- ITE enchanted book offers that split an emerald-only price across both slots now show the combined price in the left slot when it fits. For example, 32 + 8 becomes 40 emeralds. Selecting the offer gathers payment from multiple stacks. The inventory limit stays at 32 emeralds per stack.

Build file `MITE-Modern-ITE-0.4.8-Dev1.jar`.

Requires MITE: Modern 0.4.8-Dev1 or newer, Minecraft 1.21.1, Java 21 and NeoForge 21.1.259 or newer within the 21.1 series. Install both mods on the client and server for multiplayer.

## 中文更新日志

本日志涵盖从 0.4.7 正式版到 0.4.8-Dev1 的改动。

### 女巫召唤

- 流浪女巫和女巫领主召唤蝙蝠、蜘蛛与洞穴蜘蛛时，**每轮合计最多 4 只**。成功召唤后冷却 **7.5 秒**（20 TPS 下为 150 tick）。即使这一轮只召出部分随从，也会进入冷却。
- 每名女巫同时最多拥有 **8 只存活随从**。蝙蝠和蜘蛛没有累计召唤上限。随从死亡后，女巫可以在冷却结束且满足召唤条件时补足空位。
- 流浪女巫受击反击和近身逃跑时召唤蝙蝠共用同一段冷却。召唤冷却期间仍可投掷药水。
- 女巫领主仍可召唤最多 2 名流浪女巫，并沿用附近女巫数量限制。这项能力独立于蝙蝠和蜘蛛的召唤冷却。普通女巫召狼的规则不变。
- 存档和读档会保留剩余冷却。旧存档中的累计次数失效，剩余冷却超过 150 tick 时会缩短至 150 tick。

### 锻造台升级

- 使用锻造台升级装备材质时，**成品保留原装备品质，品质不再影响升级耗时**。同一配方的耗时仍受锻造台等级、玩家等级和笨拙诅咒影响。JEI 已同步更新耗时说明。
- 升级后仍保留附魔、成长数据和磨损比例。在普通工作台制作装备时，耗时仍按所选品质计算。

### 配套本体的交易调整

- ITE 中只收绿宝石的附魔书交易，若原价分在两格且合计能放进一格，现在会在左格显示总价。例如，原来的 32 颗加 8 颗会合并显示为 40 颗。点选报价可跨组凑齐，背包中每组绿宝石的上限仍为 32 颗。

构建文件为 `MITE-Modern-ITE-0.4.8-Dev1.jar`。

需要 MITE: Modern 0.4.8-Dev1 或更新版本、Minecraft 1.21.1、Java 21 和 NeoForge 21.1.259 或更新的 21.1 系列版本。多人游戏的客户端与服务端均须安装本体和扩展。

开发者 NingMeng123。

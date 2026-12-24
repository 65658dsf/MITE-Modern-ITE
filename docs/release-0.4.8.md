# MITE: Modern ITE 0.4.8

December 24, 2026. Developed by NingMeng123.

## Changes since 0.4.7

### Repeated attacks from the same mob

- The first hit deals its base damage. Each previous attack by that mob against the same player adds 1 point, up to **1.5 times the current hit's base damage before defense**. A 5-point attack progresses through **5 → 6 → 7 → 7.5 → 7.5**. Switching attacks recalculates the cap using the new attack's base damage.
- Each mob and player pair has its own counter. Melee hits, arrows, explosions, Thorns and magic attributed to the same mob share it. This includes a Dragon Zombie's breath, whose base damage still does not scale with the day count. Ender Dragons, slimes and damage without a mob source are exempt.
- An attack counts once it passes immunity and cancellation checks, even if a shield, invulnerability frames or absorption hearts prevent health loss.
- The bonus and base damage form a single hit. Armor, toughness, blocking, enchantments, Resistance, absorption and invulnerability frames follow the usual MITE: Modern rules. For example, a 12-point hit with a 1-point bonus is resolved as a single 13-point hit. Lightning Skeleton arrows keep their fixed damage.

### Witch summons

- Wandering Witches and Witch Lords can summon **up to 4 bats, spiders or cave spiders in total per wave**. A successful wave starts a **7.5-second cooldown** (150 ticks at 20 TPS), even if only some of the creatures fit.
- Each witch can have up to **8 living minions** at a time. There is no lifetime cap on bats and spiders. When a minion dies, the witch can fill the vacancy once the cooldown ends and the summoning conditions are met.
- A Wandering Witch shares one cooldown between calling bats in retaliation and calling them while escaping at close range. She can still throw a potion while the summons are on cooldown.
- A Witch Lord can still call up to two Wandering Witches under the existing nearby-witch limit. This ability runs independently of the bat and spider cooldown. Ordinary witches keep their wolf summons.
- Saving and reloading preserves the remaining cooldown. Old cumulative counts are ignored, and a saved cooldown longer than 150 ticks is reduced to 150.

### Equipment upgrades and workbench tiers

- Every equipment upgrade on a **vibranium smithing table takes 25 ticks (1.25 seconds at 20 TPS)**, even when the target material is below vibranium. JEI shows the fixed duration. Other smithing tables still use recipe difficulty, table tier, player level and the Clumsiness curse to calculate the time.
- Upgrades keep the item's quality, enchantments, progression and proportional wear. Quality no longer changes the upgrade time. Crafting equipment at a regular workbench still uses the chosen quality to calculate crafting time.
- You can craft an iron, mithril, adamantium or vibranium **forging table** at a workbench of its tier or higher. For example, a mithril forging table can be made on mithril, adamantium and vibranium workbenches. JEI lists all eligible workbenches. The integration now uses the core mod's workbench list and retains Phantom Blade recipes.

### Trading with the updated core mod

- ITE enchanted book offers that split an emerald-only price across both slots now show the combined price in the left slot when it fits. For example, 32 + 8 becomes 40 emeralds. Selecting the offer gathers payment from multiple stacks. The inventory limit stays at 32 emeralds per stack.

### Existing saves and configuration

- Existing counters and settings carry over. New defaults for starting progress, progress cap and days per progress point are 1, 4 and 24. Progress controls whether the rule is active. The bonus stays at 1 point per previous attack even with an older starting value of 0.5.
- To disable the bonus and pause counting, set `stepped_mob_damage_progress_max` to `0` under `[GameMechanics]` in `config/modern_ite-common.toml`. English and Chinese tooltips now explain the settings.

Build file `MITE-Modern-ITE-0.4.8.jar`.

Requires MITE: Modern 0.4.8 or newer, Minecraft 1.21.1, Java 21 and NeoForge 21.1.259 or newer within the 21.1 series. Install both mods on the client and server for multiplayer.

## 中文更新日志

本日志涵盖从 0.4.7 正式版到 0.4.8 正式版的改动。

### 怪物渐进伤害

- 同一只怪物攻击同一名玩家时，首击按原伤害计算，之后每次多 1 点，**防御前的总伤害最高为本次原伤害的 1.5 倍**。例如，原伤害为 5 点时，前五次依次为 **5 → 6 → 7 → 7.5 → 7.5** 点。切换武器或攻击方式后，按本次原伤害重新计算上限。
- 每只怪物对每名玩家分别计数。同一怪物的近战、箭矢、爆炸、荆棘反伤和有明确来源的魔法共用计数。龙头僵尸的龙息也计入施放者的攻击次数，基础伤害仍不随世界天数增长。末影龙、史莱姆族和没有怪物来源的伤害不参与。
- 攻击通过免疫和取消检查后就会计数。即使盾牌、无敌帧或吸收生命挡下了这次伤害，下一击仍会算上这次攻击。
- 渐进加成与原伤害合并为一次攻击。格挡、护甲、盔甲韧性、附魔、抗性、吸收生命和无敌帧均沿用现代版规则。例如，12 点普通攻击叠加 1 点后，按一次 13 点普通攻击结算。闪电骷髅的箭保留原有的固定伤害。

### 女巫召唤

- 流浪女巫和女巫领主召唤蝙蝠、蜘蛛与洞穴蜘蛛时，**每轮合计最多 4 只**。成功召唤后冷却 **7.5 秒**（20 TPS 下为 150 tick）。即使这一轮只召出部分随从，也会进入冷却。
- 每名女巫同时最多拥有 **8 只存活随从**。蝙蝠和蜘蛛没有累计召唤上限。随从死亡后，女巫可以在冷却结束且满足召唤条件时补足空位。
- 流浪女巫受击反击和近身逃跑时召唤蝙蝠共用同一段冷却。召唤冷却期间仍可投掷药水。
- 女巫领主仍可召唤最多 2 名流浪女巫，并沿用附近女巫数量限制。这项能力独立于蝙蝠和蜘蛛的召唤冷却。普通女巫召狼的规则不变。
- 存档和读档会保留剩余冷却。旧存档中的累计次数失效，剩余冷却超过 150 tick 时会缩短至 150 tick。

### 装备升级与工作台等级

- 使用**振金锻造台**升级装备，每次固定耗时 **25 tick（20 TPS 下为 1.25 秒）**，即使目标材质低于振金也一样。JEI 已同步显示固定耗时。其他锻造台仍按配方难度、锻造台等级、玩家等级和笨拙诅咒计算耗时。
- 升级后保留原装备的品质、附魔、成长数据和磨损比例。品质不再影响升级耗时。在普通工作台制作装备时，耗时仍按所选品质计算。
- 铁、秘银、艾德曼和振金**强化锻造台**均可在同级或更高阶的工作台上制作。例如，秘银强化锻造台可在秘银、艾德曼或振金工作台上制作。JEI 沿用本体的工作台列表，显示所有符合等级要求的工作台，并保留幻灵刃配方。

### 配套本体的交易调整

- ITE 中只收绿宝石的附魔书交易，若原价分在两格且合计能放进一格，现在会在左格显示总价。例如，原来的 32 颗加 8 颗会合并显示为 40 颗。点选报价可跨组凑齐，背包中每组绿宝石的上限仍为 32 颗。

### 旧存档与配置

- 旧存档中的攻击次数和已有配置继续生效。新配置的基础进度、进度上限和每点进度所需天数分别为 1、4 和 24。进度只决定是否启用渐进。即使旧配置的基础进度仍为 0.5，每次也按 1 点累计。
- 如需关闭怪物渐进并暂停计数，可在 `config/modern_ite-common.toml` 的 `[GameMechanics]` 下将 `stepped_mob_damage_progress_max` 设为 `0`。中英文配置提示已同步更新。

构建文件为 `MITE-Modern-ITE-0.4.8.jar`。

需要 MITE: Modern 0.4.8 或更新版本、Minecraft 1.21.1、Java 21 和 NeoForge 21.1.259 或更新的 21.1 系列版本。多人游戏的客户端与服务端均须安装本体和扩展。

开发者 NingMeng123。

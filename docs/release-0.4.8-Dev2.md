# MITE: Modern ITE 0.4.8-Dev2

December 23, 2026. Developed by NingMeng123.

## Changes since 0.4.8-Dev1

### Vibranium smithing tables

- Every equipment upgrade on a **vibranium smithing table takes 25 ticks (1.25 seconds at 20 TPS)**, even when upgrading to a lower-tier material. Recipe difficulty, player level and the Clumsiness curse cannot change this time. JEI shows the fixed duration.
- Other smithing tables retain their existing timing rules. All tiers still preserve the item's quality, enchantments, progression and proportional wear.

### Repeated attacks from the same mob

- The first hit deals its base damage. Each previous attack by that mob against the same player adds 1 point, up to **1.5 times the current hit's base damage before defense**. A 5-point attack progresses through **5 → 6 → 7 → 7.5 → 7.5**. Switching attacks recalculates the cap using the new attack's base damage.
- Each mob and player pair has its own counter. Melee hits, arrows, explosions, Thorns and magic attributed to the same mob share it. This includes a Dragon Zombie's breath, whose base damage still does not scale with the day count. Ender Dragons, slimes and damage without a mob source are exempt.
- An attack counts once it passes immunity and cancellation checks, even if a shield, invulnerability frames or absorption hearts prevent health loss.
- The bonus and base damage form a single hit. Armor, toughness, blocking, enchantments, Resistance, absorption and invulnerability frames follow the usual MITE: Modern rules. Lightning Skeleton arrows keep their fixed damage.

### Existing saves and configuration

- Existing counters and settings carry over. New defaults for starting progress, progress cap and days per progress point are 1, 4 and 24. Progress controls whether the rule is active. The bonus stays at 1 point per previous attack even with an older starting value of 0.5.
- To disable the bonus and pause counting, set `stepped_mob_damage_progress_max` to `0` under `[GameMechanics]` in `config/modern_ite-common.toml`. English and Chinese tooltips now explain the settings.

Build file `MITE-Modern-ITE-0.4.8-Dev2.jar`.

Requires MITE: Modern 0.4.8-Dev2 or newer, Minecraft 1.21.1, Java 21 and NeoForge 21.1.259 or newer within the 21.1 series. Install both mods on the client and server for multiplayer.

## 中文更新日志

本日志涵盖从 0.4.8-Dev1 到 0.4.8-Dev2 的改动。

### 振金锻造台

- 在**振金锻造台**上升级装备，每次固定耗时 **25 tick（20 TPS 下为 1.25 秒）**。即使目标材质低于振金，耗时也相同。配方难度、玩家等级和笨拙诅咒均不会改变这一时长，JEI 已同步显示固定耗时。
- 其他锻造台沿用原有耗时规则。各级锻造台升级后仍保留装备品质、附魔、成长数据和磨损比例。

### 怪物渐进伤害

- 同一只怪物攻击同一名玩家时，首击按原伤害计算，之后每次多 1 点，**防御前的总伤害最高为本次原伤害的 1.5 倍**。例如，原伤害为 5 点时，前五次依次为 **5 → 6 → 7 → 7.5 → 7.5** 点。切换武器或攻击方式后，按本次原伤害重新计算上限。
- 每只怪物对每名玩家分别计数。同一怪物的近战、箭矢、爆炸、荆棘反伤和有明确来源的魔法共用计数。龙头僵尸的龙息也计入施放者的攻击次数，基础伤害仍不随世界天数增长。末影龙、史莱姆族和没有怪物来源的伤害不参与。
- 攻击通过免疫和取消检查后就会计数。即使盾牌、无敌帧或吸收生命挡下了这次伤害，下一击仍会算上这次攻击。
- 渐进加成与原伤害合并为一次攻击。格挡、护甲、盔甲韧性、附魔、抗性、吸收生命和无敌帧均沿用现代版规则。闪电骷髅的箭保留原有的固定伤害。

### 旧存档与配置

- 旧存档中的攻击次数和已有配置继续生效。新配置的基础进度、进度上限和每点进度所需天数分别为 1、4 和 24。进度只决定是否启用渐进。即使旧配置的基础进度仍为 0.5，每次也按 1 点累计。
- 如需关闭怪物渐进并暂停计数，可在 `config/modern_ite-common.toml` 的 `[GameMechanics]` 下将 `stepped_mob_damage_progress_max` 设为 `0`。中英文配置提示已同步更新。

构建文件为 `MITE-Modern-ITE-0.4.8-Dev2.jar`。

需要 MITE: Modern 0.4.8-Dev2 或更新版本、Minecraft 1.21.1、Java 21 和 NeoForge 21.1.259 或更新的 21.1 系列版本。多人游戏的客户端与服务端均须安装本体和扩展。

开发者 NingMeng123。

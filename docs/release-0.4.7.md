# MITE: Modern ITE 0.4.7

December 20, 2026. Developed by NingMeng123.

## Changes since 0.4.6

Update the core mod to **MITE: Modern 0.4.7 or newer** on both the client and server before using this release.

### Four new flint and steel variants

- Ancient Metal, Mithril, Adamantium and Vibranium flint and steel have **32, 128, 512 and 1,024 durability** respectively. The iron version retains 16. Each new icon keeps the original flint and recolors the metal.
- Pick up a matching metal nugget to unlock the recipe. At a workbench of that tier or higher, place the nugget at the top left and one whole piece of flint at the bottom right of a 2×2 area. The mirrored recipe works too. JEI shows the recipes.
- A successful ignition normally uses one durability in Survival. Using the tool on a dry campfire lights it and fills all three fuel points. A waterlogged campfire or an already lit, fully fueled one costs no durability. The tools also work with TNT, candles, candle cakes, creepers and dispensers.

### Yellow Hearts and item recovery

- With mob loot enabled, a Dragon Zombie drops exactly **one Yellow Heart** and an Exchanger drops exactly **one Ender Pearl** regardless of who lands the final blow. The Exchanger's held pearl no longer drops a second time. Loot previews show the new drops.
- Right-click a Yellow Heart for three temporary absorption hearts (6 damage points) lasting up to two minutes. They coexist with golden apple absorption. Using another while the effect lasts grants no extra hearts and leaves the item in your inventory.
- Only players and their projectiles can damage the Mimic Zombie carrying your death inventory. It survives the five-minute idle cleanup even without a custom name and after reloading. Killing it with a melee attack or arrow returns the stored items exactly once.

### Villages and combat

- All 22 ITE zombie variants, giants, Dark Iron Golems, zombified piglins and Zombie Pigman Lords can attack villagers day and night, even outside Blood Moons.
- Ordinary melee and bow-wielding zombified piglins remain neutral toward players until provoked, then retaliate in groups. A Zombie Pigman Lord pursuing a player can call them for help only after being hit. Phantom Blades skip unprovoked piglins and still target hostile lords, Rabid Dogs and Dark Iron Golems.
- Zombie Ghasts cry out on melee hits and when charging a fireball. The launch sound follows the ranged warning by 9 ticks. In the Nether each five-fireball volley gets one warning, with 60 ticks between volleys.
- Dragon breath, harming potions and other mob magic no longer scale with the day count, land critical hits, benefit from combos or build a combo for the next melee hit.
- Hostile mobs that collect equipment, eat dropped food or use repair items now keep the core mod's protection from the five-minute cleanup even after losing the item or reloading the world.

### Black Infernal Creeper explosions

> **Flash warning.** Lower Screen Effects in Accessibility to reduce the flash. Enabling Hide Lightning Flashes also disables the freeze frame.

- Within 256 blocks, the blast briefly freezes the view in black and white, inverts the silhouettes and fades back to color. A fireball rises above a dust wall and spreading shock ring. The mushroom cloud cools and disperses over about 18 seconds.
- Beyond 256 and up to 1,000 blocks you see only a roughly three-second monochrome flash and brief freeze frame. Farther away or in another dimension you see no special effects. The same ranges apply in Creative and Spectator modes.
- Player input and the world keep running during the freeze frame. Flashes from closely spaced explosions merge.
- If the blast kills you directly, the camera pulls back until the smoke clears. Press Esc to skip to the normal death screen. Death drops, respawn timing and the immediate respawn rule are unchanged.

### Trading, building and configuration

- ITE trades share the core restock timer. From the first sale at full stock, villagers must wait at least 40 minutes at 20 TPS and reach their workstation during working hours. Discounts can reduce the first cost to half its base amount, rounded up. The second cost stays at full price. Both slots support payments from multiple stacks.
- Maple stairs, maple slabs and the Gem Setting Table use the core mod's material-based placement costs.
- Enchanted golden apples now take 10 ticks (0.5 seconds) to eat by default. During the one-time migration, ITE changes `enchanted_golden_apple_eat_time` under `[Item]` in `config/modern_ite-common.toml` from 32 to 10. Other custom values are preserved. You can set it back to 32 afterwards.
- Eclipse launch configurations now use the correct project name. Tool progression tests check pickaxe level thresholds and carried XP separately.

> **Known issue.** Curing a zombified villager can add extra ITE offers because the add-on loses its trade history during conversion. The core mod's existing trade uses and original restock deadline are preserved.

Build file `MITE-Modern-ITE-0.4.7.jar`.

Requires MITE: Modern 0.4.7 or newer, Minecraft 1.21.1, Java 21 and NeoForge 21.1.259 or newer within the 21.1 series. Install both mods on the client and server for multiplayer.

## 中文更新日志

本日志涵盖从 0.4.6 正式版到 0.4.7 正式版的改动。请将客户端和服务端的本体同步更新到 **MITE: Modern 0.4.7 或更新版本**。

### 四种金属打火石

- 新增**古代金属、秘银、艾德曼和振金打火石**，满耐久依次为 **32、128、512、1024**。铁制打火石仍为 16 点。图标保留原版燧石纹理，金属部分按材质重新配色。
- 拿到对应的金属粒即可解锁配方。在同级或更高级的工作台中，选一个 2×2 区域，左上放 1 颗金属粒，右下放 1 块完整燧石，左右镜像也可以。配方可在 JEI 中查看。
- 生存模式下每次成功点火默认消耗 1 点耐久。右键干燥的篝火会点燃并补满 3 点燃料。篝火浸水，或已经点燃且燃料已满时，不扣耐久。新打火石也可用于 TNT、蜡烛、插蜡烛的蛋糕、苦力怕和发射器。

### 黄心与死亡物品找回

- 开启生物掉落时，龙头僵尸固定掉落 **1 颗黄心**，转移骷髅固定掉落 **1 颗末影珍珠**，都无需玩家补最后一击。转移骷髅手中的末影珍珠不会重复掉落，掉落预览也已同步更新。
- 右键消耗 1 颗黄心，获得 3 颗临时吸收心，可吸收 6 点伤害，最长持续 2 分钟。黄心可与金苹果的吸收心共存。效果期间再次右键不会消耗黄心，也不会叠加效果。
- 保管死亡物品的玩家僵尸（拟态僵尸）只会受到玩家及其发射物的伤害。即使没有命名或重新读档，也不会因五分钟没有目标而被清理。用近战或箭矢击杀后，寄存的物品会完整掉落一次。

### 村庄与战斗

- 22 种 ITE 僵尸变种、巨人、暗黑铁傀儡、僵尸猪人和僵尸猪人领主在非血月也能全天攻击村民。
- 普通近战和持弓僵尸猪人对玩家保持中立，受击后仍会群体反击。僵尸猪人领主追击玩家时只有受击后才能召集普通猪人。幻灵刃会跳过未被激怒的普通猪人，仍能攻击有敌意的领主、疯狗和暗黑铁傀儡。
- 恶魂僵尸近战命中或蓄力发射火球时会发出恶魂叫声。远程预警 9 tick 后发射火球并播放发射声。在下界，每轮 5 发火球只预警一次，齐射间隔仍为 60 tick。
- 龙息、伤害药水等怪物魔法伤害不再随世界天数成长，也不再触发暴击、享受连击加成或为下一次近战攻击累积连击次数。
- 敌对生物捡起装备、吃掉掉落的食物或使用修复物品后，即使失去物品或重新读档，也会受到本体的保护，免于五分钟未索敌清理。

### 黑暗地狱苦力怕的核爆特效

> **闪光提示**　可在辅助功能中调低「屏幕效果」强度来减弱闪光，或开启「隐藏闪电闪烁」来减弱闪光并关闭画面停格。

- 距爆心 256 格以内，画面短暂停在黑白剪影上，反相后逐渐恢复色彩。火球升起，尘墙和冲击环向外扩散，蘑菇云翻卷、冷却，约 18 秒后散尽。
- 超过 256 格且在 1000 格以内时，只会看到约 3 秒的黑白闪和短暂停格。超过 1000 格或处于其他维度时不会看到专属特效。创造和旁观模式也按相同距离判定。
- 画面停格期间仍可操作，世界照常运行。短时间内连续爆炸的闪光会合并。
- 只有被这次爆炸直接炸死的玩家才会看到镜头拉远。等烟云散尽或按 Esc 跳过，就会显示原版死亡界面。死亡掉落、复活计时和立即重生规则保持不变。

### 交易、建造与配置

- ITE 交易沿用本体补货规则。从满库存后的第一笔成交起，村民在 20 TPS 下至少等待 40 分钟，还要在工作时段回到工作站。第一格折后最低五折，向上取整，第二格按原价收取。两个付款格均支持跨组付款。
- 枫木楼梯、枫木半砖和宝石镶嵌台按本体对应的材质规则计算放置耗竭。
- 附魔金苹果的默认食用时间缩短至 10 tick（0.5 秒）。首次迁移时，ITE 只会将 `config/modern_ite-common.toml` 中 `[Item]` 下值为 32 的 `enchanted_golden_apple_eat_time` 改为 10，其他自定义时长都会保留。迁移后仍可手动改回 32。
- 修正了 Eclipse 启动配置中的项目名。工具成长测试会单独核对镐的升级门槛与剩余经验。

> **已知问题**　村民被感染再治愈后，ITE 的交易记录可能丢失，导致额外增加货单。本体已有交易的使用次数和原定补货时间仍会保留。

构建文件为 `MITE-Modern-ITE-0.4.7.jar`。

需要 MITE: Modern 0.4.7 或更新版本、Minecraft 1.21.1、Java 21 和 NeoForge 21.1.259 或更新的 21.1 系列版本。多人游戏的客户端与服务端均须安装本体和扩展。

开发者 NingMeng123。

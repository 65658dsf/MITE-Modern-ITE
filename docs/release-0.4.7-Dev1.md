# MITE: Modern ITE 0.4.7-Dev1

December 17, 2026. Developed by NingMeng123.

## Changes since 0.4.6

### Yellow Hearts and mob drops

- With mob loot enabled, a Dragon Zombie drops exactly one **Yellow Heart** and an Exchanger drops exactly one Ender Pearl. Neither requires a player to land the final blow. An Exchanger's held pearl no longer produces a duplicate. The loot previews reflect both drops.
- Right-click a Yellow Heart to gain three temporary absorption hearts (6 damage points) for up to two minutes. They can coexist with golden apple absorption. Using another Yellow Heart while the effect is active leaves the item in your inventory and grants no extra hearts.

### Recovering your items

- Only players and their projectiles can damage the Mimic Zombie holding your death inventory. Environmental damage, attacks from other mobs and kills without an attacker no longer destroy it.
- With MITE: Modern 0.4.7-Dev1, even an unnamed Mimic Zombie survives the five-minute idle cleanup after a reload. A melee or arrow kill returns the stored items exactly once.

### Black Infernal Creeper explosions

> **Flash warning.** Lower Screen Effects in Accessibility to reduce the flash, or enable Hide Lightning Flashes to reduce it and disable the freeze frame.

- Within 256 blocks, the blast briefly freezes the image in black and white, inverts it and fades back to color. A fireball rises through a spreading dust wall and shock ring. The mushroom cloud rolls, cools and disperses over about 18 seconds.
- Beyond 256 and up to 1,000 blocks, only the roughly three-second monochrome flash and brief freeze frame appear. Players farther away or in another dimension see no special effect. These distances also apply in Creative and Spectator modes.
- Only the image freezes. Player input and the world keep running. Flashes from closely spaced explosions merge.
- If the blast kills you directly, the camera pulls back until the smoke clears. Press Esc to skip to the normal death screen. Death drops, respawn timing and the immediate respawn rule still work as usual.

### Combat and building

- Ordinary melee and bow-wielding zombified piglins stay neutral until provoked. A Zombie Pigman Lord pursuing a player calls them for help only after being hit. Phantom Blades ignore unprovoked zombified piglins and still target hostile lords, Rabid Dogs and Dark Iron Golems.
- Zombie Ghasts give a ghast cry on melee hits and when charging a fireball. The launch sound follows the ranged warning by 9 ticks. In the Nether, each five-fireball volley has one warning and volleys remain 60 ticks apart.
- Dragon breath, harming potions and other mob magic can no longer crit, receive combo bonuses or build a combo for the next melee hit.
- Maple stairs, maple slabs and the Gem Setting Table now use the core mod's material-based placement costs.

### Configuration and development

- Enchanted golden apples now take 10 ticks (0.5 seconds) to eat by default. On first load, ITE changes a value of 32 to 10 for `[Item] enchanted_golden_apple_eat_time` in `config/modern_ite-common.toml`. Other custom values are preserved. You can set it back to 32 after migration.
- Updated the Eclipse launch configurations for the client, server and GameTest server. Tool progression tests now check pickaxe thresholds and leftover XP separately from other tools.

Build file `MITE-Modern-ITE-0.4.7-Dev1.jar`.

Requires MITE: Modern 0.4.7-Dev1 or newer, Minecraft 1.21.1, Java 21 and NeoForge 21.1.259 or newer within the 21.1 series. Install both mods on the client and server for multiplayer.

## 中文更新日志

本日志涵盖从 0.4.6 正式版到 0.4.7-Dev1 的改动。

### 黄心与生物掉落

- 开启生物掉落时，龙头僵尸固定掉落 **1 颗黄心**，转移骷髅固定掉落 **1 颗末影珍珠**。两者都无需玩家补最后一击。转移骷髅手中的末影珍珠不会重复掉落，掉落预览也已同步更新。
- 右键消耗一颗黄心，获得 3 颗临时吸收心，可吸收 6 点伤害，最长持续 2 分钟。黄心可以和金苹果的吸收心共存。效果期间再次右键不会消耗黄心，也不会叠加效果。

### 死亡物品找回

- 保管死亡物品的玩家僵尸（拟态僵尸）现在只会受到玩家及其发射物的伤害。环境伤害、其他生物的攻击和无来源的击杀都无法将其杀死。
- 配合本体 0.4.7-Dev1，即使玩家僵尸没有自定义名称，读档后连续五分钟没有目标也不会被清理。用近战或箭矢将其击杀，都能完整取回寄存物品，且只掉落一次。

### 黑暗地狱苦力怕的核爆特效

> **闪光提示**　可在辅助功能中调低「屏幕效果」强度来减弱闪光，或开启「隐藏闪电闪烁」来减弱闪光并关闭画面停格。

- 距爆心 256 格以内，画面短暂停在黑白剪影上，反相后逐渐恢复色彩。火球升起，尘墙与冲击环向外扩散，蘑菇云翻卷、冷却，约 18 秒后散尽。
- 超过 256 格、在 1000 格以内时，只会看到约 3 秒的黑白闪和短暂停格。超过 1000 格或处于其他维度时不会看到专属特效。创造和旁观模式也按相同距离判定。
- 停格只影响画面，玩家操作和世界运行照常进行。短时间内连续爆炸的闪光会合并。
- 只有被这次爆炸直接炸死的玩家才会看到镜头拉远。等烟云散尽或按 Esc 跳过，就会显示原版死亡界面。死亡掉落、复活计时和立即重生规则保持不变。

### 战斗与建造

- 普通近战和持弓僵尸猪人恢复中立，受击后仍会群体反击。僵尸猪人领主主动追击时不再召集普通猪人，受击后仍可求援。幻灵刃会跳过未被激怒的普通猪人，仍能攻击有敌意的领主、疯狗和暗黑铁傀儡。
- 恶魂僵尸近战命中或蓄力发射火球时会发出恶魂叫声。远程预警 9 tick 后发射火球并播放发射声。在下界，每轮 5 发火球只预警一次，齐射间隔仍为 60 tick。
- 龙息、伤害药水等怪物魔法伤害不再享受暴击或连击加成，也不会为下一次近战攻击累积连击次数。
- 枫木楼梯、枫木半砖和宝石镶嵌台现在按本体对应的材质规则计算放置耗竭。

### 旧配置迁移与开发环境

- 附魔金苹果的默认食用时间缩短至 10 tick（0.5 秒）。首次加载时，ITE 只会将 `config/modern_ite-common.toml` 中 `[Item]` 下值为 32 的 `enchanted_golden_apple_eat_time` 改为 10，其他自定义时长都会保留。迁移后仍可手动改回 32。
- 修正了 Eclipse 客户端、服务端和 GameTest 服务端启动配置中的项目名。工具成长测试现在会单独核对镐的升级门槛与剩余经验。

构建文件为 `MITE-Modern-ITE-0.4.7-Dev1.jar`。

需要 MITE: Modern 0.4.7-Dev1 或更新版本、Minecraft 1.21.1、Java 21 和 NeoForge 21.1.259 或更新的 21.1 系列版本。多人游戏的客户端与服务端均须安装本体和扩展。

开发者 NingMeng123。

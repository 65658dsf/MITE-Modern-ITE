# MITE: Modern ITE 0.4.5

December 15, 2026. Developed by NingMeng123.

## Changes since 0.4.4

> **Back up `config/mite-common.toml` and `config/modern_ite-common.toml` before the first launch.** The new spawn rules reset `[monster_spawning]` in the first file and `[GameMechanics.MobSpawning]` in the second, including custom rates and weights. Reapply your values after migration and keep `extreme_lh_spawning_migrated = true` in both files. Each file migrates once. Later edits survive restarts.

### Extreme LH spawning

- **Starting protection is off by default.** Set `hostile_spawn_grace_ticks = 13000` for protection until the first night. This does not restart protection that has already ended.
- Extreme mobs are eligible from day 1, subject to each species' own conditions. Dragon Zombies and Skeleton Elite Lords now have a day 1 threshold, and bat riders have no extra waiting period. Ancient Bone Lords unlock in the Overworld on day 192 and still require the right conditions. This date does not apply in the Underworld. Unlocks use the highest day the world has reached.
- Eligible mobs now have a 3% chance to spawn riding a bat, down from 20%.
- Natural spawning runs every tick by default, up from once every five ticks. A normal Overworld round allows three groups of four attempts per eligible chunk. A blood moon allows six groups of eight attempts, doubles the per-chunk success limit and triples the overall cap.
- The default shallow cap outside blood moons is `floor(50 × eligible chunks / 128) + max(100, current day)`. The deep cap is twice the shallow cap. Negative Overworld heights count as deep. Nearby mob limits for natural spawning are 8 normally, 10 on a full moon and 12 on a blood moon.
- In the Overworld and Underworld, the minimum distance from a player is 8 blocks in complete darkness at both head and feet, and 24 blocks otherwise. During Overworld blood moons these distances become 12 and 32 blocks. The world spawn retains a 24-block buffer.
- Daylight keeps undead from spawning outdoors. Sheltered cave mouths and other mob types use their own light checks. Restored Underworld species weights and group sizes. Default deep and shallow roll chances there are 2.5% and 4.25%.
- In the Nether, Zombie Pigman Lords remain a separate spawn candidate. A normal pigman group also has a 1-in-5 chance to be replaced by a lord.

### Gear and crafting

- Weapons can roll the new **Experience** growth affix with a weight of 7. Each level adds 5 XP to a kill that already awards XP, up to 25 extra XP at level V. It stacks with the Experience enchantment. Switching weapons cannot transfer the bonus away from the weapon credited with the kill.
- Iron, mithril, adamantium and vibranium Forging Tables each require a workbench of the same material. Higher tiers cannot substitute. Recipe previews, crafting timers, shift-clicking and JEI follow the same rule. Using the wrong workbench consumes no ingredients.
- The Chinese name of Extend changed from 「延伸」 to 「扩展」. Its ID is unchanged. Each level in the main hand adds 0.25 blocks of reach for blocks and entities. The enchantment and growth affixes share a level II cap, for a maximum of 0.5 extra blocks. Lower server limits still apply.
- Villagers can offer Extend I and II books. Combining two copies of Extend I on an anvil yields II. Two copies of II cannot produce III.

### Armor growth and equipment enchantments

- All four armor slots can roll **Thorns** as a growth affix with a weight of 7 and a default cap of V. On a qualifying melee hit, each affected piece reflects 1 damage per level and takes 3 extra points of base durability wear. A Thorns II chestplate and Thorns III boots reflect 5 damage together. Ranged hits do not trigger the affix.
- The ordinary Thorns enchantment rolls independently. Its damage is added to the same hit when it triggers. The growth affix is mutually exclusive with the four protection affixes. A Protection Tome can convert it to Protection, respecting the configured cap.
- All eight metal clubs can receive Conqueror and roll weapon affixes including Durability, Sharpness, Webbing, Demon Power and Experience. Wooden clubs are unchanged.
- War hammers retain their weapon affixes, gain access to Geology and can receive Efficiency, Fortune, Silk Touch and MITE's Piercing. Mattocks can receive Fortune and Silk Touch.
- Daggers and knives can receive Critical, Conqueror and Disarming. Hatchets and battle axes can receive Beheading. The enchanting table and anvil use the same item rules. Chain and Silk Touch remain mutually exclusive.

### Just Enough Resources (JER)

- JER now shows ITE mob drops, lord armor trims and special reward conditions, including damage contributions for Zombie Boss rewards. You can also check the contents of Triangular Gem Boxes and Wither Treasure, extra fishing catches and the chance to obtain a Planting Voucher when harvesting crops.
- Villager trade examples draw from ITE's trade and enchanted book pools. Look up an item such as a mithril ingot to find matching trades.

### Gem Ascension and Starfire Ribbons

- The first time your four equipped armor slots and current main-hand item hold at least 25 socketed gems in total, a chat prompt appears. Close any open screen and press **X** to ascend. The key can be rebound in Controls. Offhand and inventory gems do not count.
- In a 6.6-second cinematic, gems spiral up from the chest and form twin ribbons at the center of the upper back. Nearby players see the effect. Only the wearer’s camera moves, and taking damage, opening a screen or changing perspective ends the camera movement early.
- Ascension is cosmetic. Gems and bonuses are preserved, and the unlock survives death and login. Dropping below 25 equipped gems restores the chest ornament. Equipping 25 again brings the ribbons back automatically.
- The ribbons follow the torso, chest armor and cape. Their tips swing independently as you turn, crouch or stop. Highlights travel along silver-to-ice-white and vermilion-to-gold gradients even while standing still.
- Fixed the body and armor obscuring the ribbons with Accelerated Rendering. Improved alignment with FA+Player, Polaris and Traben’s 3D Armor without requiring resource pack edits or load order changes.

Build file `MITE-Modern-ITE-0.4.5.jar`.

Requires MITE: Modern 0.4.5 or newer, Minecraft 1.21.1, Java 21 and NeoForge 21.1.259 or newer within the 21.1 series. Install both mods on the client and server for multiplayer.

## 中文更新日志

本日志涵盖从 0.4.4 正式版到 0.4.5 正式版的改动。

> **首次启动前请备份 `config/mite-common.toml` 和 `config/modern_ite-common.toml`。** 新版会将前者的 `[monster_spawning]` 和后者的 `[GameMechanics.MobSpawning]` 恢复为默认值，包括手动修改的刷怪倍率和权重。迁移完成后再按需填回自定义值，两份文件中都保留 `extreme_lh_spawning_migrated = true`。每份文件只迁移一次，之后重启会保留调整。

### 极难 LH 自然刷怪

- **默认关闭开局刷怪保护。** 如需保护到第 1 天入夜，可设置 `hostile_spawn_grace_ticks = 13000`。已结束的保护期不会重新开启。
- 极难怪物的总开放日期提前到第 1 天，各物种仍须满足自身生成条件。龙头僵尸和骷髅暴君从第 1 天起即可出现，蝙蝠骑士取消额外等待天数。主世界的远古骷髅领主改为第 192 天解锁，仍需满足血月等条件，地底不受这一日期限制。物种解锁按世界历史最高天数判断。
- 符合条件的怪物生成时，成为蝙蝠骑士的概率从 20% 降至 3%。
- 自然刷怪默认从每 5 刻调度一次改为每刻一次。主世界普通时段每轮每个有效区块尝试 3 组，每组 4 次。血月提高到 6 组，每组 8 次，每区块成功生成上限翻倍，总额度提高到 3 倍。
- 非血月时，浅层默认额度为 `向下取整(50 × 有效区块数 ÷ 128) + max(100, 当前天数)`，深层额度为浅层的 2 倍。主世界负高度计入深层。普通、满月和血月的自然刷怪局部拥挤阈值分别为 8、10、12。
- 主世界和地底的生成位置如果脚部、头部都全黑，距玩家至少 8 格，其他情况至少 24 格。主世界血月时分别提高到 12 格和 32 格。世界出生点周围保留 24 格安全距离。
- 白天限制亡灵在露天生成。有遮挡的洞口和其他种类的怪物仍按各自的光照条件判断。恢复地底的物种权重和群体规模，深层、浅层每轮默认通过概率分别为 2.5% 和 4.25%。
- 下界保留僵尸猪人领主的独立生成机会。选中普通猪人组后，另外有 1/5 的概率替换为领主。

### 装备与制作

- 武器成长池新增副属性「阅历」，抽取权重为 7。击杀原本会掉落经验的目标时，每级额外获得 5 点经验，最高 V 级增加 25 点。可与同名普通附魔独立叠加。加成按实际获得击杀奖励的武器计算，切换武器不能转移加成。
- 铁、秘银、艾德曼和振金强化锻造台必须在同材质的工作台上制作，更高等级的工作台也不能替代。合成预览、制作计时、快捷移动和 JEI 提示均遵循这一规则，使用错误的工作台不会消耗材料。
- 「延伸」附魔更名为「扩展」，原有附魔 ID 不变。主手持有时，每级增加 0.25 格方块和实体交互距离。普通附魔与成长词缀合计最高 II 级，最多增加 0.5 格。服务器设置的更低上限仍然生效。
- 村民可以交易扩展 I 和 II 两种附魔书。铁砧可将两份扩展 I 合并为 II，无法把两份 II 合并为 III。

### 护甲成长与装备附魔

- 头盔、胸甲、护腿和靴子均可抽到「荆棘」成长副属性，抽取权重为 7，默认最高 V 级。受到有效近战攻击时，每件带有该副属性的护甲每级反弹 1 点伤害，并额外消耗 3 点基础耐久。例如，荆棘 II 胸甲和荆棘 III 靴子合计反弹 5 点伤害。远程攻击不会触发该副属性。
- 普通荆棘附魔独立判定，触发时与副属性的反伤合并结算。荆棘副属性与保护、火焰保护、爆炸保护、弹射物保护四种成长副属性互斥。防护宝典可将其转换为保护，等级受配置上限约束。
- 八种金属棒可附魔「征服者」，并按武器抽取耐久、锋利、织网、恶魔之力和阅历。木棒沿用原有规则。
- 战锤保留武器成长副属性，新增「地质学」，并可附魔效率、时运、精准采集和穿甲。鹤嘴锄可附魔时运和精准采集。
- 短剑、小刀可附魔暴击、征服者和缴械，手斧、战斧可附魔斩首。附魔台和铁砧遵循相同的装备适用规则。连锁与精准采集仍然互斥。

### JER 物品来源查询

- 安装 Just Enough Resources（JER）后，可查询 ITE 生物的额外掉落、领主纹饰和特殊奖励条件，包括僵尸 Boss 奖励所需的伤害贡献。还可查看三角宝石箱和凋零宝藏的内容、钓鱼额外收获，以及收割作物时获得种植凭证的概率。
- 村民交易示例使用 ITE 的交易和附魔书候选池。可按物品反查相关交易，例如查看哪些村民会交易秘银锭。

### 宝石升华与星焰双飘带

- 穿戴的四件护甲和当前主手装备合计首次镶嵌至少 25 颗宝石时，聊天栏会提示升华。关闭界面后按 **X** 即可触发，按键可在控制设置中修改。副手和背包中的宝石不计入总数。
- 升华演出持续约 6.6 秒。镜头绕到角色身前，宝石从胸前螺旋升起，在上背部正中凝成双飘带。附近玩家也能看到演出，只有触发者的镜头会移动。受伤、打开界面或切换视角可提前结束运镜。
- 升华只改变外观，所有宝石和属性加成都保留。解锁状态随角色保存，重生或重新登录后依然有效。换装后不足 25 颗时恢复胸前星饰，再次凑齐会自动显示双飘带。
- 双飘带从同一个挂点向两侧展开，跟随躯干、胸甲和披风的位置调整。转身、潜行或急停时，两条飘带的末端会各自随惯性摆动。银白飘带从冷银过渡到冰白，赤金飘带从朱红过渡到金黄，静止时也能看到流光沿布面移动。
- 修复开启 Accelerated Rendering 后角色身体或盔甲遮挡飘带的问题，改善搭配 FA+Player、Polaris 动作优化和 Traben’s 3D Armor 时的动作错位。无需修改资源包或调整加载顺序。

构建文件为 `MITE-Modern-ITE-0.4.5.jar`。

需要 MITE: Modern 0.4.5 或更新版本、Minecraft 1.21.1、Java 21 和 NeoForge 21.1.259 或更新的 21.1 系列版本。多人游戏的客户端与服务端均须安装本体和扩展。

开发者 NingMeng123。

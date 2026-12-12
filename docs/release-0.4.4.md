# MITE: Modern ITE 0.4.4

December 12, 2026. Developed by NingMeng123.

## Changes since 0.4.3

**Upgrading an existing world** — Attack Speed Gems become Toughness Gems of the same rank. Gems left in weapons no longer grant attack speed. Use a gem socketing station to remove them and fit them into armor.

### Gems, workstations and smelting

- Toughness Gems fit all four armor slots. Each rank adds 0.25 armor toughness, up to 1.5 per piece or 6 for a full set with rank VI gems.
- Each piece of equipment accepts one gem of each type, regardless of rank. You can replace a gem in its current socket. If old gear has duplicates, only the highest rank counts until you remove the extras.
- Gem socketing stations and all four tiers of forging stations keep each player's items separate during use. You can recover the stations by hand in Survival.
- Added the Vibranium Blast Furnace. At a vibranium workbench, place a Vibranium Furnace in the center with one netherite ingot on each of its four sides. It smelts 30% faster at 154 ticks (7.7 seconds) per batch, keeps heat level 5 and has a 5% chance to produce an extra item when space permits. Click the progress arrow to see recipes in JEI.

### Phantom Blades and enchantments

- Craft copper, silver or gold Phantom Blades with eight matching swords around the corresponding metal block. For the rusted iron blade, surround a block of raw iron with eight rusted iron swords.
- Upgrade any starter blade to iron, then progress through ancient metal, mithril, adamantium and vibranium at a smithing table. Each step uses an equipment upgrade template and two blocks of the target metal. Upgrades retain the blade's properties. JEI shows the new recipes and costs.
- Phantom Blades check whether neutral spiders and piglins are hostile to their owner before attacking. Each monster kill credited to a weapon adds 0.0005 attack damage to that weapon, including kills by Phantom Blades.
- Grindstones remove only non-curse level I enchantments, including those on enchanted books. The cost in XP points is the sum of all input enchantment levels multiplied by the number of enchantments and by 1,000.

### Spawning and drops

- The opening grace period for hostile spawns now defaults to the first night, at Overworld calendar tick 13,000. Set `hostile_spawn_grace_ticks` to 0 to disable it. Delayed structure guards can spawn once protection ends and their area is loaded. A completed grace period stays over even if the clock is set back.
- Bat riders become eligible on day 49 by default. Eligible mobs have a one-in-five chance to ride a bat. Set `bat_rider_delay_days` to 0 to allow them from day one.
- Player zombies equip only what the player wore or held at death, in the corresponding slots. They no longer pick up items.
- Only rusted iron, leather, wood and flint gear that monsters spawn with can drop on death, replacement or disarming. Regular bows and crossbows count as wood. Reinforced bows use their reinforcement material.
- When a monster dies, it returns any player items it picked up and still holds, even if the environment killed it. Enchantments, custom names and remaining durability are preserved.

Build file `MITE-Modern-ITE-0.4.4.jar`.

Requires MITE: Modern 0.4.4 or newer, Minecraft 1.21.1, Java 21 and NeoForge 21.1.259 or newer within the 21.1 series. Install both mods on the client and server for multiplayer.

## 中文更新日志

本日志涵盖从 0.4.3 正式版到 0.4.4 正式版的改动。

**旧存档升级提示**　原有攻速宝石会转为同阶韧性宝石。留在武器上的宝石不再提供攻速加成，可在宝石镶嵌台取下，改镶到护甲上。

### 宝石、工作站与熔炼

- 头盔、胸甲、护腿和靴子都能镶嵌韧性宝石。每阶增加 0.25 点盔甲韧性，六阶单件增加 1.5 点，四件满阶合计增加 6 点。
- 每件装备同类宝石限一颗，不同阶也不能重复镶嵌。可以在原孔位替换宝石。旧装备已有的重复宝石可逐颗取出，取出前仅最高阶生效。
- 宝石镶嵌台和四个等级的强化锻造台会为每名玩家独立保存本次操作的物品。生存模式下可空手挖掘回收这些工作站。
- 新增振金高炉。在振金工作台中央放振金熔炉，上下左右各放一枚下界合金锭。熔炼速度提高 30%，每批耗时 154 刻（7.7 秒），保留五级炉温。输出槽有空间时，有 5% 概率额外产出一件物品。点击进度箭头可在 JEI 中查看配方。

### 幻灵刃、武器成长与附魔

- 铜、银、金幻灵刃在工作台用八把同材质的剑围绕对应金属块制作。锈铁幻灵刃则用八把锈铁剑围绕一块粗铁块制作。
- 四种起步幻灵刃都能在锻造台升至铁阶，再依次升级为远古金属、秘银、艾德曼和振金。每次升级使用装备升级模板和两块目标金属块，继承原有属性。JEI 同步显示配方和用量。
- 幻灵刃攻击中立蜘蛛和猪灵前，会检查它们是否对持有者敌对。每次计入武器的怪物击杀为该武器增加 0.0005 点攻击力，幻灵刃也能获得击杀成长。
- 砂轮只能移除 I 级非诅咒附魔，附魔书也遵循此规则。祛魔消耗的经验点数为「输入物品的附魔总等级 × 附魔条数 × 1000」。

### 刷怪与掉落

- 开局刷怪安全期默认持续到第一天入夜，即主世界日历第 13000 刻。将 `hostile_spawn_grace_ticks` 设为 0 可关闭保护。保护结束后，延期的结构守卫会在区块加载且满足条件时补刷。回拨时间不会重启已经结束的保护。
- 蝙蝠骑士默认从第 49 天起出现，符合条件的怪物有五分之一概率骑乘蝙蝠。将 `bat_rider_delay_days` 设为 0 可从首日开始生成。
- 玩家僵尸只在对应槽位装备玩家死亡时实际穿戴或手持的物品，不再拾取地上的物品。
- 怪物自带的装备中，只有锈铁、皮革、木制和燧石装备仍可按原概率掉落。死亡、换装和缴械都遵循这条规则。普通弓弩按木制装备判定，强化弓按强化材质判定。
- 怪物正常死亡时，拾取后仍持有的玩家物品必定返还。即使怪物死于环境伤害，也能取回附魔、自定义名称和剩余耐久都完整的物品。

构建文件为 `MITE-Modern-ITE-0.4.4.jar`。

需要 MITE: Modern 0.4.4 或更新版本、Minecraft 1.21.1、Java 21 和 NeoForge 21.1.259 或更新的 21.1 系列版本。多人游戏的客户端与服务端均须安装本体和扩展。

开发者 NingMeng123。

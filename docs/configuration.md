# ITE 扩展玩法配置

开发署名：NingMeng123。

在模组列表打开 **MITE: Modern → 配置**。ITE 设置按功能并入本体分区。可在**世界与资源**中调整下界艾德曼矿脉，在**生物与刷怪**中调整生物参数，在**战斗与附魔**中调整格挡、连击和附魔效果，在**生存与成长**中调整环境、经验和金属升级，在**性能与管理**中调整传送提示。首页支持按配置名称、配置键和注册 ID 搜索。

在单机中，点击条目右侧的**编辑**按钮即可切换开关或输入数值。编辑页显示默认值和可用范围，点击**保存**应用，点击**取消**或按 Esc 放弃草稿。

配置保存在游戏实例的 `config/modern_ite-common.toml`，同实例单机存档共用。多数开关和战斗数值保存后生效；初始化型基础属性与出生时抽取的随机特性在相应初始化或抽取时采用新值，已有特性的启用状态由对应开关控制。矿物设置只影响新生成区块。已经存入装备的紧急守备剩余冷却保留，新触发使用新设置。

多人服务器在玩家登录和配置重载时同步生效值。ITE 专属设置在联机时供查看，具备权限的管理员可以修改统一刷怪规则。矿物倍率与通用怪物成长仍使用各自专页，矿物原始候选次数和通过概率可通过首页搜索定位或在本体 TOML 中调整。

额度、日期、组数、概率、光照与拥挤参数统一位于 **生物与刷怪 → 上限与刷怪节奏**，保存后应用到下一次调度。安装 ITE 后，此页自动显示 ITE 刷怪参数。[刷怪公式、参数与文件迁移](spawning-settings.md)

`extreme_mob_spawn_limit_day`默认1。除玩家僵尸外，所有极难生物及狂犬均可单独配置出现日期；流浪女巫保留主世界／地底两项。生效日期为总限制与单项日期中的较大值，按历史最高日期判断：总限制10天、某怪物5天时第10天允许出现；该怪物改为15天时第15天才允许出现。该检查覆盖自然生成、刷怪笼、转换、骑手、召援及事件，维度和其他生成条件继续生效。玩家死亡生成玩家僵尸的概率为5%，单独豁免此日期及开局平安期；黑暗地狱苦力怕直接炸死玩家也按5%判定，未生成或生成失败时正常落地，成功时由玩家僵尸保管真实死亡物品。玩家僵尸不会自然消失或被环境、其他生物伤害杀死，存档后继续保留，直到被玩家击杀后释放接管的物品一次。苦力怕和骷髅分裂完整保留。旧JSON仅作为键和说明的参考，不自动导入。单位tick按20 tick/秒计算；原JSON的32个主世界／地底矿物频率与概率项仍由本体高级矿物参数管理，见后文。

**生物与刷怪**中的“ITE 怪物刷新权重”列出 `modern_ite` 实体，可填写 0～1000000 的绝对权重，支持小数。留空使用各候选池原始值，0 移除相应候选。同一分区的“怪物刷新权重”管理本体与原版怪物。权重只决定同池相对份额，仍受原有日期、维度、光照、密度和总量限制。

权重保存在同一配置文件的`[GameMechanics.MobSpawning]`，例如`natural_spawn_weights = ["modern_ite:zombie_lord=2.0"]`。旧`natural_spawn_rates`倍率继续兼容；编辑或还原实体的绝对权重时清除该实体旧倍率，未编辑及未知实体数据保留。四项`*_spawn_frequency`调整对应ITE候选的原始权重。下界保留独立的僵尸猪人领主候选。普通猪人被选中后，默认每组另有 1/5 概率替换为领主。

MITE 的“导出配置”会一并导出 `modern_ite-common.toml`，将两份 TOML 放入服务端 `config` 目录即可使用。首次加载新版 ITE 时，两份文件的刷怪区都会恢复默认，包含旧版手动调整。迁移标记随文件导出，之后的新调整可保留。

### 怪物渐进伤害

同一只怪物攻击同一名玩家时，首击按原伤害计算，之后每次增加 1 点，**防御前的总伤害最多为本次原伤害的 1.5 倍**。例如，原伤害为 5 点时，前五击依次为 5、6、7、7.5、7.5 点。换武器或攻击方式时，按本次原伤害重新计算上限。换怪物或换玩家会使用各自的记录，切换回来时沿用之前的次数。

攻击通过免疫和取消检查后，先按此前次数加伤，再记录本次攻击。即使盾牌、无敌帧或护甲完全挡住这次攻击，下一击也会多算一次。近战、箭矢、爆炸、荆棘反伤和有明确怪物来源的魔法共用计数。末影龙、史莱姆族和没有怪物来源的伤害不参与。每名玩家最多保存 256 个攻击者，每个计数最多 100 万次。

参与渐进的攻击按 R196 的规则结算。

- 无敌帧内只结算超过上次伤害的部分。差额不足 1 点时不扣血，也不磨损护甲。
- 护甲按材质、耐久和保护附魔提供固定防护，抗性提升每级再加 5 点。例如，完好、无附魔的全套铁甲提供 8 点防护，12 点和 13 点的普通攻击会分别扣掉 4 点和 5 点生命。
- 防护不低于伤害时，有一次 20% 的完全抵挡机会。每多出 1 整点防护，再独立判定一次。完全抵挡后，上一次伤害的比较值清零。判定全部失败时扣 1 点生命。
- 按旧版规则，未完全抵挡的正伤害扣除吸收生命后，至少损失 1 点生命。原本能绕过防护的特殊攻击仍按各自的伤害类型处理。

```text
进度 = min(stepped_mob_damage_progress_max,
    stepped_mob_damage_factor + 主世界天数 / stepped_mob_damage_progress_increase_day)
进度非零时，本次加伤 = min(该怪物此前对该玩家的攻击次数, 本次原伤害 × 0.5)
```

旧配置和存档计数可以继续使用。进度仅决定是否启用渐进。即使旧配置中 `stepped_mob_damage_factor` 仍为 0.5，每次也按 1 点累计，达到伤害上限后只继续计数。将 `stepped_mob_damage_progress_max` 设为 0 可关闭该规则，恢复原生防御并暂停计数。

### 玩家渐进伤害与征服者

```text
玩家持工具近战怪物的基础渐进伤害 = min(stepped_player_damage_progress,
    此前成功命中次数 × max(0, 玩家经验等级) × stepped_player_damage_increase_per_lvl)

征服者额外伤害 = 此前成功命中次数 × 附魔等级 × conqueror_damage_boost_per_lvl
```

玩家持工具直接近战怪物时，基础渐进伤害与征服者共用计数，首击均无加成。此后两项加伤相加，每次实际造成伤害只累计一次。不同玩家和目标分别计数。僵尸 Boss 免疫这两项加成。将玩家基础渐进伤害上限或每级系数设为 0，征服者仍然生效，并保留原有的 PvP 目标范围。

特殊生物的原生攻击固定使用第1天原始值；已有生物保存的旧日期攻击会在加载或刷新时归一化，生命曲线及装备等日期进程保留。精英猪人的力量效果固定I级，效果持续时间和速度效果继续使用各自的日期进程；现存更强药水照常保留，到期后光环只续力量I。

全套保护 V 默认额外减伤 10%。怪物渐进伤害在扣除固定防护之前应用这项减免。其他伤害在原生护甲与附魔结算后应用。此效果与振金装饰光效分别判定。

## GameMechanics

| 旧配置键 | 设置项 | 默认值 | 生效说明 |
|---|---|---|---|
| `first_day_longer_day_time` | 前期双倍白天 | `true` | 历史最高日期达到第32天前，白天日历以半速推进；夜晚、AI和生产速度不变。 |
| `in_rain_debuff_time` | 淋雨虚弱阈值（tick） | `3600` | 累计淋雨达到此时间后施加虚弱；在遮蔽处计数逐tick减少。 |
| `player_enchant_defense` | 武器格挡需要附魔 | `true` | 关闭后，原本支持格挡附魔的振金工具可直接格挡；不改变武器适用范围。 |
| `player_defense_cooldown` | 武器格挡冷却（tick） | `160` | 结束武器格挡后施加的物品冷却。 |
| `player_defence_max_time` | 武器格挡最大时间（tick） | `40` | 只控制本拓展的武器格挡，不改变原生盾牌。 |
| `in_wall_damage_for_player` | 玩家墙内窒息伤害 | `1` | 修改原生墙内窒息入口每次造成的伤害；0禁用，其他来源伤害不变。 |
| `stepped_mob_damage_factor` | 怪物渐进基础进度 | `1` | 与日期进度相加。进度非零时，每次累计 1 点，总伤害最多为本次原伤害的 1.5 倍。 |
| `stepped_mob_damage_progress_max` | 怪物渐进进度上限 | `4` | 只限制进度。设为 0 关闭渐进并暂停计数。 |
| `stepped_mob_damage_progress_increase_day` | 怪物渐进增长天数 | `24` | 主世界天数除以此值后加到基础进度。 |
| `stepped_player_damage_progress` | 玩家基础渐进伤害上限 | `2` | 只限制无附魔部分；征服者加伤仍独立相加。 |
| `stepped_player_damage_increase_per_lvl` | 玩家渐进伤害每级系数 | `0.1` | 持工具近战怪物时，按此前命中次数与非负经验等级计算；0仅禁用此部分。 |
| `fishing_xp` | 每次钓获经验 | `30` | 替换每个实际钓获物结算的原生随机经验，不额外叠加另一份经验；0不提供经验。 |
| `player_disarm_player` | 玩家缴械玩家 | `true` | 持缴械附魔近战，按原附魔概率掉落对方主手物品；只在成功伤害后结算，服从服务器PvP、队伍友伤、格挡及创造／旁观限制。 |

## GameMechanics.Underworld

| 旧配置键 | 设置项 | 默认值 | 生效说明 |
|---|---|---|---|
| `underworld_random_teleport` | 地底随机传送 | `true` | 关闭会清除待传送坐标并停止累计随机传送计时。 |
| `underworld_random_teleport_time_new` | 地底随机传送间隔（tick） | `132000` | 离开地底后计数逐tick减少；仅传送到同维度的安全落点。 |
| `underworld_debuff` | 地底疲劳 | `true` | 使用原有Extreme地底计数器并增加第二阶段；关闭清理本机制计时，不移除其他来源的药效。 |
| `underworld_debuff_period1` | 地底疲劳第一阶段（tick） | `54000` | 达到时施加缓慢I，保留此前首阶段默认时间。 |
| `underworld_debuff_period2` | 地底疲劳第二阶段（tick） | `108000` | 达到两阶段阈值中的较大值时升级为缓慢II；离开地底一天后按原有机制恢复。 |

## GameMechanics.Nether

| 旧配置键 | 设置项 | 默认值 | 生效说明 |
|---|---|---|---|
| `netherrack_damage` | 下界地狱岩热伤 | `true` | 保留当前游戏默认开启；旧JSON样本中的false不会自动覆盖它。 |
| `netherrack_damage_limit_day` | 地狱岩热伤开始日期（天） | `96` | 按主世界当前显示日期检查；每21个接触tick造成一次火伤。 |
| `nether_debuff` | 下界疲劳 | `true` | 在下界实际累计计时，离开后逐tick减少；关闭清理本机制计时。 |
| `nether_debuff_time` | 下界疲劳阈值（tick） | `72000` | 达到时施加挖掘疲劳II；计数随玩家保存和复制，已有药效按其剩余时间消退。 |

## Item

| 旧配置键 | 设置项 | 默认值 | 生效说明 |
|---|---|---|---|
| `quartz_max_exp_level` | 石英献祭等级上限 | `55` | 玩家等级达到此值时拒绝献祭石英并显示需低于该等级的提示，不消耗物品；0完全禁用石英献祭，包括负经验状态，并显示配置禁用提示。 |
| `diamond_exp` | 钻石献祭经验 | `500` | 每颗钻石实际给予的经验；保留本体当前默认值，0禁用该献祭。 |
| `red_diamond_exp` | 红钻献祭经验 | `250` | 每颗红钻献祭给予的经验，设为0禁用红钻献祭。 |
| `emerald_exp` | 绿宝石献祭经验 | `250` | 每颗绿宝石实际给予的经验；0禁用该献祭。 |
| `quartz_exp` | 石英献祭经验 | `35` | 新配置默认每颗35经验，同时受石英等级上限限制；0禁用该献祭并显示提示。已有配置的有效自定义值仍优先；若旧TOML仍为50，需要在模组设置改成35，不自动覆写用户配置。 |
| `lapis_exp` | 青金石献祭经验 | `25` | 每颗青金石实际给予的经验；0禁用该献祭。 |
| `golden_apple_eat_time` | 金苹果食用时间（tick） | `32` | 只改变食用耗时，保留现有营养和药效。 |
| `enchanted_golden_apple_eat_time` | 附魔金苹果食用时间（tick） | `10` | 默认半秒。旧配置的 32 首次加载时改为 10，其他数值保留，之后仍可手动调回 32。 |

## Item.Recipes

金属升级使用独立的“金属升级炉”和 `modern_ite:metal_upgrading` 配方类型，可从对应菜单与JEI分类查看。升级炉由8个黑曜石围绕一个普通熔炉合成；铁块升级要求至少热级3的燃料，秘银块升级要求至少热级4。燃料热级与燃烧时间复用现有热控规则。原熔炉的铁块／秘银块烧制宝石碎片路线继续保留，两种用途使用不同机器与配方入口。

| 旧配置键 | 设置项 | 默认值 | 生效说明 |
|---|---|---|---|
| `iron_to_mithril_cook_time` | 铁块升级秘银耗时（tick） | `6000` | 独立升级炉每批耗时，默认5分钟；产出1个秘银锭。 |
| `iron_block_count_to_mithril` | 每批铁块消耗 | `2` | 可设1–4，遵守铁块原生堆叠上限。 |
| `mithril_to_adamantium_cook_time` | 秘银块升级艾德曼耗时（tick） | `9000` | 独立升级炉每批耗时，默认7分30秒；产出1个艾德曼锭。 |
| `mithril_block_count_to_adamantium` | 每批秘银块消耗 | `1` | 可设1–4，遵守秘银块原生堆叠上限。 |

升级炉保存库存、燃烧和制作进度。切换配方或修改当前配方的耗时／消耗数量会清空本批进度；输入不足、热级不足或输出槽没有空间时不会完成升级。

## Item.Enchantment

| 旧配置键 | 设置项 | 默认值 | 生效说明 |
|---|---|---|---|
| `crit_enchantment_chance_boost_per_lvl` | 暴击每级几率（%） | `20` | 20代表每级20%，不是2%或0.2%；总概率最多100%。 |
| `crit_enchantment_damage_boost_per_lvl` | 暴击每级额外伤害 | `0.4` | 玩家与持有暴击附魔的怪物共用此数值；暴击倍率仍为1.5。 |
| `emergency_cooldown_` | 紧急守备基础冷却（tick） | `120000` | 新触发时使用新数值；已写入装备的剩余冷却会保留。 |
| `emergency_cooldown_reduce_every_armor` | 紧急守备每件额外装备冷却减免 | `0.2` | 0.2代表20%；第一件以外每件就绪护甲减少此比例，最终冷却至少0。 |
| `emergency_health_recover_amount` | 紧急守备恢复至的生命值 | `10` | 实际恢复不会超过玩家最大生命值。 |
| `conqueror_damage_boost_per_lvl` | 征服者每级每次叠加伤害 | `1` | 与玩家基础渐进伤害共用命中计数，附魔部分独立加算；基础渐进上限不限制征服者，原有PvP目标范围保留。 |
| `beheading_chance_boost_per_lvl` | 斩首每级额外头颅掉落概率 | `0.05` | 0.05代表5%，总概率最多100%。 |
| `all_protection_v_defence_fraction` | 全套保护 V 额外减伤比例 | `0.1` | 四件护甲的普通或成长保护均达到 V 时，按比例减伤。绕过附魔的伤害不受影响。 |

## Block

| 旧配置键 | 设置项 | 默认值 | 生效说明 |
|---|---|---|---|
| `mob_spawner_speed_up_with_players` | 玩家近场加速刷怪笼 | `true` | 玩家在近场时，每tick额外减少2tick刷怪倒计时；旁观者除外。 |

## Entities

| 旧配置键 | 设置项 | 默认值 | 生效说明 |
|---|---|---|---|
| `enhance_limit` | 特殊生物生命成长天数上限 | `366` | 仅控制特殊生物按日期计算的生命曲线；攻击固定为第1天原始值，已有生物的旧日期攻击会归一化。本体生命成长仍由主模组设置控制。 |
| `skeleton_triple_shot` | 三发骷髅 | `true` | 允许已抽中三发特性的骷髅发射额外两支箭。 |
| `compressed_skeleton` | 分裂骷髅 | `true` | 允许符合条件的非 Boss 骷髅以3%概率获得死亡分裂特性，生成同类小型骷髅。时间领主、湮灭骷髅、骷髅暴君和镜像骷髅禁止分裂。幼体无法再次分裂，仍服从召援数量与密度限制。 |
| `compressed_skeleton_crack_stand_time` | 分裂骷髅停滞时间（tick） | `20` | 分裂后小型骷髅的虚弱、缓慢与抗性持续时间。 |
| `compressed_skeleton_expand_count` | 分裂骷髅分裂数量中值 | `7` | 实际随机取设置值±1（限制在1～64）；默认7生成6～8只，0禁用。召援和局部密度可能减少实际成功数量；已有配置值保留，需设为7才能采用新的默认数量。 |
| `skeleton_force_melee_attack` | 允许强制骷髅近战 | `true` | 控制带近战特性的骷髅；不强制所有骷髅近战。 |
| `bone_lord_and_longdead_change_weapon_chance` | 古尸和骷髅领主切换武器概率 | `0.25` | 0.25代表25%；对新抽取切换特性的生物生效。 |
| `bat_poison_attack` | 吸血蝙蝠攻击中毒 | `true` | 关闭仅禁用本拓展添加的中毒效果。 |
| `zombie_pigman_use_bow` | 允许僵尸猪人使用弓 | `true` | 开启时保留当前的带弓抽取概率。 |
| `zombie_pigman_boost_chance` | 精英猪人生成概率 | `0.025` | 0.025代表2.5%，对新抽取特性的猪人生效。力量效果等级固定，不随日期增长；效果持续时间和速度效果保留日期进程。 |
| `ghast_overworld_boost` | 主世界恶魂火球爆炸范围倍率 | `1.25` | 控制本拓展火球计算中的主世界增强系数。 |
| `wolves_attack_players_with_meat` | 野狼攻击手持肉的玩家 | `true` | 按当前有效逻辑检查手持肉，不扫描整个快捷栏。 |
| `can_boost_iron_golem` | 允许强化铁傀儡 | `true` | 关闭时已有强化标记保留，但额外20生命、3攻击及体型暂时停用；再次开启恢复加成，不额外回血。 |
| `annihilation_skeleton_despawn_time` | 湮灭骷髅受击后消失时间（tick） | `3600` | 从其受攻击进入消失阶段后开始计时。 |
| `ender_dragon_attack_wither_chance` | 末影龙受击反击凋零概率 | `0.2` | 0.2代表20%。 |
| `ender_dragon_immune_to_arrow_health_percent` | 末影龙免疫箭矢生命比例 | `0.3` | 0.3代表生命低于30%时免疫箭矢。 |
| `ender_dragon_attack_slowness` | 末影龙攻击附加缓慢 | `true` | 控制本拓展添加的龙攻击缓慢效果。 |
| `nether_mod_attack_fire_chance` | 下界生物攻击点燃概率 | `0.5` | 0.5代表50%，包括当前实装的火焰攻击路径。 |
| `slime_attack_damage_multiplier` | 绿色史莱姆伤害倍率 | `1` | 初始化时按原始伤害×倍率+加成计算；不反复叠加。 |
| `slime_attack_damage_bonus` | 绿色史莱姆伤害加成 | `4` | 仅绿色史莱姆；对新初始化的生物生效。 |
| `giant_zombie_spawn_zombie_cooldown` | 巨型僵尸召援间隔（tick） | `1200` | 仍保留召援总量、存活随从和局部密度限制。 |
| `zombie_pigman_attack_animails` | 僵尸猪人攻击动物 | `false` | 关闭保持当前默认目标选择；开启后允许猪人选择动物为攻击目标。 |
| `bone_lord_tweak` | 骷髅领主增强 | `true` | 控制本拓展给本体骷髅领主与远古骷髅公爵增加的属性，已有生物会定期刷新；不关闭本体通用日期成长。 |
| `infernal_creeper_boost` | 地狱爬行者增强 | `true` | 控制本体地狱爬行者的额外爆炸增强；独立黑色地狱爬行者身份保留。 |
| `villager_wool_to_emerald_shard_count` | 羊毛交易消耗数量 | `4` | 现有羊毛收购报价改为绿宝石碎片交易，包含已保存报价，不重复添加同一笔交易。 |
| `villager_wool_to_emerald_shard_shard_count` | 羊毛交易获得碎片数量 | `1` | 使用本体注册的绿宝石碎片，报价库存、已用次数与声望相关信息保留。 |
| `mob_defense` | 怪物格挡 | `true` | 关闭会停止怪物武器、盾牌格挡；保留目标选择与普通攻击。 |
| `mob_attack_cause_fire` | 怪物持械攻击概率点燃 | `true` | 控制持械怪物额外火焰攻击特性；下界生物的独立点燃概率仍由 `nether_mod_attack_fire_chance` 控制。 |
| `mob_disarm_when_defence` | 怪物缴械附魔效果 | `true` | 控制怪物攻击及格挡时的缴械效果；玩家对怪物缴械继续使用原有路径。 |

## Entities.Animals

| 旧配置键 | 设置项 | 默认值 | 生效说明 |
|---|---|---|---|
| `animal_ill_to_death_time` | 牲畜患病死亡时间（tick） | `144000` | 本体判定患病时累计，康复逐tick消退，达到时死亡；随实体保存，0禁用并清理病死计数。 |
| `breed_xp_chicken` | 鸡繁殖经验 | `15` | 只在真实繁殖成功且允许生物掉落时结算；0不提供经验。 |
| `breed_xp_sheep` | 羊繁殖经验 | `30` | 替换原生繁殖经验，不另外叠加一批经验球。 |
| `breed_xp_pig` | 猪繁殖经验 | `25` | 实际繁殖成功时给予的经验；0不提供经验。 |
| `breed_xp_cow` | 牛繁殖经验 | `45` | 牛及哞菇使用此值；其他未列物种保留原生规则。 |

## Misc

| 旧配置键 | 设置项 | 默认值 | 生效说明 |
|---|---|---|---|
| `log_players_interact_with_portal` | 成功使用传送门时广播 | `true` | 只在本体传送门真正完成传送后广播；目的地查询、失败或取消传送不广播。 |

## GameMechanics.MobSpawning

所有下列字段直接参与统一刷怪规则，均可在模组设置编辑。额度采用深浅独立预算，血月放大区块与日期相加后的总额度；自然拥挤阈值与分裂／召援局部上限分开。完整公式与迁移说明见[实时刷怪设置](spawning-settings.md)。

| 配置键 | 设置项 | 默认值 | 生效说明 |
| --- | --- | --- | --- |
| `hostile_spawn_grace_ticks` | 开局刷怪安全期（刻） | `0` | 所有维度共用主世界日历。默认 0，关闭保护。设为 13000 可保护到第 1 天入夜。保护结束后延长时限或回拨时间不会重新开启。 |
| `bat_rider_delay_days` | 蝙蝠骑士等待天数 | `0` | 怪物骑蝙蝠前需经过的完整游戏日数，按历史最高日期计算。默认 0，从首日允许生成。 |
| `extreme_mob_spawn_limit_day` | 极难怪物开始日期 | `1` | 所有极难生物及狂犬的自动生成总日期限制，与各自单独日期取较大值；按历史最高日期判断。玩家死亡的玩家僵尸豁免日期及开局平安期，生成蛋、命令与已有怪物不受影响。 |
| `ghast_spawn_limit_day` | 主世界恶魂开始生成日期（天） | `128` | 主世界恶魂开始生成日期（天），默认第128天；仍需满足血月夜晚等物种生成条件。 |
| `annihilation_skeleton_spawn_in_light` | 允许主世界湮灭骷髅在亮处生成 | `false` | 允许主世界湮灭骷髅在亮处自然生成。关闭使用物种原有光照检查；日期、空间与其他条件仍生效。 |
| `wandering_witch_spawn_chance_overworld` | 主世界女巫生成通过率（%） | `33` | 主世界流浪女巫自然生成通过率（%），默认33。0停止自然生成，100跳过此概率筛选；日期与其他条件仍生效。 |
| `wandering_witch_spawn_limit_day_overworld` | 主世界流浪女巫开始日期（天） | `65` | 主世界流浪女巫开始自动生成日期（天），默认第65天；与总日期限制取较大值，其他条件仍生效。 |
| `wandering_witch_spawn_limit_day_other` | 地底流浪女巫开始日期（天） | `65` | 地底流浪女巫开始自动生成日期（天），默认第65天；与总日期限制取较大值，其他条件仍生效。 |
| `wandering_witch_spawn_chance_underworld` | 地底女巫生成通过率（%） | `50` | 地底流浪女巫自然生成通过率（%），默认50。0停止自然生成，100跳过此概率筛选。 |
| `zombie_lord_spawn_frequency` | 僵尸领主生成权重 | `2` | 僵尸领主生成权重。0禁用对应自然池条目；保留其他召援或事件入口。 |
| `zombie_pigman_lord_spawn_frequency` | 僵尸猪人领主生成权重 | `1` | 僵尸猪人领主生成权重。0禁用对应自然池条目；不改变其他来源的生成。 |
| `annihilation_skeleton_spawn_frequency` | 湮灭骷髅生成权重 | `1` | 湮灭骷髅生成权重。0禁用对应自然池条目。 |
| `wandering_witch_spawn_frequency` | 流浪女巫生成权重 | `1` | 流浪女巫生成权重。0禁用对应自然池条目。 |
| `blood_moon_max_hostile_fraction` | 血月敌对生物总额度倍率 | `3` | 先将区块额度和日期额度相加，血月再乘此值，默认 3。深层随后应用独立倍率。 |
| `ancient_bone_lord_spawn_limit_day` | 主世界远古骷髅公爵开始日期 | `192` | 默认第 192 天在主世界解锁。自然生成仍需满足血月等条件，地底不受此日期限制。 |
| `mob_max_spawn_count_increase_per_day` | 日期刷怪额度增长系数 | `1` | 每个计入天数增加的敌对额度，默认 1。日期部分受增长上限限制，再计入血月倍率。 |
| `mob_max_spawn_count_chunk_base` | 每 128 区块基础刷怪额度 | `50` | 每 128 个有效区块的基础额度，默认 50。按区块数计算后向下取整，再加日期额度。 |
| `mob_max_spawn_count_day_minimum` | 计算额度的最低天数 | `100` | 默认 100。取当前日期和此值中的较大者，再乘每日增长系数。 |
| `mob_max_spawn_count_day_maximum` | 日期刷怪增长上限（0 不限） | `0` | 限制日期部分的增长额度。默认 0 表示不限。 |
| `deep_hostile_cap_multiplier` | 深层敌对额度倍率 | `2` | 深层敌对额度倍率，默认2。深层独立计数，普通与血月均在基础加日期额度后乘此值；0停止深层自然补怪。 |
| `natural_local_hostile_limit` | 普通自然刷怪拥挤阈值 | `8` | 普通自然刷怪附近拥挤阈值，默认8。超过阈值时跳过该玩家周围候选区块；深度与要塞修正继续生效，不限制分裂和召援。 |
| `full_moon_natural_local_hostile_limit` | 满月夜自然刷怪拥挤阈值 | `10` | 满月夜自然刷怪附近拥挤阈值，默认10。与普通阈值的深度修正取较大值，再应用要塞修正；不限制分裂和召援。 |
| `blood_moon_natural_local_hostile_limit` | 血月夜自然刷怪拥挤阈值 | `12` | 血月夜自然刷怪附近拥挤阈值，默认12。与普通阈值的深度修正取较大值，再应用要塞修正；不限制分裂和召援。 |
| `local_hostile_limit` | 普通分裂与召援局部上限 | `32` | 普通日期分裂与非遭遇战召援准入上限。玩家周围水平32格、垂直8格，默认32；0停止此类新增。自然刷怪使用单独的附近拥挤阈值，不移除已有怪物。 |
| `blood_moon_local_hostile_limit` | 血月分裂与召援局部上限 | `48` | 血月分裂与非遭遇战召援准入上限。玩家周围水平32格、垂直8格，默认48；0停止此类新增。自然刷怪使用单独的附近拥挤阈值。 |
| `hostile_spawn_groups` | 普通日期每区块生成组数 | `3` | 普通日期每轮每个有效区块的生成组数，默认 3。下界有 60% 概率额外加一组。设为 0 停止尝试。 |
| `blood_moon_hostile_spawn_groups` | 血月每区块生成组数 | `6` | 主世界血月每轮每个有效区块的生成组数，默认 6。设为 0 停止尝试。 |
| `hostile_spawn_attempts` | 每组敌对生成尝试次数 | `4` | 每组尝试次数，默认 4。主世界血月翻倍，下界加 1，保留相位蜘蛛特殊判定。设为 0 停止尝试。 |
| `hostile_spawn_interval_ticks` | 自然刷怪调度间隔（tick） | `1` | 默认 1，范围 1～72000。血月使用相同间隔。每轮仍需通过深浅层概率和拥挤检查。 |
| `deep_spawn_chance_percent` | 深层每轮刷怪通过率（%） | `10` | 每轮深层刷怪通过率（%），默认10。调度间隔后判定，之后仍应用随机节奏、密度及物种条件；0停止深层自然尝试。 |
| `surface_spawn_chance_percent` | 浅层每轮刷怪通过率（%） | `17` | 每轮浅层刷怪通过率（%），默认17。调度间隔后判定，之后仍应用随机节奏、密度及物种条件；0停止浅层自然尝试。 |
| `blood_moon_spawn_chance_multiplier` | 血月刷怪轮次概率倍率 | `1` | 血月刷怪轮次概率倍率，默认1。乘深浅层通过率，不改变每轮组数或额度；最终概率最多100%。 |
| `other_dimension_spawn_chance_multiplier` | 其他维度刷怪轮次概率倍率 | `0.25` | 主世界以外维度的刷怪轮次概率倍率，默认0.25。乘深浅层通过率，最终概率最多100%；0停止这些维度自然尝试。 |

### 极难生物独立日期

以下 44 项字段同属 `[GameMechanics.MobSpawning]`，位于 **生物与刷怪 → 上限与刷怪节奏**。各项接受 1～1000000 的整数，保存后新的自动生成检查立即采用新值。完成本次重置后，新修改的日期会保留。

实际允许出现日期 = `max(extreme_mob_spawn_limit_day, 该生物单独日期)`。流浪女巫使用上表已有的主世界／地底日期，不增加重复键。玩家僵尸没有独立日期项，玩家实际死亡生成时仍保留豁免。日期设置不创建缺失的自然入口，僵尸Boss等仍从原有事件入口出现。

| 配置键 | 生物 | 独立默认日期 |
| --- | --- | --- |
| `zombie_door_spawn_limit_day` | 僵尸盗贼 | `1` |
| `miner_zombie_spawn_limit_day` | 矿工僵尸 | `33` |
| `zombie_chaos_spawn_limit_day` | 混乱僵尸 | `1` |
| `zombie_fly_away_spawn_limit_day` | 大力士僵尸 | `1` |
| `zombie_ghast_spawn_limit_day` | 恶魂僵尸 | `33` |
| `zombie_jump_spawn_limit_day` | 倒立僵尸 | `1` |
| `zombie_knockback_spawn_limit_day` | 击退僵尸 | `1` |
| `zombie_invisible_look_up_spawn_limit_day` | 仰头僵尸 | `1` |
| `zombie_pumpkin_spawn_limit_day` | 万圣僵尸 | `1` |
| `zombie_iron_bucket_spawn_limit_day` | 铁桶僵尸 | `1` |
| `zombie_siege_spawn_limit_day` | 攻城尸 | `1` |
| `dragon_zombie_spawn_limit_day` | 龙头僵尸 | `1` |
| `random_zombie_spawn_limit_day` | 随机僵尸 | `1` |
| `fishing_rod_zombie_spawn_limit_day` | 大头僵尸 | `1` |
| `mirror_zombie_spawn_limit_day` | 镜像僵尸 | `33` |
| `zombie_caller_spawn_limit_day` | 唤尸 | `1` |
| `zombie_boss_spawn_limit_day` | 僵尸BOSS | `1` |
| `zombie_elite_lord_spawn_limit_day` | 僵尸精英领主 | `33` |
| `undying_zombie_emperor_spawn_limit_day` | 不朽尸皇 | `128` |
| `exchanger_spawn_limit_day` | 转移骷髅 | `64` |
| `mirror_skeleton_spawn_limit_day` | 镜像骷髅 | `1` |
| `skeleton_fast_arrow_spawn_limit_day` | 速射手骷髅 | `1` |
| `skeleton_knockback_spawn_limit_day` | 击飞骷髅 | `1` |
| `skeleton_lightning_spawn_limit_day` | 闪电骷髅 | `96` |
| `skeleton_floating_spawn_limit_day` | 漂浮骷髅 | `1` |
| `skeleton_blaze_spawn_limit_day` | 烈焰骷髅 | `33` |
| `wither_skeleton_arrow_spawn_limit_day` | 凋零骷髅射手 | `1` |
| `skeleton_elite_lord_spawn_limit_day` | 骷髅暴君 | `1` |
| `skeleton_zombie_spawn_limit_day` | 骷髅僵尸 | `1` |
| `run_creeper_spawn_limit_day` | 疾跑苦力怕 | `1` |
| `phase_creeper_spawn_limit_day` | 相位苦力怕 | `1` |
| `chaos_creeper_spawn_limit_day` | 混乱苦力怕 | `64` |
| `invisible_creeper_spawn_limit_day` | 隐形苦力怕 | `1` |
| `invisible_reversed_creeper_spawn_limit_day` | 隐形颠倒苦力怕 | `1` |
| `black_infernal_creeper_spawn_limit_day` | 黑暗地狱苦力怕 | `1` |
| `flash_creeper_spawn_limit_day` | 闪光苦力怕 | `1` |
| `wither_creeper_spawn_limit_day` | 凋零苦力怕 | `1` |
| `witch_lord_spawn_limit_day` | 女巫领主 | `96` |
| `red_ghoul_spawn_limit_day` | 红色食尸鬼 | `1` |
| `dark_iron_golem_spawn_limit_day` | 暗黑铁傀儡 | `1` |
| `zombie_lord_spawn_limit_day` | 僵尸领主 | `1` |
| `zombie_pigman_lord_spawn_limit_day` | 僵尸猪人领主 | `1` |
| `annihilation_skeleton_spawn_limit_day` | 湮灭骷髅 | `33` |
| `rabid_dog_spawn_limit_day` | 狂犬 | `1` |

## WorldGen.Nether

| 旧配置键 | 设置项 | 默认值 | 生效说明 |
|---|---|---|---|
| `nether_adamantium_max_count_per_chunk` | 下界艾德曼矿脉尝试次数／区块 | `4` | 只影响新生成区块；这是候选矿脉次数，不是最终矿石方块数量。 |
| `nether_adamantium_max_count_per_vein` | 下界艾德曼矿脉尺寸 | `3` | 只影响新生成区块；受地形、替换目标与原生矿脉算法影响。 |

## 本体管理的矿物与地形参数

原JSON中主世界、地底世界各8种矿物的32个频率／概率键，统一对应主模组的高级TOML字段；常用页面按本次要求仅显示倍率，原始候选与概率留在高级TOML参数中。`*_frequency_*` 对应每区块候选次数 `candidates`，`*_chance_*` 对应候选通过概率 `chance_percent`；这里的“频率”是候选次数，不是互相竞争的矿物权重。路径分别为 `overworld_generation.<矿物>.candidates`／`chance_percent` 与 `underworld_generation.<矿物>.candidates`／`chance_percent`。

| 矿物路径名 | 原主世界频率／概率键 | 原地底频率／概率键 |
|---|---|---|
| `copper` | `copper_frequency_overworld`、`copper_chance_overworld` | `copper_frequency_underworld`、`copper_chance_underworld` |
| `silver` | `silver_frequency_overworld`、`silver_chance_overworld` | `silver_frequency_underworld`、`silver_chance_underworld` |
| `iron` | `iron_frequency_overworld`、`iron_chance_overworld` | `iron_frequency_underworld`、`iron_chance_underworld` |
| `gold` | `gold_frequency_overworld`、`gold_chance_overworld` | `gold_frequency_underworld`、`gold_chance_underworld` |
| `mithril` | `mithril_frequency_overworld`、`mithril_chance_overworld` | `mithril_frequency_underworld`、`mithril_chance_underworld` |
| `lapis` | `lapis_frequency_overworld`、`lapis_chance_overworld` | `lapis_frequency_underworld`、`lapis_chance_underworld` |
| `diamond` | `diamond_frequency_overworld`、`diamond_chance_overworld` | `diamond_frequency_underworld`、`diamond_chance_underworld` |
| `adamantium` | `adamantium_frequency_overworld`、`adamantium_chance_overworld` | `adamantium_frequency_underworld`、`adamantium_chance_underworld` |

本体分别提供主世界和地底世界的矿物倍率，路径为 `overworld_ores.<矿物>` 与 `underworld_ores.<矿物>`。地底还可调整砾石、红石及虫蚀方块。倍率 0 禁用生成，0.5 将候选次数减半，2 将候选次数加倍。实际候选数为高级候选数乘倍率，之后按每个候选的通过率筛选一次。旧 JSON 样例的数值不会自动导入。矿物调整只影响新生成的区块。

主世界艾德曼的原生高级候选次数默认0，因此仅把倍率设为1或2不会生矿；需要先在高级TOML中将 `overworld_generation.adamantium.candidates` 设为正数，并保持概率与倍率非0。旧 `overworld_adamantite_ore` 的开关用途由这里的0／正数候选设置承担。

红钻矿石可在 MITE 本体的「矿石生成设置 → 地底世界」调整生成倍率和高度。在本体设置首页搜索「红钻矿石」也可打开候选次数和通过率设置。使用 `config/mite-common.toml` 时，倍率键为 `underworld_ores.red_diamond`，候选次数和通过率位于 `underworld_generation.red_diamond`。默认每区块一次候选、通过率 100%、倍率 1、高度 `[131,274]`。调整只影响新生成的区块。

`underworld_mantle_block_offset` 没有单独加入这些扩展设置；地底世界保留本体当前地形与高度规则。下界艾德曼的两个扩展旧键保留名称，实际控制候选矿脉尝试次数及矿脉尺寸，不能理解成每区块最终矿石方块数量。世界生成继续保留原有替换目标、高度、弃矿概率和群系筛选。

自动回归入口：`./gradlew runGameTestServer -PmodernIteGameTestDirectory=run-config-gametest`；客户端独立界面检查：`./gradlew runClient -PmodernIteConfigAudit=true`。客户端检查只在隔离目录打开设置页，不载入玩家世界。

## 本次验证（2026-10-19）

提交前从暂存区独立导出配置功能源码，构建、27项JUnit和208项GameTest通过。原有拟态僵尸修改保留在工作区，未纳入配置功能提交；下述212项是包含该独立修改的工作区组合验证结果。

扩展27项JUnit、本体1644项JUnit、212项扩展GameTest和1932项本体GameTest已通过。覆盖真实渐进伤害与征服者共用计数及PvP回归、成功伤害后的缴械、原生窒息与钓鱼经验、地底两阶段／下界计时和复制、宝石献祭、金苹果用时、全套保护V减伤、成功门户广播、独立升级炉交易与进度保存、牲畜病死／繁殖经验、羊毛交易以及高级矿物候选与倍率控制。

此前的客户端审计在 320×240 和 854×480 下保存了 14 张设置页截图，验证矿物倍率、跨维度草稿、无效输入校验、还原与持久化。金属升级炉保留 5 张中文截图，验证两种菜单的进度同步、JEI 两项升级配方、机器催化剂、U／R 查询与箭头入口。设置页审计位于 `build/verification/config/`，升级炉审计位于 `build/verification/metal/`。

打包检查确认本体1324个生产类、938份资源JSON，以及扩展228个生产类、538份资源JSON逐字节匹配编译与资源处理结果；未内嵌测试类或JEI实现。

联机验证覆盖服务端权限方向、快照编解码及断连清理入口；尚未做独立客户端和服务器双进程多人实测，上述客户端审计不替代该验证。

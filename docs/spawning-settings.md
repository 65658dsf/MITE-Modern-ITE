# 实时刷怪设置

开发者 NingMeng123。适用于配套更新后的 MITE: Modern 和 Modern ITE。

在 **MITE: Modern → 配置 → 生物与刷怪 → 上限与刷怪节奏** 中可调整刷怪额度、日期、拥挤阈值、轮次概率和物种出现条件。安装 ITE 后，此页使用 ITE 提供的刷怪设置和默认值。同一分区中的“ITE 怪物刷新权重”可调整物种在自然候选池中的权重。

分页和缩放窗口会保留草稿，数值校验通过后才能保存，取消会放弃草稿。单机保存到 `config/modern_ite-common.toml` 后，下次调度读取新值。联机时，客户端显示服务端同步值，具备权限的管理员可以修改统一刷怪规则。降低额度只影响后续生成，已有怪物和开局平安期继续按原规则处理。

自然候选权重支持0至1000000的有限小数，例如`modern_ite:zombie_chaos=2.5`，保存、服务器同步与实际选怪都保留小数，不取整。旧整数写法继续有效；清空沿用原候选权重，0移除整个候选族，未知ITE实体ID的设置仍会保存。负数、NaN、Infinity与超上限数值会被拒绝。权重随后仍乘自然生成倍率，不绕过入口、日期、维度和数量限制；旧`spawn_frequency`整数配置的类型保持不变。

开局刷怪安全期由 `[GameMechanics.MobSpawning]` 下的 `hostile_spawn_grace_ticks` 控制，所有维度共用主世界日历。默认关闭保护（0）。设为 13000 可保护到第 1 天入夜，`24000` 表示保护一个完整游戏日，`72000` 表示保护三个完整游戏日。可以在保护期间调整时长。一旦存档记录了保护结束，调长时限或回拨时间都不会重新开启保护。

现代原生生物保留本体合并的群系与结构候选，并执行共同的开局平安期和人口准入。新袭击成员实际入场失败时会撤销其波次、队长和总血量登记，避免未生成的成员阻止袭击推进。监守者等使用原生 `SpawnUtil` 的入口会根据实体是否实际入场返回结果，失败实体释放人口预留，后续尝试可继续执行。

一次性结构居民在准入受限时保存在主世界的延迟结构居民数据中，目标区块加载且条件满足后重试。末地城潜影贝和冰屋地下室僵尸村民会记录结构来源，按原生已保存状态恢复。真正结构放置通过 `WorldGenRegion` 创建的新敌对居民也统一等待主线程人口检查，已完成的最终化状态随 NBT 保存，回放使用该状态。作用域覆盖结构生成和 `/place structure`，独立模板放置使用原生入口。

单装本体保留 R196 刷怪规则。加载 ITE 才启用极难 LH 的敌对自然生成规则，并在首次加载时重置两份配置中的刷怪数值。

## 数量额度与默认值

下列自然刷怪参数位于 `[GameMechanics.MobSpawning]`；召援与刷怪笼键沿用原有分类。有效区块数 `C` 按多人覆盖区块的并集计算；当前显示日期 `D` 从第1天起计算，与下文按历史最高日期判断的物种解锁分开。

```text
日期额度 G = max(最低天数, D) × 每日增长
若日期上限 > 0，则 G = min(G, 日期上限)
区块额度 B = floor(区块基础值 × C / 128)
浅层额度 = floor(floor(B + G) × 血月倍率)
深层额度 = floor(浅层额度 × 深层倍率)
```

非血月时倍率为 1。没有有效区块或仍在自定义开局保护期时额度为 0。深浅层独立计数，包含同 tick 已准入、尚未加入世界的实体。已离开模拟距离且无需持久化的自然怪物暂不占用额度。

| 配置键 | 默认值 | 作用 |
| --- | --- | --- |
| `mob_max_spawn_count_chunk_base` | 50 | 每128个有效区块的基础额度 |
| `mob_max_spawn_count_increase_per_day` | 1 | 当前显示日期每一天增加的额度 |
| `mob_max_spawn_count_day_minimum` | 100 | 计入每日增长的最低天数 |
| `mob_max_spawn_count_day_maximum` | 0 | 日期附加额度上限；0不限 |
| `blood_moon_max_hostile_fraction` | 3 | 乘区块与日期相加后的额度 |
| `deep_hostile_cap_multiplier` | 2 | 整个深层额度倍率；深浅分别计数 |
| `hostile_spawn_groups` | 3 | 普通日期每区块每轮生成组数 |
| `blood_moon_hostile_spawn_groups` | 6 | 血月每区块每轮生成组数 |
| `hostile_spawn_attempts` | 4 | 每组尝试次数，血月翻倍，下界加 1，相位蜘蛛有独立规则 |

以 289 个有效区块为例，普通日期前 100 天的浅层、深层额度为 212 和 424，第 32 天血月为 636 和 1272。实际生成数量还取决于区块和位置检查。把组数或每组尝试次数设为 0 会暂停相应的自然生成，已有怪物保留。

## 拥挤与调度

自然刷怪和分裂、召援分别检查局部数量。

| 配置键 | 默认值 | 可填范围 | 实际作用 |
| --- | --- | --- | --- |
| `natural_local_hostile_limit` | 8 | 0～1000000整数 | 普通自然刷怪附近拥挤基值 |
| `full_moon_natural_local_hostile_limit` | 10 | 0～1000000整数 | 满月夜自然拥挤阈值 |
| `blood_moon_natural_local_hostile_limit` | 12 | 0～1000000整数 | 血月夜自然拥挤阈值 |
| `deep_hostile_cap_multiplier` | 2 | 0～1000 | 深层独立额度倍率 |
| `hostile_spawn_interval_ticks` | 1 | 1～72000整数 | 敌对自然刷怪调度间隔，单位tick |
| `deep_spawn_chance_percent` | 10 | 0～100 | 每轮深层通过率，单位% |
| `surface_spawn_chance_percent` | 17 | 0～100 | 每轮浅层通过率，单位% |
| `blood_moon_spawn_chance_multiplier` | 1 | 0～100 | 血月轮次概率倍率 |
| `other_dimension_spawn_chance_multiplier` | 0.25 | 0～100 | 主世界外维度轮次概率倍率 |

主世界普通拥挤基值继续按深度修正；满月夜或血月夜取对应阈值与深度修正值的较大者，再应用原有要塞接近度修正。主世界外使用普通基值。附近怪物数量超过最终阈值时，跳过该玩家整个候选区域。阈值控制新增自然刷怪，不是场上硬上限，已有怪物仍可移动过来。

默认每刻调度一次，主世界深层、浅层基础通过率分别为 10% 和 17%，再应用原版随机节奏。地底使用 0.25 倍，实际每刻为 2.5% 和 4.25%。不叠加本体单装时的地底 1.2 倍或血月半间隔。普通日每轮每个合格区块尝试 3 组，每组 4 次。主世界血月为 6 组，每组 8 次，散布范围从 6 增至 8，每区块成功数量上限翻倍。下界普通日有 60% 概率多一组，每组 5 次。

离玩家 48 格外的起点，普通日跳过 1/2，主世界血月跳过 1/4。主世界和地底的脚部、头部都全黑时，玩家最小距离为 8 格，其他情况为 24 格。主世界血月改用 12 和 32 格。世界出生点始终保留 24 格。主世界白天用短距离露天检查排除户外亡灵。夜间户外通过率在普通夜、满月、新月、蓝月和血月依次为 1/4、1/3、1/6、1/54 和 100%。蓝月仍检查天空光。

主世界负高度归入深层，地底按旧版 256 层映射现代高度。保留当前群系、现代物种放置检查与服务器可模拟区块限制。

## 极难怪物日期与物种参数

首屏“极难怪物开始日期”对应 `extreme_mob_spawn_limit_day`，默认1。除玩家僵尸外，每种极难生物与狂犬均有独立日期设置，共44项；流浪女巫继续使用已有主世界／地底两项日期。总日期与单项日期均可填1～1000000整数，实际允许出现日期为两者中的较大值，按主世界历史最高日期判断。该检查统一覆盖自然池、刷怪笼、转换、骑手、召援和事件入口；普通刷怪笼和试炼刷怪笼在自然刷怪数量或玩家附近敌对生物数量达到上限时仍可出怪。开局平安期和物种解锁日期仍生效，普通刷怪笼仍检查笼旁同类数量，试炼刷怪笼仍按波次控制同时存活的怪物数。命令、生成蛋和已有存档实体保留，时间回拨不会重置解锁进度。

地底沿用基础群系及地底群系的双重追加规则。同一极难物种的两笔权重先合并，例如铁桶僵尸在主世界权重为 20，在地底为 40。手动指定绝对权重时只覆盖一次。龙头僵尸和骷髅暴君默认第 1 天即可出现。

自然候选以R196与老ITE基础池为依据，再在门槛后加入额外Extreme候选；末地、蘑菇群系、女巫小屋和下界要塞仍保留各自特殊池。玩家僵尸与拆笼挑战僵尸Boss维持事件入口，不进入自然池。下界保留僵尸猪人领主独立候选。普通猪人组被选中后，默认有 1/5 概率替换为领主。

| 配置键 | 默认值 | 作用 |
| --- | --- | --- |
| `ghast_spawn_limit_day` | 128 | 主世界恶魂开始日期，仍需血月夜晚等条件 |
| `ancient_bone_lord_spawn_limit_day` | 192 | 主世界远古骷髅公爵自动生成日期，仍需血月等条件 |
| `wandering_witch_spawn_limit_day_overworld` | 65 | 主世界流浪女巫开始日期 |
| `wandering_witch_spawn_limit_day_other` | 65 | 地底流浪女巫开始日期 |
| `wandering_witch_spawn_chance_overworld` | 33 | 主世界流浪女巫自然通过率（%） |
| `wandering_witch_spawn_chance_underworld` | 50 | 地底流浪女巫自然通过率（%） |
| `annihilation_skeleton_spawn_in_light` | false | 是否放宽主世界湮灭骷髅的光照检查 |

例如总限制设10天、铁桶僵尸单独设5天，它仍须等到第10天；单独设15天时则须等到第15天。新键采用 `<实体ID>_spawn_limit_day`，例如 `zombie_iron_bucket_spawn_limit_day`、`witch_lord_spawn_limit_day` 和 `rabid_dog_spawn_limit_day`。原先写死的物种日期改为默认值：普通种类默认1，矿工／恶魂／龙头／镜像僵尸、僵尸精英领主、烈焰骷髅及骷髅暴君默认33，转移骷髅和混乱苦力怕默认64，闪电骷髅和女巫领主默认96，不朽尸皇默认128；湮灭骷髅默认33。上述独立日期均可降低或提高，流浪女巫两项默认65。完整键名和默认值见[玩法配置表](configuration.md#极难生物独立日期)。调整日期或通过率不绕过维度、空间与其他物种条件，也不为事件Boss创建自然入口。

## 玩家僵尸、分裂与召援

玩家僵尸不提供独立日期项。玩家实际死亡时独立按5%判定玩家僵尸，即使尚未到总日期限制或仍在开局平安期也可能生成。它不进入自然池，保留原局部密度准入。未抽中或生成失败时正常掉落物品；成功时由玩家僵尸接管实际死亡掉落并保存，不会因远离玩家、和平难度而自然消失，也不会被环境或其他生物伤害杀死，保存重载后继续保留，玩家击杀后只释放一次。黑暗地狱苦力怕直接炸死玩家同样按5%判定；成功时由玩家僵尸保管真实死亡物品，未生成或生成失败时正常落地。

苦力怕与骷髅的分裂机制完整保留：默认3%获得分裂特性，生成6～8只同种小型个体，保留现有体型与属性缩放，幼体不会再次分裂。骷髅仍受 `compressed_skeleton` 开关、`compressed_skeleton_expand_count` 数量中值（默认7，实际±1）和初始停滞时间控制。

| 配置键 | 默认值 | 作用 |
| --- | --- | --- |
| `local_hostile_limit` | 32 | 普通日期分裂与非遭遇战召援的局部准入上限 |
| `blood_moon_local_hostile_limit` | 48 | 血月分裂与非遭遇战召援的局部准入上限 |
| `giant_zombie_spawn_zombie_cooldown` | 1200 | 巨型僵尸召援间隔，单位tick |
| `mob_spawner_speed_up_with_players` | true | 玩家近场刷怪笼加速 |
| `mob_spawner_extra_delay_reduction` | 2 | 加速时每tick额外减少的冷却tick；0使用原生速度 |

32／48在玩家周围水平32格、垂直8格范围检查，与自然刷怪的8／10／12阈值分开。分裂仍遵守每主人最多8只存活随从、平安期、日期与碰撞条件，空间或额度不足时数量可能减少。64格追踪、巨型僵尸召援及刷怪笼正在运行的倒计时读取相应配置。

流浪女巫和女巫领主各自计算蝙蝠、蜘蛛和洞穴蜘蛛的召唤数量。每次合计最多召唤 4 只，成功后冷却 15 秒（300 tick）。每名流浪女巫累计最多召唤 8 只，每名女巫领主累计最多召唤 12 只。仅成功生成的随从计入累计数量，随从死亡不返还次数，读档保留已用数量和剩余冷却。女巫领主召唤流浪女巫、普通女巫召狼仍按原有规则处理。

## 权重与旧配置迁移

四项 `*_spawn_frequency` 调整对应ITE候选原始权重，0关闭该自然候选。

| 配置键 | 默认值 |
| --- | --- |
| `zombie_lord_spawn_frequency` | 2 |
| `zombie_pigman_lord_spawn_frequency` | 1 |
| `annihilation_skeleton_spawn_frequency` | 1 |
| `wandering_witch_spawn_frequency` | 1 |

“ITE 怪物刷新权重”页面直接填写0～1000000的有限数值，支持2.5、0.125等小数；留空使用各池原始值，0移除候选。权重只决定同池相对份额，不增加额度或绕过日期，也不会给玩家僵尸、事件Boss新增自然入口。

编辑或还原某个实体的绝对权重时，清除该实体旧 `natural_spawn_rates` 倍率，避免重复缩放；未编辑和未知ITE ID的数据继续参与导出、登录同步与热重载。

加载新版 ITE 时，本体 `mite-common.toml` 的 `[monster_spawning]` 与扩展 `modern_ite-common.toml` 的 `[GameMechanics.MobSpawning]` 分别执行一次重置，包括手动调整的日期、间隔、数量、概率、物种倍率和绝对权重。两个区段内的 `extreme_lh_spawning_migrated` 标记分别记录完成状态，其他区段不参与本次迁移。后续再修改的值会保留。只替换其中一份为未迁移文件时，仅重置该文件。单装本体不会触发重置。

本体区段恢复本体默认参数并清空物种倍率和权重。安装 ITE 后，实际调度使用扩展区段的间隔、通过率和额度。以下示例用于迁移后的自定义调整。

```toml
[GameMechanics.MobSpawning]
extreme_mob_spawn_limit_day = 10
zombie_iron_bucket_spawn_limit_day = 5 # 实际第10天允许出现
witch_lord_spawn_limit_day = 15 # 实际第15天允许出现
mob_max_spawn_count_chunk_base = 50
mob_max_spawn_count_day_minimum = 100
mob_max_spawn_count_day_maximum = 0
mob_max_spawn_count_increase_per_day = 1.0
blood_moon_max_hostile_fraction = 3.0
deep_hostile_cap_multiplier = 2.0
natural_local_hostile_limit = 8
full_moon_natural_local_hostile_limit = 10
blood_moon_natural_local_hostile_limit = 12
hostile_spawn_interval_ticks = 1
deep_spawn_chance_percent = 10.0
surface_spawn_chance_percent = 17.0
blood_moon_spawn_chance_multiplier = 1.0
other_dimension_spawn_chance_multiplier = 0.25
hostile_spawn_groups = 3
blood_moon_hostile_spawn_groups = 6
hostile_spawn_attempts = 4
natural_spawn_rates = []
natural_spawn_weights = ["modern_ite:zombie_lord=2.0"]
```

## 验证记录

本轮实际构建、自动测试、客户端审计与包校验结果统一记录在[验收记录](verification.md)。自动调度与密度夹具不代替真实地形、生存战斗或多人长期试玩。

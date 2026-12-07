# 自动验证与游戏内验收

## 凋零宝藏立体模型与开箱动画补全（2026-11-04）

开发署名：NingMeng123。凋零宝藏由初版平面图标和即时开奖改为原生 3D 黑石骨饰宝箱：124 个有体积的立方体，箱体 74 个、盖子 50 个，真实空腔与后铰链。复用宝石箱的双手开盖、翻找和取奖动画；第 36 tick 同步并展示实际奖励，第 56 tick 扣一个宝藏并发放，概率不变。奖励预览使用原版不可变 `ItemContainerContents` 网络组件；满背包发奖使用本体的 `insertWithoutDiscard`，真实创造模式也不会吞掉奖励。

40 项 JUnit 与 WitherPlus 0.1.1、EnderDragonPlus 0.2 环境下的 351 项 GameTest 全通过（`build/verification/wither-treasure/server2.log`）。覆盖原宝石箱回归、宝藏完整数量和附魔的显奖／结算一致、显奖前后中断、跨箱与双手互斥、死亡／丢弃／登出／维度／克隆、真实创造模式和满背包。

独立客户端 `modernIteWitherTreasureAudit=true` 实际 OpenGL 绘制检查通过，报告 `build/verification/wither-treasure/client-audit.json` 的状态为 `passed`、失败列表为空。验证背包立体显示、第一／第三人称、左右惯用手与主副手、三种奖励各八阶段；原生模型有 744 个四边形，开盖角从 0 到 100 度，并有实际像素变化。保存了 56 帧连续动画和截图，已肉眼检查。预览 `build/verification/wither-treasure/wither-treasure-opening.gif` 由实际 GPU 帧以 20 FPS 编码，未使用示意模型代替游戏渲染。

在用户确认退出游戏后备份并安装新版 ITE，版本保持 0.3.0，SHA-256 为 `6db3594f0350b69c0ee110042be3f0dd6210684e65992541ad347f92a88c29f5`；旧 ITE 备份在版本目录 `.codex-backups/wither-treasure-3d-2026-11-04/modern-ite-0.3.0.before-6291b47d0a48.jar`。安装本体仍与上轮通过客户端验证的配套本体逐字节一致。未操作用户存档。

## 客户端本体配套修复（2026-11-04 23:00）

开发署名：NingMeng123。用户报告 `crash-2026-11-04_22.58.04-fml.txt`：`IteConfigClient.register:30` 缺少 `ConfigSearchIndex`。此前仅安装新 ITE，用户目录中的同名 0.3.0 本体仍是旧构建；旧包还缺少 `ConfigSearchIndex$Entry`、`SingleConfigValueScreen` 及 `MonsterSpawnSettingsScreen.setSearchQuery(String)`。只绕过第一处调用不能解决后续设置页面缺口。

已备份并安装本地配套本体 `mite-0.3.0.jar`，保持版本号不变。旧包 SHA-256 为 `413a19ed5e0e0be3a3549e896e98ff943605a8227beb564154b25dda06e85b7e`，备份在整合包版本目录 `.codex-backups/client-api-pair-2026-11-04/mite-0.3.0.before-413a19ed5e0e.jar`；新包 SHA-256 为 `02f03afe86c9db494be9b9923cd3bf6515d1f64dba15e7652c2ba4f90a6b9550`。本体与 ITE 的安装文件均已逐字节核对本地构建。

使用配套本体、ITE、WitherPlus 0.1.1、EnderDragonPlus 0.2，在 `build/verification/client-api-pair/run` 独立启动客户端，并运行设置界面检查；结果 `passed`、失败列表为空，生成 28 张界面截图。日志为 `build/verification/client-api-pair/client.log`，报告为 `build/verification/config/client-audit.json`。只检查独立测试客户端，不进入用户存档。用户需关闭原错误界面并重启游戏加载新的本体。

## 凋零宝藏、特殊头召唤与极难 Boss 生命（2026-11-04）

开发署名：NingMeng123。普通与强化凋零均为 1300 生命，末影龙为 7500，取值已核对旧版极难的生命注入。强化凋零固定额外掉五个宝藏；普通头仅召唤普通技能的凋零，实际阵列含 WitherPlus 特殊头才启用强化技能和宝藏。奖励概率及实现说明见 [凋零宝藏](wither-treasure.md)。

`build` 的 40 项 JUnit 通过；无 Plus 环境 `modern_ite,modern_ite_wither,modern_ite_boss` 的 344 项服务端 GameTest 全通过，日志 `build/verification/wither-native/run2.log`；WitherPlus 0.1.1 + EnderDragonPlus 0.2 环境的 15 项专项全通过，日志 `build/verification/wither-plus/run4.log`。真实物品摆头验证普通／特殊／邻近无关特殊头；实际死亡事件验证五个宝藏、下界之星保留、环境与玩家击杀及抢夺 0/10。还覆盖六档概率、实际宝石等级／钻石范围、单附魔满级书、禁用和上限配置、满背包、最后一个宝藏、创造消耗、冷却、原生存档标记和受伤比例保持。

562 个主资源 JSON 校验通过。图标经内置 image_gen 处理透明背景、缩为 128×128，已检查 alpha 和图片，记录在 [图标来源](wither-treasure-art.md)。已备份替换用户整合包的 ITE JAR，构建与安装文件 SHA-256 一致；发布包不包含依赖或 GameTests。本轮验证范围为服务端和资源检查，未启动整合包客户端。

## 肉眼可见的流动彩色玻璃渐变（2026-10-29）

开发署名：NingMeng123。上版18%暖冷色漂移过轻，改为玻璃正面完整、连续的彩色色相循环，约12秒一轮；同一颗星的不同局部位置也使用不同颜色，形成会流动的面内渐变。正面饱和度84%、明度100%，中心高光只混白6%，alpha108～124，既有颜色变化又能透底。侧壁、细轮廓与斜边固定保留宝石类型色；六芒星浅浮雕、独立不定时闪光、5×5布局及稳定随机25颗继续保留。当前规格见 [玻璃六芒星显示](chest-gem-display.md)。

在独立冻结源码 `build/verification/rainbow-glass-stars-20261029/source/` 构建，38项JUnit及全部GameTest源码编译通过。原生 `native/client-audit.json` 和Sodium／EMF／ETF／Iris（关闭光影）／Cloth Config／Punchy兼容客户端 `compat/client-audit.json` 均为 `passed`、失败列表为空；日志为同任务目录 `native.log` 与 `compat.log`。

本轮增加明显程度的实机验收：取60／120／180 tick的相同呼吸相位，并排除独立闪光，观察到177个星饰区域像素变化，其中68个像素的单通道差超过40，最大差92；不再用少量微弱像素变化作为通过条件。实际单帧正面有13种顶点颜色，完整周期每个通道至少跨度215，每四分之一tick最大步进2。三个时刻正面alpha均为114，侧壁／轮廓／斜边RGB逐顶点不变，确认面内渐变、时间变色与类型轮廓各自成立。既有立体几何、透明、随机选择、装备来源、类型阶级、姿态、盔甲架、振金星光和独立闪光回归通过。

交付 `build/delivery/rainbow-glass-stars/modern-ite-0.2.18.jar` 为1735052字节，SHA-256 `93faee6cfb1414c98244b2776b632af2718edb62668b08c7b4a7b8e327ebb92b`；`package-audit.json` 完整核对355个生产类及757份处理资源，支持Windows长路径，均与编译输出逐字节一致，无测试类或嵌套JAR。相对上一交付只改变 `ChestGemLayer` 类族。三倍局部动态预览 `rainbow-glass-stars-detail.gif` 为60帧真实GPU图像、12秒、5fps；没有改变游戏内星饰尺寸。本轮不改玩法、本体或版本设置，沿用既有36项服务端结果。

## 玻璃六芒星、浅浮雕轮廓与缓慢渐变（2026-10-29）

开发署名：NingMeng123。按最新外观要求，六芒星增加薄侧壁、细窄轮廓、斜切亮边与略隆起的正面切面。外侧平面尺寸及5×5排列保持，中心取消暗底，正面alpha约84～100，呈现能透出胸甲纹理的玻璃观感。各面的真实法线参与光照，侧视能看到约0.128模型像素的浅厚度；光晕与独立闪光同步前移到最高点前。类型基色以18%暖／冷色混合、约12秒周期连续渐变，邻星错相；保留原五件装备来源、超过25颗的稳定随机选择、类型辨识与独立不定时闪光。当前规格见 [玻璃六芒星显示](chest-gem-display.md)。

为保证编译输出独立，本轮从当前已提交基线 `3a5502b` 冻结源码，在 `build/verification/glass-stars-20261029/source/` 编译。构建、38项JUnit及全部GameTest源码编译通过。该目录下的原生 `native/client-audit.json` 与Sodium／EMF／ETF／Iris（关闭光影）／Cloth Config／Punchy兼容客户端 `compat/client-audit.json` 均为 `passed`，失败列表为空；日志为同任务目录 `native.log`、`compat.log`。

新增 `embossed_hexagram_relief` 从实际发射几何核对侧壁、窄环、斜面与正面各48顶点，每星主体192、光效160，总352顶点，25星8800顶点。实机测得浅侧壁／斜面／中心凸起深度分别约0.788／1.463／1.800渲染单位，有19种单位法线方向；窄斜边的亮暗RGB总值差130，轮廓附近41个像素明确变化。六个长尖和1/√3轮廓比仍通过。

新增 `glass_color_gradient` 校验十种类型都缓慢变化、相位错开，每四分之一tick单通道最大变化1。实机选取60／120／180 tick的相同呼吸光相位、且单颗闪光为0的三个时刻，颜色变化造成82个星饰区域像素改变，三个时刻正面alpha均为90，避免将呼吸或闪光误算成渐变。透底、十种类型、同类型不同阶级、随机选取及顺序、主手切换、下蹲／转身、隐身、盔甲架、独立闪光和振金星光回归全部通过。

原生完整渲染器另以三倍视图放大重渲染60帧胸口近景，没有改变实际游戏星饰尺寸。交付目录中的 `glass-stars-detail.gif` 为12秒、5fps的实机局部预览，`glass-stars-detail.png` 为静态近景，`glass-stars.png` 为正常全身视图。

成品 `build/delivery/glass-hexagram-stars/modern-ite-0.2.18.jar` 为1734947字节，SHA-256 `5678efec498659f5c213ee907b1b765ed1ffbd9dd2bbb59e71bee9393e40f819`。`package-audit.json` 确认355个生产类、757份处理资源与冻结编译输出逐字节一致，无测试类或嵌套JAR。相对上次交付包，差异仅为本轮 `ChestGemLayer` 类族及当前基线已提交的时间领主挂钟类族，未混入其他改动。本轮仅改显示，沿用既有36项服务端结果，未重复运行服务端，未修改本体或版本设置。

## 六芒星与逐颗独立不定时闪光（2026-10-29）

开发署名：NingMeng123。胸前小五角星改为六芒星，保持0.07尺寸、5×5布局、十种宝石颜色、五件装备来源及超过25颗的稳定随机选取。每颗独立约隔2.5～7秒闪亮一次，单次约0.45秒，快速亮起后柔和消退；闪时出现偏白亮心和细X形光芒，未闪时闪光网格完全透明。取消整排扫光，保留低强度呼吸光。当前规格见 [胸前宝石勋章](chest-gem-display.md)。

构建、38项JUnit及全部GameTest源码编译通过。原生 `build/verification/chest-gems-20261029/client-hexagram-flashes/client-audit.json` 与Sodium／EMF／ETF／Iris（关闭光影）／Cloth Config／Punchy兼容客户端 `client-hexagram-flashes-compat/client-audit.json` 均为 `passed`，失败列表为空；日志为同名 `.log`。实际发射轮廓验证每颗12个交替顶点、6个长尖，内外半径比为1/√3；每星主体96、光晕96、亮心与光芒64，共256顶点，满25颗为6400顶点。

独立闪光报告为 `independent_hexagram_flashes`：固定身份的25颗星在60秒时序采样中均有各自不同、且间隔不固定的起闪序列，实测间隔54～140 tick。实机在185.5 tick验证第0颗闪峰且其余7颗闪光alpha精确为0；单星前／峰／后截图中闪光alpha为0／220／0，峰值改变182个星饰区域像素，18个中心像素明显变亮。三个上升期的分数tick采样alpha依次为110、163、204，验证连续淡入。普通半透明状态单星中心九个像素仍透出底甲差异；各装备来源、40选25、类型与阶级、下蹲／转身、隐身、盔甲架及振金星光回归通过。动态预览由60帧真实GPU画面封装为12秒、5fps的 `build/delivery/hexagram-gem-flashes/hexagram-flashes.gif`。

首轮兼容启动在共享编译输出遇到既有 `ExtremeLifeEvents.class` 缺失，记录保留为 `client-hexagram-flashes-compat-initial.log` 及该客户端的初轮崩溃报告。为避开同时进行的其他开发，以提交 `720f615` 导出独立源码，仅覆盖本轮星饰代码、审计与既有版本设置，在 `build/verification/hexagram-isolated-20261029/source/` 完成独立构建及兼容复验。导出时还原未改资源的Windows换行后，全部类及资源文件与首次原生验证包逐字节相同；成品只存在ZIP目录条目差异，未混入并行功能。

成品 `build/delivery/hexagram-gem-flashes/modern-ite-0.2.18.jar` 为1729677字节，SHA-256 `eba9b37f9f4621734042c3c67749b5c3754ad326ff2b0fc3efba315093bcd918`。同目录 `package-audit.json` 确认354个生产类、756份处理资源匹配独立编译输出，且包内全部文件与原生验证包相同，无测试类或嵌套JAR；较上版仅 `ChestGemLayer` 类族改变。此次只改客户端外观，沿用既有36项服务端结果，未重复运行服务端，未修改本体或版本设置。

## 全装备宝石集中胸口、随机25颗与动态流光（2026-10-29）

开发署名：NingMeng123。当前按用户最新要求，将四件护甲与当前主手武器／工具的实际镶嵌宝石集中显示在胸前，每排五颗、最多五排；头、腿、脚和武器本体不绘制星饰。每颗缩至0.07，半透明类型色保留，并增加斜向流光与尖角闪烁，原三秒呼吸光继续保留。超过25颗时无放回随机抽取25个实际孔位，同一角色及相同镶嵌内容保持选择稳定，无分页或按时间重新抽取。当前规格以本节及 [胸前宝石勋章](chest-gem-display.md) 为准，下文为历史记录。

构建、38项JUnit及全部GameTest源码编译通过。原生 `build/verification/chest-gems-20261029/client-combined-medals/client-audit.json` 与装载Sodium 0.8.13／EMF 3.3.12／ETF 7.2.6／Iris 1.8.14（关闭光影）／Cloth Config／Punchy的 `client-combined-medals-compat/client-audit.json` 均为 `passed`，失败列表为空，日志为同名 `.log`。逐件装备各五颗的实机对照确认五种来源均改变胸前像素，胸前几何边界外变化为0；主手铁剑切铁镐或空手立即同步，错槽甲、手持甲、副手及不支持镶嵌的物品不贡献星饰。完整25颗实际发射4800顶点，五行各五颗，行距21.09像素、列距19.37像素。40候选控制在实际GPU中只发射所抽25颗且类型颜色逐颗对应；512个稳定种子均无放回并覆盖全部40个候选，跨tick位置和选取类型序列不变。

光效实机检查记录八星896个全亮发光顶点，其中256个为新增尖角闪光顶点；闪光alpha随流光位置变化。不同tick星饰区域有417个变化像素，暗光对照变化952像素，单星中心九个像素仍透出底甲差异。普通／纤细玩家、1～8颗与稀疏孔、同类型不同阶级、下蹲／转身、隐身可见甲、无胸甲的胸口显示、盔甲架及振金保护Ⅴ星光均通过。20帧真实GPU图像封装为4秒、5fps的 `build/delivery/combined-gem-medals/combined-medals.gif`；满格截图和40选25截图同目录保存。

首轮新增显示筛选错误地沿用了新镶嵌的材料准入，挡住了已有护甲的真实组件，失败证据保存为 `client-combined-medals-initial.log` 与 `.json`。已恢复护甲读取既存组件的显示兼容行为，武器／工具继续遵守实际镶嵌白名单；新武器夹具使用正常支持镶嵌的铁剑与铁镐，随后完整复跑通过。

成品 `build/delivery/combined-gem-medals/modern-ite-0.2.18.jar` 为1729464字节，SHA-256 `6087a48880e4b917ce3d2e6336c60e21ba100fab738397cb2b0cc2c3a1d86d27`。同目录 `package-audit.json` 确认354个生产类、757份资源与隔离编译输出逐字节一致，无测试类或嵌套JAR；较上一版仅 `ChestGemLayer` 类族改变。显示调整未改玩法，沿用既有36项服务端结果，未重复运行服务端。本轮未修改版本设置或本体。

## 仅胸甲显示两排勋章式星饰（2026-10-29）

开发署名：NingMeng123。按最新要求，头盔、护腿与靴子取消星饰显示，仅胸甲保留；其他部位原有镶嵌数据和属性不变。胸前每排四颗，最多两排，按实际非空孔顺序先填上排、再填下排，未满四颗的行水平居中。小尺寸、类型色、半透明、柔光及三秒轻微呼吸继续保留。当前规格见 [胸甲星形勋章](chest-gem-display.md)。

构建、38项JUnit及全部GameTest源码编译通过。`build/verification/chest-gems-20261029/client-chest-medals/client-audit.json` 为 `passed`，失败列表为空；日志 `client-chest-medals.log`。真实GPU从实际发射网格核对每排四颗，两排间距26.72像素、列间距22.83像素；1～8颗布局均通过，半透明、暗光柔光、呼吸、类型颜色、宽细玩家、下蹲／转身、盔甲架及振金星光回归保留。穿戴四件且各自八孔全满时，仍只发射胸甲八星的1280顶点；修改其他三件的宝石不改变任何胸口星饰像素，取出胸甲宝石后全身不再绘制星饰。主预览为 `client-chest-medals/mob-render-audit/chest-medals-full-equipment.png`。

成品 `build/delivery/chest-medal-stars/modern-ite-0.2.18.jar` 为1727588字节，SHA-256 `db0cd67f33450e9aaff85f5dd85104132a9d7bc7b36f9b71a4788907fdab2f20`。同目录 `package-audit.json` 确认354个生产类、757份资源与隔离编译输出逐字节一致，无测试类或嵌套JAR，旧全套绘制目标类已移除。本轮为显示范围与布局调整，沿用既有36项服务端结果，未重复运行服务端或兼容客户端。

## 全套盔甲半透明星饰与柔光（2026-10-29）

开发署名：NingMeng123。头盔、胸甲、护腿与靴子均独立读取本件真实八孔组件，并核对实际装备槽。头盔星饰贴额头金属带、随头转动；胸甲保留居中小徽饰；护腿和靴子分别位于大腿／靴子前侧，按可见索引交替分到左右腿，每颗只绘制一次。头、身体和腿分别使用对应原生模型部件及幼体缩放／偏移。星面不透明度约47%～54%，轮廓外有低强度、渐隐的自发光晕，按约三秒周期轻微呼吸；类型色与阶级数据规则不变。当前规格见 [盔甲宝石显示](chest-gem-display.md)。

构建、38项JUnit和全部GameTest源码编译通过。`build/verification/chest-gems-20261029/client-armor-stars/client-audit.json` 与装载Sodium／EMF／ETF／Iris（关闭光影）／Cloth Config／Punchy的 `client-armor-stars-compat/client-audit.json` 均为 `passed`，失败列表为空；日志分别为 `client-armor-stars.log`、`client-armor-stars-compat.log`。实际GPU验证四件各1颗共4星、各8颗共32星（5120顶点），逐件移除只改变本件投影区域，装备槽错误不绘制，以及转头、走步、侧视和下蹲；保留十色、同类不同阶级同外观、宽细玩家、隐身、盔甲架、稀疏孔、振金保护Ⅴ星光回归。

半透明及光效使用实际顶点和画面验证：顶点alpha为0～138、单胸甲八星有640个发光顶点且在暗光时仍使用全亮光照；120／135／150 tick之间，仅实际星饰区域有422个变化像素。单星中心9个像素在钻石／铁胸甲对照中仍传递底甲颜色变化，验证真实透底。截图包含 `mob-render-audit/armor-stars-full-set-eight-each.png`、`armor-stars-pieces-and-poses.png`、`chest-stars-glow-phases.png` 和 `chest-stars-transparency-armor-comparison.png`。

成品 `build/delivery/armor-gem-stars-glow/modern-ite-0.2.18.jar` 为1730949字节，SHA-256 `a1a49c777aaab992e08453ac2fce3e3239ebc0c897c3b337c245ce32bfa915ac`。同目录 `package-audit.json` 确认355个生产类、757份资源匹配隔离编译输出，无测试类或嵌套JAR；较上一版彩色星星包仅 `ChestGemLayer` 及嵌套／编译器生成类改变。本轮未改玩法，沿用既有36项服务端专项结果。

## 胸甲改用按类型着色的小五角星（2026-10-29）

开发署名：NingMeng123。按最新外观要求，将胸前物品图案统一替换为小五角星，每孔一星；按宝石类型固定为暖银、红、紫、蓝、青绿、冷钢、金、浅蓝、黄绿、橙十种颜色，同类不同阶级保持相同轮廓和颜色。保留上一版缩小后的自适应居中徽饰布局及原镶嵌数据。星形使用原生实体缓冲区绘制，细暗边与轻微高光跟随正常光照，复用原版白纹理，不修改物品图标或新增纹理文件。当前显示规格见 [胸甲宝石显示](chest-gem-display.md)。

构建、38项JUnit及全部GameTest源码编译通过。原生客户端 `build/verification/chest-gems-20261029/client-colored-stars/client-audit.json` 和装载Sodium／EMF／ETF／Iris（关闭光影）／Cloth Config／Punchy的 `client-colored-stars-compat/client-audit.json` 均为 `passed`，失败列表为空；日志分别为 `client-colored-stars.log`、`client-colored-stars-compat.log`。真实GPU覆盖十类型单星两两颜色差异、每类型1／6阶精确像素一致、1～8颗与稀疏孔布局，以及普通／纤细玩家、空甲、取出复原、下蹲／转身、隐身可见甲、盔甲架、振金保护Ⅴ星光。每星80顶点，八星640顶点；星光胸甲中有1033个像素变化，取出后精确恢复。截图含 `mob-render-audit/star-colors.png` 与 `chest-gems-vibranium-protection-v-eight.png`。

成品 `build/delivery/chest-gems-colored-stars/modern-ite-0.2.18.jar` 为1724949字节，SHA-256 `5edf02695760fb54e0051244b4803b0b11e3d0ceb223687a77228f8cfcd6628a`。同目录 `package-audit.json` 确认353个生产类、757份资源与隔离编译输出逐字节一致，无测试类或嵌套JAR；较上一版只改变 `ChestGemLayer` 及其嵌套／编译器生成类。未修改玩法，沿用既有36项服务端专项结果。

## 胸甲宝石缩小与自适应居中布局（2026-10-29）

开发署名：NingMeng123。按后续外观反馈，将宝石线性大小从0.15缩至0.09，即初版的60%；取消四列两排网格，按实际占用数量在胸口中央排列成小型徽饰。一颗居中、两颗竖向、三颗三角、四颗菱形，更多时采用中心加外圈或小环，八颗为小八边菱形环；空孔不占布局位置，类型、等级与镶嵌顺序保留。当前外观以本节及 [显示规格](chest-gem-display.md) 为准。

构建、38项JUnit及全部GameTest源码编译通过。`build/verification/chest-gems-20261029/client-compact/client-audit.json` 为 `passed`，失败列表为空；日志 `client-compact.log`。真实GPU审计覆盖1～8颗的全部布局、稀疏孔与相邻孔相同宝石的精确像素一致性，并复验普通／纤细玩家、空甲、实际物品顶点、类型替换、取出复原、下蹲／转身、隐身可见甲、盔甲架及振金保护Ⅴ星光。缩小后的八颗宝石仍有六种可分辨色系，在振金实机对照中改变1566像素。数量画廊为 `client-compact/mob-render-audit/compact-gems-counts.png`。

成品冻结于 `build/delivery/chest-gems-compact/modern-ite-0.2.18.jar`，1722717字节，SHA-256 `5946a2188dff67298c1c1f48d91e42e2a7878740e87b1eb62c434370f6bab536`。同目录 `package-audit.json` 确认352个生产类及757份资源匹配隔离编译输出，较上版成品仅 `ChestGemLayer` 及其嵌套记录类字节码变化，未包含测试类或嵌套JAR。本轮为显示布局调整，沿用此前36项服务端专项结果，未重复运行服务端或兼容客户端。

## 胸甲显示实际镶嵌宝石、黑暗地狱爆炸不留火（2026-10-29）

开发署名：NingMeng123。按后续要求关闭黑暗地狱苦力怕实际起爆的燃烧标记，成年40格／历史幼体20格爆坑、分帧破坏与容器库存掉落保持；普通地狱苦力怕的残火继续保留。下节为先前恢复残火的历史验证，当前行为以本节及 [残火规格](infernal-creeper-fire.md) 为准。

胸甲新增实际宝石物品显示层，读取装备原有八孔组件并按四列两排固定槽位绘制类型、颜色及阶级外观。空孔留空，重复宝石分别显示；宽／细玩家、下蹲、身体转动、幼体及盔甲架跟随身体模型。隐身时仍可见的胸甲继续显示宝石，振金星光与原附魔外观可同时显示。未修改镶嵌数据、保存、属性与玩法数值；见 [胸甲宝石显示](chest-gem-display.md)。

隔离构建与38项JUnit、全部GameTest源码编译通过。`build/verification/chest-gems-20261029/server.log` 记录 **36/36服务端专项通过**，包含更新后的5项黑暗无残火／通用计算器测试、40／20格实际球形边界、取消／关规则／事件保护与替换，以及容器库存和普通爆炸对照；厚地形完整破坏129395块且无新增物品／经验。

原生客户端报告 `build/verification/chest-gems-20261029/client-final/client-audit.json` 为 `passed`，失败列表为空。通过完整原生玩家渲染器核对普通／纤细、空甲与八空孔精确像素一致、八颗宝石的808个实际物品顶点、六种可分辨色系、单孔替换、移除复原、下蹲／转身、隐身可见胸甲，以及盔甲架。振金全套保护Ⅴ使用真正原生缓冲区、固定时钟与实际星光着色器，检查宝石层位于星光层之后，八孔变化4269像素且取出后恢复原像素。日志 `client-final.log`，截图位于同目录 `client-final/mob-render-audit/`。

另在独立目录装载Sodium 0.8.13、EMF 3.3.12、ETF 7.2.6、Iris 1.8.14（关闭光影）、Cloth Config及Punchy 2.8g，执行同一完整GPU审计通过，报告 `client-compat/client-audit.json`，日志 `client-compat.log`；本次该目录未启用FA资源包或第三方光影。所有客户端只创建自己的新测试世界。本轮未做真实多人实战。

成品沿用工作区已有 **0.2.18** 版本，`build/delivery/chest-gems-no-black-fire/modern-ite-0.2.18.jar` 为1722381字节，SHA-256 `5c27f746bbd98120f705814da060354cdd2cd6c3070d1df881f0a09f93c17d98`；同目录 `package-audit.json` 确认352个生产类和757份处理资源与隔离编译输出一致，无测试类或嵌套JAR。使用的本体0.2.18固定于 `build/verification/chest-gems-20261029/base/`，SHA-256 `5d8b8f0ed9600b3053a5a6e19c8912cddd5521d11a82d753806280e11d42829c`，本轮未修改本体。

## 地狱苦力怕爆炸地面残火（2026-10-29）

开发署名：NingMeng123。按本地 R196 `abr.java` 恢复普通地狱与黑暗地狱的残火：全部地形破坏完成后，受批准位置为空气且下方完整不透明时，以1/3概率放火。现代原生火焰负责后续燃烧和熄灭；保留当前爆炸范围适配、普通地狱带电／配置缩放与黑暗40／历史幼体20格球形。关闭 `mobGriefing`、取消爆炸及事件删位继续保护残火。来源、差异和实现见 [地狱苦力怕爆炸残火](infernal-creeper-fire.md)。

配套本体在独立输出中构建并通过 **2036项JUnit、12/12真实起爆GameTest**；日志位于相邻本体仓库 `build/verification/infernal-fire-20261029-build.log` 和 `infernal-fire-20261029-tests.log`。拓展构建、38项JUnit及全部GameTest源码编译通过，日志 `build/verification/infernal-fire-20261029/build.log`；实际加载这份固定本体后，**36/36服务端专项全部通过**，日志 `tests-verified.log`。包含5项黑暗残火专项、实际40／20格边界、取消／关规则／公开事件空气保护、事后放置方块、空气和水面不生火、容器库存矩阵及普通爆炸掉落对照。新增独立命名空间使用自己的测试结构资源，资源只在GameTest源集。

初轮测试先修正新命名空间的测试模板引用；随后既有库存来源断言遇到物品原生合并使已移除实体的物品栈变空，改为在 `EntityJoinLevelEvent` 保存物品栈快照，继续检查包括已消失实体在内的全部新增物品和经验；真实46颗钻石数量断言未改变。初轮日志 `tests.log`、`tests-final.log` 保留，最终36项全部通过。

厚地形实测完整破坏129395块，公开列表含134408个破坏／表面空气位置，新增物品／经验均为0。总服务145 tick，最大单次4.0205ms；4ms是检查点间的软预算，不能视为原生回调的硬上限。新增残火检查也计入同一全局预算，`processedBlocks`仍仅计破坏目标。本轮未运行图形客户端或真实多人实战。

配套成品保持0.2.16版本，冻结在 `build/delivery/infernal-fire/`：`mite-0.2.16.jar`（9960584字节，SHA-256 `def7a6efb08ee471791faae4958356a67bca2dd3498991a9b9df29524fa9d278`）与 `modern-ite-0.2.16.jar`（1716625字节，SHA-256 `5a3260799205ac9a315448e507ecacb156d7c8ec506dcb6bb3d3d1a7c20a648c`）。同目录 `package-audit.json` 核对本体1552个生产类／4698份资源、拓展349个生产类／757份资源与各自隔离编译输出逐字节一致，无测试类或嵌套JAR。

## 2026-10-29：旧生物测试夹具跟进

保留下文全部历史失败记录。本轮将 `EarlyEquipmentBridgeGameTests` 的四项旧断言更新为当前已取消出生装备锁的规则：第1／35／36天保留物种原生武器、专属附魔、防具和备用武器，旧锁迁移保留自定义装备及隐藏库存，并允许镜像复制、近战切换及已配置的猪人弓抽取。原有真实射箭、目标调度、存档迁移和重复入场检查继续覆盖，不修改生产玩法。

`SkeletonCombatAiGameTests` 的测试实体改走实际刷怪蛋出生初始化并检查明确来源，避免武器切换夹具意外参与闪电骷髅第96天等自然准入门槛。此前同名五项基线失败见 `build/verification/zombie-lord/head-baseline.log`；本轮最终结果以统一复跑日志为准，夹具更新本身不代表测试已通过。


开发署名：NingMeng123。

## 僵尸领主战锤、旧版护甲与武器拾取防降级（2026-10-28）

按用户要求，普通与精英领主的新生默认装备统一为振金战锤、四件振金板甲和空副手。旧JAR原普通领主是振金剑、精英是战锤，本轮普通换锤属于定制。五件装备改用本体`R196MobEquipment.generated`恢复随机附魔、平均品质语义和磨损；普通的源附魔开关按`min(最高日期, enhance_limit)>64`，精英按`最高日期>64`，本体全局日期附魔补充保留。地底按旧版为锋利及各件甲保护分别独立抽0～5，只提高等级，不固定Ⅴ。永久速度Ⅰ／力量Ⅰ保留；新生不额外配盾。

旧存档只转换能识别的普通默认振金剑：数量1、非拾取保证掉落、显式组件仅磨损／附魔／品质，转换保留组件和磨损比例且记录修订号；自定义、命名、拾取或其他武器及护甲不重抽。完整来源和行为见[zombie-lord.md](zombie-lord.md)，字节码审计保存在`build/verification/lord-equipment/legacy-audit.md`。

同时修复领主拿振金武器却追逐并换上高品质铜武器的问题：本体原品质优先规则未比较材料与攻击属性。仅这两种领主增加主手准入，已知材料档次、常驻攻击属性、锋利及原生`DAMAGE`效果附魔等级均不能降低；未知第三方材料按攻击属性兜底。主手伤害只收集`ATTACK_DAMAGE`条目，用临时原生`AttributeInstance`计算，避免把攻速混入。主动寻物、碰撞拾取及装备接收共用限制；空手、护甲、副手及其他僵尸规则保留。

构建与38项JUnit通过，最终44项专项全部通过，日志`build/verification/lord-equipment/pickup-tests.log`：此前34项召援／大力士／时间领主回归，新增6项出生及旧档装备、4项拾取回归。装备测试涵盖实际出生加入、日期边界、随机磨损和附魔、NBT不重抽、默认剑迁移及7类定制记录保留；拾取测试涵盖两领主×剑／锤拒绝高品质铜剑、锋利Ⅴ保留、伤害与攻速分离、真实ItemEntity与可行走地板上的SeekBetterEquipmentGoal拒绝／阳性路径，以及空手和其他变体对照。为实际执行地底装备测试，GameTest专用flat预设加入`mite:underworld`，该资源不进入生产JAR。此前40项装备阶段日志保存在`tests.log`；本轮未重跑全量，旧5项基线失败记录保留如下。

成品`build/delivery/zombie-lord-equipment/modern-ite-0.2.16.jar`包含此前召援和大力士空手修复，SHA-256 `0127c0f973452e9e03cba7219729349190f839c3e70c5c3480671b07c3eb19fb`。`package-audit.json`确认332个生产类与751份处理后资源匹配编译输出，不含测试、本体类、嵌套JAR或测试世界预设；与上一轮空手包相比生产资源完全一致。冻结本体仍为同一0.2.16包，SHA-256 `512eafac1921e3a75c970e50bb7a06b21d3f86e746508064c5accf3c01425045`，本轮未修改本体。

## 大力士僵尸空手、保留护甲（2026-10-28）

`modern_ite:zombie_fly_away`的主副手保持空手：出生、血月装备与剑盾回调、拾取、直接装备写入均不能使其持武器、工具、弓弩或盾。四个护甲槽保留原来的出生生成、质量比较及拾取流程；不能替换现有装备的护甲返回拾取失败，避免回退主手后物品被消耗。旧NBT的`HandItems`由父类直接恢复，在读取后清空两手，保留护甲及其名称、磨损等组件。其他僵尸变体的装备规则不变。

构建及38项JUnit通过，5项大力士专项、10项僵尸领主专项与19项时间领主回归全部通过，共34项。5项新增场景涵盖第512天32种随机种子的实际出生／加入世界并生成护甲，7类手持装备的拾取及主副手拒绝，四个护甲槽正常拾取与较差头盔拒绝，旧手持NBT清理及护甲组件保留、其他僵尸仍可持剑盾，以及穿甲空手真实近战命中保留原有上抛。日志为`build/verification/strong-zombie/tests.log`。此次未重复全量测试；上一轮5项既有全量失败的修复前基线证据保留如下。

成品`build/delivery/strong-zombie-unarmed/modern-ite-0.2.16.jar`包含上一轮两种领主召援修复，SHA-256 `fc580e67441e99993bbf46aa2f6f2f3b1712fb372d759cd54a23cab076dab824`。同目录验证用本体沿用上一轮冻结的0.2.16，未修改本体。包审计`build/verification/strong-zombie/package-audit.json`确认331个生产类及751份资源匹配编译输出，不包含测试或本体类；与上一轮领主修复包相比，资源完全一致，生产字节码仅`ExtremeMobs`及其内部类有变化。

## 僵尸领主与精英领主召援修复（2026-10-28）

按用户确认，两种领主均采用旧版精英领主的矿工僵尸／食尸鬼／尸妖／亡魂四等概率召援池。首只及后续每51个有效玩家战斗tick召唤一只，成功次数累计最多24；随从正常初始化、继承目标、永久力量Ⅰ，保留现有碰撞及拥挤管线。普通领主为新增此能力；精英领主修复首日手动遭遇被开局保护拒绝、失败消耗次数、缺少力量效果等问题。成功计数和独立剩余计时随NBT保存。两类掉落仍分别为钻石／绿宝石，数量`min(3, day/32+1)`，要求近期玩家参与击杀，掉落代码和空战利品表均未修改。

旧精英领主的尝试次数无法普遍区分成功与失败，因此仅对仍处于从未结束的开局保护期、已初始化且来自命令／刷怪蛋的旧精英领主恢复一次额度。这段时期旧准入必然拒绝全部随从；迁移修订号防止重复恢复，后期及其他旧实体保留原计数。详见[zombie-lord.md](zombie-lord.md)。

固定验证依赖为`build/verification/zombie-lord/base/mite-0.2.16.jar`，SHA-256 `512eafac1921e3a75c970e50bb7a06b21d3f86e746508064c5accf3c01425045`。两个参考旧JAR的完整字节码、Mixin注解和哈希保存在同目录`legacy-audit.md`及`*.javap.txt`。

修复前8项专项中7项召援断言失败，原奖励测试通过，日志`baseline.log`。修复后构建及38项JUnit通过（`build.log`），新增10项僵尸领主专项与19项时间领主回归全部通过，共29项（`fixed.log`）。覆盖首轮与后续51tick、四类实际随从加入世界与力量／目标、失去目标／创造／旁观暂停、生存／冒险恢复、NBT剩余间隔及24次上限、取消／拥挤不消耗额度、第一天两类领主×命令／刷怪蛋召援、原奖励日期边界、窄迁移只执行一次、首日军队保存加载和8只存活随从限制。

默认全量为394/399通过，日志`full.log`；失败为4项旧早期出生装备断言和1项骷髅原生装备切换测试的闪电骷髅加入世界断言。用修复前提交`e1bb0cb509a871cd7af0a6d9a91aeeb444a0bb30`的隔离完整源码及同一冻结本体运行`modern_ite`命名空间，320/325通过，以上5项同名断言全部复现（`head-baseline.log`）。本轮不更改这些既有装备和骷髅测试。

成品为`build/delivery/zombie-lord-summon-fix/modern-ite-0.2.16.jar`，SHA-256 `14e725f06835c6e3c40140ee04dc1026c68ec39879355faf35483d264f342aca`。`package-audit.json`逐文件确认331个生产类、751份处理后资源匹配编译输出，不含本体类、测试类或嵌套JAR。此次没有修改或替换用户正在运行的游戏及存档，未做客户端多人实战。

## 0.2.16 正式配套构建（2026-10-27）

拓展源码版本、JAR元数据、默认编译本体和最低本体依赖统一为0.2.16。最终 `build compileGametestJava runGameTestServer` 构建及38项JUnit、19项时间领主专项通过，日志 `build/verification/time-lord/release-0.2.16-build.log`。与下文召援修复的功能冻结包逐文件比较，仅版本／依赖元数据改变，生产类与其他资源完全一致，因此保留其全量384/388及同名4项旧装备基线失败记录。

双JAR及安装说明位于 `build/delivery/0.2.16-time-lord/`，合包为 `MITE-Modern-and-ITE-0.2.16.zip`。包审计 `build/verification/time-lord/release-0.2.16-package-audit.json` 核对330个生产类、751个处理后资源与构建输出一致，无测试类、本体类或嵌套JAR。拓展SHA-256为 `2dd50ae23a120beb9a2b774da43ae6b8eb26ad4bdc9a7ac93615d63bd4980b2b`。

配套本体直接使用已发布的0.2.16成品，源码提交 `5a8ca3670948c1f300135e93a44e5d9308b22570` 已存在于本体GitHub的main；与用户当前本体及本轮固定验证依赖逐字节一致。本轮没有重新构建或提交本体工作区中的其他资源修改。

## 时间领主：手动生成后的第一天召援修复（2026-10-27）

用户懒人包实际加载本体0.2.16和前述动作适配版拓展0.2.15，拓展SHA-256与交付一致。只读检查测试存档：历史最高日期为1，时间领主已有生存玩家交战技能冷却及反复重置的召援冷却，成功召援计数始终为0。原因是 `reserveSupport` 的开局保护拒绝了狂风人，并非实体ID错误；使用的正是原版 `minecraft:breeze`。按用户要求只修改召援，装备及动画文件保持不变。

修复使命令／刷怪蛋时间领主的专属狂风人继承手动遭遇准入，覆盖预留、出生初始化和加入世界三个阶段，并保存来源。仍需要可见的生存／冒险玩家目标；保留局部拥挤、碰撞、每100tick一只、累计6只、取消回收和失败不计数。自然领主、自然狂风人、其他随从及世界开局保护不获得例外。

固定复制用户本体0.2.16为 `build/verification/time-lord/base/mite-0.2.16.jar`，SHA-256 `086683f00d4c531e54d005b9090298b080ca40f9ab5cc75a1ad767e9c1672260`。构建及38项JUnit通过，时间领主专项 **19/19通过**，新增3项覆盖第一天命令／蛋生成的真实狂风人加入和脑目标、保存加载、自然及其他随从保护、创造玩家不触发和局部拥挤。日志 `manual-support-tests.log`。

全量 **384/388通过**，失败4项均为既有早期无装备断言，与当前本体已取消的出生装备锁冲突；使用修复前HEAD隔离源码及同一用户本体，`modern_ite`命名空间基线 **320/324通过**，同名4项均失败。日志分别为 `manual-support-full.log` 与 `manual-support-base-0.2.16-baseline.log`（均位于 `build/verification/time-lord/`）。未修改这些装备规则或测试，也未重跑未改动的GPU动作路径。

成品 `build/delivery/time-lord-summon-fix/modern-ite-0.2.15.jar`。与动作适配版比较，仅 `SpawnPopulation`（含内部Ledger类调试行号）、`TimeLordAbilities`、`TimeLordMinions` 的生产字节码变化，资源完全一致。包核对见 `build/verification/time-lord/manual-support-package-audit.json`。用户正在运行的游戏与存档没有被修改，替换JAR需先退出游戏再重新启动。

## 时间领主：Fresh Animations 动作适配（2026-10-27）

按其他骷髅的既有兼容方式新增 `TimeLordSkeletonModel`，在护甲层构造后重新烘焙标准骷髅根，显式使用本体的可选 `FreshAnimationsModelDriver`。保留材质包的完整嵌套骨骼与装备挂点，先清理前一次借用的姿态再执行当次原版／CEM 动画。

只读取用户提供的 `D:/我的世界/.minecraft/versions/mite–1.21.1/resourcepacks/`，将实际启用的22份文件材质包按原顺序复制到独立测试目录，并复制 EMF 3.3.12、ETF 7.2.6；没有修改原目录、模组或 options。Fresh Animations 1.10.4 下真实客户端待机、行走、近战三个GPU样本都确认已执行CEM动画，与原版动作负对照分别相差18401、20653、24751个像素；秘银甲、秘银剑和时钟绘制正常。完整报告 `build/verification/time-lord/fresh-animations/client-audit.json`，截图位于其同级 `mob-render-audit/`。这是材质包及EMF／ETF组合验证，未加载用户整合包的全部其他模组。

无 EMF／材质包的实际客户端检查也通过，三个姿态与原版骷髅负对照均为0像素差异；报告 `build/verification/time-lord/fresh-animations/fallback-client-audit.json`。两次客户端都再次通过真实 LocalPlayer 80／16更新比、输入、鼠标、背包和连续镜头检查，且只创建独立测试世界并保存退出。

最终构建、38项JUnit和16项时间领主GameTest均通过，日志为 `fa-build-tests.log` 与 `fa-fallback.log`（位于 `build/verification/time-lord/`）。本次只修改客户端动画路径，未重跑全量服务端回归；此前全量382/385及3项已复现的旧装备基线失败记录保留如下。

成品 `build/delivery/time-lord-fresh-animations/modern-ite-0.2.15.jar` 包含此前秘银起始装备、强化狂风人及玩家1/5时钟功能。逐文件包核对见 `build/verification/time-lord/fa-package-audit.json`；配套本体仍为下文固定的0.2.15。

## 时间领主：秘银装备下限与强化狂风人召援（2026-10-27）

按用户选择，以秘银剑和全套秘银甲为初始材料下限，副手保留时钟。通过定向兼容层让时间领主进入现有 `SpecialMobEquipment` 生成器，直接复用出生时的历史最高日期快照、材料权重、严格高于下限的比较，以及本体品质、附魔和磨损生成。原生领主及其他拓展怪物的装备策略保持既有行为；已生成或NBT加载的时间领主不重抽，旧存档中更强的振金装备也保留。

通过原有 `MobAbilities.summonType` 支援生成流程召唤原版狂风人：100世界tick间隔、累计最多6次成功召唤，独立冷却和成功次数均持久保存。沿用开局保护、自动准入、拥挤、碰撞、归属和取消回收；狂风人攻击目标写入实际脑记忆。专属永久修饰符提高基础生命50%、攻击属性25%、移速10%，实际固定风弹命中伤害另提高25%。自然狂风人和玩家风弹不触发加成；保存加载不叠加修饰符或回满受伤生命。

38项JUnit、全部16项时间领主专项通过，其中新增6项覆盖低日期秘银保底、后期真实生成艾德曼／振金、无关领主策略、日期回拨及自定义高品质装备保留、冷却与累计次数保存、真正的狂风人脑目标、各属性、6只上限、取消回收、加载不叠加和实际归属风弹伤害。专项日志 `build/verification/time-lord/minions-tests.log`；最终全量 **382/385通过**，只剩此前基线也失败的3项旧出生装备断言，无新增失败，日志 `build/verification/time-lord/minions-final.log`。

实际图形客户端审计 **passed**。`client-audit.json` 记录由隔离服务器实际生成并复制到渲染样本的秘银剑、四件秘银甲和时钟；领主及原版狂风人均成功执行GPU绘制。截图为 `build/verification/time-lord/mob-render-audit/time_lord.png` 和同目录 `time_lord_breeze.png`；此前1/5玩家模拟、输入、镜头和背包的客户端检查再次通过。没有执行实际双人联机游玩。

交付目录 `build/delivery/time-lord-minions/`，并更新先前两个时间领主交付链接。包边界及逐文件核对见 `build/verification/time-lord/minions-package-audit.json`。配套本体继续使用下文固定的0.2.15。

## 时间领主：玩家全部操作按1/5时钟推进（2026-10-27）

按用户要求，先通过实际客户端新建超平坦世界并执行 `/tick rate 5`，确认原生命令反馈为每秒5 tick，观察挥手及传送后下落，再执行 `/tick rate 20` 并正常保存退出。测试世界位于 `build/verification/time-lord/tick-rate-comparison-client/saves/New World`，过程日志为同目录上级的 `tick-rate-comparison.log`。此次保留原速1/5的明确要求，正常20 TPS世界中对应每秒4次玩家更新。

玩家模拟、键盘与滚轮输入、连续右键／放置延迟、攻击／使用／换手／丢弃／容器操作包、背包点击拖动松开、鼠标转动及动作渲染均已接入玩家时钟。镜头和角色位置在五个世界tick内连续插值；服务端挖掘计时降为1/5，每次挖掘强度保留原值。没有额外施加原版缓慢或挖掘疲劳，没有降低移动速度属性，也没有重复叠加成1/25。输入保留先后顺序与修饰键；角色换体和跨维度时清理旧输入。

38项JUnit通过。10项时间领主GameTest在最终全量中全部通过，覆盖80／16更新比、真实物理位移、攻击和使用时长、原生挖掘时钟、操作包延后与顺序、恢复时待执行输入、换体后的旧输入隔离，以及原有范围、遮挡、冷却、豁免和生成规则。最终全量 **376/379通过**，仅剩下文基线也失败的3项旧出生装备断言；没有新增失败。日志为 `build/verification/time-lord/fifth-final.log`。

实际图形客户端审计 **passed**，报告 `build/verification/time-lord/client-audit.json`：真实 Minecraft.tick 运行80次，LocalPlayer模拟16次；热栏键保留到第5tick，右键延迟从20降至4；原生鼠标横纵转角均为正常1/5；原生Camera在五个慢时钟阶段的15个样本严格连续推进；原生背包在第5tick正确拿起3根木棍，无丢失或复制，玩家模型实际绘制通过。到期后下一tick恢复正常。测试夹具显式使用生存模式与独立UUID，避免创造背包替换和重复实体UUID影响断言。

首轮自动客户端遇到本机 Java 符号链接路径的 GLFW 窗口创建错误；使用同一个JDK的真实路径 `D:/Coding/huanjing/jvms/store/jdk21/bin/java.exe` 后完成审计。专用启动覆盖写在 `build/verification/time-lord/client-java.gradle`，没有更改系统Java配置。所有自动测试只使用新建的隔离世界；未执行实际双人联机游玩。

交付使用 `build/delivery/time-lord-one-fifth/modern-ite-0.2.15.jar`，同时更新原 `build/delivery/time-lord/` 链接。`fifth-package-audit.json` 和当前 `package-audit.json` 位于 `build/verification/time-lord/`，记录最终生产类、资源逐字节匹配与包边界。初版四分之一速度JAR保留在该验证目录的 `initial-quarter.jar`，不作为本次成品。

## 时间领主初版历史记录（2026-10-27，已由上述1/5修订替代）

新增 `modern_ite:time_lord` 和玩家专属 `modern_ite:time_dilation`。服务端和客户端玩家每四个世界 tick 推进一次实际物理、动作与攻击／物品计时，挖掘速度同步乘以四分之一，世界 TPS 保持原值。状态计时按世界时间推进；客户端计时归零即停止减速，等待原生移除包期间也不会继续减速。默认生成日96、权重1、16格可见范围、12秒间隔和4秒持续时间均已接入现有配置；玩法与命令见[时间领主](time-lord.md)。

38项JUnit通过。新增7项GameTest验证真实玩家及ServerPlayer.doTick的80／20更新比、实际下落位移、攻击恢复、弓使用计时、挖掘倍率、状态刷新／提高等级／清除／自然到期、原生药水时长、非玩家及创造／旁观豁免、多人光环的视线／距离／冷却，以及生成日期、权重和维度。最终与爆炸及默认配置组合运行 **31/31通过**，日志 `build/verification/time-lord/targeted-final.log`。

原生客户端实际审计通过，`build/verification/time-lord/client-audit.json` 记录真实 LocalPlayer 在80个世界tick内推进20次模拟，位移与20次普通模拟相等，攻击恢复倍率与本地到期恢复正常。状态图标、持剑持钟模型及GPU绘制通过，截图 `build/verification/time-lord/mob-render-audit/time_lord.png`。只使用自动新建的隔离世界并正常保存退出，未执行实际双人联机游玩。

最终全量服务端回归 **372/376通过**，日志 `build/verification/time-lord/final.log`。其中3项 EarlyEquipmentBridgeGameTests 仍断言前35天禁用出生装备，与当前配套本体已取消该限制的规则冲突；使用本次修改前HEAD及同一固定本体的基线366/369通过，同名3项失败，日志 `build/verification/time-lord/baseline.log`。另有1项既有爆炸测试等待目标进入实体查询超时，随后上述31项隔离回归通过；未修改该爆炸规则或夹具，不将本轮标为全量通过。

交付包 `build/delivery/time-lord/modern-ite-0.2.15.jar`；`build/verification/time-lord/package-audit.json` 逐字节核对310个生产类和750个资源，不含测试类、本体类及嵌套JAR。固定配套本体为0.2.15，SHA-256为 `5CF216DB249F0A7F426DF3B07082B1B64F7B64E17FDCB7404C6DA581A0613438`。

## 极难生物独立生成日期（2026-10-26）

新增44项独立日期配置，配合流浪女巫已有的两项维度日期，覆盖除玩家僵尸外的45种生物。实际日期统一取总限制与单项的较大值，旧物种硬编码日期成为可编辑默认值；自然候选、刷怪笼、转换、召援和事件准入共用此检查。玩家实际死亡生成僵尸的日期与开局平安期豁免保留。湮灭骷髅的独立日期默认33，统一作用于各维度。

构建、38项JUnit、最终367项GameTest全部通过。新增7项专项覆盖所有物种与各维度、总10／单项5及15、旧物种门槛可降低、真实候选池及Finalize／Join／召援、服务器同步、设置保存和玩家死亡例外；独立运行另通过1项完整默认配置检查。最终全量日志为`build/verification/spawn-days/regression-confirm-gradle.log`。首轮修正旧战斗夹具在物种解锁前创建不朽尸皇的问题；随后一次全量遇到已有爆炸范围夹具的实体查询时序失败，未修改爆炸实现或该夹具，复核全量367项通过。

实际客户端设置审计在320×240和854×480界面通过，验证单项日期的整数／范围校验、翻页保留草稿、保存TOML和即时生效；报告为`build/verification/spawn-days/client-audit.json`。JAR逐项匹配306个生产类与747个资源，不含测试类、本体类或嵌套JAR，报告为同目录`package-audit.json`。成品为`build/delivery/individual-spawn-days/modern-ite-0.2.13.jar`，1562078字节，SHA-256为`9C8267D639846F9834075AD58CFD2D43EA7B642B6147008668E6A1346A566C89`。

## 本体与ITE配套0.2.13（2026-10-26）

根据用户确认，本体与ITE均使用本轮0.2.13构建。ITE最低本体版本声明由0.2.14改为0.2.13，默认编译依赖同步指向mite-0.2.13.jar，README与模型兼容说明同步更新。本体现成0.2.13包的1493个生产类与当前本体编译输出一致；和前轮固定本体0.2.14逐个核对6378个JAR条目，只有META-INF/neoforge.mods.toml版本元数据不同，玩法和模型功能保留。

两份实际0.2.13通过模组加载、构建、38项JUnit和 **24/24 实际爆炸专项测试**，日志为 `build/infernal-container-pair-0.2.13.log`；前轮360项全量的行为代码保持不变。`build/verification/infernal-container/pair-0.2.13/package-audit.json` 确认ITE内部版本0.2.13、最低本体0.2.13，306个生产类及747个资源与输出一致，无测试、审计类、本体类或嵌套JAR；本体比对记录为同目录base-comparison.json。

最终配套冻结在 `build/delivery/paired-0.2.13/`：`mite-0.2.13.jar` 为9790491字节，SHA-256 `324B6542E5A4BACA164C1DA71C10F2284A0264BF703222843444528A7381CFD6`；`modern-ite-0.2.13.jar` 为1556116字节，SHA-256 `F24A040381AC42930D2E38B8EF619BC18263E15CA15DAE7B427B3A6C4B1FC454`。此前要求本体0.2.14的ITE包为历史冻结记录，本轮交付使用此配套目录。

## 黑暗地狱苦力怕保留容器库存掉落（2026-10-26）

专属爆炸现在会释放被实际摧毁的箱子、桶、熔炉、发射器、投掷器、漏斗及其他实现 Container 的方块库存。处理每个物理容器自身的槽位，暂存物品后执行原有无掉落爆炸／移除回调，确认原容器移除后再在抑制范围外撒出物品，避免回调重复释放及爆炸衰减吞物；如果容器拒绝移除，则恢复原槽。普通方块、容器本体、熔炉替代材料与普通生物仍无掉落。玩家死亡、5%玩家僵尸与蘑菇云规则保持。

双箱每半仅处理自己的库存，按原 BlockEntity 身份识别，允许左半移除后的连接状态变化；排队后换成同类型同状态但不同实体的新容器会跳过。潜影盒内部物品散落，不额外生成潜影盒本体；末影箱不读取玩家个人库存，不抽取可能跨容器或远程网络的通用物品能力。本体天然试炼容器的库存禁掉落规则保留，装饰罐沿用既有例外；doTileDrops=false 时仍按原生库存散落语义释放存储物品，游戏规则值不变。

38 项 JUnit、构建与全部 GameTest 源码编译通过。独立爆炸专项 **24/24 通过**，日志为 `build/infernal-container-blast-final.log`。新增五项实际爆炸回归覆盖 18 种单容器和双箱两半、三种原版熔炉、本体五炉、振金炉／箱和金属升级炉、两种潜影盒，逐项核对带名称、耐久、附魔的库存数量；另覆盖保护事件、不同类型／同类型替换、关闭 mobGriefing、天然试炼标记与关闭 doTileDrops。旧回归精确核对箱子／熔炉共46颗钻石，其余方块材料、生物装备与经验仍无新增。厚地形压测仍完整处理129395块、零物品／经验；87个服务tick，最大实测4.02ms，软预算不代表严格上限。

首轮发现双箱右半因连接状态变化被旧队列误跳过，已改为按物理容器实体校验；随后两项新夹具曾把超出本体堆叠上限的钻石当作初始库存，现使用上限内数量并在爆炸前校验实际存入值，数量守恒断言保持。

最终 **360/360 全量服务端测试通过**，日志为 `build/infernal-container-full-final.log`。首轮全量另遇既有范围测试在实体加入后立即起爆的查询时序问题；将其改为独立批次、持有区块并等待内外目标实际可查询后，成年40／幼体20格边界的健康和击退断言保持，最终全量通过。该调整不改变生产伤害规则。

按用户要求，最终源码和 JAR 内 `META-INF/neoforge.mods.toml` 的版本号均为 **0.2.13**，以该版本重新构建并通过38项JUnit及全部测试源码编译；日志为 `build/infernal-container-0.2.13-build.log`。冻结成品 `build/delivery/infernal-container-drops/modern-ite-0.2.13.jar`，1556117字节，SHA-256 `90F81495268A8F7B60A61FDABC88AB397C3295B8E83BC9B41DDCA4D6BC8AAFA4`。`build/verification/infernal-container/package-audit.json` 核对306个生产类、747个资源与编译输出一致，无测试、审计类、本体类或嵌套JAR。固定配套本体0.2.14的SHA-256为 `BC3DF7B95B2278D008C76F6335D69B20CE59EACD70A1677119885429076FA560`。本轮未改客户端特效或重跑图形客户端。

## 玩家爆炸死亡掉落与5%持久玩家僵尸（2026-10-26）

黑暗地狱苦力怕的专属死亡掉落拦截现在只针对非玩家生物，玩家重新经过原生死亡掉落、经验和 LivingDropsEvent 流程。所有玩家死亡（包括该爆炸）统一以 nextInt(20)==0，即 5% 判定玩家僵尸；生成成功时保管实际死亡掉落，未命中或加入失败时物品正常落地。keepInventory 和消失诅咒仍由原生流程处理，不复制保留的背包；方块、容器和普通生物的专属零掉落继续生效。

玩家僵尸在构造和读取旧存档时恢复持久标记，不随距离、空闲时间、和平难度或日晒消失，不会水下转化。非玩家归属的环境、其他生物及爆炸伤害不能杀死它；玩家近战和玩家投射物正常生效，击杀后只释放一次保管物品。保留显式 /kill 管理清理入口，不妨碍区块正常保存和卸载。

构建、38 项 JUnit 和 **355 项全量服务端 GameTest 全部通过**，日志为 `build/player-death-fix-final.log`；独立的爆炸与厚地形专项 **19/19 通过**，日志为 `build/player-death-fix-blast.log`。新增三项原生 ServerPlayer 实际爆炸回归，验证 5% 未命中落地、命中僵尸保管、keepInventory、消失诅咒及分帧挖坑结束后物品仍存在；新增生命周期回归覆盖旧存档、远离和和平难度、环境／怪物伤害，以及玩家近战／箭击杀和重复回调不复制。19 个失败随机结果逐一保留实际原始掉落。

初轮将可选厚地形压测与全量测试混跑时出现两项旧场景失败：压测区域有物品、光照 1 边界等待超时；正常全量复跑中光照通过，另遇旧角落工具尚未进入实体查询的固定 5 tick 假设。该夹具改为有界等待工具实际可查询后再起爆，未改生产范围规则或光照逻辑；随后全量 355/355 通过，独立厚地形压测零物品／经验，旧光照测试原样隔离 **6/6 通过**（`build/player-death-fix-light-isolated.log`）。未确认首轮混跑失败的唯一原因，不将其归因于生产修复。

成品为 `build/delivery/player-death-fix/modern-ite-0.2.14.jar`，1555032 字节，SHA-256 `F878728796AA748C81E0F2FA8E5595C583A3D451E1A12E588EF0D39402931F66`，配套本体 0.2.14。`build/verification/player-death-fix/package-audit.json` 核对 306 个生产类、747 个资源与编译输出一致，无测试、审计类、本体类或嵌套 JAR。本轮只执行服务端测试，未重跑图形客户端。

上述冻结交付产物包含当时工作区中的独立模型兼容改动；本次玩家死亡提交仅包含其行为、测试、文案和共享版本号，模型兼容另行提交。待提交快照已单独导出，使用本体 0.2.14 执行 `build compileGametestJava` 成功，38 项 JUnit 通过，日志为 `build/verification/player-death-fix/commit-snapshot-build.log`，确认无需未提交的模型文件即可构建。

## 黑暗地狱苦力怕蘑菇云消失修复（2026-10-26）

优化版曾把整朵云放进原生粒子引擎的单个批次。原生资源重载清空或粒子队列容量逐出时不会调用粒子 remove，因此云仍在计时，批次却已不再被绘制；批次原先固定在世界原点，也不能正确向按位置裁剪粒子的模组表达位置。现在在客户端 AFTER_PARTICLES 世界阶段直接提交同一个排序批次，位置使用实际爆心；不依赖原生队列存续，继续使用粒子图集、深度测试与最多四朵云的预算。资源重载后为现有烟团重新绑定图集 sprite。半径 40、无掉落、约 6 秒展开与 18 秒结束保持。

原生实机报告 `build/verification/infernal-explosion/visibility-regression/client-audit.json` 通过：实际苦力怕在 X=300.5 自爆，六个阶段截图确认逐渐升高、变大；第 80 tick 主动执行原生 ParticleEngine.clearParticles 后，第 120／220 tick 仍正常显示。第 120 tick 可见火云约 242×353 像素，坑内抬头截图确认近距离仍可见，低头时云在视野上方。400 tick 后清理完成，爆炸后及动画结束时均无物品、经验。对应日志 `build/infernal-visibility-client.log`。

额外装载 Sodium 0.8.13、Iris 1.8.14（关闭光影）、EntityCulling 1.11.3、AsyncParticles 21.1.4.8、AcceleratedRendering 1.0.14 的同一实际爆炸审计通过，报告为 `build/verification/infernal-explosion/visibility-optimized-client/client-audit.json`，日志为 `build/infernal-visibility-optimized-client.log`。截图再次确认队列清空后正常显示；平均帧间隔基线 8.43 ms、升起阶段 8.49 ms、成熟阶段 8.47 ms，受硬件和帧限影响，不代表所有设备或开启第三方光影的性能。

38 项 JUnit、最终构建和 16 项真实服务器专项测试通过，日志分别为 `build/infernal-visibility-final-build.log` 与 `build/visibility-server-final.log`。新增回归验证球形边界前置于公开 Detonate、半径外 (40,40) 角落铁镐不移动且不损坏、既有绿宝石总量保持，以及普通爆炸仍将 5 颗绿宝石转换为 5 个碎片。厚地形仍完整处理 129395 块，新增物品与经验为 0；此轮初始同步 36.65 ms、后续 79 tick，单次最大 15.38 ms，4 ms 是回调检查点间软预算，不能视作硬上限。

修复成品冻结在 `build/delivery/mushroom-visibility-fix/modern-ite-0.2.13.jar`，1545132 字节，SHA-256 `C9964A2E1B4DE98075C9AFE66138F571F5F9E6B8F5143B70995C2894B99FF319`。`build/verification/infernal-explosion/visibility-package-audit.json` 核对 303 个生产类、747 个资源与编译输出逐字节一致，无测试、本体类或嵌套 JAR。配套本体仍为 mite-0.2.12.jar。

## 黑暗地狱苦力怕圆形爆坑、环流蘑菇云与性能优化（2026-10-25）

开发署名：NingMeng123。

成年体的实际破坏范围是以爆点为中心、半径 40 格的球，地面截面为直径约 80 格的圆；旧存档小型个体为半径 20 格。伤害与击退立即结算并遵守 40／20 格边界，方块在保护模组筛选后从中心向外分帧破坏。整个服务器共享每 tick 最多 2048 个方块、约 4 ms 的软预算，多个爆坑公平轮转；不会在一个 tick 破坏 13 万方块或一次发送整坑坐标。保留基岩、黑曜石、流体、取消事件与 mobGriefing；排队期间修改过的方块、未加载的区块会跳过，关停破坏规则、卸载世界和停服会清理对应作业。

此专属爆炸不产生方块、容器内容物、直接炸死生物的物品与经验；原版和其他爆炸仍正常掉落。抑制仅作用于本次爆炸的死亡或方块回调，不修改全局掉落规则，不额外扫删世界里已有物品。后续边界回归补充：专属爆炸保留既有物品，不把绿宝石、钻石转换为新碎片；公开 Detonate 事件前将实体候选限制在真实球形边界内。

烟云运动设计参考 HBM 的 [EntityNukeTorex](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/blob/06e9aa0a3d6aa3a1e627bc5079f98a169265eddd/src/main/java/com/hbm/entity/effect/EntityNukeTorex.java) 与 [RenderTorex](https://github.com/HbmMods/Hbm-s-Nuclear-Tech-GIT/blob/06e9aa0a3d6aa3a1e627bc5079f98a169265eddd/src/main/java/com/hbm/render/entity/effect/RenderTorex.java)，在本项目中独立实现地面供烟、上升热柱和云顶内侧上升／顶部外翻／外缘下卷的环流；原版粒子贴图配合空间热度，形成较亮热核与同时存在的暗色外围烟团。约 6 秒逐渐展开，后续继续缓慢翻卷、供烟并冷却，18 秒结束。上方凝结雾延后出现，每颗新生粒子都平滑长大和淡入。

全细节每朵云最多生成 868 个烟团，较原来的 2492 个减少约 65%；远距离和减少／最少粒子设置继续降低密度，最多保留 4 朵云。整个效果复用一个排序批次，按远近正确绘制透明团块；公共升高、扩张、冷却和环流时钟每云每 tick 只计算一次，无需逐粒子网络包。2026-10-26 改为在世界粒子阶段直接绘制，详见上方消失修复。

配套本体为 mite-0.2.12.jar。38 项 JUnit、构建与全部 GameTest 源码编译通过；modern_ite_feedback 与 modern_ite_infernal_benchmark 共 16 项真实服务端测试全部通过，日志为 build/infernal-optimized-server-rerun.log。逐格检查 85×85 石头平台圆形边界、19／21 格幼体边界、实体伤害与击退、基岩／黑曜石、已修改方块保护、开关破坏规则、取消爆炸及保护事件；开启正常掉落规则，用填满物品的箱子／熔炉和保证装备掉落的生物验证专属零掉落，并验证普通爆炸仍有物品和经验。

厚地形实测选中并完整处理 129395 块石头，新物品和经验球均为 0。初始同步处理约 102.10 ms（选块 52.55 ms、入队 49.55 ms），后续使用 193 个服务 tick，最慢一次约 6.42 ms；4 ms 是检查点间软预算，单次原生方块回调无法中断。正常 20 TPS 约需 9.65 秒完成这块厚地表，期间继续正常 tick；GameTest 不限速墙钟约 1165 ms 不应当作正常游戏挖坑时间。此前整坑同步破坏与掉落的同规模测试约 3978 ms、1611 个掉落物，见 build/infernal-benchmark.log。

隔离客户端通过真实自爆、网络包接收、六个阶段的升高／展开截图、粒子批次与帧耗时统计，以及爆炸后和动画结束时物品／经验为零的验证。报告为 build/verification/infernal-explosion/client-audit.json，截图为同目录 mushroom-cloud-{5,20,45,80,120,220}ticks.png，最终构建与实机日志为 build/infernal-optimized-final.log。400 tick 检查烟云完成清理。运行命令为 ./gradlew.bat runClient -PmodernIteInfernalExplosionAudit=true；本轮未进行第三方光影或双客户端联机验收。

该轮历史成品已冻结在 build/delivery/mushroom-optimized/modern-ite-0.2.12.jar，为 1541353 字节，SHA-256 FB33ACB34D5606929A6E2C1E6E9DD0F00D03881CA8E36570053405430B2E45DE；不包含 GameTest 或客户端审计类。新版成品见上方消失修复。

## 颠倒效果同步翻转玩家模型（2026-10-25）

`modern_ite:reversed` 现在接入原版玩家倒立渲染，按实体高度平移后绕 Z 轴翻转 180°，玩家皮肤、盔甲和手持物品一起倒立。保留原有镜头翻转和移动输入反向；效果解除后立即恢复正常，原版 Dinnerbone／Grumm 行为保持。可见状态同步共用 `PlayerVisualEffectSync`，对附近追踪玩家补发颠倒效果，支持开始追踪、刷新、移除和自然到期，正常倒计时不逐 tick 刷包。

隔离客户端 `./gradlew.bat runClient -PmodernIteReversedPlayerAudit=true --console=plain` 通过。真实混入后的本地／远程玩家判定、玩家旋转矩阵和普通僵尸对照均通过；宽／细两种装备玩家的 GPU 截图确认整体倒立，解除后逐像素恢复。报告为 `build/verification/reversed-player/client-audit.json`，截图位于同目录的 `mob-render-audit/`，日志为 `client.log`。

服务端通过 `build/verification/reversed-player/sync.init.gradle` 仅筛选 `BucketHeadSyncGameTests`，4 项真实 ChunkMap 追踪和原生效果包测试全部通过，覆盖铁桶效果回归及新增颠倒同步，日志为 `build/verification/reversed-player/sync-gametest.log`。本轮使用远程玩家渲染与原生观察者数据包验证两端，未运行两个真实客户端联机。

最终 `build compileGametestJava` 和 38 项 JUnit 通过，日志为 `build/verification/reversed-player/build.log`。产物 `build/libs/modern-ite-0.2.12.jar` 包含新渲染 Mixin 和同步类，已排除旧同步类与测试类；1,502,919 字节，SHA-256 `e9b84f6184cb211960411bf569c4dacdff0994e347ec1950e94074c5145d3212`，记录见 `build/verification/reversed-player/package-audit.json`。

## 主模组统一刷怪配置与可编辑默认值（2026-10-23）

ITE 0.2.9取消参考／自定义切换，以ITE 2.0.28数值为可编辑默认值。主模组的“怪物刷新权重 → 上限与刷怪节奏”页面通过可选接口接入34个刷怪控件；未安装ITE时不注册这些字段，仍显示本体配置。ITE入口仅打开同一主页面，原重复ITE规则页已移除。所有额度、日期、自然拥挤阈值、深层倍率、尝试次数和调度概率均有实际读写路径，保留独立深浅预算和来源物种条件。

旧配置在ConfigSpec加载前识别废弃开关并一次迁移旧默认值，移除开关后不再覆写用户后续编辑。主页面提供器验证了完整字段、类型／边界、非法请求不改值、有效保存到隔离TOML、调度与额度立即读取及原值恢复。怪物解锁天数、玩家死亡僵尸10%及日期／平安期豁免、分裂均保留。真实草地召狼回归发现新生狼尚未初始化地面状态导致无法寻路，在确认支撑后设置onGround修复，现已验证60 tick后召1～3狼且成功后不重复。

构建与**37项JUnit、315项全量ITE服务器GameTest全部通过**，日志`build/verification/unified-spawning/final.log`。本体单独安装的`mite_config,mite_spawning` **55项GameTest**通过，日志位于相邻本体工程`build/verification/unified-spawning-base-tests.log`。本体`runData -PmiteGameplayConfigClientAudit=true`也通过入口、后端链接与中英文静态审计；本轮未执行真实窗口渲染或双客户端联机。

配套产物保存在`build/verification/unified-spawning/delivery/`：主模组`mite-0.2.9.jar` SHA-256 `12a148599eb75ecf86b6d0368439174acdf0626b10388c0d3c25769ce53bfe39`；ITE `modern-ite-0.2.9.jar` SHA-256 `26497b4cbae8cd1d5680dbb877b33fd6f7ddea0f24d33dc33062dd77e3391249`。`package-audit.json`确认ITE263个生产类、743个资源与输出逐字节匹配，无旧重复规则页、测试或本体类混入；分裂源文件保持不变。新版ITE依赖主模组0.2.9的新接口，两个包需配套替换。

## 历史验证：可配置极难日期与10%玩家死亡僵尸（2026-10-23）

模组设置的ITE刷怪规则首屏新增 `extreme_mob_spawn_limit_day`，默认65、范围1～1000000，两种刷怪预设均生效。按历史最高日期解锁，门槛后额外Extreme自然怪及狂犬加入对应自然池；降低门槛可提前普通物种，原有更晚物种日期、维度、特殊池、光照、数量额度与拥挤保护仍生效。玩家僵尸仍为死亡事件专用，概率由25%改为10%；只有真实玩家死亡来源豁免日期及开局平安期，局部人口准入、失败回退和物品只释放一次的规则保留。

构建、**36项JUnit、310项全量服务器GameTest全部通过**，日志为 `build/verification/extreme-unlock-day/gametest-final.log`。覆盖两预设日期前后、动态调高／降低、历史回退、物种晚日期／维度、参考特殊群系与结构、自然权重0、无自然入口身份、真实自然资格／Finalize／Join，以及第1天且门槛999时的死亡掉落接管。10个概率结果逐个验证，1个成功、9个保留原掉落。首轮仅新测试的假玩家 `moveTo` 因无网络连接报错，改为既有夹具使用的 `setPos` 后全部通过，未因此修改生产逻辑。

生产包 `build/libs/modern-ite-0.2.8.jar`，1,463,656字节，SHA-256 `35b3c008a2548002cd0c265d92ea9128c8b68eefce5be748bfd761cb7d7637c7`。固定本体依赖为 `build/verification/extreme-unlock-day/mite-base.jar`，SHA-256 `b078c37b33ed6d319370b9b34bf345587c1588bd821b541e7ecf693b66879368`。`package-audit.json`确认265个生产类、743个资源逐字节匹配，无开发测试、本体类或嵌套JAR；分裂源文件保持不变。配置UI审计源和双语检查已更新，本轮未执行真实图形客户端或双客户端联机。

## 历史验证：ITE 生物在第 64 天结束后生成（2026-10-23）

参考和自定义两种预设均对全部 `modern_ite` 生物的自动生成增加历史最高日期第 65 天底线，覆盖自然池、刷怪笼、转换、替换、骑手、召援、事件和无生成原因的直接加入。更晚的物种日期与原维度、光照、平安期条件继续生效；本体 `mite` 生物日期、命令、生成蛋和已有存档实体保留。自定义自然池对物种日期取较晚值，防止统一底线把闪电骷髅第 96 天等原有晚期条件提前。

构建、**35 项 JUnit、301 项全量服务端 GameTest 全部通过**。新增真实入口回归覆盖两种预设的 45 种 ExtremeKind 加狂犬、第 64 天最后 tick `1535999` 拒绝、第 65 天首 tick `1536000` 解锁、九种自动生成原因、转换加入、召援、候选池过滤、已有实体与回拨；既有光照与生成权重夹具改为解锁后的日期。铁门防御的控制器恢复测试显式开启怪物 Better Combat 配置并在同步测试结束后恢复，适配其默认关闭的新基线。

初轮命令：`./gradlew.bat build runGameTestServer -PmiteJar=build/verification/ite-day65/mite-base.jar -PmodernIteGameTestDirectory=build/verification/ite-day65/run-final --console=plain`；日志为 `build/verification/ite-day65/gametest-final.log`。该轮固定本体依赖 SHA-256 为 `cf71cf3e58403f1d1c58f689a5b610debdcc3bc7905b641cb44be261b0951af5`。本轮未执行真实客户端或双客户端联机。

随后配套包含日常合成计时补表的新本体重新构建和全量验证，冻结依赖为 `build/verification/final-crafting-day65/mite-final.jar`，SHA-256 `82e2fb2b7c7b5804c1a3f436ae0b9f7e113fb78270f609d0b9995455002d76fb`。新本体首轮 300/301 通过，既有石英等级 2 交易断言偶发失败；只补充其库存、等级、经验和有效配置诊断后，使用独立测试世界再次 **301/301 全部通过**，包括第 64/65 天真实 tick 边界。前后本体仅合成计时相关生产类变化，石英和经验实现逐字节一致；未修改其生产逻辑，未确认该偶发失败的原因。最终日志为 `build/verification/final-crafting-day65/gametest-diagnostic.log`，配套产物核对为 `build/verification/final-crafting-day65/final-pair-audit.json`。

最终交付本体另补齐静态烟花配方 `firework_rocket_simple` 的源难度 100，冻结为 `build/verification/final-crafting-day65/mite-final-firework.jar`，9,584,906 字节，SHA-256 `b078c37b33ed6d319370b9b34bf345587c1588bd821b541e7ecf693b66879368`。使用该依赖再次构建并执行 **301/301 全量 GameTest 全通过**，第 64/65 天真实 tick 边界保留，石英失败未再次出现；ITE 成品哈希保持下方所列值。交付配套日志为 `build/verification/final-crafting-day65/gametest-firework-final.log`，核对记录为 `build/verification/final-crafting-day65/final-pair-firework-audit.json`，先前冻结依赖与日志均保留。

交付 `build/libs/modern-ite-0.2.8.jar`，1,461,791 字节，SHA-256 为 `1aaf25b70e0b755b24e362bf4e35bd83bcaba80bc2638d939bb107735b08b1ef`。`build/verification/ite-day65/package-audit.json` 确认 265 个生产类、743 个资源与编译输出逐字节一致，无测试类、本体类或嵌套 JAR。

## 振金熔炉右键无法使用修复（2026-10-22）

振金熔炉继承的原版 `FurnaceBlock.openContainer` 只接受 `FurnaceBlockEntity`，而振金炉实体继承 `AbstractFurnaceBlockEntity`，因此右键消耗了交互却未打开菜单。现在为振金炉重写容器入口，打开其真实实体的原生 `FurnaceMenu`，保留炉口可达限制和熔炉交互统计。

新增两项回归在修复前均复现失败，日志 `build/verification/vibranium-furnace-before.log`；修复后 **30项JUnit、5项熔炉GameTest全部通过**，日志 `build/verification/vibranium-furnace-fixed.log`。新增测试覆盖真实方块右键、菜单库存绑定、原生同步器向客户端菜单副本传输热量五、注册ticker第199/200 tick的产出边界、燃料消耗及四朝向阻挡后恢复；另三项为既有熔炉JEI索引和实际批量冶炼回归。新测试使用默认启用的 `modern_ite` 命名空间。

首次在 `build/verification/vibranium-furnace-snapshot` 中以已提交版本仅叠加本次熔炉源码和测试完成修复前后对照；随后对包含其他既有改动的当前完整工作区再次验证：构建、全部GameTest源码编译、30项JUnit和5项熔炉GameTest全部通过，日志为 `build/verification/vibranium-furnace-full-build.log` 和 `build/verification/vibranium-furnace-full-gametest.log`。完整构建与专项测试分别使用 `build/verification/vibranium-furnace-full.init.gradle`、`build/verification/vibranium-furnace.init.gradle` 隔离输出，固定本体为 `build/verification/vibranium-furnace-base/mite-0.2.7.jar`。

最终修复包 `build/libs/modern-ite-0.2.7-furnace-fix.jar` 包含当前完整工作区改动，为1,432,581字节，SHA-256为 `ea7a8b15c37ffa812eefcacfe07539a928a713c31fc8b55f140b6656e5b80f9d`；炉方块类与完整构建及隔离回归的编译输出均一致，无测试类、本体类或嵌套JAR，核对记录为 `build/verification/vibranium-furnace-package.json`。

## 大力士僵尸与击飞骷髅统一约15格（2026-10-22）

此前将平地受击的小跳高度作为减半基准，导致最终只有约 `0.577` 格，不符合十几格击飞的要求。现将两种怪的有效近战命中最终向上速度统一为 `1.6929821475097433` 格/tick，标准空气、上方无障碍时上升约15格；原生运动包量化后约 `14.998` 格。保留近战末尾设置速度、覆盖快落、金心承伤仍触发以及拒绝伤害不触发的规则。

23 项战斗 GameTest 全部通过，日志 `build/verification/fifteen-block-launch-gametest.log`。实测 `Player.travel` 覆盖72组运动状态／击退抗性组合、两种怪同高、连续命中及吸收生命；原生 `ServerPlayer` 运动包发送后，使用解码速度再次模拟实际移动，检查上升 `15±0.01` 格。负对照包含无敌、取消、受击冷却及盾牌完全格挡。专项命令为 `./gradlew.bat -I build/verification/launch-height.init.gradle runGameTestServer --console=plain`。

真实客户端在独立新世界完成四项验收：大力士僵尸、默认木剑击飞骷髅分别在平地和三层雪旁土墙攻击真实生存玩家，经原生网络同步和 `LocalPlayer` 正常 tick，两者四次实测均上升 `14.99836672524168` 格。测试玩家临时增加生命避免木剑直接击杀；客户端不注入速度。报告 `build/verification/launch-height-client.json` 状态为 `passed`、失败列表为空，日志 `build/verification/fifteen-block-launch-client.log`。可复跑命令为 `./gradlew.bat runClient -PmodernIteLaunchHeightAudit=true --console=plain`，自动创建并关闭专用测试世界和客户端。本轮未执行真实双客户端联机或完整第三方整合包测试。

`./gradlew.bat build compileGametestJava --console=plain` 成功，30项JUnit及全部GameTest源码编译通过，日志 `build/verification/fifteen-block-launch-build.log`。成品 `build/libs/modern-ite-0.2.7.jar` 的击飞实现与编译输出一致，无测试类；SHA-256：`8d5ea93d63e457fd029a719732ae10bb2dbae1033ba74e7447b26509579ff978`。

## 历史调整：大力士僵尸与击飞骷髅漏击飞修复（2026-10-22）

复现了快落抵消向上冲量，以及金心承伤未减少普通生命导致技能被跳过的问题。现在两种怪在真实近战成功且生命或吸收生命减少后，将最终向上速度固定为 `0.2681150704457247` 格/tick，标准空气中上升约 `0.577` 格；地面、空中、跳跃、快落和击退抗性均不改变此次高度。纵向技能完全移到近战末尾，保留骷髅原有水平击退和大力士的小幅水平分离及动画。

新增回归在修复前复现 5 项失败，日志为 `build/verification/reliable-launch-before.log`。修复后构建、30 项 JUnit、全部 GameTest 源码编译和 23 项战斗 GameTest 全部通过：72 组地面／空中、六种初始纵向速度、三档击退抗性及两种怪的真实命中与 `Player.travel` 高度；金心完全吸收仍起飞；连续有效命中；无敌、取消、伤害冷却和原生盾牌完全格挡负对照；实际 `ServerPlayer` 与 `ServerEntity.sendChanges` 捕获发送给受击者本人的小速度运动包。原生同步确认能发送低于 `3.9` 的最终速度，无需改变协议。日志为 `build/verification/reliable-launch-build.log`、`reliable-launch-gametest.log`，专项启动仍使用 `build/verification/launch-height.init.gradle`。本轮未重跑全量 GameTest 或真实双客户端联机实战。

## 历史调整：大力士僵尸与击飞骷髅高度统一（2026-10-22）

大力士不再采用固定高抛，改为与当前击飞骷髅共用命中向上冲量、原版近战结算及半高反解。普通地面命中最终向上速度均约 `0.268115070` 格/tick，标准空气上升约 `0.577` 格；相同运动状态与击退抗性下两者同高。大力士保留双臂上挑及 `0.25` 格/tick水平分离，完全吸收和拒绝伤害不触发技能，暗黑铁傀儡强度保持。

18 项战斗 GameTest 全部通过，其中用真实近战和 `Player.travel` 对照地面、空中、跳跃、两种下落速度及上升速度、普通／完全击退抗性共 12 组，核对两者最终纵向速度和实际上升高度一致；同时验证地面上升不足一格、快落保持、完全吸收、拒绝伤害和速度同步队列。专项命令仍为 `./gradlew.bat -I build/verification/launch-height.init.gradle runGameTestServer`，日志为 `build/verification/launch-height-aligned-gametest.log`。构建、30 项 JUnit 和全部 GameTest 源码编译通过，日志为 `build/verification/launch-height-aligned-build.log`。本轮未重跑全量 GameTest 或真实联机客户端实战。

## 历史调整：大力士僵尸与击飞骷髅高度减半（2026-10-22）

大力士最终向上速度降为 `5.710941971` 格/tick，标准空气无障碍上升约 `111.142` 格，为此前一半。击飞骷髅在完整近战结束后，按原版重力与空气阻力将最终上升高度减半，覆盖地面受击速度钳制，保留水平击退及既有快落；完全吸收和拒绝伤害不触发额外调整。暗黑铁傀儡保持原强度。

构建、30 项 JUnit、全部 GameTest 源码编译及 18 项战斗 GameTest 通过。真实 `Player.travel` 覆盖大力士半高、骷髅地面／空中／跳跃／下落及普通／完全击退抗性共 8 组半高对照，另覆盖快落、完全吸收、拒绝命中和旧高速度同步队列清除。专项启动包含 `SpawnBalanceTestSetup`，确保原有攻城尸和女巫召援测试满足日期前提。日志为 `build/verification/launch-height-build.log`、`launch-height-gametest.log`，命令为 `./gradlew.bat build compileGametestJava` 和 `./gradlew.bat -I build/verification/launch-height.init.gradle runGameTestServer`。本轮未重跑全量 GameTest 或真实联机客户端实战。

## 0.2.6 疯狗、矮冬瓜诅咒和末影人大头（2026-10-21）

新增独立敌对疯狗与速度 I、成功咬伤后 120 tick 的服务端自动挥砍；女巫在原诅咒流程中加入半生命、半攻击属性、半体型的矮冬瓜诅咒；末影人头部及原生发光眼睛固定放大 2 倍。玩法与管理员命令见 [三项生物更新](mob-additions.md)。

`build`、30 项 JUnit 和完整 266 项服务端 GameTest 全部通过，其中新增疯狗 4 项、失控攻击 5 项、矮冬瓜诅咒 7 项。覆盖真实攻击与受击、无敌拒绝、距离和墙体、120 tick 到期、原生施咒、属性恢复、牛奶与祛咒瓶、保存和跨维度、真实死亡复活以及管理员命令。日志为 `build/verification/mob-additions/gametest-rerun.log`。

隔离客户端 GPU 验证通过，报告 `build/verification/mob-render-audit.json` 的 `status` 为 `passed`、失败列表为空。相同镜头下末影人头宽由 35 像素变为 70，发光眼睛由 108 像素变为 468；愤怒和携物姿态、重复动画、正常身体尺寸及移速检查通过。疯狗专用狼模型、1.2 倍头部、愤怒狼材质及两个新状态图标通过。截图为 `build/verification/mob-render-audit/enderman_big_head.png` 和 `rabid_dog.png`，日志为 `build/verification/mob-additions/client-rerun.log`。本轮未进行真实双客户端联机实战或完整第三方整合包测试。

成品 `build/libs/modern-ite-0.2.6.jar` 的 990 个生产类和资源条目与构建输出逐字节一致，无 GameTest 或客户端审计测试类。SHA-256：`b865cff43334439fe2c4fa6a4f49f0eb8d92261cab85b6295efeb0de4fe59381`。保留了工作区原有铁桶头盔资源修改。

## 0.2.6 苦力怕与骷髅小型死亡分裂（2026-10-21）

各类苦力怕与骷髅默认以3%概率生成6～8只同类型小型个体，苦力怕自爆也可触发；幼体半体型、四分之一日期成长后生命、半攻击伤害，苦力怕爆炸半径减半，幼体不再分裂。保留骷髅配置开关、初始停滞和生成额度。镜像生命阈值、闪电箭固定伤害、黑色地狱苦力怕专属爆炸均已适配。本体固定站立尺寸原先覆盖原生SCALE，现按同步属性补回小型碰撞尺寸，并在生成落点检查前立即刷新。

使用本地构建的 `mite-0.2.6.jar`，执行 `./gradlew.bat build compileGametestJava`：30项JUnit、构建及全部GameTest源码编译通过。隔离世界执行 `./gradlew.bat -I build/verification/mob-splitting.init.gradle runGameTestServer -PsplitFocused=true`，11项专项GameTest全部通过：19种骷髅、10种苦力怕的真实死亡路径；失败概率与取消死亡；成长刷新、伤势、存读与尺寸；防重复和防递归；实际伤害管线中的近战、箭与闪电固定伤害；普通、地狱及黑色地狱爆炸半径；自爆后幼体存活；镜像生命复制；配置关闭与零数量；每名父体最多8个存活随从。

日志为 `build/verification/mob-splitting-build.log` 和 `build/verification/mob-splitting-server-verified.log`，安装包为 `build/libs/modern-ite-0.2.6.jar`。已有骷髅数量配置值会保留，将 `compressed_skeleton_expand_count` 设为7即可采用6～8只。此次未运行全量GameTest或真实联机客户端验收。

## 0.2.5 铁桶套头与第三人称遮蔽（2026-10-21）

铁桶僵尸成功近战命中玩家后施加独立 `modern_ite:bucket_head` 状态，持续 200 tick，重复命中刷新。原头盔实例及附魔、名称等组件保留，空头盔槽也不插入物品；到期或喝奶解除。玩家头上的铁桶由独立渲染层绘制，支持宽／细模型、下蹲及大头缩放，并通过原生效果包向追踪玩家同步。第一人称、背后第三人称、正面第三人称均遮挡上方 75% 视野，只露出屏幕底部 25%。南瓜僵尸的原生南瓜视野遮罩也在三个视角下生效，两种遮罩均不受 F1 隐藏 HUD 影响。

使用当前本地本体 `mite-0.2.5.jar`，隔离输出 `build/bucket-head`；构建、30 项 JUnit 和全部 GameTest 源码编译通过。9 项专项 GameTest 全部通过，其中 7 项覆盖真实近战、原头盔及组件保留、空头槽、拒绝命中、远程归因和其他僵尸负对照、非玩家负对照、刷新、自然到期及真实牛奶清除；另 2 项通过实际 ChunkMap 追踪、服务端 tick 和连接包捕获，验证新追踪者补状态、添加／刷新／移除／到期同步，以及普通倒计时不逐 tick 发包。

隔离客户端新建测试世界完成原生 GPU 检查：三视角铁桶遮罩逐像素相同，上部完全不透光、下部场景像素完整保留；南瓜遮罩三视角一致，F1 保留遮挡，双效果叠加仍保留铁桶上部不透明区域；移除后原像素恢复。宽／细玩家模型的独立桶层、原钻石头盔保留、下蹲和大头变换也通过检查。桶层采用原生铁块的不透明材质，完整覆盖内部头盔和面部。日志为 `build/verification/bucket-head/build.log`、`gametest-final.log`、`client-final.log` 和 `final-build.log`；图像及完整客户端报告分别位于同目录 `mob-render-audit/` 和 `client-audit.json`。

本轮安装包为 `build/bucket-head/libs/modern-ite-0.2.5.jar`，包含工作区已有修改；生产类和资源均与构建输出逐字节一致，无测试类、本体类或嵌套 JAR，核对见 `build/verification/bucket-head/package-audit.json`。本轮未重跑全量 GameTest，也未执行两个真实游戏客户端的联机实战。

提交前在当前 0.2.6 主线基础上，仅导出本次暂存内容至 `build/verification/bucket-commit/snapshot`，使用本体 `mite-0.2.6.jar` 独立验证：构建、30 项 JUnit、全部 GameTest 源码编译及 9 项套桶／同步 GameTest 全部通过。日志为 `build/verification/bucket-commit/candidate-build.log` 和 `candidate-gametest.log`；客户端 GPU 结果沿用上文此前验证，本次提交前未重新运行客户端。

## 0.2.5 灯笼种类精简（2026-10-20）

正常展示与合成仅保留艾德曼、振金；秘银保留注册及模型、语言以兼容旧存档，隐藏于创造栏、搜索和 JEI，移除合成配方；铜、银、金、铁、古代金属灯笼及专用模型、配方、语言移除。已有秘银灯笼的照明、耐久和金属粒修复继续生效。

执行 `./gradlew.bat build compileGametestJava`，构建、30 项 JUnit 和全部 GameTest 源码编译通过。通过 `./gradlew.bat -I build/verification/lantern-selection/focused.init.gradle runGameTestServer` 独立运行灯笼照明、铁砧修复和资源配方三组共 15 项 GameTest，全部通过，包含真实创造栏与搜索仅显示两档、秘银无任何配方产物以及三档修复验证。本轮未运行客户端或实际 JEI 界面验收。

发布包 `build/libs/modern-ite-0.2.5.jar` 为 1,344,578 字节，SHA-256 为 `794c0d4ca7e209dac0f121df616fac9ffc50f50f91a71339f520a84b56967b9f`。228 个生产类和 527 份 JSON 与源码及编译输出逐字节一致，确认仅三份灯笼模型、两份配方，无测试类、本体类、JEI 实现或嵌套 JAR。专项日志与包核对报告位于 `build/verification/lantern-selection/server.log` 和 `package-audit.json`；以下同步发布及更早记录保留为历史证据。

## 0.2.5 同步发布（2026-10-20）

本体与 ITE 同步发布为 0.2.5，仅调整版本元数据、默认依赖路径和最低依赖版本。ITE 的 228 个生产类与下方已验证交付包逐字节一致，本体的 1338 个生产类也与固定功能验证依赖一致，沿用下方 **217 项 GameTest** 的功能证据；对固定 0.2.5 本体依赖重新执行 **30 项 JUnit 和打包，全部通过**，不把改版本号视为再次运行 GameTest。

发布包 `build/libs/modern-ite-0.2.5.jar` 为 **1,348,205 字节**，SHA-256 为 `11f861dac2d3029499911e41c042fbfa8e1a2721ebc610888d7a328a298c0f66`；最低本体依赖为 0.2.5。包内 228 个生产类、737 份资源与输出逐字节一致，无测试类、本体类或嵌套 JAR。固定本体 SHA-256 为 `bd8fd7fc664bab7092c78251c62565eb9506db903aaa5ee5444a51221a2bce36`。构建日志与核对报告分别为 `build/verification/source-progression-0.2.5-ite.log`、`build/verification/source-progression-0.2.5-ite-package.json`。

## 0.2.1 旧版装备成长规则（2026-10-20）

本轮要求本体 0.2.4：非护甲成长装备上限为 15 加独立锻造等级，人形护甲为材质最低采集级乘 3 再加锻造等级；振金工具与护甲最高分别为 25、28。历史磨具组件保留，磨具点击不再消耗或扩展等级；零成长上限的皮革仍可镶嵌宝石并通过维护继承。锻造经验采用旧 float 表达式、整经验截断及护甲外层乘 2，单次奖励最多升一级并清空多余经验。

固定本体依赖 SHA-256 为 `3e88ab94e887cbaf316371dcaa92f1a18848cdb8f69bc8cda29747ccf0b77591`，保存在 `build/verification/base/mite-0.2.4-source-final.jar`。**30 项 JUnit、217 项组合 GameTest 全部通过**，包含实际 ServerPlayer 奖励截断、振金装备逐次升至上限、完整组件存档、皮革镶嵌、历史磨具无消耗和金属棒维护。组合日志为 `build/verification/source-modifier-final-ite.log`；随后仅补齐燧石/石/黑曜石/钻石四种原料采集级的纯算式一致性，重新执行 30 项 JUnit 和打包通过，日志为 `build/verification/source-modifier-final-ite-package.log`。既有刷怪笼设置测试补充登入后两 tick 的实体索引等待，配置切换的原倒计时断言保留。

交付包为 `build/libs/modern-ite-0.2.1-source-progression.jar`，**1,348,206 字节**，SHA-256 为 `8271f99bc74fba2ac68180ca04e7ae8984d9ae6283fe34912a9254ae788b73ff`。包内 **228 个生产类、737 份资源**逐字节匹配最终编译输出；无测试类、本体类或嵌套 JAR，依赖元数据最低本体版本为 0.2.4。核对报告为 `build/verification/source-modifier-final-ite-package.json`。下方其他版本的验证记录保留为历史证据。

2026-10-19 的 0.2.0 振金符文、15 种简易武器动画、单层原版流光验证见 [符文与流光验收](vibranium-runes-and-glint.md)；灯笼与大头效果的最新增量验证见下方对应节。下方 0.2.0 材质叠加包的字节数与 SHA 为本轮之前的历史构建。

**0.2.0 材质轮次**移除了背部光翼及安装座，保留振金原纹理并在甲面叠加星光，全套振金每件保护至少V的触发门槛保持。该材质轮次的构建、14项JUnit、标题页、实际GPU及包一致性检查通过，源码按功能分类提交；该轮刷怪调整的验证见下节。以下0.1.12及更早的通过结果、包哈希和光翼预览均为历史证据。

## 0.2.0 开荒平安期、昼长与刷怪平衡（2026-10-19）

主世界日历到达 `37000 tick` 前禁止全部自动敌对生成，动物、命令及刷怪蛋保留；保护状态在主世界保存，跨维度共享，时间回拨、死亡或重进不重置。历史最高日期32天前白天按本体边界以0.5日历tick推进，夜晚正常；第32天起恢复原生昼长。只设置NeoForge原生昼长速率，停时规则、睡眠及游戏tick保持原有语义。

深浅层改用共享额度：`floor(50 × 有效区块并集 / 128) + max(100, 当前日期)`，血月三倍，无有效区块为0。289区块时普通前期212、首次血月636；日期项第101天起继续增长。玩家水平32格、垂直8格内普通上限32、血月48；逐次复核并登记同tick尚未加入的怪。自然生成距离至少24格，主世界极难怪方块光照须为0；普通3轮×4次、血月4轮×4次，相位蜘蛛使用相同尝试数。

12种领主及同级强敌共享历史最高日期33天门槛，覆盖自然池、猪人替换、骑手、召援与事件；原有维度、权重和地形条件继续生效。普通召援每个召唤者最多8个存活随从，死亡和移除释放额度；存档中的随从UUID重新计数。龙、凋零及拆笼Boss挑战保留编队数量，但不绕过平安期和领主日期限制。命令豁免只传给显式根实体与NBT乘客，不传给它们之后的技能召援；既有存档实体继续保留。

一次性结构敌对守卫在平安期被拦截时，将原UUID、维度和实体NBT存入主世界延期队列；符合条件且所属区块载入后补回一次，避免海底神殿等结构的固定守卫永久丢失。队列跨存档保留并去重，循环自然刷怪不排队。没有召唤者UUID的本体自动召援也在真实Finalize/Join入口复核局部密度。

测试新增或更新日期额度与强敌门槛JUnit、日历策略、世界保护存读、跨维度状态、自然光照0/1/7真实传播、23/24格距离、8种自动生成原因、无原因加入、命令NBT实体树、刷怪蛋、同tick重叠玩家密度、交替深浅候选共用212额度、存活随从上限和读档重建，以及结构延期队列存读、自然候选不排队和原UUID只补回一次。原生 `ServerLevel.tickTime` 每组实推20次，确认早期白天日历+10而游戏时间+20、夜间两者均+20、停时时仅游戏时间+20，第32天白天恢复两者均+20。

修改全局时间的同步用例集中于独立 `spawn_balance` 批次，异步光照用例各自独立批次；测试保存并恢复游戏时间、日历、日历小数、速率、最高日、保护状态和停时规则。服务端战斗测试基线仅在原生GameTestServer中从第33天夜间开始，普通客户端和用户世界不受此测试设置影响。

最终构建、**25项JUnit与175项服务端GameTest全部通过**，其中 `spawn_balance` 19项、实际光照传播2项均通过。服务端175项耗时19.25秒，保留日志为 `build/verification/spawn-balance/verified-server.log`。首轮172项中的刷怪相关18项已通过，唯一失败为既有防御测试的玩家空间查询fixture；测试场地改用首次固定锚点和80格间隔，避免测试重排后场地重叠。最终全套175项包含该用例并通过，没有据此调整生产AI。

复现使用冻结本体 `build/verification/defense-intent/mite-0.2.0.jar`，SHA-256为 `e720e895f79338c80f57e21caa33ec951079ef0e0a1fc50a28f2038fa55f0353`；命令为 `./gradlew.bat build runGameTestServer '-PmiteJar=build/verification/defense-intent/mite-0.2.0.jar'`。本轮产物 `build/libs/modern-ite-0.2.0.jar` 为 **1,227,463字节**，SHA-256为 `b8aa575d63ce85ba224e8157fc8f6a1e39342863e1232facf857c1d0b0ae6461`。包审计 `build/verification/spawn-balance/package-audit.json` 确认192个生产类与编译输出逐字节一致，528份JSON可解析、全部编译资源一致，无测试类、本体类或嵌套JAR。产物保留工作区已有的其他改动，未修改本体源码或拓展版本号。

跨维度真实服务端测试载入主世界、下界和末地；地底世界未在该GameTestServer中实际载入，只能确认它复用相同共享规则，仍保留游戏内验收。真实联机客户端的昼长同步、多人长期刷怪分布和整合包组合本轮未实测。

提交范围另做隔离验证：排除任务开始前已有的拟态僵尸生命、概率和存档迁移改动及其4项新增测试，从Git暂存区导出至 `build/spawn-commit`。独立构建、**25项JUnit和171项服务端GameTest全部通过**。验证中补齐防御夹具的成长刷新及完整场地实体tick就绪等待，保留原有断言。提交候选包为 `build/spawn-commit/build/libs/modern-ite-0.2.0.jar`，**1,225,084字节**，SHA-256为 `08c24d5a87e51f8d7beee68e562c627439717d840f2e37a4f98a24c743ed75ec`；192个生产类与编译输出一致，528份JSON及资源核对通过，无测试类、本体类或嵌套JAR。审计为 `build/verification/spawn-balance/commit-audit.json`，服务端日志为 `build/verification/spawn-balance/commit-verified-server.log`。前述175项及其包哈希仍属于包含其他未提交改动的工作区验证。

## 0.2.0 持盾攻击意图与主动防御（2026-10-19）

普通盾经 ITE Mixin 接入本体 `ShieldBlockGoal`，与僵尸盗贼铁门共用 `DefenseIntent`。持械逼近、近战戒备、真实攻击、弓弩／三叉戟瞄准及预测来箭触发主动防御，取消随机起盾门槛。非仇恨玩家威胁只改变临时防御焦点；停步转身后继续追击原目标。有限窗口、强制休息、起盾延迟、斧破防及真实正面格挡范围保留。完整规则见 [攻击意图与主动防御](defense-intent.md)。

使用冻结本体 **0.2.0**，SHA-256 为 `e720e895f79338c80f57e21caa33ec951079ef0e0a1fc50a28f2038fa55f0353`，在独立 `build/defense-intent-build` 输出、`run-defense-intent-gametest` 世界运行。最终构建、**22 项 JUnit、161 项服务端 GameTest 全部通过**；配方／标签解析错误为 0。测试总数包含当前工作区的其他功能，本次意图与门防御分别有 10 组真实 GameTest，另新增 8 项数学测试。

覆盖两 tick 真实位置观测、停步／远离／传送、实际武器攻击距离、主副手远程使用、已装填弩、三叉戟、近期攻击过期、非仇恨玩家与稳定焦点，以及空手／挖掘／背对／隔墙／创造／旁观／盟友负例。来箭测试包含穿透、擦身、远离、途中阻挡及射手隐藏；松弓后通过世界实际推进箭矢，验证盾牌耐久减少且生命不损失。防御链覆盖 5 tick 起手、有限窗口、休息与破防、真实近战互斥、侧后伤害、转向限速、保留物理运动和放盾恢复追击。铁门另验证原生挥手及 Better Combat 状态恢复期间不举门、恢复后的 Pre 优先起门，同 tick Post 不重复计时；可选 Better Combat 客户端未安装，恢复用例使用本体真实状态接口构造隔离测试状态。

独立客户端 `modernIteDefenseAudit=true` 验证通过：普通盾／铁门 × 双惯用手共 4 组，**224 次原生客户端 tick、36 张 GPU 姿态图**，含侧转、反向、角度环绕及网络插值移动；头部每 tick 不超过 25°、身体不超过 15°，原生模型装备方向与实际身体／头部方向一致，并有卸下装备的像素负对照。普通盾使用原生服务端物品使用同步数据；没有加载既有世界或连接多人服务器。拼图已人工检查。

最终产物 `build/defense-intent-build/libs/modern-ite-0.2.0.jar` 为 **1,204,283 字节**，SHA-256 为 `ca456a66085f1c25da12e601ddaa219fd73faaffafa95943ca9bbf8180cfdffa`。184 个生产类与编译输出逐字节一致，3 个防御 Mixin 齐全，无测试类、本体类或嵌套 JAR。此包保留当前工作区其他待提交功能，未修改本体仓库或版本号。

日志和报告均在 `build/verification/defense-intent/`：最终服务端 `verified-server.log`、客户端 `client-audit.json`、包核对 `package-audit.json`，姿态拼图 `mob-render-audit/defense-intent-poses.png`。本轮命令为 `./gradlew.bat -I build/verification/defense-intent/isolated.init.gradle -PmiteJar=build/verification/defense-intent/mite-0.2.0.jar build runGameTestServer`；同一依赖和隔离 init 加 `-PmodernIteDefenseAudit=true runClient` 执行客户端专项。init 只设置上述独立输出与测试世界目录。

提交前仅提取持盾意图及其铁门防御前置代码，共 26 个文件，在 `build/verification/defense-intent/commit-check/snapshot` 独立完成构建、**22 项 JUnit、157 项 GameTest，全部通过**。拟态僵尸的并行源码、测试和文档改动均未纳入；上述 161 项与客户端图像仍为此前工作区验证记录。本次提交候选日志为 `build/verification/defense-intent/commit-check/candidate-build.log`，包核对为同目录 `candidate-audit.json`。

## 0.2.0 击退僵尸水平击退修正（2026-10-19）

击退僵尸从大力士的固定上抛分支分离，成功近战结束后追加 `3.2` 格/tick的向外水平速度，纵向完全保留原生受击及既有跳跃／下落速度。大力士与暗黑铁傀儡的上抛规则保持；下方0.1.10两种僵尸统一上抛的记录属于历史行为。

使用固定依赖 `build/verification/base/mite-0.1.10.jar`，独立构建、14项JUnit与14项战斗GameTest全部通过。新增回归用真实 `doHurtTarget` 对照普通僵尸，覆盖地面／跳跃／下落、四个攻击方向、普通／完全击退抗性共24组，确认明显水平推离、方向正确、纵向速度与普通受击一致；保留大力士半高、运动状态不改变上抛高度、拒绝伤害不追加特技和速度codec检查。

本次只运行 `ExtremeCombatRegressionGameTests`，未重跑全量GameTest或客户端。日志为 `build/verification/knockback-fix-gametest.log`；测试包 `build/knockback-fix-build/libs/modern-ite-0.2.0.jar` 包含当前工作区的其他待提交更改。

提交前仅提取本次5个文件的改动，在 `build/verification/knockback-commit/snapshot` 独立完成构建、14项JUnit和14项战斗GameTest，全部通过；日志为 `build/verification/knockback-commit/candidate-build.log`。

## 0.2.0 灯笼提携动画与耐久（2026-10-19）

第一人称绘制真实玩家手臂和袖子，手掌握住提环，前臂从侧面伸入，灯体向下悬挂；站立轻晃、行走摆动并保留装备切换和挥手过渡。第三人称提臂姿态、掌心锚点和悬挂摆动同步支持左右惯用手及主副手。弓弩、盾、望远镜、游泳等动作保留原有手臂姿态。

后续修复耐久同步引起的周期性抬手抖动：灯笼物品的原生换装备判断忽略单独的耐久变化，保持手持高度并立即更新渲染缓存；切换槽位、材质、空手和其他组件变化仍保留动画。构建与14项JUnit通过；原生客户端对八材质双手执行440次手持渲染器tick，连续耐久同步及最后一点耗尽均不降低手持高度，真实切换负对照正常。该回归与原有GPU／HUD／光照检查一起通过，日志为 `build/verification/lantern-wear-client.log`，结果位于客户端报告的 `lanterns.carry.durability_reequip`。

八种灯笼最大耐久依材质减半为铜800、银1200、金1600、铁2400、古代金属3200、秘银4800、艾德曼8000、振金12800。耐久条满值也显示，双语提示新增剩余／总耐久，副手槽上方显示数值，低于等于四分之一变黄、耗尽变红；F1隐藏数值。照明效果、每10 tick消耗2点和耗尽后保留物品的规则沿用。

使用固定本体 `build/verification/base/mite-0.1.10.jar`，独立输出构建、14项JUnit、6项灯笼GameTest全部通过。原生客户端专项通过40个物品显示样本及16个实际持灯样本，覆盖双惯用手、主副手、站立／行走、卸下后的共享模型恢复；另检查实际HUD满／半／空数值、F1与非灯笼负对照，以及原有照明和药水兼容。截图已人工检查。报告为 `build/verification/lantern-carry-client-audit.json`，姿态拼图及HUD截图在 `build/verification/mob-render-audit/lantern-carry-poses.png` 和 `lantern-durability-hud.png`。

混合工作区全量GameTest为142/144通过，失败为既有的 `idleextremezombiecanretaliateagainstanirongolem` 与 `idleextremezombiecanattacktheselectedbatmount`；对应历史基线复现见下节。本次未修改僵尸AI。灯笼专项的最终独立日志为 `build/verification/lantern-carry-focused-gametest.log`，客户端日志为 `lantern-carry-client-final.log`。

产物 `build/lantern-carry-build/libs/modern-ite-0.2.0.jar` 包含当前工作区其他待提交功能，170个生产类和528份JSON与编译输出／源码逐字节一致，无测试类、本体类、JEI实现或嵌套JAR。扣耐久抖动修复后的大小1,177,402字节，SHA-256为 `d46e1252e849a81af91962eccbb27acbb487dba751e31f82ead8974c886cd2c3`，最新包检查记录为 `build/verification/lantern-wear-package-audit.json`。

## 0.2.0 大头减速与镜头拉近（2026-10-19）

大头效果保留玩家头部和帽层两倍缩放，补充固定45%移速减益，以及客户端FOV系数额外乘0.75的镜头拉近。减速基准来自旧Extreme的 `getSpeedBoostVsSlowDown`；当前实现使用独立属性修饰符，刷新和升级不叠加，移除或自然到期均清除。原版速度、缓慢效果保留，玩家FOV设置不修改。最终视角还会叠加原生移速对FOV的影响，不能将额外0.75系数视为最终视角比例。

使用固定依赖 `build/verification/base/mite-0.1.10.jar`，在当前含其他待提交功能的工作区完成独立输出构建、14项JUnit和GameTest源码编译。新增5项服务端专项全部通过，覆盖实际玩家移速、等级与刷新、自然到期、原版效果共存，以及真实大头僵尸15格边界和施加刷新。隔离客户端新建测试世界检查通过：头部/帽层添加与移除、4组原生FOV采样（效果比例0/1、设置55/100）、重复查询和续时、玩家间隔离，以及已有FOV事件修饰的乘法组合。

全量GameTest为140/143通过，失败项为 `dragonbreathneverexpandsbeyondoneandhalfblocks`、`idleextremezombiecanretaliateagainstanirongolem` 和 `idleextremezombiecanattacktheselectedbatmount`。另在源码副本中将此次两个生产文件恢复为HEAD，保持其余工作区逻辑，单独运行这两类测试：13/15通过，两项相同的僵尸AI失败复现，龙息用例通过。全量测试未全部通过，龙息失败的完整原因尚未确认；本次未修改龙息或僵尸AI。

提交前仅提取本次7个文件的改动，在 `build/verification/big-head-commit/snapshot` 独立完成构建、14项JUnit和GameTest源码编译，全部通过；日志为同目录上级的 `candidate-build.log`。上述143项服务端结果与客户端检查属于此前混合工作区验证。

产物 `build/big-head-build/libs/modern-ite-0.2.0.jar` 为1,167,165字节，SHA-256为 `c20b9e814baa7975376aa13ffcb0580305804d15eb13fd54f3c497b443a07de9`；166个生产类与本次编译输出逐字节一致，无测试类、本体类、JEI实现或嵌套JAR混入。日志为 `build/verification/big-head-build.log`、`big-head-gametest.log`、`big-head-focused-gametest.log`、`big-head-baseline-gametest.log` 和 `big-head-client.log`；客户端与包检查报告分别为 `big-head-client-audit.json`、`big-head-package-audit.json`。

## 0.2.0 初次材质叠加历史构建：移除光翼，在原甲面叠加星光

背部光翼及安装座均已移除；星光叠加在原振金甲面上，原材质RGB和alpha都参与绘制，保留蓝灰颜色、明暗层次及像素纹理，也保留面孔、裸前臂及透明开口。玩家与僵尸共用原触发规则：四个正确槽位穿齐振金护甲，每件普通保护附魔或MITE保护成长词缀至少V，两类来源可跨部件混用，同件等级不相加。

**初次材质叠加构建历史状态：0.2.0验收通过。** 14项JUnit本轮执行通过，GameTest源码编译通过；服务端108项GameTest沿用0.1.11历史证据，本轮未重跑。标题页、原生GPU、200帧／10fps／20秒GIF和包一致性检查通过。玩家与僵尸的原材质颜色、纹理边缘、皮肤开口及动态星光均通过检查，背部原生轮廓2像素容差之外的新几何为0。本地包 `build/libs/modern-ite-0.2.0.jar` 为1,068,706字节，SHA-256为 `a473b57c60c9c1587dfe29479292a375d19d832ca5c506880cb770928c826d18`；157个生产类、528份资源JSON和3份shader均与编译输出或源码一致，包内无光翼类。动图为 `build/verification/mob-render-audit/cosmic-vibranium-armor.gif`，SHA-256为 `30d07b385e8a86a33fa02ed13581ec23157021ffda1321781abd0af56db33c5b`。日志为 `build/verification/armor-overlay-build.log`、`armor-overlay-client.log`、`armor-overlay-render.log`，当前完整核对见 `build/verification/release-audit.json`。初次构建当时仅保留本地改动；其后续源码与符文、原版流光修改一并分类提交。

## 0.1.12 历史版本：振金配色与根部向尖端流光

触发门槛保持为玩家或僵尸四个正确槽位均穿振金，每件普通保护附魔或MITE保护成长词缀至少V，可跨部件混用；同件两类等级不相加。甲面继续只使用原生护甲贴图alpha，RGB不用来上色；程序化星空采用原振金锭底色 `#404058`、`#4A5C8A`、`#6E6E86` 与高光 `#77CEFB`、`#D8D8D8`，保留面孔、裸前臂及透明开口。Re-Avaritia固定提交的渲染方法参考与独立程序化资源说明沿用下方记录。

4对、共8片阶梯像素光翼跟随最终身体姿态及幼年模型缩放。黄→绿→青色带以 `FLOW_PERIOD_TICKS=80`（4秒）由根部向尖端平移，亮屑沿翼移动；完整星空周期仍为400 tick（20秒），时间来自实体tick，额外粒子为0。固定姿态GPU审计分别比较0、5、10、80 tick，并用归一化色比排除单纯亮度脉冲：玩家两侧5／10 tick分别向外平移12／23像素，僵尸两侧为13／25像素；80 tick回归，轮廓IoU均超过0.95。

**本轮渲染范围验收通过。** 构建、GameTest源码编译、标题页与实际GPU检查通过；14项JUnit复用既有通过结果，服务端108项GameTest未重跑，历史来源明确为0.1.11的 `build/verification/cosmic-gametest.log`。新预览 `build/verification/mob-render-audit/cosmic-vibranium-flow.gif` 为200个原生GPU帧、10fps、20秒，SHA-256为 `25afd9c67ae946467963ee6eeaecb66094822762df769b97e645b1a48aa187dc`。

本地包 `build/libs/modern-ite-0.1.12.jar` 为1,077,523字节，SHA-256为 `675a8b1ea22c2915c048ee4efd05a20e3d9fcca0cbc0df5897bf7ba665a772b1`；160个生产类、528份资源JSON及3份shader资源均与编译输出或源码逐字节一致，无测试类、本体类、旧运行时类、嵌套JAR或JEI实现混入。日志为 `build/verification/vibranium-flow-build.log`、`vibranium-flow-client.log`、`vibranium-flow-render.log`，当前完整核对为 `build/verification/release-audit.json`。0.1.12源码提交包含全套振金保护V星空和动态光翼；下方独立0.1.10发布范围保留为历史证据，真实多人实战仍待验证。

## 0.1.11 历史本地版本：星空甲面与八片光刃

四个正确槽位均为振金护甲，且每件普通保护附魔或MITE保护成长词缀至少V时，玩家和僵尸共用星空甲面及背部光刃；两类来源可在不同部件混用。混入其他材质、缺件、错槽或一件不足V均不触发，同一件普通IV与成长IV不相加。原生护甲纹理只用于alpha覆盖区域，RGB不参与最终颜色；头、胸、腿、靴的可见甲面统一替换为星空，保留原生面孔、裸前臂与透明开口。

实现参考 [Re-Avaritia的固定cosmic.fsh](https://github.com/Nova-Committee/Re-Avaritia/blob/43fdb64ceacf07662c39c1e82cc07fdc322163ef/src/main/resources/assets/avaritia/shaders/core/cosmic.fsh) 的视线与分层星空方法，适配本项目NeoForge 1.21.1原生shader管线。星云、星点和颜色均独立程序化生成，没有复制上游星图或美术资源。每个实体的shader pass立即绘制，时间来自实体tick，不使用真实墙钟；400 tick（20秒）循环可用于固定时刻GPU复验。

参考图的背部结构落实为4对、共8片阶梯像素光刃，浅金经黄绿到翡翠绿流光；安装座和光刃跟随最终身体姿态，幼年模型采用对应身体分支缩放。星空与光刃共用400 tick周期，额外粒子数量为0。最终动态预览目标为 `build/verification/mob-render-audit/cosmic-light-wings-dynamic.gif`：40个实际GPU帧，每帧500毫秒，总长20秒。

**0.1.11历史状态：本地最终验收通过。** 最后亮度调整后构建、14项JUnit、108项GameTest、标题页及实际GPU检查全部通过，配方和标签错误为0。GPU控制覆盖完整星空甲面、皮肤开口、背部光刃连接、姿态与动态变化；40帧GIF已核对总长20秒，SHA-256为 `b35bc5f3547dd9fc3bb5562e2ca8c5cd8b9bfa4c2edcb1a4a335abc1c415aa4e`。发布包 `build/libs/modern-ite-0.1.11.jar` 为1,076,512字节，SHA-256为 `08726d0481484031538b7b553a5eae17c61692c1162c80d1c15ee6505d506e0f`；160个生产类与编译输出逐字节匹配，528份资源JSON及3份shader资源与源码逐字节一致，无测试类、本体类、嵌套JAR或JEI实现混入。日志为 `build/verification/cosmic-build.log`、`cosmic-gametest.log`、`cosmic-client.log`、`cosmic-render.log`；该版本历史核对摘要保存在 `docs/verification-summary.json` 的 `local_validation_0_1_11`；同名 `release-audit.json` 当前已更新至0.1.12。0.1.11当时未作为独立版本提交或推送，其后续实现纳入0.1.12源码提交；真实多人实战仍待验证。

## 0.1.10 已推送版本独立验收（2026-10-18）

该范围已随提交 `c03abc3f25cc6971a0127e1b264aee0fff3f3f11` 推送GitHub。验证时从候选树 `874bedee6d35186435001997ed02b62613868651` 建立 `build/verification/commit-prep/snapshot`，独立完成构建、**14 项 JUnit 和 102 项 GameTest**，失败和错误均为0，配方与标签解析错误均为0。102项是本次隔离提交范围的测试，与历史混合工作区的108项分别记录；最终文档仅补充实测证据，不改变已验证的代码和资源。

标题页检查通过45个生物渲染器、2个弹体、160个物品模型、7个状态效果图标和2个菜单工厂；振金棒以128×128单帧尺寸加载8帧动画，每帧3 tick。实际GPU检查通过45种纹理、14个重点模型、玩家大头添加／移除，以及5组生物粒子预览；所有检查仅使用隔离目录和自动新建测试世界，未进入用户存档。可选JEI实际界面检查仍是下文历史证据，本轮未重新运行。

发布包 `build/verification/commit-prep/snapshot/build/libs/modern-ite-0.1.10.jar` 为 **1,052,650 字节**，SHA-256 为 `2e509fb2ec3cf1ea8ae01c3985b230f54797dbff25d72d9c139255180aa6b74e`。全部 **152个生产类** 与本次编译输出逐字节一致，**527份资源JSON** 解析成功且与打包内容逐字节一致；无测试类、本体类、旧运行时类、嵌套JAR或JEI实现混入，已删除生物的刷怪蛋与掉落表均未打包。

日志：`build/verification/commit-prep/submission-build-gametest.log`、`submission-client.log`、`submission-render.log`。完整独立核对记录为 `build/verification/commit-prep/submission-validation.json`；标题页和GPU报告在同目录的 `snapshot/build/verification/`。真实多人高延迟、Better Combat安装后的实战及长期生存平衡仍待游玩验证。

## 0.1.10 历史行为：大力士与击退僵尸向上击飞

本次“大力士僵尸”和“击飞僵尸”分别对应 `modern_ite:zombie_fly_away` 与现名“击退僵尸”的 `modern_ite:zombie_knockback`；旧Extreme资源和当前注册均没有第三个独立“击飞僵尸”身份。两者的成功近战命中统一为向上抛飞：最终 `vy = 9.105464833` 格/tick，水平速度仅作 `0.25` 格/tick的小幅分离；不再随天数增大，也不保留原击退僵尸的远距离水平弹射。

暗黑铁傀儡的高度基准固定为最终 `vy = 15` 格/tick。按标准空气中的原生重力与阻力逐tick递推，从命中位置计算的理论最高上升量约为 `444.57` 格；两个僵尸约为 `222.285` 格，目标是实际高度约为其一半，不能直接把初速度除以二。这些数值为标准空气理论基准；本次隔离候选提交的真实 `Player.travel` 测试已确认半高比例，误差小于0.02格。

此前在 `LivingDamageEvent.Post` 应用特技时，事件之后仍有原生受击击退逻辑，可能覆盖已经施加的向上速度。现在由 `ZombieVariant` 和 `GolemVariant` 的实际 `doHurtTarget` 成功返回后再设置最终速度，并同步到玩家客户端，确保近战命中链结束时保留完整击飞。

历史混合工作区在2026-10-18通过构建、14项JUnit及108项GameTest，配方和标签解析错误为0。其真实近战链、真实玩家 `travel` 半高（误差小于0.02格）、18组运动／抗性组合、拒绝伤害和速度codec检查均作为历史证据保留；日志为 `build/verification/launch-build.log` 与 `launch-gametest.log`。这些历史数字不代表本次候选提交。本次隔离范围的102项GameTest已通过，包括真实近战链、半高、18组运动／抗性组合、拒绝伤害和速度codec；发布包一致性通过，多人实战仍待验证。

## 弓箭手预判与静止命中率（2026-10-18）

普通骷髅、本体长死人及 11 种拓展骷髅共 13 个实体类型，在简单、普通、困难三个难度分别验证 6、15、30 格平地距离，以及 15 格距离的正负 5 格高低差。每个组合以 100 支固定随机种子的真实原生箭射击已加入世界的静止生存玩家，逐 tick 执行箭矢碰撞，以实际扣血计数；195 个组合、共 **19,500 箭全部命中，每组最低 100/100**，达到至少 95% 的目标。场景为无遮挡空气环境、站立玩家，不以伤害直调或仅方向检查代替命中。

移动测试覆盖全部上述骷髅的 0.215 格/tick 横向走位，每种各 100 箭，预判命中至少 85%，且比无运动信息对照至少多命中 60 箭；猪人真实持弓 Goal 的静止与移动各 100 箭也通过对应门槛。另覆盖服务器位置取样识别停步、反向、传送及同 tick 多弓手共用观测，石墙遮挡拒绝射击，以及发射后持续遵守原生重力、阻力。6 项新增纯数学测试独立积分弹道，验证静止距离/高差/朝向、5 类移动轨迹、限幅、不可达目标及数值边界。

在包含其他待提交改动的当前工作区，以本地固定 `build/verification/base/mite-0.1.10.jar` 为依赖，执行 `./gradlew.bat build runGameTestServer -PmiteJar=build/verification/base/mite-0.1.10.jar`，**14 项 JUnit、105 项 GameTest 全部通过**，配方与标签解析错误为 0。发布包 `build/libs/modern-ite-0.1.9.jar` 的 158 个生产类逐项匹配当前编译产物，包含预判 Mixin，不含测试类、本体类或嵌套 JAR；包检查记录为 `build/verification/predictive-archery-package.json`。

提交前从 `322bc1e` 单独提取本次弓箭手代码、测试和文档，在 `build/verification/archery-commit-scope/snapshot` 验证候选提交：构建、**14 项 JUnit、67 项 GameTest 全部通过**，三种难度的静止测试仍全部为 100/100。候选保留基线版本及其他功能，显式使用上述固定本体包的绝对路径；日志为 `build/verification/archery-commit-check.log`。此前 105 项结果属于混合工作区验证。

## 彩石及相关方块移除（2026-10-18）

移除 16 色彩石、彩石砖、台阶、楼梯、墙和缓冲彩光石，共 96 个方块及其物品注册；删除 720 个专用资源文件，清理配方、掉落、挖掘标签、中英文名称、素材来源记录及生成脚本。

在包含其他待提交开发改动的当前工作区中，使用本地已验证的 `build/verification/base/mite-0.1.10.jar` 作为依赖，`build runGameTestServer` 通过，8 项 JUnit 和 97 项 GameTest 全部通过；配方解析错误与标签加载错误均为 0。该工作区源码与发布 JAR 均无已移除内容的代码或资源引用。日志与专项报告分别为 `build/verification/remove-colorful-build-gametest.log`、`build/verification/colorful-removal-audit.json`。

## 自动验证范围

- JUnit：日历边界、累计血月数、共享额度、日期增长及领主门槛、生命门槛、强化运算和经济抽取规则。
- 组合 GameTest：实际注册与组件序列化、45 种实体创建和保存、镜像装备引用、矿工寻路、专属弹体、Boss 基础生命和日成长、主装备组件维护、宝石槽不复制、四甲属性叠加、锻造成功/失败及读档继续、宝典真实制作流程、交易去重/读档/换职、真实钓鱼表、环境计数、复活安全和容器物品唯一性。
- 客户端自动检查：在隔离目录启动到标题页，检查45种生物及两个弹体渲染器、所有新增物品模型、两类菜单注册和七种状态效果图标；另在专属新世界做模型与粒子截图。
- 基础模组 0.1.9 独立回归：1590 项 JUnit、2054 项 GameTest 全部通过（`../miteto1.21.1neoforge/extension-base-regression.log`）。该记录不能替代其他会话在此之后修改的回归。

2026-10-18 的 **0.1.1** 最终构建：**8 项 JUnit、50 项组合 GameTest 全部通过**，包括亡灵恶魂充能同步和自然生成落点回归；配方解析错误 0、缺失标签错误 0。标题页自动检查 **50 个实体/弹体渲染器、253 个物品模型、7 个效果图标、2 个菜单工厂全部通过**。另完成下述五种生物的实际 GPU 绘制，不包含完整游玩和菜单视觉截图验收。发布 JAR 的边界与逐文件来源记录见 `build/verification/release-audit.json`。

仓库保留可审阅的精简结果 [verification-summary.json](verification-summary.json)。构建日志、运行存档和 `build/` 下的完整报告只在本地保存，不进入 Git 历史。

## 盾牌耐久消耗调整

仅安装 ITE 时生效：成功格挡后的玩家盾牌耐久消耗为本体的三倍，怪物为本体的一半并向下取整。例如耐久损伤预算为 4 时，本体扣 5 点，ITE 玩家扣 15 点、怪物扣 2 点。倍率在原生耐久附魔结算前应用；预算低于 3、取消事件、零预算、绕背不消耗和盾牌破损回调保留。本体源码不包含此倍率调整。

2026-10-18 验证：ITE 构建和 8 项 JUnit、54 项组合 GameTest 全部通过。新增 `ShieldWearGameTests` 的 4 项用例覆盖所有已注册盾材质、玩家/怪物、主副手、事件改写预算及末点破损。日志为 `build/verification/shield-wear-build.log` 与 `build/verification/shield-wear-gametest.log`。本体单独运行的 23 项相关 JUnit、34 项盾牌 GameTest 也全部通过，日志为 `../miteto1.21.1neoforge/build/verification/shield-wear-baseline.log`。

## 副手材质灯笼（2026-10-18）

秘银、艾德曼光源核心保留原注册 ID，改用立体灯笼模型；新增铜、银、金、铁、古代金属、振金六种材质。八档最大耐久为 1600、2400、3200、4800、6400、9600、16000、25600，所有材质的照明一致。只有未耗尽的副手灯笼生效，生存模式每 10 tick 消耗 2 点，末点可用，耗尽保留物品。创造免损耗，旁观不生效。

服务端仅消耗副手灯笼耐久，客户端接入原生光照计算；不再添加普通夜视效果，取下当帧恢复光照，已有夜视药水保持原状态。八份工作台配方统一使用对应材质 5 锭、1 玻璃、1 火把；中英文名称、提示、共享模型和资源生成器同步更新。

2026-10-18 在含其他并行开发改动的工作区中独立构建通过，8 项 JUnit、97 项 GameTest 全部通过，配方和标签解析错误均为 0；新增 5 项灯笼用例覆盖全部材质、背包和主手无效、只磨损副手、末点耗尽和普通夜视药水完整保留。最终日志为 `build/verification/lantern-final.log`，固定依赖 `build/verification/base/mite-0.1.10.jar`。

原生客户端灯笼专项验收通过：八材质均为 72 面立体模型、贴图无缺失，GUI 和第一／第三人称双手共 40 个 GPU 显示样本正常。真实玩家光图像素的 RGB 总和从暗处 42 提高到 756；全部材质亮度一致。主手／背包、耗尽和旁观负对照通过，装备切换不等待光图 tick 即可恢复；7 tick 短效药水的原对象、时长及原生渐退强度保持，灯笼亮度与原版完整夜视一致。报告为 `build/verification/lantern-client-audit.json`，预览图为 `build/verification/mob-render-audit/lantern-eight-materials.png`。

为避免同目录其他聊天的构建覆盖，本轮产物位于 `build/lantern-verification/libs/modern-ite-0.1.9.jar`。153 个生产类逐字节匹配编译输出，八份模型／配方与双语提示齐全；测试类、本体类及嵌套 JAR 均未打包，旧客户端核心 mixin 已移除。核对报告为 `build/verification/lantern-release-audit.json`。

提交前从 `21c2f07` 单独提取灯笼修改，在 `build/verification/lantern-commit-scope/snapshot` 验证候选提交：构建、8 项 JUnit、59 项 GameTest 全部通过，配方和标签解析错误为 0。该候选保留基线的版本及其他功能，日志为 `build/verification/lantern-commit-check.log`；上述 97 项及 153 类记录属于此前混合工作区验收。

## 0.1.7 生物修复与外观调整

本节记录生物战斗、生成、装备和模型调整，移除亡灵恶魂及两个旧版掠夺者注册和刷怪蛋，现有45种生物。原版掠夺者保留身份和袭击/巡逻AI，并可使用原拓展弩。

| 范围 | 修改与验证重点 |
|---|---|
| 僵尸外观 | 迷你恶魂头和触须、龙首、双段铁门盾牌、倒扣铁桶、两倍大头、大力士双臂铁傀儡式上挑；玩家桶盔和大头效果共用有效渲染入口 |
| 骷髅与苦力怕外观 | 凋零射手模型、疾跑前倾和加长腿、修长黑色相位及紫眼、混乱旋转箭头 |
| 粒子 | 不朽尸皇暗红灵魂环、闪电电弧、漂浮云雾、烈焰旋转火焰、湮灭紫黑逆传送与烟雾 |
| 伤害与控制 | 击退僵尸原力度×3、大力士和击飞骷髅上抛增强、暗黑铁傀儡攻击×2；真实箭命中链核对闪电6点真伤及漂浮；鼠标输入临时×12 |
| 视野与爆炸 | 万圣节用原版南瓜遮罩；闪光白屏并渐退；闪光/凋零对爆炸可见范围施效；隐身苦力怕死亡/爆炸前清除隐身，阻止永久药水云 |
| AI与生成 | 镜像/双武器骷髅幂等切换本体战斗目标，僵尸领主真实双向近战可用；攻城骑手绕过本体普通僵尸成人策略并保持幼年；漂浮骷髅仅地底自然生成 |
| 装备与龙息 | 随机僵尸四甲每件独立50%、主手70%，材质独立；龙息云最大半径固定1.5格；尸皇全甲保护V；大头移除钓竿 |
| 女巫与替身 | 女巫不互伤、不互相锁敌，召唤吸血蝙蝠和蜘蛛；替身完整接管真实死亡掉落，37堆栈带附魔/磨损重载验证，死亡不依赖玩家击杀或doMobLoot且只释放一次 |
| 旧存档与联机 | 已初始化的旧生物执行一次装备/AI迁移；大速度自定义同步绕过原版运动包±3.9截断，双端均需0.1.7 |

本轮新增实质回归包括实际箭伤害、背包NBT存读、真实爆炸、女巫随从上限、武器AI对象保留、攻城幼年存读、旧装备迁移和精确速度包编码。客户端使用隔离平坦世界验证45种纹理和14个重点GPU目标，另检查大力士实际攻击姿态、玩家大头添加/移除和新增粒子入口。截图在 `build/verification/mob-render-audit/`。

历史混合工作区于2026-10-18通过串行构建、8项JUnit及87项GameTest，配方和标签解析错误为0；当时还完成45种生物、2个弹体和7个效果图标的资源检查，以及14个重点GPU模型样本。此处仅保留历史来源，相关截图和测试数量不能代替本次候选提交树的隔离验证；本次发布包的生产类一致性与资源边界需重新核对。

本体源码未修改，构建继续固定使用同一份0.1.10依赖。Better Combat接入沿用本体SourceMeleeGoal桥接；本轮未安装Better Combat做完整联机实战。长期生存平衡、多人高延迟和大量特效同屏仍需游玩验证。

## 0.1.6 大棒模板升级

依赖包含装备升级模板的本体 0.1.10。铜／银／金→铁、铁→远古金属→秘银→艾德曼→振金共七条原生锻造配方，每条消耗模板、原棒、目标锭各一个；四种低阶直接制作配方保留，四种旧高阶工作台升级配方移除。复用本体转换逻辑继承品质、附魔、成长及拓展组件，并采用目标材质的属性与按比例换算的磨损。

2026-10-18 构建、8 项 JUnit 和 **68 项组合 GameTest** 全部通过。新增五项大棒用例验证真实配方加载、八种材质与锭的完整合法性矩阵、缺槽／错模板／越阶／降级／终阶拒绝、全组件及磨损继承、普通取出与 Shift 取出的真实锻造菜单消耗和旧预览防复制。

本轮只重新构建本体以取得已有新模板和扩展接口，没有编辑本体源码。组合验证固定使用 `build/verification/base/mite-0.1.10.jar`，SHA-256 为 `277c0fdfaec26c950b8ae7e601788530a8565894843d5fb4abd40e1a75342a97`，通过 `-PmiteJar=build/verification/base/mite-0.1.10.jar` 指定，避免其他会话继续出包时改变测试依赖。旧本体独立回归记录是历史结果，不能替代本轮本体的完整独立回归。

不安装 JEI 的标题页资源检查通过。JEI 19.57.0.451 实际客户端验证七条原生锻造配方、七个原生布局、产物 R 查询及默认锻造台左栏；四种高级棒旧配方在加载数据、原版合成分类和本体全部工作台分类中均为零。布局输出按原生 `recipe.assemble(...)` 的完整组件结果核对，包含继承品质。艾德曼棒→振金棒的实际页面截图为 `build/verification/forge-jei-audit/club-smithing-upgrade.png`。单一强化分类与振金熔炉回归也通过。

## 0.1.5 振金熔炉 JEI

振金熔炉原先只通过运行时策略提供热量五的能力，本体 JEI 枚举的是另一份固定熔炉索引，因此没有为它生成分类。现在仅在拓展内补充该索引，本体自动为它生成唯一的 `mite:furnace_modern_ite_vibranium_furnace` 分类，继续复用实际熔炼预览和原生配方布局，不复制配方计算。

熔炉界面的进度箭头优先打开振金熔炉分类，避免 JEI 的原版入口抢先打开已隐藏的普通冶炼分类。仅处理振金熔炉已同步的热量五界面与箭头区域；其他熔炉和区域保留原处理。JEI 显示保证获得的产物，5% 额外一件的概率通过物品说明展示。

按用户后续要求，本次不修改金属棒的合成、工作台规则或升级逻辑，等待本体的升级模板。

2026-10-18 构建及 8 项 JUnit、未安装 JEI 的 63 项组合 GameTest 全部通过。新增 3 项用例覆盖九种设备索引、每条振金页所有输入与燃料组合的实际预览、热量五配方、沙子温度分支、黏土 1～4 件批量及真实第 200 tick 产出。

JEI 19.57.0.451 实际客户端通过：振金炉只有一个对应分类，共 102 条配方，五个热量档的原生布局、炉用途 U 查询及产物 R 查询正常；箭头首个处理器确实打开该分类，左栏只有振金炉。普通炉、地狱岩炉和箭头区域外保留原处理，单一强化标签回归通过。截图为 `build/verification/forge-jei-audit/vibranium-furnace.png` 和 `vibranium-furnace-heat-5.png`。

## 0.1.4 单一强化标签

强化配方合并为唯一的 `modern_ite:forging` 分类，顶部标题统一为“强化锻造”。每条配方分别登记可用台的不可见催化剂，保持铁台等物品的 JEI 用途查询准确；不再把四种台注册为整个分类的全局催化剂。

独立的可选客户端 JEI 钩子根据当前排序后可见的配方生成原生左栏，同屏有多条配方时取可用台交集。只作用于强化分类，沿用本体铁砧的缓存/翻页处理方式，不改变其他分类。未安装 JEI 时跳过该钩子。

2026-10-18 最终构建通过 8 项 JUnit、未安装 JEI 的 60 项组合 GameTest 和标题页资源检查。安装 JEI 19.57.0.451 的真实客户端确认只有一个强化分类及一个顶部标签，1122 条强化配方和 50 个原生布局检查通过；各档装备左栏分别为 4、3、2、1 个台。铁、秘银、艾德曼、振金台的用途查询分别返回 132、468、762、1122 条有效配方。

同屏铁与振金配方仅列出共同可用的振金台；对铁剑的普通 R 查询、原生下一页切换及左栏更新均通过。截图保存在 `build/verification/forge-jei-audit/`，其中 `forging-tier-0.png` 展示单标签和四台左栏，`mixed-tier-0-and-3-single-tab.png` 展示混合页，`native-page-before-next.png` / `native-page-after-next.png` 展示实际翻页。本次未修改本体源码，生物绘制沿用 0.1.2 已通过的记录。

## 0.1.3 强化锻造 JEI

JEI 19.57.0.451 为客户端可选依赖，不嵌入发布 JAR；未安装时，客户端及独立服务器保持可运行。独立的四个最低台阶分类使用 JEI 公共催化剂接口，在原生左栏展示全部符合实际强化条件的锻造台。

| 装备材质 | 最高强化等级 | 左栏锻造台 |
|---|---|---|
| 铁 | 3 | 铁、秘银、艾德曼、振金 |
| 远古金属 | 3 | 秘银、艾德曼、振金 |
| 秘银 | 5 | 秘银、艾德曼、振金 |
| 艾德曼 | 7 | 艾德曼、振金 |
| 振金 | 10 | 振金 |

配方索引读取真实注册装备与服务端规则，包含每个有效强化等级的输入、输出、材料、斧和战锤、耐久消耗、耗时/失败概率区间及品质奖励。普通石和万能石分别展示，失败消耗规则在提示中说明。未注册全局物品子类型，也不隐藏或替换本体现有配方。仅强化界面的进度箭头提供入口，同类宝石镶嵌界面不启用入口，强化按钮保留原操作。

8 项 JUnit、未安装 JEI 的独立服务器 **60 项组合 GameTest** 全部通过；其中 6 项新增强化配方回归对照真实锻造操作。另保留了并行的护盾耐久修复和其 4 项测试。未安装 JEI 的标题页资源检查也通过。

真实安装 JEI 的客户端检查通过：共 **1122 张强化配方页**、**50 个原生配方布局**，完整核对全部装备/等级/强化石变体；箭头实际打开 JEI，宝石界面无强化入口；原生左侧工作站逐个检查并截图，分别为 **4、3、2、1** 个独立可见槽位。报告为 `build/verification/forge-jei-audit.json`，截图为 `build/verification/forge-jei-audit/forging-tier-0.png` 至 `forging-tier-3.png`。所有客户端测试只使用工程内新建的隔离测试世界，正常保存退出。

## 0.1.2 大力士僵尸贴图修复

来源 `RenderZombieFlyAway` 使用 `new ModelZombie()`，默认逻辑 UV 高度为 64；之前依据 PNG 的 64×32 物理尺寸误用了 32 高度，导致眼睛、身体和四肢采样错位。现在为大力士单独注册 64×64 逻辑 UV 模型，保留镜像肢体映射。

来源贴图的头部外层是不透明绿色，会遮住实际脸部，因此大力士专用模型保留空的 `hat` 节点，让原始脸部和眼睛正常显示；装备头盔仍由独立护甲层绘制。红色食尸鬼继续使用原来的 32 高度模型。本次只调整模型，未重绘或转换来源 PNG，也未修改本体工程。

0.1.2 构建和 8 项 JUnit、50 项组合 GameTest 全部通过。客户端实际绘制检查增加大力士这一第六个目标，六种生物均通过：大力士的旧 32 高度模型负对照与修复后有约 92.89% 的体表像素不同；修复后头部绘制有 156 个黑眼像素，保留不透明外帽的 64 高度模型负对照为 0，证明两个问题均已覆盖。头部、躯干和四肢逐顶点 UV 检查也通过。

大力士完整截图为 `build/verification/mob-render-audit/zombie_fly_away.png`，头部和两个错误模型的对照图位于同一目录。来源 PNG 的 SHA-256 仍为 `a43d30564026526e12ab075a8601767a1783470e1f017a0cc290aba035e920f6`，与旧 JAR 中对应文件一致。

## 0.1.1 生物渲染修复

- 流浪女巫、女巫领主、湮灭骷髅的来源发光图在全透明像素里保留白色 RGB。原版 `RenderType.eyes` 使用加法混合，不按这些像素的 alpha 遮罩绘制，导致全身发白；改为丢弃透明像素的自发光层，保持来源 PNG 原样。
- 亡灵恶魂保留来源的原版恶魂本体与自有发光层组合，修正透明混合，并按充能状态切换普通/攻击贴图。服务器同步预开火标记，沿用现有攻击冷却。
- 猪人领主显式选择僵尸猪灵材质，避免原生 `PiglinRenderer` 仅按原版实体类型查材质时抛出异常。对应实际游戏报告为 `crash-2026-10-18_14.06.36-client.txt`。
- 开发目录 `crash-2026-10-18_11.51.24-client.txt` 是 NeoForge early display 的 UnionFileSystem 初始化异常，发生在游戏初始化阶段；开发 `runClient` 任务现在只在本工程对应运行目录的 `config/fml.toml` 中设置 `earlyWindowControl = false`，新目录也会得到该修正，其他配置保留。

原有标题页检查只确认渲染器存在，没有执行实体绘制，无法发现这次问题。新增 `modernIteMobRenderAudit` 检查会在专用目录创建测试世界，实际调用全部 48 种实体的材质选择，并对这五种生物执行 GPU 绘制、读取像素及保存截图；结果写入 `build/verification/mob-render-audit.json`。它不操作启动器目录或用户存档。

最终绘制回归 **passed**，无失败：两种女巫发光层只影响约 1.07% / 0.87% 的体表像素，湮灭骷髅暗光下只影响约 1.43%，亡灵恶魂充能改变 6637 个像素，猪人领主材质选择和实际绘制均成功。女巫和湮灭骷髅各有一次旧加法绘制负对照，均能重现整身白罩，确认检查能捕获原错误。截图位于 `build/verification/mob-render-audit/`。测试世界在启动区块完成后再检查，最后正常保存退出。

此绘制验证使用原生 NeoForge 客户端、本体 0.1.9 与本拓展；未覆盖用户整合包的所有其他模组组合。

## 分批游戏内验收

在备份的测试存档中同时安装本体和拓展，先检查旧物品和品质/成长不变，再按以下顺序操作。

| 批次 | 操作 | 检查重点 |
|---|---|---|
| 日历 | 依次到第 128、144、208、224、256 天的日夜交界，再回拨时间并重登 | 128 仅蓝月；其余指定日为血月；装备进阶依据历史最高日期，不因回拨倒退；老怪不重抽装备 |
| 刷怪 | 双人重叠区块分别在地表和深层观察，血月与普通日对照；对照第100/101天 | 共享额度随日期增长、区块并集、局部32/48限制、自然24格距离、方块光照0、骑手及随从实际高度、碰撞与生成取消 |
| 开荒保护与昼长 | 按默认配置将新世界推进至第一天入夜；跨维度、死亡、重登及回拨时间；第31/32天对照 | 主世界日历达到 13000 刻时结束保护，允许符合条件的敌对生物自动生成。早期白天双倍、夜晚正常，首次血月日恢复昼长，停时和睡眠语义保持 |
| 新生物 | 对来源表的 48 个身份逐一使用生成蛋/自然入口，制造目标后战斗并重登 | 模型、声音、换位/控制/召援/阶段、装备、掉落和保存；专属技能需要实际战斗观察 |
| 生成入口 | 第31/32/33天巡逻/前哨站、领主自然池/替换/骑手/召援、地底拆笼；玩家实际死亡 | 领主及同级强敌统一第33天，回拨不重新上锁；保留维度和事件条件，Boss编队与普通随从上限分别验证 |
| 生命 | 日期 95/96/127/128/169/170；135 级四甲六阶生命宝石；卸下一件后死亡重登 | 20/30/40 日期门槛、170 后 84 点、提升上限不回血、卸装截断、多排心形、营养最多 20 |
| 宝石 | 八孔同类型不同阶反复装拆、Shift 点击、关闭容器、破坏工作站 | 同类仅最高阶生效，装备和投影宝石不能同时取出复制，返回物品不丢失 |
| 成长 | 非护甲按 15 加锻造等级、护甲按采集级乘 3 加锻造等级；振金护甲锻造 10 时到 28，磨具点击不消耗；修理/升级/砂轮各一次 | 主装备宝石、历史磨具、独立锻造与成长都保留，牺牲装备不合并 |
| 强化 | 四档台和不同材质的斧/锤，强制观察成功及失败，过程中重登/关界面/拆台 | 来源材料和耐久消耗，失败不掉级，重新加载不重复消耗或产出 |
| 生活建筑 | 自然生成矿物与枫树、染色循环、光源核心、熔炉五级热量、私有箱、堡垒之眼和复活阵 | 实际获得路径、材质、交互、跨维度与阻塞落点、容器保存和唯一掉落 |
| 多人经济 | 钓鱼、成熟作物破坏/附魔采收、村民交易/补货/换职、破坏他人私人箱 | 凭证来源和概率、交易不重复追加、取消操作无奖励/广播、破坏记录准确 |

日期命令的原始 tick 起点为 `(显示日期 - 1) × 24000`，夜间可再加 18000。时间回退不会撤销历史最高日期，因此早期门槛测试使用新的测试世界或明确的测试恢复工具。

自动创建/NBT 检查并不等于所有 48 种技能均已完成真实战斗验收。多人表现、长时间平衡、控制效果舒适度和实际世界生成分布仍按此表记录游戏内结果。
# 2026-10-29 反馈修复最终验证

开发者：NingMeng123。版本保持0.2.16，使用本体0.2.16最新构建。

`build compileGametestJava runGameTestServer -PmodernIteGameTestDirectory=build/verification/feedback-20261029-clean-run`成功：38项JUnit、421项服务端GameTest全部通过。最终日志为 `build/verification/feedback-20261029-verified.log`。覆盖宝石类型/部位/插入入口、宝石箱音效、僵尸领主后方召援、合法四锭堆叠下的棒升级、村民等值付款与旧交易迁移，以及已取消旧装备锁后的真实原生装备与战斗行为。既有历史记录继续保留。

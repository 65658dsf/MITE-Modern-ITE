# 地狱苦力怕爆炸残火

由 [NingMeng123](https://github.com/65658dsf) 开发，更新于 2026-12-17。

普通地狱苦力怕保留爆炸后的地面残火。火焰是实际火方块；在批准的爆炸受影响位置中，当前位置为空气、下方为完整不透明实体方块时，以 `1/3` 概率放置。没有额外的固定燃烧时长，后续蔓延、熄灭与下雨等行为交给游戏火焰规则处理。

黑暗地狱苦力怕的专属爆炸关闭燃烧标记，完整挖坑后也不留下火焰。成年仍保留 40 格球形爆坑，历史存档幼体仍为 20 格。方块分帧破坏，容器内部物品正常掉落。

普通地狱苦力怕由配套本体的 `R196CreeperExplosionMixin` 打开原生燃烧爆炸；关闭 `mobGriefing`、取消爆炸或移除受影响位置都会阻止相应残火。通用的球形爆炸计算器仍支持显式燃烧标记，独立调用时在全部地形破坏完成后按同一服务端预算放火，公开事件可以保护候选位置；黑暗地狱苦力怕的实际起爆入口不启用该能力。

## 爆炸特效与死亡镜头

黑暗地狱苦力怕起爆后，同一维度内的玩家按到爆心的三维直线距离看到不同效果，包括创造模式和旁观模式的玩家。

| 距离 | 玩家看到的效果 |
| --- | --- |
| 256 格以内 | 黑白剪影停格、反相后逐渐回彩。火球升起，尘墙和冲击环向外扩散，火柱上方的云冠翻卷、冷却，约 18 秒后散尽。 |
| 超过 256 格，到 1000 格为止 | 只播放约 3 秒的黑白闪和顿帧。无需加载爆心区块。 |
| 超过 1000 格或跨维度 | 不播放专属特效。 |

黑白闪持续 60 个游戏刻，包含在蘑菇云的 360 个游戏刻内。停格只暂存画面，玩家操作和世界模拟照常进行。连续爆炸会合并短时间内的闪光。可在原版辅助功能中调低屏幕效果强度，或开启隐藏闪电闪烁来减弱闪光并关闭停格。

只有被这次爆炸直接炸死的玩家会看到拉远的镜头。烟云散尽后显示原版死因、分数和复活选项，按 Esc 可提前结束观看。服务端照常处理伤害、击退、死亡掉落和复活计时。开启立即重生时沿用原版规则。

实现参考 EnderDragonPlus 的[分层绘制](https://github.com/hp3081925122/EnderDragonPlus/blob/030f26c3e6eda90e98c73ec5f6416210181a196a/src/main/java/com/enderdragonplus/client/VfxManager.java)与[屏幕取样](https://github.com/hp3081925122/EnderDragonPlus/blob/030f26c3e6eda90e98c73ec5f6416210181a196a/src/main/java/com/enderdragonplus/client/ScreenFx.java)方式。本模组独立计算三维火云、飞散轨迹和黑白冲击帧，无需安装 EnderDragonPlus。联机时请在服务端和客户端都安装更新版本。

## 低版本依据与范围适配

本地原始证据位于相邻本体仓库：

- `.reference/r196/decompiled/abr.java:92`：`EntityInfernalCreeper` 自动启用燃烧爆炸；黑暗地狱苦力怕继承该类。
- 同文件 `225–234`：完成地形破坏后，遍历受影响位置，在空气上方、下方为不透明标准立方体时，按 `nextInt(3) == 0` 放置普通火焰。
- `.reference/r196/decompiled/aqz.java:399`：下方判定对应 `isAlwaysOpaqueStandardFormCube()`。
- `.reference/r196/decompiled/tf.java:100`：方块强度为爆炸标量乘 `0.715`，生物强度乘 `1.1`；带电各再翻倍。
- `.reference/ite/decompiled/net/xiaoyu233/mitemod/miteite/trans/entity/EntityCreeperTrans.java:41` 与 `EntityInfernalCreeperTrans.java:41`：ITE 基础标量为 `1.25`，地狱本身翻倍，默认增强开启再翻倍。
- `.reference/extreme/decompiled/cn/wensc/mitemod/extreme/entity/EntityBlackInfernalCreeper.java:19`：黑暗变种在此基础上再乘 `6.25`。

旧版地形采用随机能量射线、方块阻力与弱方块预破坏，没有固定球形物理半径。因此不把上述强度数值直接写入现代半径：普通地狱保留现代方块强度 `6`、带电 `12`，ITE 增强关闭和幼体仍按原配置缩放；黑暗地狱保留现有实际球形半径 `40` 格，历史幼体为 `20` 格。低版本黑暗变种原本继承残火，当前规则明确改为黑暗变种不生火，普通地狱继续保留。

旧版生火循环位于地形破坏开关之外，关闭 `mobGriefing` 仍可能放火。这里明确采用现代保护规则，关闭该规则时连同残火一起禁止。

## 验证

`InfernalExplosionFireGameTests` 保留5项专项：真实成年40格与历史幼体20格爆坑无火、事件保护与事后替换方块、取消及关闭生物破坏，以及独立计算器燃烧开关和空气／水面负对照。验证结果及配套产物记录在 [验收记录](verification.md)。

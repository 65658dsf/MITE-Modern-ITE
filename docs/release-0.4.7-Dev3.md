# MITE: Modern ITE 0.4.7-Dev3

December 19, 2026. Developed by NingMeng123.

## Changes since 0.4.7-Dev1

### 0.4.7-Dev3

- This build requires **MITE: Modern 0.4.7-Dev3 or newer**. Update the core mod and ITE together on the client and server.
- With ITE installed, the core mod's new pickup protection also applies. A hostile mob that collects equipment, eats dropped food or uses a repair item will survive the five-minute cleanup even after losing the item or reloading the world. ITE has no separate gameplay changes in Dev3.

### 0.4.7-Dev2 (including the December 19 rebuild)

- Dev2 raised the minimum core version to MITE: Modern 0.4.7-Dev2. Multiplayer installations needed matching updates on both the client and server.
- The December 19 core rebuild added instant zombie villager cures with enchanted golden apples and disabled Underworld coal by default. ITE gameplay was unchanged in that rebuild.
- ITE trades share the core mod's new restock timer. After the first sale from full stock, villagers must wait at least 48,000 game ticks (40 minutes at 20 TPS) and return to their workstation during working hours. Reloading a world with used stock cannot bypass the wait.
- The first payment slot now costs at least half the base price after discounts, rounded up. The second slot stays at full price. ITE's own trade list and base prices are unchanged.

> **Known issue.** Curing a zombified villager can add extra ITE offers because the add-on's trade history is lost during conversion. This also affected 0.4.7-Dev1.

Build file `MITE-Modern-ITE-0.4.7-Dev3.jar`.

Requires MITE: Modern 0.4.7-Dev3 or newer, Minecraft 1.21.1, Java 21 and NeoForge 21.1.259 or newer within the 21.1 series. Install both mods on the client and server for multiplayer.

## 中文更新日志

本日志涵盖从 0.4.7-Dev1 到 0.4.7-Dev3 的改动。

### 0.4.7-Dev3

- 配套本体最低版本更新为 **MITE: Modern 0.4.7-Dev3**。联机时请在客户端和服务端同步更新本体与 ITE。
- 安装 ITE 后同样适用本体新增的拾取保护。敌对生物捡起装备、吃掉地上的食物或使用修复物品后，即使失去物品或重新读档，也不会因五分钟未锁定玩家而被清理。Dev3 没有单独调整 ITE 的玩法。

### 0.4.7-Dev2（含 12 月 19 日重建内容）

- Dev2 将配套本体的最低版本提高至 MITE: Modern 0.4.7-Dev2，联机时客户端和服务端均需同步更新。
- 12 月 19 日重建的本体补入了附魔金苹果即时治愈僵尸村民和地底煤矿默认关闭两项改动。该次重建未调整 ITE 自身玩法。
- ITE 的交易与本体共用新的补货计时。村民从满库存后的第一笔成交起至少等待 48,000 个游戏刻（20 TPS 下为 40 分钟），再于工作时段到工作站补货。重新读档不能让已消耗的库存立即补满。
- 交易折扣沿用本体规则，第一支付槽最低五折，遇到奇数向上取整，第二支付槽仍按原价收取。ITE 自身的交易项目和基础价格保持不变。

> **已知问题**　村民被感染时会丢失 ITE 补充交易的生成记录，治愈后可能额外生成交易。0.4.7-Dev1 也存在这个问题。

构建文件为 `MITE-Modern-ITE-0.4.7-Dev3.jar`。

需要 MITE: Modern 0.4.7-Dev3 或更新版本、Minecraft 1.21.1、Java 21 和 NeoForge 21.1.259 或更新的 21.1 系列版本。多人游戏的客户端与服务端均须安装本体和扩展。

开发者 NingMeng123。

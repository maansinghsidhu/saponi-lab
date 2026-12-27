# Privacy Policy — SaponiLab

**生效日期：** 2026年12月27日  
**应用程序：** SaponiLab (`com.northfield.saponilab`)  
**开发者：** Northfield Software LTD  
**注册地址：** 89 Queens Head Road, Birmingham, United Kingdom  
**联系邮箱：** maanindersinghsidhu@gmail.com

---

## 1. 离线优先架构

SaponiLab 旨在打造成为一个**离线优先**的植物手工皂与蜡烛配方台账。所有核心功能——包括皂化碱液计算（NaOH、KOH、双碱混合）、86种油品脂肪酸分析、蜡烛香精添加量换算、固化架倒计时、单位成本计算、Glance 主屏幕小组件、CSV/JSON 备份以及可打印的工作台卡片——均在您的 Android 设备本地运行，无需互联网连接或用户账户。

## 2. 存储在您设备本地的数据

默认情况下，您保存的配方、自定义油/蜡规格、固化开始日期以及工作室偏好设置（工作室品牌名称、质量/温度单位、货币符号和主题设置）均专有存储于 SaponiLab 的私有应用沙盒内的本地 Android 存储中（Room SQLite 数据库和 Jetpack DataStore）。

- **零广告 SDK：** SaponiLab 不包含任何第三方广告网络或行为追踪器。
- **零数据出售：** Northfield Software LTD 绝不会向数据经纪人出售、出租或分享您的配方或个人信息。

## 3. 可选的 AI SDS 与 IFRA 文档扫描仪（工坊专业版）

如果您解锁了**工坊专业版**并选择解析供应商安全数据表（SDS）、IFRA 证书摘要或成分发票：

- **零权限照片选择：** SaponiLab 使用系统 Android 照片选择器（`PickVisualMedia`），因此应用绝不会请求对您的照片库或相机存储的广泛访问权限。
- **临时处理：** 仅将您明确提交的特定文本摘要或文档照片通过 TLS 传输至 **Firebase AI Logic (Gemini 2.5 Flash)**，其目的仅用于提取结构化配方安全字段（最大皮肤安全添加量、蜡烛添加量、闪点和单位成本）。SaponiLab 不会在外部服务器上保留上传的 SDS 图像。

## 4. 可选的云端工作室备份与多设备同步（工坊专业版）

云端同步严格遵循**自愿加入（opt-in）**原则：

- 如果您通过 Android 凭据管理器选择**使用 Google 登录**，SaponiLab 将通过隔离的 Identity Platform 租户（`saponi-lab-4km8q`）经由 **Firebase Authentication** 验证您的账户。
- 当您点击**备份至云端**时，您保存的批次记录将在传输过程中进行加密（HTTPS/TLS），并存储在隔离的 Cloud Firestore 数据库（`saponi-lab`）中您的已认证用户 ID（`users/{uid}/batches`）下。
- 您可以随时从**工坊专业版 -> 可选云端工作室同步**登出，或通过发送邮件至 `maanindersinghsidhu@gmail.com` 请求永久删除云同步记录。

## 5. Google Play 计费

可选的**工坊专业版**订阅和终身买断直接由 **Google Play 计费**处理。Northfield Software LTD 绝不会接收或存储您的信用卡号、银行详细信息或支付凭据。

## 6. 您的权利与数据删除

- **本地数据：** 您可以随时在固化架工作空间内删除单个保存的批次，或通过 **Android 设置 -> 应用 -> SaponiLab -> 存储 -> 清除数据**（或卸载应用程序）擦除所有本地应用数据。
- **云端数据与咨询：** 如需请求访问或删除可选的云备份数据，或针对英国 GDPR / 欧盟 GDPR / CCPA 下的任何隐私问题，请联系 **Northfield Software LTD**，邮箱：`maanindersinghsidhu@gmail.com`。

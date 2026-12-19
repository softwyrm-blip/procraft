# HANDOFF · ProCraft 安卓主题改版（Soft Blossom / Bluebell）

> 给接手的 AI：这是一个「给开源绘画软件 ProCraft 的安卓端加两套可切换主题」的个人改版项目。
> 仓库：https://github.com/softwyrm-blip/procraft （fork 自 https://github.com/bearcraft-studios/procraft）
> 主人是小白，请用中文、一步一步带着做，尽量直接帮他执行命令，少让他自己敲。

## 一句话现状

- 主题代码已写好并推到 fork 的 `main`（上游 main + 2 个提交）。
- `.github/workflows/theme-apk.yml` 负责：每周一 04:00（北京时间）自动合并上游 main → 编译 arm64 APK → 发布 Release。
- 最新构建看：https://github.com/softwyrm-blip/procraft/actions
- 产物在 Releases：https://github.com/softwyrm-blip/procraft/releases ，文件名 `procraft-theme-<版本>-arm64.apk`。
- 用户在安卓平板使用（arm64）。装改版前需卸载官方版（签名不同，会清数据，先导出备份）。

## 改了什么（都在 fork main 上，可用 `git log` 查看）

1. `android/app/src/main/java/io/github/artcraftandroid/procraft/ui/Theme.kt`
   - 新增 `enum class PcTheme { BLOSSOM, BLUEBELL }`，`Pc.theme` 状态。
   - `Pc.pick(dark, light)` 从「直接返回原色」改为经过 `themed()` 映射：
     - 蓝色系（界面强调蓝 0xFF0076FD/0xFF0190FF/0xFF0A84FF 等）→ 主题强调色；
     - 其他高饱和语义色（危险红等）保持原样；
     - 中性灰按亮度重排到主题的「墨色 → 纸色」渐变，保留 alpha。
   - 主题参数（在 `themed()` 的 `mixed(...)` 与 `ThemeAccent` 里）：
     - BLOSSOM 深色：`#1F1526 → #F8ECF2`，浅色：`#4A3340 → #FFFBF9`，强调色 深 `#E58A9B` / 浅 `#C9647C`
     - BLUEBELL 深色：`#14202F → #EEF5FD`，浅色：`#2E3B55 → #FAFDFF`，强调色 深 `#8FBAEE` / 浅 `#4A7EC0`
   - `tinted()` 把各种界面蓝替换为主题强调色（插件给了 accent 时仍优先插件）。
   - `Surround`、`LightPanel/LightText/LightRow*` 等改为走 `themed()`。
2. 24 个 UI 文件里 233 处 `if (Pc.light) Color(浅) else Color(深)` 批量改为 `Pc.pick(深, 浅)`，让面板/弹窗/调整面板/图库等都跟随主题。剩余约 19 处 `Color.Black/White` 的明暗翻转未改（可接受）。
3. `canvas/CanvasViewModel.kt`：新增 `theme` 状态、`changeTheme()`，持久化在 SharedPreferences `"interface"` 的键 `theme`（值为 `blossom` / `bluebell`）。
4. `ui/ActionsPanel.kt`：Prefs 页最上方新增一行 `Theme`（`opensTheme`），弹菜单选 `Soft Blossom` / `Bluebell`。
5. `.github/workflows/theme-apk.yml`：自动同步上游 + 编译 + 发 Release（详见文件内注释）。
6. 桌面/网页概念稿（不在仓库里，仅在原电脑工作区）：
   - `procraft-concept-soft-blossom.html`、`procraft-concept-bluebell.html`
   - 配色：BLOSSOM 奶油白 #FFF8F5 / 胭脂粉 #F6D9DF / 玫瑰粉 #E58A9B / 藕荷紫 #C9A3E0 / 蜜桃橙 #F8C3A5 / 深梅 #4A3340；BLUEBELL 雾白 #F8FBFE / 冰川蓝 #DCEBF9 / 海盐蓝 #7FA8DC / 长春花蓝 #A9B8EE / 薄荷青 #BFE3EA / 深海蓝 #2E3B55。

## 常用操作（在本机已登录 GitHub CLI 的前提下）

- 本机便携 gh：`C:\Users\GS\WorkBuddy AI\2026-12-19-08-14-01\tools\gh.exe`（换电脑需重新下载 gh 并 `gh auth login`，需要 `repo` + `workflow` 权限）。
- 手动触发构建：`gh workflow run theme-apk.yml --repo softwyrm-blip/procraft --ref main`
- 看运行：`gh run list --repo softwyrm-blip/procraft --workflow theme-apk.yml`
- 看日志：`gh run view <id> --repo softwyrm-blip/procraft --log-failed`
- 直接推代码（本机 gh 不在 PATH 时）：
  `git -c credential.helper= -c credential.helper='!"<gh.exe 路径>" auth git-credential' push https://github.com/softwyrm-blip/procraft.git main`

## 注意事项 / 已知坑

- 原开发机没有 JDK / Android SDK / NDK / Rust，**未在本地编译过**，编译验证靠 GitHub Actions；报错就 `gh run view --log-failed` 看日志修。
- 固定签名密钥已配置在 fork 的 Secrets（`PROCRAFT_KEYSTORE_BASE64`、`PROCRAFT_KEYSTORE_PASSWORD`、`PROCRAFT_KEY_ALIAS`、`PROCRAFT_KEY_PASSWORD`），keystore 备份在开发机工作区 `signing/` 文件夹（请勿丢）。
- 构建版本号规则：上游 `X.Y.Z-xxx` 的主题构建命名为 `X.Y.Z-theme.<rev>`（rev 1..98 随运行号递增），versionCode 同步增大，Obtainium 才会提示更新。
- 上游发新版时，定时任务 `git merge upstream/main`；有冲突会失败，需要人工解决后重跑。
- 同版本号的小改（只调颜色）versionCode 不变，Obtainium 可能不提示更新，手动重装 APK 即可。
- 配色要微调：只改 `Theme.kt` 里的 `ThemeAccent` 和 `themed()` 的 `mixed(...)` 参数，提交推送后手动跑一次 workflow。
- 用户的 GitHub 账号：`softwyrm-blip`。公开仓库，Actions 免费；勿改成私有仓库（私有有每月额度）。

## 接手后先做什么

1. `gh auth status`（或让用户 `gh auth login`，记得要 `workflow` scope：`gh auth refresh -h github.com -s workflow`）。
2. `gh run list --repo softwyrm-blip/procraft --workflow theme-apk.yml --limit 3` 看最近构建是否成功。
3. 如果失败，看日志修；成功则把最新 Release 的 APK 链接给用户，并指导：卸载官方版 → 安装 APK → 扳手 › Prefs › Theme 切主题。

## 简体中文本地化（已做）

- 官方 zh-Hans 目录原本缺 139 条 UI 文案，已全部补进 `crates/core/src/i18n/simplified_chinese.rs`（现 1961 条，`python tools/check_i18n.py --catalog --complete` 对 zh-Hans 零缺失）。
- 新增 `android/app/src/main/res/values-b+zh+Hans/strings.xml`（最近作品小组件文案）。
- 我们自加的 `Theme` / `Soft Blossom` / `Bluebell` 已译为「主题 / 奶油玫瑰 / 铃兰蓝」。
- 如果上游以后也做了全汉化：冲突只会出现在 `simplified_chinese.rs`（数据文件）。解决原则：同一 key 上游已有译文就以上游为准（更贴合官方新文案），上游仍缺的保留我们的译文，去重后按 key 排序；可写脚本自动合并（以 key 为单位，上游优先）。代码逻辑零冲突。
- 检查命令：`python tools/check_i18n.py --catalog --complete 2>&1 | grep simplified_chinese`（无输出即完整）。

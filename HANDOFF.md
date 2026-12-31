# HANDOFF · ProCraft 安卓改版（主题 / 汉化 / 检查更新 / 笔刷收藏）

> 给接手的 AI：这是给开源绘画软件 ProCraft 安卓端做的个人改版。主人是小白，请用中文、一步一步带着做，能直接帮他执行命令就少让他自己敲。
> 先读本文件，再看 `git log --oneline`（下面列了全部提交），基本就能接上。

## 0. 关键信息

- 上游：https://github.com/bearcraft-studios/procraft （MIT OR Apache-2.0）
- 我们的 fork：https://github.com/softwyrm-blip/procraft （公开仓库）
- 主人 GitHub 账号：`softwyrm-blip`（**不要**把密码/token 贴给任何人；登录用 gh 设备码授权）
- 最新代码在 fork 的 `main` 分支；主题等改动都在上游 main 之上追加提交
- Releases（安装包）：https://github.com/softwyrm-blip/procraft/releases
- 自动构建：`.github/workflows/theme-apk.yml`（Actions 页 → Theme APK）
- 安装包文件名：`procraft-theme-<版本>-arm64.apk`，约 318 MB，仅安卓 arm64
- 改版版本号规则：上游 `X.Y.Z-xxx` → 改版 `X.Y.Z-theme.<rev>`，rev 取 `(运行号-1) % 98 + 1`，versionCode 随 rev 增大
- **最新发布**：见文末最新一节（截至 2026-12-24 晚为 `theme-0.0.9-theme.38-38`，`update.json` 已指向 `0.0.9-theme.38`；已合并上游至 `e7e5fe7b`（其后上游又有新提交，留待周检合并），含六主题：奶油玫瑰 / 铃兰蓝 / 抹茶奶绿 / 蜜桃乌龙 / 香芋奶盖 / 彩虹雪酪，以及汉化、内置更新、笔刷收藏、对比度自检等）
- 主题对比度自检：`python tools/theme_contrast.py`（六主题共 150 项，0 failed 才算过；改 `Theme.kt` 颜色后务必先跑它）
- 上游文档：`README.md`、`docs/plugins.md`、`docs/icons/STYLE_GUIDE.md`；翻译检查工具 `python tools/check_i18n.py --catalog --complete`

## 1. 现在有哪些改动（按提交顺序）

1. `1c6607f` + `22e85eb` **双主题切换**
   - `android/.../ui/Theme.kt`：新增 `enum class PcTheme { BLOSSOM, BLUEBELL }`、`Pc.theme` 状态。
   - `Pc.pick(dark, light)` 改为经 `themed()` 映射：
     - 蓝色系（0xFF0076FD / 0xFF0190FF / 0xFF0A84FF 等）→ 主题强调色；
     - 其他高饱和语义色（危险红等）原样保留；
     - 中性灰按亮度重排到主题「墨色→纸色」渐变，保留 alpha。
   - 主题参数（`ThemeAccent` 与 `themed()` 里 `mixed(...)`）：
     - BLOSSOM 深色 `#1F1526 → #F8ECF2`，浅色 `#4A3340 → #F9EBEF`；强调色 深 `#E58A9B` / 浅 `#C9647C`
     - BLUEBELL 深色 `#14202F → #EEF5FD`，浅色 `#2E3B55 → #E3F0FD`；强调色 深 `#8FBAEE` / 浅 `#4A7EC0`
     - MATCHA（抹茶奶绿，后加）：深色 `#16211B → #EFF7EC`，浅色 `#33453A → #EDF6E8`；强调色 深 `#9CC9A2` / 浅 `#4F8160`。除配色外还有专属造型：`SideBarCorner` 26dp（其余 20）、`SliderCorner` 17dp（其余 13）、顶部栏玻璃更透（浅 `0xD9DCEAD6` / 深 alpha `0xD9`）。zh 词条 `Matcha` → `抹茶奶绿`。
   - `tinted()` 把界面蓝替换为主题强调色（插件 accent 优先）；`Surround`、`LightPanel` 等改走 `themed()`。
   - 24 个 UI 文件 233 处 `if (Pc.light) Color(浅) else Color(深)` 批量改为 `Pc.pick(深, 浅)`（剩余约 19 处 `Color.Black/White` 明暗翻转未改，可接受）。
   - `CanvasViewModel`：`theme` 状态 + `changeTheme()`，存 SharedPreferences `"interface"` 键 `theme`（`blossom`/`bluebell`/`matcha`/`peach`，后两个见第 12 节）。
   - `ActionsPanel`：Prefs 页最上方新增 `Theme` 行，菜单选 `Soft Blossom` / `Bluebell`。
   - 概念稿配色（HTML 不在仓库里，仅原电脑工作区）：BLOSSOM 奶油白 #FFF8F5 / 胭脂粉 #F6D9DF / 玫瑰粉 #E58A9B / 藕荷紫 #C9A3E0 / 蜜桃橙 #F8C3A5 / 深梅 #4A3340；BLUEBELL 雾白 #F8FBFE / 冰川蓝 #DCEBF9 / 海盐蓝 #7FA8DC / 长春花蓝 #A9B8EE / 薄荷青 #BFE3EA / 深海蓝 #2E3B55。

2. `8961c71` + `e7b156b` **浅色界面可读性修复**（用户反馈浅色侧栏在蓝画布上看不清、面板在白画布上太淡）
   - 浅色「纸色」改为带色调（见上），面板/弹窗/图层行/菜单/图库都带主题色；
   - `Bar`、`Capsule`、`SideBar`、`SliderTrack`、`SliderRim`、`SliderEdge`、`SliderThumb` 单独定制浅色值（更实的带色玻璃、更深的轨道、白色内描边与细边线）。

3. `59091c3` + `9a43d59` **简体中文补齐**
   - `crates/core/src/i18n/simplified_chinese.rs` 补齐 139 条官方缺失的 zh-Hans 文案（插件商店、二维码导入笔刷提示、内置读取器说明、插件能力标签、相对时间等）；
   - 新增 `android/app/src/main/res/values-b+zh+Hans/strings.xml`（「最近作品」小组件文案）；
   - 自加文案译文：`Theme` 主题、`Soft Blossom` 奶油玫瑰、`Bluebell` 铃兰蓝。

4. `9a78720` **CI 版本号修复**：Gradle 的 `procraft.versionCode` 要传「版本基数」（如 `0.0.9-theme.5` → 905），ABI 位由 Gradle 自己加，不能传最终 code。

5. `c5fa041` **写死未走 tr() 的界面文案**
   - `ColorPanel.kt`：模式标签 Disc/Classic/Harmony/Value/Palettes、调色板切换 Compact/Cards、Color history/Active palette、内置调色板名 Basics/Earth（新增 `paletteTitle()`，并补 zh 词条 基础/大地）。
   - `GalleryScreen.kt`：Share 按钮、顶栏 Screen Size、左滑 Share/Duplicate/Delete。
   - `GuideUi.kt`：2D Grid/Isometric/Perspective/Symmetry 显示时 tr。
   - `AdjustmentsUi.kt`：半调（Full Color/Screen Print/Newspaper）、透视模糊（Positional/Directional）、色散（Perspective/Displace/Transition/Fall off/Blur/Transparency）、QuickShapeKind.label() 全部 tr。
   - `FloatingPanels.kt` `pieceTitle()`、`QuickMenuUi.kt` 页标题 tr。
   - Rust `crates/core/src/gallery.rs`：图库顶栏按钮 label 用 `crate::tr(label)`。
   - Rust `crates/core/src/layers.rs`：默认图层名 `format!("Layer {}")` → `crate::trf("Layer {0}", ...)`，新增 zh 词条 `Layer {0}` → `图层 {0}`。
   - Rust `crates/core/src/lib.rs`：新建作品的默认名 `DEFAULT_NAME.to_owned()` → `crate::tr(DEFAULT_NAME).to_owned()`（否则新建画布标题显示英文 Untitled Artwork）；`folders.rs` 的 `artwork_name()` 兜底也改用 `crate::tr(crate::DEFAULT_NAME)`。

6. `71038ea` + `9dbfd45` **笔刷名**：曾把 83 个英文专名笔刷（Aberdeen、Victoria Street 等）音译成中文，用户决定**不改笔刷专名**，已回退 `brush_names/zh-Hans.json`，仅保留 `BrushLibrary.kt` 左滑 `Reset` 的 tr 修复。**不要再翻译这些笔刷专名。**

7. `8c584ae` **内置「检查更新」（轻量版）**
   - 新文件 `android/.../ui/UpdateCheck.kt`：
     - `UPDATE_REPO = "softwyrm-blip/procraft"`；
     - `versionOfTag("theme-<version>-<run>") → "<version>"`；
     - `checkForUpdate(currentVersion)` 请求 `https://api.github.com/repos/softwyrm-blip/procraft/releases/latest`（12s 超时，UA `ProCraft-Theme`），取 `tag_name` 对比版本；有新版返回 `UpdateResult.Newer(version, notes, arm64ApkUrl)`；403 返回限流文案；非 200 返回「服务器返回了 code」；异常返回网络错误文案。
   - `ActionsPanel.kt` Help 页第一组新增 `Check for updates` 行（右侧显示当前版本/正在检查…）；点击后在 IO 线程检查：
     - 最新 → 对话框「当前已是最新版本（{0}）。」
     - 失败 → 对话框「无法检查更新。」+ 原因
     - 有新版 → `Alert`「发现新版本」显示版本号 + 更新说明（截 600 字），按钮「下载」用浏览器打开 APK 直链，「稍后」关闭。
   - **后续已升级为完整应用内更新（方案 B）**：`UpdateCheck.kt` 新增 `updateFile()`（cache/updates/procraft-update.apk）、`downloadApk(url, target, onProgress)`（手动跟随 301/302/303/307/308 重定向到 GitHub 资产域名，64KB 缓冲，按 Content-Length 报 0..100 并校验长度）、`apkMatches()`（`getPackageArchiveInfo` 校验包名与 versionName）、`canInstallApk()` / `openInstallSettings()`（Android 8+ 未知来源安装权限，`ACTION_MANAGE_UNKNOWN_APP_SOURCES`）、`installApk()`（复用 FileProvider authority `${packageName}.files` + `ACTION_VIEW` + `application/vnd.android.package-archive`）。
   - 清单新增 `REQUEST_INSTALL_PACKAGES`；`res/xml/shared_files.xml` 新增 `<cache-path name="updates" path="updates/" />`。
   - `ActionsPanel.kt`：点「下载」后若未授权先跳系统授权页并提示「允许安装更新」；已授权则后台下载并显示「正在下载更新… {0}%」对话框，完成后校验并调起系统安装器；失败弹中文原因。
   - 新增 zh 词条：Update available / You're using the latest version ({0}). / Version {0} is ready to download. / …\n\n{1} / Download / Later / Downloading update… / …{0}% / Allow installing updates / Turn on "Allow from this source"… / Couldn't download the update. / Check your internet connection and try again. / Couldn't open the installer. / Open in browser。
   - **国内网络优化（后续）**：workflow 发布 Release 后还会把 `update.json`（version/tag/apkUrl/sha256/notes）提交回 main；`checkForUpdate` 先请求 `api.github.com`，失败（超时/非 200/限流）时回退到 `UPDATE_MANIFESTS`（`https://cdn.jsdelivr.net/gh/softwyrm-blip/procraft@main/update.json` 与 `https://fastly.jsdelivr.net/...`，国内通常可达、无速率限制；注意 jsDelivr 分支缓存约 12 小时）。workflow 发布 Release 时在 notes 末尾写入 `APK SHA-256: <hash>`；`checkForUpdate` 用正则解析成 `UpdateResult.Newer.sha256`；`downloadUpdate(urls, target, expectedSha256, onProgress)` 依次尝试直链 + `UPDATE_MIRRORS`（`https://gh.llkk.cc/`、`https://hk.gh-proxy.com/`、`https://gh-proxy.com/`、`https://ghfast.top/`、`https://ghproxy.net/`，镜像前缀直接拼在 GitHub 资产直链前），每个文件用 `sha256Of()` 校验，哈希不符自动换下一个镜像；更新弹窗多了「用浏览器打开」备用按钮（`Alert` 的 `extra`）。

8. `fb4323a` **笔刷收藏**
   - `CanvasViewModel.kt`：新增 `FAVORITES_SET = -2`；`favoriteBrushes: List<String>`（元素 `"set:index"`，按收藏顺序）存 SharedPreferences `"interface"` 键 `brush_favorites`（逗号分隔字符串）；`isBrushFavorite(b)`、`toggleBrushFavorite(b)`；`showSet(FAVORITES_SET)` 直接返回；原先 `shownSet != RECENT_SET` 的判断改为 `shownSet >= 0`（libraryChanged / newBrush / moveBrushSet / addBrushesRead / libraryOpens）。
   - `BrushLibrary.kt`：左侧列表最上方新增「Favorites / 收藏」行（在 Recent 上方，`revealRow` 与 `foundBrush` 滚动索引由 `shownSet + 1` 改为 `+ 2`）；`favorites` 为虚拟集合：列表由 `favoriteBrushes` 解析 `set:index` 得到；普通组笔刷长按菜单/左滑新增「收藏/取消收藏」；收藏视图内长按/左滑为「查找/取消收藏」，不可拖动、不可多选、不显示删除；新增 zh 词条 Favorites/Favorite/Unfavorite。
   - 已知限制：收藏按 `set:index` 记录，笔刷被移动/删除后可能失效（失效项在展示时自动忽略，不会崩溃）。

9. `7e08fb7` + `9a43d59` + 本文件：交接文档。

## 2. 签名与自动构建（重要）

- **固定签名密钥已配置**：fork 的 Secrets 有 `PROCRAFT_KEYSTORE_BASE64`、`PROCRAFT_KEYSTORE_PASSWORD`、`PROCRAFT_KEY_ALIAS`（值 `procraft`）、`PROCRAFT_KEY_PASSWORD`。
  - keystore 备份在原开发机 `C:\Users\GS\WorkBuddy AI\2026-12-19-08-14-01\signing\`（`procraft-release.p12`、`password.txt`、`.b64`、`README.txt`）。**换电脑不会带过去；如需长期保留请让主人备份该文件夹**。Secret 无法读回，丢了只能换新密钥（届时用户需卸载重装一次）。
- **安装覆盖规则**：最早的 `0.0.9-beta (build 1)` 是调试签名，从它升级必须卸载一次；从 `0.0.9-theme.5` 起都是固定签名，可直接覆盖安装，数据保留。
- **`theme-apk.yml` 行为**：
  - 触发：`workflow_dispatch` 手动 + 每周一 04:00（北京时间）定时（cron `0 20 * * 0` UTC）。
  - 定时任务先 `git merge upstream/main` 再 `push origin HEAD:main`（有冲突会失败并邮件提醒，需要人工/AI 解决后重跑）。
  - job `prepare`（新增）：做上面的上游合并，然后判断「上次发布 tag 之后是否真的有进 APK 的改动」（`git diff --name-only <最近 theme-* tag>..HEAD`，排除 `update.json`、`HANDOFF.md`、`.github/**`）。定时任务没变化就 `build=false`，后面两个 job 跳过、不发 Release（避免每周一个内容相同的版本、应用内更新天天提示）；手动触发始终构建。判断结果写进 run 的 Summary。
  - job `stock-quick-looks` 先渲染笔刷预览包；job `apk` 装 JDK17、Rust 1.99.0、cargo-ndk 4.1.2、NDK 29.0.14206865，读 `android/gradle.properties` 上游版本算改版版本号/versionCode，`./gradlew :app:assembleFullRelease -Pprocraft.abis=arm64-v8a -Pprocraft.version=... -Pprocraft.versionCode=...`，产物复制为 `dist/procraft-theme-<版本>-arm64.apk`，`gh release create theme-<版本>-<run号> ... --latest`。
  - 两个 job 都带 `if: needs.prepare.outputs.build == 'true'`（`apk` 还要求 `needs.stock-quick-looks.result == 'success'`）。
- **成本**：公开仓库 GitHub Actions 免费；私有仓库每月 2000 分钟额度（别改私有）。
- **限流**：GitHub 匿名 API 每 IP 每小时 60 次；Obtainium 刷新频繁会报限流（用户已不用 Obtainium，改为看 Releases 页面/Atom 源/应用内检查更新）。Atom 源无此限制：`https://github.com/softwyrm-blip/procraft/releases.atom`。

## 3. 常用操作（本机）

- 便携 gh：`C:\Users\GS\WorkBuddy AI\2026-12-19-08-14-01\tools\gh.exe`（换电脑重新下载 gh 并 `gh auth login`，需要 `repo` + `workflow` scope：`gh auth refresh -h github.com -s workflow`）。
- 手动触发构建：`gh workflow run theme-apk.yml --repo softwyrm-blip/procraft --ref main`
- 看运行：`gh run list --repo softwyrm-blip/procraft --workflow theme-apk.yml --limit 3`
- 看日志：`gh run view <id> --repo softwyrm-blip/procraft --log-failed`
- 推代码（gh 不在 PATH 时）：
  `git -c credential.helper= -c credential.helper='!"<gh.exe 路径>" auth git-credential' push https://github.com/softwyrm-blip/procraft.git main`
- 本地仓库是 `--filter=blob:none --sparse` 浅克隆，缺文件时 `git sparse-checkout add <path>`（网络偶发失败就重试）。
- 原开发机**没有 JDK/Android SDK/NDK/Rust**，无法本地编译，所有验证靠 GitHub Actions；Kotlin/Rust 改动前仔细核对括号/签名，改完推上去看 CI。

## 4. 上游更新了怎么办

1. **自动**：每周一定时任务会合并上游 main；只有相对上次发布真的有进 APK 的改动时才出包，成功后 Releases 出现新版本。可让主人关注 fork 的 Releases，或让助手读 `releases.atom` 汇报。
2. **冲突处理**：定时任务失败时，看 `gh run view <id> --log-failed`。常见冲突文件及策略：
   - `Theme.kt` / `ActionsPanel.kt` / `BrushLibrary.kt` / `CanvasViewModel.kt`：上游若重构界面，优先采用上游结构，再把我们的改动（主题引擎、Theme 行、检查更新行、收藏行/分支）重新挂上去。
   - `simplified_chinese.rs`：纯数据文件。**同一 key 上游已有中文就采用上游译文**（更贴合官方新文案），上游缺的保留我们的；去重、按 key 排序（原文件是 ASCII 升序、4 空格缩进、长条目换行）。可写脚本按 key 合并，以上游优先。
   - `gallery.rs` / `layers.rs`：两处很小的 tr 包装，容易重放。
   - 上游若做了官方主题/全汉化/收藏/更新器：优先保留上游实现，撤掉我们对应的重复改动，只保留上游没有的部分。
3. **合并后验证**：`python tools/check_i18n.py --catalog --complete 2>&1 | grep simplified_chinese` 应为空（zh-Hans 无缺失）；再触发构建确认成功。
4. 版本号：上游 `procraft.version` 变了，workflow 自动按新版本算 `X.Y.Z-theme.<rev>` 和 versionCode，无需手改。

## 5. 已知问题 / 注意

- `theme-apk.yml` 定时任务若仓库连续 60 天完全无提交会被 GitHub 停用（上游活跃时每周合并提交即算活动；停了点 Re-enable）。
- 应用内检查更新走 `api.github.com`，国内网络可能偶发失败，会弹中文错误；手动检查频率低，不会撞 60 次/小时限制。
- 笔刷收藏按 `set:index` 存储，移动/删除笔刷可能让收藏项失效（展示时自动跳过）；如需更稳可改成存稳定 id（需改 Rust 核心）。
- 汉化剩余未走 tr 的零散点：~~`GalleryScreen.kt` 关于页版本字符串~~ 已改为 `tr("Version {0} Build {1}", ...)`（见第 16 节）。
- 主题改动后用户反馈：浅色已加深过一次；如果还要调，只改 `Theme.kt` 里 `ThemeAccent` 与 `themed()` 的 `mixed(...)` 锚点，以及 `SideBar/SliderTrack` 等浅色定制值。

## 6. 新对话 / 换电脑怎么交接

- 新 AI 直接读本文件：https://github.com/softwyrm-blip/procraft/blob/main/HANDOFF.md
- 主人只需说：
  > 继续我的 ProCraft 安卓改版项目，先读 https://github.com/softwyrm-blip/procraft/blob/main/HANDOFF.md ，再帮我看看最新构建和 Release 状态。我是小白，请中文一步步带我。
- 新电脑准备：浏览器登录 GitHub；让 AI 帮装 gh CLI 并 `gh auth login`（授权后 `gh auth refresh -h github.com -s workflow`）。不需要原电脑的概念稿/补丁/gh.exe；只有 `signing/` 备份需要主人自己拷走保存。
- 安装包始终在 Releases 页面下载；已装 `theme.5` 及之后的版本可直接覆盖安装。

10. **主题小巧思 / 和谐度（后续）**
   - ~~`ThemeMotif.kt` + `GalleryScreen.kt` 图库背景纹样~~：用户反馈不好看，已移除图库壁纸（`themeMotifBackground`/`drawThemeMotif` 已删）；`ThemeMotif.kt` 现在只保留滑块与收藏图标用的绘制函数。
   - `Theme.kt` 新增 `fixed(dark, light)`（绕过 `themed()` 直接给手选色）、`SelectedRow` / `PickedRow` / `SelectedRowInk`（图层选中/多选行的柔和主题色 + 对应文字色，取代原来刺眼的纯强调色底 + 白字）。
   - `LayersPanel.kt`：当前图层行用 `Pc.SelectedRow`、多选行用 `Pc.PickedRow`、文字/勾选/混合模式滚动带用 `Pc.SelectedRowInk`。
   - 工具栏图标颜色主题化：`BarGlyph` / `ActionGlyph` / `SideGlyph` 用各主题的低饱和强调色（BLOSSOM 深 `#D9B6C0` 浅 `#8F5E6D`；BLUEBELL 深 `#A9C3E3` 浅 `#5E7CA3`；MATCHA 深 `#B4D0B8` 浅 `#5F8068`），`ColorRing` 也按主题（深 `#E3B6C3`/`#B2CBEA`/`#BBD5BE`，浅 `#C98A9B`/`#86A8D4`/`#7FA987`）。图标尺寸未改，保证可点性与清晰度。

11. **主题滑杆小巧思（后续）**
   - `ThemeMotif.kt` 增加 `themeThumbPath(rect)`（滑块形状：BLOSSOM 圆珠、BLUEBELL 细胶囊、MATCHA 叶形）、`themeSliderWash(path)`（轨道渐变：BLOSSOM 底部腮红晕、BLUEBELL 顶部玻璃高光、MATCHA 顶部奶盖泡沫）、`themeThumbMark(rect)`（滑块中心小标记：圆点/小点/叶脉）。
   - `Chrome.kt` `BrushSlider`：轨道窗口按主题形状镂空，滑块阴影改为随形状的轻阴影，滑块填充后用 `themeThumbMark` 画小装饰；notches 与交互逻辑不变。

12. **第四主题 Peach Oolong 蜜桃乌龙 + 18 小巧思（后续）**
   - `Theme.kt` 新增 `PcTheme.PEACH("peach")`：深色 `#241814 → #FBF0E6`、浅色 `#4A3228 → #FBEDE3`；强调色 深 `#F0B58E` / 浅 `#C97A52`；Bar 浅 `0xE6F5E1D5`、SideBar 浅 `0xF0F7E5DA`、SliderTrack 浅 `0xF2EBC8B4`、SliderEdge 浅 `0x334A3228`；SelectedRow/PickedRow/SelectedRowInk/BarGlyph/ColorRing 均已加 PEACH 分支；zh 词条 `Peach Oolong` → `蜜桃乌龙`。
   - **轮廓性格**：`SideBarCorner` BLOSSOM 23 / BLUEBELL 18 / MATCHA 26 / PEACH 22；`SliderCorner` 15 / 11 / 17 / 14；新增 `ToolPill`（强调色低透明度底托）与 `ToolPillCorner`（19 / 10 / 16 / 13）。
   - `ThemeMotif.kt`：新增 `peach()` 图库底纹（小桃子+叶子）、`ThemeFavoritesIcon`（收藏行图标按主题画花/星芒/叶/桃）、PEACH 的滑块形状（圆角方枕）、轨道晕染、中心点。
   - `Chrome.kt` `ToolButton`：选中工具背后淡入主题色圆角底托（随 `animateHighlight` 渐变）。
   - `ActionsPanel.kt` `ChoiceMenu` 新增 `swatches: List<List<Color>>` 参数；主题菜单每项前显示该主题三颗代表色圆点（`themeSwatches()`）。

13. **选中图层可读性 + 玻璃滑块（用户反馈修复，theme.19）**
   - `Theme.kt`：`SelectedRow`/`PickedRow`/`SelectedRowInk` 加浓（浅色如 BLUEBELL 选中 `#B3CEF2` 配 `#1C3966` 字，BLOSSOM `#F3C2D0`/`#5E2237`，MATCHA `#BDDCB8`/`#1F4A2E`，PEACH `#F5C5A6`/`#6B3416`；深色对应深底浅字），与普通图层行（由灰阶映射出的浅底）拉开明显差距。
   - `LayersPanel.kt`：新增 `Modifier.selectionMark(current)`（选中行左侧 4dp 强调色竖条）+ 选中行 1dp 强调色描边；GroupRow/MiniRow 的 ink 与 CheckBox 颜色统一改用 `Pc.SelectedRowInk`（之前还有 `Color.White` 残留）。
   - 滑块改磨砂玻璃质感：`SliderThumb` 改半透明白（浅 `0xA8FFFFFF` / 深 `0x80FFFFFF`），新增 `SliderThumbRim = Accent.copy(alpha=0.55/0.65)`，`Chrome.kt` 在填充后描 1.3dp 强调色边；MATCHA 滑块由尖叶改为柔和椭圆叶。**后续用户要求去掉滑块中心的点和线（`themeThumbMark` 已删），只留干净的磨砂玻璃 + 强调色细边。**

14. **主题对比度自检脚本（theme.20 之后）**
   - 新增 `tools/theme_contrast.py`：直接从 `Theme.kt` 解析四主题 × 浅/深色的 token（SelectedRow/PickedRow/SelectedRowInk/BarGlyph/ColorRing/ThemeAccent/Bar + `themed()` 灰阶 ramp 的 Python 复刻），计算 WCAG 对比度与 OKLab ΔE，检查 92 项（选中行文字、选中行 vs 普通行可辨度、强调色在面板/顶栏、白字在强调色填充上等）。运行：`python tools/theme_contrast.py`（0 failed 才通过）。
   - 根据脚本结果微调 `Theme.kt`：浅色选中行加深（BLOSSOM `#EAA4BA`/`#5A1F38`、BLUEBELL `#95B8E4`/`#14305A`、MATCHA `#86B980`/`#184024`（用户反馈绿色仍不够明显后再次加深；PickedRow `#A2C99E`）、PEACH `#EAA67D`/`#5A2A10`），PickedRow 为同色系更浅一档（`#EFBACB`/`#AFC9EA`/`#B1D2AD`/`#EFBC9D`），深色选中行也略提亮（BLOSSOM `#683C55`/`#573146`、PEACH `#75472C`/`#5C3925`）；浅色强调色加深（BLOSSOM `#C25D77`、PEACH `#B5653E`），深色强调色改为中明度（`#DD7189`/`#6694CE`/`#66A072`/`#CB8155`）使白字填充与面板文字都达标；浅色 ColorRing 加深（`#BC7C90`/`#6F93C6`/`#6A9474`/`#C28258`）。脚本当前 92 项全部 PASS。

15. **色轮缩小（用户反馈，theme.22）**
   - `ColorPanel.kt` 新增 `DiscSide = 300.dp`；`Disc` 与 `ModelDisc` 的缩放 `k = if (compact) 240f/364f else DiscSide / 364.dp`（原来全尺寸是 1f=364dp）。所有半径/绘制/触摸坐标都用 k 等比缩放，交互逻辑不变；面板高度因此减少 64dp，历史记录与调色板不用滚动就能看到。

16. **收尾三件套（2026-12-19 晚，theme.25）**
   - **关于页版本号汉化**：`GalleryScreen.kt` 的 `AboutApp` 原来用 Kotlin 字符串模板拼 `"Version ${versionName} Build ${versionCode}"`（没走 `tr()`，中文界面显示英文），改为 `tr("Version {0} Build {1}", info.versionName, ...)`，直接复用已有词条 `版本 {0}，构建 {1}`（iOS 端也用同一条，无需新增词条）。
   - **ibis-brushes 插件简体中文补全**：上游 `f989350a` 在 `plugins/ibis-brushes/src/studio.rs` 新增文案 `{0}: built in, no need to attach`，但 27 种语言的 `locales` 全都没加，导致 `check_i18n.py --complete` 报 zh-Hans 缺失。已在 `plugins/ibis-brushes/manifest.json` 的 `zh-Hans` 补 `"{0} : 内置，无需附加"`（与相邻词条 `"{0} : 附上图片"` 格式一致、按 key 排序），并**同步重打了内置插件包** `crates/core/bundled-plugins/ibis-brushes.craft-plugin`、更新 `sources.txt` 里 ibis-brushes 的摘要（新摘要 `6a5b56f6…`）。
     - **没有 Rust 时怎么重打包**：`pack_plugin_v2.py` 需要 cargo 编译 wasm，但这次只改了语言数据、`plugin.wasm` 一个字节都没动。做法是用 Python `zipfile` 按 `tools/pack_plugin_v2.py` 的 `pack()` 原样重建：manifest（去掉 locales、`json.dumps(..., ensure_ascii=False, separators=(',', ':'))`）、原 `plugin.wasm`、新的 `assets/procraft-locales.json`（同样紧凑 JSON）、`README.md`、`assets/pictures.bin`，顺序和 `entry()` 元数据（1980-01-01、0o644、DEFLATE）照旧。摘要算法：`sha256(digest(plugins/ibis-brushes) + digest(sdk/procraft-plugin))`（`digest` 来自 `tools/pack_plugin.py`）。改完用 Python 复刻 `crates/core/src/bundled.rs` 里 `each_holds_up_as_a_plugin_file_and_is_its_folder_as_it_is_now` 的 4 条断言自检全部通过。**以后改插件 manifest 的 locales 也要这样做（或装 Rust 后跑 `python tools/pack_plugin.py --bundle`），否则 CI 的 Rust 测试会挂。**
   - **定时构建去重**：`theme-apk.yml` 原来每周一不管有没有变化都完整构建 17–25 分钟并发布一个新版本（版本号随 run 号递增，等于每周都推一个内容相同的「新版本」）。现在新增 `prepare` job：定时任务先合并上游，再 `git diff --name-only <最近 theme-* tag>..HEAD`（排除 `update.json`、`HANDOFF.md`、`.github/**`），没变化就 `build=false`，`stock-quick-looks` 和 `apk` 都跳过、不发 Release；手动触发（`workflow_dispatch`）始终构建。判定结果和改动文件统计会写进该次运行的 Summary。`apk` 里原来的「Sync with upstream」步骤已挪进 `prepare`，不会再重复合并。
   - **Release 说明补全主题**：`gh release create --notes` 里原来只写了 Soft Blossom / Bluebell / Matcha，补上 `Peach Oolong (peach)`（`update.json` 的 notes 之前已含蜜桃乌龙）。
   - 验证：`python tools/check_i18n.py --catalog --complete 2>&1 | grep zh-Hans` 为空（zh-Hans 0 缺失）；`python tools/theme_contrast.py` 仍 92 项 0 failed；工作流判定脚本在本地克隆上模拟了「定时无变化 → build=false」「手动 → build=true」「改了 crates → build=true」「只改 HANDOFF → 不触发」四种情形，结果符合预期。
   - 本轮构建结果：Release `theme-0.0.9-theme.25-25`（run 50490532809，成功；`update.json` 已由工作流提交回 main）。

17. **色环居中修复（用户反馈，theme.26）**
   - 现象：颜色面板的「色轮」页色环整体偏左，左边几乎贴面板边、右边空一大块（用户截图实测：面板宽 634px≈376dp，环直径 479px≈284dp，环中心比面板中心偏左 67.5px≈40dp）。
   - 原因：面板 `PanelWidth = 376.dp`，`Disc`/`ModelDisc` 的 `Box` 用的是固定 `padding(start = 6.dp)`，而父 `Column` 是左对齐——最初 `DiscSide = 364.dp` 时 6+364+6 正好占满 376，看起来是居中的；后来缩到 300、284 后没有改成居中，所以偏左 46−6=40dp。`Harmony` 用的是 `PanelWidth / 2 - radius`，所以一直是对的；`Classic`/`ModelClassic` 用 `padding(horizontal = 16.dp)` + 344dp 也正好 376；`Value` 是 fillMaxWidth 不受影响；紧凑/悬浮选择器（`compact = true`）是 10 + 240 + 10 = 260 = `CompactWidth`，也是居中的。
   - 修复：`ColorPanel.kt` 新增 `private val DiscInset = (PanelWidth - DiscSide) / 2`（=46dp），`Disc` 与 `ModelDisc` 的 `short` 与常规分支的 `start` 由 `6.dp` 改为 `DiscInset`（compact 分支仍 10dp 不动）。`Disc` 的 KDoc 也同步改为「[DiscSide] square, centred in it」。
   - 以后若再改 `DiscSide`，`DiscInset` 会自动跟着居中，无需再手调。

18. **同步上游 + 收藏标签页记忆修复（2026-12-20，theme.27）**
   - **上游更新**：`git fetch https://github.com/bearcraft-studios/procraft.git main` 后上游领先 18 个提交（`75efef4b..2c7fcd11`：NixOS 包、x86_64 安卓包、GPU 大量修复/性能 #554、Pocket 修复、菜单/弹窗可滚动 #609、调色板重命名 #610 等），已 `git merge upstream/main` 合入。上游版本号仍 `0.0.9-beta / 901`，没变。
     - 唯一冲突：`ColorPanel.kt` 调色板标题两处。上游把标题行抽成了 `PaletteHeader(...)`（新文件 `ui/PaletteHeader.kt`，内部直接用 `name`），我们的 fork 之前把标题经 `paletteTitle(p.name)` 本地化（`Basics`/`Earth` 走 `tr()`）。解决：采用上游 `PaletteHeader(...)`，但第一个参数传 `paletteTitle(p.name)`（两处调用都改了），其余（悬浮调色板、底部 ShortBottom、停靠调色板第 364 行）保持不变。
     - 合并后核对：相对上游的改动文件集合与合并前完全一致（48 个文件），逐文件比对 fork 新增行只有 ColorPanel 那两处按预期改写；`check_i18n` zh-Hans 0 缺失；`theme_contrast.py` 92 项 0 failed。
   - **收藏标签页 bug**：在「Favorites / 收藏」标签页里点选笔刷后，退出应用再进入，笔刷库会回到该笔刷原本所在的原版笔刷组（例如 Pencils）。
     - 原因：`shownSet`（当前显示的集合，`FAVORITES_SET = -2`、`RECENT_SET = -1` 为虚拟集合）只存在 ViewModel 里，应用重启后重置为 `0`；打开笔刷库时 `libraryOpens()` 看到 `shownSet >= 0` 就把它改成当前笔刷所在的组 `currentBrush.set`，于是收藏视图丢失。同一会话内关闭再打开没事（`shownSet` 仍为 -2，`libraryOpens` 不动负数）。
     - 修复（`CanvasViewModel.kt`）：`shownSet` 改为 backing property `shownSetState`，初始化读 `interfacePrefs` 的 `brush_shown_set`（`BRUSH_SHOWN_SET`），只接受负值（非负按 0 处理）；setter 里：写入负值（`RECENT_SET`/`FAVORITES_SET`）时持久化，写入 `>= 0` 的真实组时清掉该键。这样收藏/最近两个虚拟视图在重启后仍被记住，而普通组仍按上游设计在打开时回到当前笔刷所在的组。
     - 注意：`toggle(Panel.BRUSHES)` → `libraryOpens()` 对负数不动；`BrushLibrary` 的 `spot.start` 为 null 时会 `revealRow` 到 `shownSet + 2`（收藏是第 0 行）并滚动到当前笔刷所在行。
   - 验证：`python tools/check_i18n.py --catalog --complete 2>&1 | grep zh-Hans` 为空；`python tools/theme_contrast.py` 92 项 0 failed；本机无 JDK，Kotlin 改动靠 CI 构建验证。
   - ~~构建被 GitHub 挡住~~：已恢复，theme.27 于 2026-12-20 成功发布；旧 run 26 的实际风险与后续处理见第 19 节。

19. **接手审查与流水线/更新器修复（2026-12-20 晚，Muse）**
   - 背景：主人让 Muse（手机端个人智能体）接手日常维护：每周一上午复查上游同步与周构建，有更新合并兼容、出包并汇报；可顺手修小问题；每次更新都要在本文件写带日期的说明，方便其他 AI 接手。主人其他电脑上的 AI 照常可用（同一 GitHub 账号多处授权不冲突），但不要与别的 AI 同时改同一批文件，动手前先拉最新 `origin/main`，绝不 force push。
   - Actions 已恢复：run 27（`6494df57`）构建成功，`theme-0.0.9-theme.27-27` 已发布，`update.json` 指向 27。旧 run 26（`50495626996`，旧代码 `df267dea`）仍 `queued`；审查确认它即使跑起来也不会在旧代码上发 theme.27——job 检出的是当前 `main`，版本号按 run 号算 theme.26 且 tag 已存在，发布会失败；实际风险是白跑约 20 分钟，若拖到上游升版后才跑则可能以 rev.26 成为 latest。仍建议取消（等主人确认）。
   - 本轮修复（审查发现的问题）：
     - `theme-apk.yml` 加 `concurrency: theme-apk`（排队不取消）；`prepare` 输出要构建的 SHA，`stock-quick-looks`/`apk` 检出该 SHA 而不是浮动的 `main`，避免并发/排队运行构建到别的提交。
     - 发布前校验：现有 latest Release 的 run 号若不小于本次 run 号，拒绝发布，防止旧的排队运行覆盖新版本与 `update.json`。
     - 签名 fail closed：四个签名 secret 任一缺失直接构建失败，不再静默发布调试签名的包（那种包无法覆盖安装固定签名版，应用内更新会把用户引到装不上的包）。
     - `UpdateCheck.kt` 新增 `isNewerVersion()` 做真正的版本比较（`X.Y.Z-theme.N` / `X.Y.Z-beta`，同基数 theme 版新于 beta），只在严格更新时报 Newer；此前只比相等，当前版本比 latest 新（手动包、Release 撤回、jsDelivr 旧缓存）会把降级当更新推送。新增 `UpdateCheckTest.kt` 覆盖 `versionOfTag` 与版本比较。
     - 下载加固：只允许 https（重定向降级到 http 直接失败）；无 SHA-256 时只走 GitHub 直链，不走第三方镜像。
     - 调色板重命名不再把中文译名写回数据：`ColorPanel.kt` 两处 `PaletteHeader` 在重命名时传原始名 `p.name`、平时传 `paletteTitle(p.name)`（此前中文界面点一下 Basics 名字再失焦，调色板就被永久改名为「基础」）。
     - `shownSetState` 初始化只接受 `RECENT_SET`/`FAVORITES_SET` 两个负值，异常负值按 0 处理。
     - 工作流头部注释补齐四主题与签名 fail-closed 说明。
   - 审查发现但**本轮未修**（按重要性）：
     - **笔刷收藏位置键不重映射**（最重要）：收藏存 `"set:index"`，移动笔刷组、在组顶新建笔刷、删除笔刷/组、复制组、切换笔刷库时都不更新收藏键。后果不只是「失效被忽略」，多数情况下位置上仍有笔刷，收藏会悄悄变成另一支笔刷，删掉的键还会在新笔刷占位时「复活」。已于同日按核心层方案修复，见第 20 节。
     - **定时同步推不动上游的工作流文件**：周一合并用默认 `GITHUB_TOKEN`（只有 `contents: write`），GitHub 不允许它改 `.github/workflows/`，上游改了工作流时自动同步推送会失败，且 token 推送不触发 CI。要么配带 `workflow` scope 的 PAT secret，要么接受上游改工作流时人工合并（Muse 每周一复查时会处理）。
     - **版本号 rev 每 98 次构建回绕**：`rev = (run-1) % 98 + 1`，run 99 时同上游版本回到 theme.1、versionCode 变小无法覆盖更新。run 27 起还有约 72 次余量，run 到 90 前定新方案（如 rev 到顶时人为抬 patch 位）。
     - 下载对话框无法取消、无断点续传；`apkMatches` 在主线程解析大 APK；下载后 cache 不清理。收藏为空时无空状态提示；Bluebell 收藏图标小圆环被裁；更新检查失败会把英文 exception message 弹给用户。`dtolnay/rust-toolchain@master` 为浮动引用、顶层 `contents: write` 权限偏大，可做供应链加固。
   - 验证：`theme_contrast.py` 92 项 0 failed；`check_i18n.py --catalog --complete` zh-Hans 无缺失；Kotlin/工作流改动靠本次触发的 CI 构建验证（结果见 Release 与 Actions）。

20. **笔刷收藏搬进 Rust 核心（2026-12-20 晚，Muse，主人批准）**
   - 背景：第 19 节审查发现收藏存 Kotlin 侧全局 `interfacePrefs` 的 `"set:index"` 字符串，漏掉全部布局重映射、还会串到别的笔刷库。主人批准按核心层方案修（不做 Kotlin 逐操作补丁，也不给笔刷加稳定 id——改动面与上游冲突面都太大）。
   - 核心（`crates/core`）：`State.favorite_brushes: Vec<(usize, usize)>`（收藏顺序）；`move_brush_refs` 把收藏与 Recent/Pinned 一起重映射、去重、过滤不存在的位置，一次覆盖新建/复制/删除/拖拽/合并/拆分/导入/组移动删除/插件组等全部布局变化；`delete_brush` 显式剔除被删笔刷的收藏（否则映射会把星给移到它位置的笔刷）；`SavedChoices` 新增 `favorites` 字段（`#[serde(default)]`，旧 choices 文件照常加载），`choices_saved`/`load_brush_choices` 同步读写（加载校验位置存在、去重）；choices 每库一份，库隔离自动成立，复制库会继承收藏；`reset_brush_choices` 清空；`lost.rs` 状态交换带上收藏。
   - 插件组 park/unpark：`ParkedSets` 新增 `favorites`（收藏顺序、组内偏移、笔刷位置，`#[serde(default)]` 兼容旧文件），插件开关关闭隐藏组时收藏随组保存、恢复时按原顺序附近重新星上，不再永久丢失。
   - API（UniFFI，照 `pin_recent_brush` 风格）：`favorite_brushes() -> Vec<BrushInfo>`、`set_favorite_brush(set, index, favorite) -> bool`。
   - Kotlin：`favoriteBrushes` 改为 `List<BrushInfo>`，从核心读（启动、`libraryChanged`、语言切换、打开收藏页时刷新）；`toggleBrushFavorite` 调核心后 `keepChoices`；`BrushLibrary.kt` 收藏页按核心给的位置解析。
   - 旧数据迁移（`CanvasViewModel.migrateFavoriteBrushes`，库加载后）：核心收藏为空且旧 `brush_favorites` 非空时，按原顺序把有效位置导入当前库，先 `keepBrushChoices` 落盘成功才置 `brush_favorites_migrated` 标记（失败下次重试；置标记后永不重复导入，用户取消全部收藏也不会复活）；旧字符串保留作备份，不再读取。**两个无法挽回的 caveat**：(a) 旧键若已因之前的移动指错，迁移保留的是「现在显示的收藏」，不是最初收藏的那支；(b) 若收藏是在另一个库里标的，会记到首次启动打开的库名下。**主人更新后请检查一遍收藏页。**
   - 测试：`brush_library.rs` 新增 `favorites` 测试模块（新建置顶、复制、删上方笔刷、删收藏本身不复活、移动组、删组、合并两个收藏只剩一条、choices 往返/旧格式加载/损坏条目过滤），随机健全性测试加入随机收藏/取消并断言位置有效、无重复。
   - 分工确认（主人 2026-12-20 决定）：仓库自带的每周一凌晨自动合并构建**保留作兜底**，Muse 每周一上午复查、处理冲突/失败并汇报；不要因为有了 Muse 就删掉仓库周检，也不要再加第三套定时。
   - 笔压/笔刷引擎行为未改动；笔刷专名仍不翻译。另：`simplified_chinese.rs` 在 main 上已过不了 `cargo fmt --check`（与本轮无关的既有问题），本分支顺手用 cargo fmt 格式化了该文件（只改排版，不改译文），CI 的 Rust job 才能跑下去。同样既有的：Android 单元测试里 6 个上游「实测颜色」断言（SideBarLookTest/ModesInkTest）与四主题色值不符、PaletteRenameTest 的源码正则与汉化标题不符，main 上 CI 本来就是红的；本分支把它们改成四主题×明暗都成立的关系断言（对比度/明暗顺序），PaletteRename 正则同步为「显示译名、编辑原名」。

21. **三个新皮肤：香芋奶盖 / 海盐焦糖 / 薄荷苏打（2026-12-21 上午，WorkBuddy，主人批准「都加上」）**
   - 背景：主人看了 `procraft-concept-skin5.html` 三套候选概念稿后决定三套全加；仓库先 `git fetch` 同步到 `6fa93e2`（theme.29，Muse 的第 16–20 节改动之上）再动手，未触碰 Muse 改过的文件（`ThemeMotif.kt`/`Chrome.kt`/`theme_contrast.py` 与 theme.24 时一致）。
   - `Theme.kt`：`PcTheme` 新增 `TARO("taro")`、`CARAMEL("caramel")`、`MINT("mint")`（`PcTheme.of(key)` 自动兼容旧键；旧 `theme` 值不受影响）。每套的 token（深/浅）：
     - TARO 香芋奶盖：ramp 深 `#1B1524 → #F1EAF6` / 浅 `#40334A → #F7EEF8`；强调色 深 `#A284D3` / 浅 `#7A5AA8`；SelectedRow 深 `#4E3B70` / 浅 `#C3A8E6`；PickedRow 深 `#3E2F5C` / 浅 `#D3BDEB`；SelectedRowInk 深 `#EADCFA` / 浅 `#2E1F52`；BarGlyph 深 `#A48CC4` / 浅 `#8A6FA8`；ColorRing 深 `#B79AE0` / 浅 `#9B7CC4`；浅 Bar `0xE6EFE6F8`、SideBar `0xF0EFE4F8`、Track `0xF2DCCFEE`、Edge `0x3340334A`；圆角 侧栏 24 / 滑杆 16 / 工具底托 15。
     - CARAMEL 海盐焦糖：ramp 深 `#201813 → #F5EDE3` / 浅 `#45362C → #F8EFE5`；强调色 深 `#C88244` / 浅 `#A9662F`；SelectedRow 深 `#6B4526` / 浅 `#E0A876`；PickedRow 深 `#58381F` / 浅 `#E8C09A`；Ink 深 `#FFE3C7` / 浅 `#4A2A10`；BarGlyph 深 `#C2A382` / 浅 `#9A7A5C`；ColorRing 深 `#D9A26A` / 浅 `#C08B58`；浅 Bar `0xE6F2E7DA`、SideBar `0xF0F2E7DA`、Track `0xF2E6CDB2`、Edge `0x3345362C`；圆角 21 / 12 / 12。
     - MINT 薄荷苏打：ramp 深 `#14201E → #EAF6F3` / 浅 `#2F4440 → #EEF7F4`；强调色 深 `#3F9E8D` / 浅 `#2E8C7C`；SelectedRow 深 `#2C5A52` / 浅 `#86C9BA`；PickedRow 深 `#234A43` / 浅 `#9BD3C6`；Ink 深 `#D6F3EC` / 浅 `#123A33`；BarGlyph 深 `#86B3AA` / 浅 `#56897F`；ColorRing 深 `#6FC7B4` / 浅 `#4FA895`；浅 Bar `0xE6DCF2EE`、SideBar `0xF0DFF4F0`、Track `0xF2C6E8DF`、Edge `0x332F4440`；圆角 25 / 18 / 17。
   - `ThemeMotif.kt`：`themeThumbPath` 新增 TARO 扁圆芋圆（宽 0.94×高 0.84）、CARAMEL 圆角方糖（圆角 0.28h）、MINT 正圆气泡（半径 0.48h）；`themeSliderWash` 新增 TARO 底部紫奶盖晕染、CARAMEL 顶部奶泡+底部焦糖、MINT 顶部汽水泡沫+底部薄荷；`ThemeFavoritesIcon` 新增 `taro()`（椭圆芋头+斜芽）、`caramel()`（两颗叠放方糖）、`bubblePair()`（大泡带高光+小泡）。
   - `ActionsPanel.kt`：`themeName` / `themeSwatches` 补三套（TARO 三色 `#A284D3/#C3A8E6/#EFE4F8`、CARAMEL `#C88244/#E0A876/#F2E7DA`、MINT `#3F9E8D/#86C9BA/#DFF4F0`）；`ChoiceMenu` 的 Column 加 `heightIn(max = 420.dp).kineticVerticalScroll(rememberScrollState())`，七行（7×40+16=296dp）正常不滚动，矮屏手机可滑到最后一项。
   - `crates/core/src/i18n/simplified_chinese.rs`：新增 `("Mint Soda","薄荷苏打")`、`("Sea Salt Caramel","海盐焦糖")`、`("Taro Milk","香芋奶盖")`（按字母序插入，保持 cargo fmt 风格）。
   - `tools/theme_contrast.py`：`THEMES` 加 `TARO/CARAMEL/MINT`；配色按脚本反复调过，当前 **161 checks · 0 failed · 0 warnings**（三套浅色选中行都加深到与普通行 ratio ≥1.35，深色强调色压到白字对比 ≥3.0，MINT 浅色 BarGlyph 加深到 `#56897F`）。`SideBarLookTest`/`ModesInkTest` 会遍历 `PcTheme.entries`，新主题同样满足（红通道 rim/edge/notch、亮暗 glyph 关系、ModesFill 灰阶范围）。
   - `.github/workflows/theme-apk.yml`：头部注释、Release notes、`update.json` 的 notes 都补上三套新主题中文名。
   - 概念稿 `procraft-concept-skin5.html` 在工作区根目录（未进仓库）。
   - 验证：`python tools/theme_contrast.py` 161 项 0 failed；`python tools/check_i18n.py --catalog --complete` zh-Hans 0 缺失；Kotlin/工作流靠本次 CI 构建验证（Release 见 Actions）。

22. **删除海盐焦糖（2026-12-21 中午，主人反馈「和蜜桃乌龙差别不大，删了吧」）**
   - 整体移除 `PcTheme.CARAMEL`：`Theme.kt` 的枚举项与全部 13 处 `when` 分支（ThemeAccent / ramp / SelectedRow / PickedRow / SelectedRowInk / Bar / BarGlyph / ColorRing / SideBar / SliderTrack / SliderEdge / 三个圆角）；`ThemeMotif.kt` 的方糖滑块、轨道晕染、`caramel()` 收藏图标与对应分支；`ActionsPanel.kt` 的 `themeName` / `themeSwatches` 分支；`simplified_chinese.rs` 的 `("Sea Salt Caramel","海盐焦糖")`；`tools/theme_contrast.py` 的 `THEMES`；`theme-apk.yml` 头部注释、Release notes、`update.json` notes 中的海盐焦糖。
   - `PcTheme.of(key)` 特意把旧键 `"caramel"` 回退到 `PEACH`：平板若正选着海盐焦糖，更新后会落到最接近的蜜桃乌龙，而不是默认的奶油玫瑰；其他未知键仍回退 BLOSSOM。
   - 现为 **六主题**：奶油玫瑰 / 铃兰蓝 / 抹茶奶绿 / 蜜桃乌龙 / 香芋奶盖 / 薄荷苏打；对比度脚本 **138 checks · 0 failed · 0 warnings**，`check_i18n --catalog --complete` zh-Hans 0 缺失；概念稿 `procraft-concept-skin5.html` 保留原样（历史概念）。

23. **新增彩虹雪酪 + 删除薄荷苏打（2026-12-21 下午，主人：「彩虹奶酪」概念通过；薄荷苏打也一起删了）**
   - **新增 `PcTheme.RAINBOW("rainbow")` Rainbow Sorbet · 彩虹雪酪**（低饱和奶油彩虹，第七套主题加进来、薄荷苏打删掉后现为六套）：
     - `Theme.kt`：ramp 深 `#201C2B → #F3EEF5` / 浅 `#453F54 → #FBF5F2`；强调色（雾蓝紫）深 `#828DD0` / 浅 `#6F79B8`；SelectedRow 深 `#4A4480` / 浅 `#ABB9E6`；PickedRow 深 `#3F3A68` / 浅 `#C7D1F0`；SelectedRowInk 深 `#E6E4FF` / 浅 `#232C55`；BarGlyph 深 `#9B93B4` / 浅 `#857C9B`；ColorRing 深 `#A8AEDC` / 浅 `#8E96C8`；浅 Bar `0xE6F3ECEF`、SideBar `0xF0F3ECEF`、Track `0xF2E7DFEC`、Edge `0x33453F54`；圆角 侧栏 24 / 滑杆 17 / 工具底托 16。新增 `Pc.SelectionMarkBrush`（RAINBOW 时为竖向彩虹渐变，其余为 null 走 `Pc.Accent`）。
     - `ThemeMotif.kt`：`RainbowBands` 六色（`#E8A7B4` 玫瑰奶、`#F0BE9B` 杏子、`#EBD79B` 奶黄、`#B5D4B0` 鼠尾草、`#A6C8E4` 雾蓝、`#B9AEE0` 香芋）；RAINBOW 滑块=扁圆雪酪珠（宽 1.0×高 0.80）；`themeSliderWash` RAINBOW=竖向六色彩虹（alpha 浅 0.56 / 深 0.48）；`themeThumbRimBrush(rect)`=RAINBOW 的 sweepGradient 彩虹细边（其他主题 null）；`themeToolPillBrush(alpha)`=RAINBOW 选中工具底托的横向彩虹渐变（其他主题 null）；`Modifier.themeBarHairline()`=RAINBOW 顶栏底部 2dp 彩虹发丝线；`ThemeFavoritesIcon` RAINBOW=`rainbowArc()` 三层彩虹弧（玫瑰/杏/雾蓝）。
     - `Chrome.kt`：`BrushSlider` 滑块描边在 `themeThumbRimBrush` 非空时用渐变；`ToolButton` 选中底托在 `themeToolPillBrush` 非空时用渐变；`TopBar` 加 `.themeBarHairline()`。
     - `LayersPanel.kt`：`selectionMark` 在 `Pc.SelectionMarkBrush` 非空时用渐变画选中行左侧竖条。
     - `ActionsPanel.kt`：`themeName` → `tr("Rainbow Sorbet")`；`themeSwatches` → 玫瑰奶 / 雾蓝 / 香芋紫三颗。
     - zh 词条 `("Rainbow Sorbet","彩虹雪酪")`；workflow 注释 / Release notes / update.json notes 加 Rainbow Sorbet (rainbow) / 彩虹雪酪。
   - **删除 `PcTheme.MINT`（薄荷苏打）**：主人反馈后整体移除——`Theme.kt` 枚举项与全部 `when` 分支；`ThemeMotif.kt` 的正圆气泡滑块、汽水泡沫晕染、`bubblePair()` 收藏图标及分支；`ActionsPanel.kt` 的 `themeName` / `themeSwatches`；zh 词条 `("Mint Soda","薄荷苏打")`；`theme_contrast.py` 的 THEMES；workflow 三处文案。
   - `PcTheme.of(key)` 回退规则：`"caramel"` → `PEACH`，`"mint"` → `MATCHA`（旧设备上正选着已删主题的落到最接近的现有主题），其余未知键 → `BLOSSOM`。
   - 现为 **六主题**：奶油玫瑰 / 铃兰蓝 / 抹茶奶绿 / 蜜桃乌龙 / 香芋奶盖 / 彩虹雪酪；`theme_contrast.py` **138 checks · 0 failed · 0 warnings**，`check_i18n --catalog --complete` zh-Hans 0 缺失；概念稿 `procraft-concept-rainbow.html` 在工作区根目录。

24. **默认图层名汉化补漏（2026-12-21 下午，Muse；主人截图抓到图层面板仍显示 `Layer 1` / `Layer 2`）**
   - 原因：第 5 节当年只把删除整组后补上的空图层改成 `trf("Layer {0}")`，普通新建图层和新作品第一层仍由语言无关的 engine 写英文 `Layer N`；同类默认名还有 `New group`、`Layer Mask`、`Frame N`、`Page N`。
   - `crates/core/src/layers.rs` 新增默认名识别与 `shown_layer_name()`：只认精确的 `Layer`、`New group`、`Layer Mask`、`Layer N`、`Frame N`、`Page N`（N 为无前导零的正整数），图层面板显示时走当前语言；用户自己起的、只是包含这些词的名字（如 `My Layer 2`、`Layer 2 copy`）不改。旧作品里已存的英文默认名因此也会在面板里显示中文，不需要迁移数据；点重命名并确认后会把中文名写回文档。
   - 新建时也直接存中文：`CanvasSession::change` 在每次文档变更后，把本次新出现的默认名图层/组/蒙版改成当前语言（已有图层不重写）；新作品/自定义画布/图片建画布的第一层、添加帧/页、补间帧、导入 PDF 页分别在创建处本地化。顺手把 `project.rs` 里几处空名兜底的英文 `Untitled Artwork` 改为 `tr(DEFAULT_NAME)`。
   - zh-Hans 新增词条：`Layer Mask` → `图层蒙版`、`New group` → `新建组`、`Page {0}` → `第 {0} 页`（`Layer {0}`、`Frame {0}` 原已有）。其他语言目录暂缺这三条时回退英文，与主题名等 fork 专有文案现状一致。
   - 新增 Rust 单元测试 `only_default_layer_names_are_localized`，覆盖默认名识别与用户自命名不误伤。验证：`cargo fmt --check` 通过；定向 Rust 测试 `only_default_layer_names_are_localized` 通过（本机内存有限，需 `CARGO_BUILD_JOBS=1 CARGO_INCREMENTAL=0 CARGO_PROFILE_TEST_DEBUG=0` 低内存参数，否则编译 `procraft-core` 测试会被 OOM 杀掉）；`python3 tools/check_i18n.py --base HEAD --check-existing` 通过；`check_i18n.py --catalog --complete` 中 zh-Hans 无 missing/unknown（完整检查仍因其他语言缺 fork 专有文案而非零退出，非本次引入）。
   - 已随 Theme APK run 34 发布为 `theme-0.0.9-theme.34-34`（2026-12-21 下午），`update.json` 已指向 `0.0.9-theme.34`；旧 run 26 仍在排队，未受影响。

25. **合并上游 41 个提交 + 取色状态指示修复（2026-12-22，Muse；主人批准一起更新）**
   - **主人报告的 bug**：主题下看不明显侧栏 modify/取色小方框何时开启。根因是 `Chrome.kt` 原先只在 `vm.modifyLit` 时把 22.5dp 方框的 2.4dp 描边从 `Pc.SideGlyph`（即各主题柔和同色系的 `BarGlyph`）换成 `Pc.Accent`；官方灰框变蓝框很明显，但六主题浅/深色的未开启描边与强调色都太接近（香芋奶盖、彩虹雪酪尤其明显）。
   - **修复（主人看过六主题浅/深实际大小预览后批准）**：新增 `modifyButtonPaint(lit)` 统一决定画法——lit 时整个方框实心填充 `Pc.Accent`，未 lit 时保持 `Pc.SideGlyph` 空心描边。状态改由“实心 vs 空心”承载，不再只靠相近描边色区分；`modifyLit` 表示其他 modify 功能时实心“点亮”语义同样成立。未改笔压/绘画手感，未新增主题。
   - **回归检查**：`SideBarLookTest.theModifySquareIsFilledWhileLitAndHollowWhileNot` 遍历六主题×浅/深，断言 lit 必填充、未 lit 必空心及对应颜色；`tools/theme_contrast.py` 新增每主题每明暗一项 `Modify lit fill on SideBar`，总检查由 138 增至 **150 项**。
   - **上游合并**：合入 `upstream/main` 至 `2c47a2b6`，共 41 个提交（官方尚无新 Release，版本仍为 `0.0.9-beta`）。主要内容：笔刷/GPU 性能与慢 GPU 跟笔修复、内存上限与大图层组分批合成、撤销历史存储大幅缩小、插件参考图/文件与小按钮、Krita brushes 升级为 Krita tools、插件商店搜索/复制链接/支持作者/README 图片、悬停笔刷光标小尺寸可见性、液化与参考图裁剪崩溃修复等。
   - **冲突处理（4 个文件）**：`simplified_chinese.rs` 保留双方新增词条（`a year ago` 与 `add picture`）；`plugins/ibis-brushes/manifest.json` 保留 fork 的 zh-Hans `built in, no need to attach` 与上游新增的二维码图片缺失说明；`ibis-brushes.craft-plugin` 采用上游新 `plugin.wasm`/README/图片资源，只把合并后的 locales 重新打进包（manifest 与上游包内 manifest 一致）；`sources.txt` 的 ibis 摘要按合并后源码重新计算。其余文件自动合并，六主题、简体中文、应用内更新、笔刷收藏、默认图层名汉化、构建防覆盖/签名 fail-closed 均保留。
   - **简体中文补齐**：上游插件商店新增 `Copy link`、`Link copied`、`Support the author` 三条且各语言目录均未译，已补 `复制链接`、`链接已复制`、`支持作者`。`check_i18n.py --catalog --complete` 中 zh-Hans 无 missing/unknown（完整检查仍因其他语言缺 fork 专有文案而非零退出，非本次引入）。
   - **验证与发布**：`theme_contrast.py` 150 项 0 failed、0 warnings；`cargo fmt --check` 通过；本地无 Java，Android 单元测试靠 CI：CI run 6（`50980865885`）的 Android（clippy/lint/单元测试/release APK）、Rust（format/clippy/全量测试）、Linux plugin undo、Linux WebKit 均成功；macOS/iPadOS Clippy 两次都因 macos runner 排队 15 分钟未分配被取消（与本次改动无关，theme.35 时同现象），故 CI 总状态为 failure。本地低内存定向 Rust 测试 `each_holds_up_as_a_plugin_file_and_is_its_folder_as_it_is_now` 通过（验证重打的 ibis 内置插件与源码目录/摘要一致）。合并提交 `8e42e853`；Theme APK run 35（`50968685720`）成功，发布 `theme-0.0.9-theme.35-35`（2026-12-22 中午），APK `procraft-theme-0.0.9-theme.35-arm64.apk`（334,330,607 字节，SHA-256 `417bb0add9211aba0aa64603e2f128a6f7dee57ed7818fe6cbd8f1f5287c7b47`），workflow 已把 `update.json` 更新到 `0.0.9-theme.35`（manifest 提交 `4c294553`）。CI run 5（`50968690190`）attempt 2 成功：Rust format/clippy/全量测试、Android clippy/lint/单元测试/release APK、Linux plugin undo、Linux WebKit、macOS/iPadOS Clippy 均通过（attempt 1 的 Apple job 因 macos-15 runner 排队 15 分钟未分配被取消，重跑失败 job 后通过；手动触发时 Localizable job 按工作流设计 skipped，zh-Hans 已本地核对无缺失）。旧 queued run 26 仍在排队，未取消、未影响本次发布。主人更新后请真机确认：modify/取色方框开启时实心、关闭时空心是否一眼可辨（顺带看收藏页与图层面板中文默认名）。

26. **拖动取色时放大镜跳回旧位置修复（2026-12-22，Muse；主人报告）**
   - **现象**：拖动取色时，取色点/放大镜会跳回之前的位置一下，随后才追上手指/笔。触发方式未确认，修复覆盖 `CanvasViewModel.pickAt` 的通用画布取色路径（手指长按、笔长按、小方框后触摸都走这里）。
   - **根因**：`pickAt` 把最新触点存进 `pendingPick`，但 `picking` 的坐标只在异步 `session.pick(...)` 读完后才更新为那次读取捕获的旧 `px, py`。读取慢时触点已拖到新位置，旧结果一回来就把 `PickState.x/y` 拉回旧坐标，放大镜随之跳回；下一轮读取才追上。
   - **修复（`CanvasViewModel.kt`）**：`PickState` 新增 `movedTo(x, y)` 与 `read(image, rgb)` 两个状态合并方法。`pickAt` 每次收到新触点立即把 `picking` 移到最新坐标（保留已有图像/颜色/lift），放大镜跟手、颜色在后面读；异步读取完成时只把图像/颜色叠到当前状态上，绝不用捕获的旧坐标覆盖。若已有更新触点在 `pendingPick` 里排队，旧结果直接丢弃、转去读最新点；若参考图窗口已接管取色（`fromReference`），画布的旧结果也不得覆盖。`finishPick` 仍等读取 job 把最新 pending 点读完才落色，快速点按不变；`cancelPick` 后旧结果因 `picking == null` 不会复活。参考图取色 `pickReference` 是同步读取、本无此问题，未改。
   - **回归测试**：`LoupeTest.aSlowReadNeverPullsThePickBackToWhereItWasRead` 覆盖拖动后坐标立即到新点、旧读取落下时只更新颜色不回退坐标。本地 `theme_contrast.py` 150 项 0 failed；本地无 Java，Android 单元测试靠 CI：CI run 6（`50980865885`）的 Android（clippy/lint/单元测试/release APK）、Rust（format/clippy/全量测试）、Linux plugin undo、Linux WebKit 均成功；macOS/iPadOS Clippy 两次都因 macos runner 排队 15 分钟未分配被取消（与本次改动无关，theme.35 时同现象），故 CI 总状态为 failure。
   - **发布**：Theme APK run 36（`50980842156`）成功，发布 `theme-0.0.9-theme.36-36`（2026-12-22 下午），APK `procraft-theme-0.0.9-theme.36-arm64.apk`（334,330,607 字节，SHA-256 `8cd9efeb6d73afb4c9fbb23a94682f5f6c55516955f01495339d6ab0585bad87`），workflow 已把 `update.json` 更新到 `0.0.9-theme.36`（manifest 提交 `fdff7c0b`）。旧 queued run 26 仍在排队，未取消、未影响本次发布。主人更新后请真机确认拖动取色时放大镜不再跳回。

27. **合并上游 46 个提交 + 色盘拖动跳点修复（2026-12-23，Muse；主人报告并拍了视频）**
   - **主人报告的 bug**：在颜色面板色盘里拖动时，圆点自己跳到中心/边缘、还粘住拖不动（两个视频：笔在左上拖，圆点在笔尖与左边缘吸附点之间来回闪；笔在上方时圆点跳到正中心，松笔后停在偏右吸附点）。色盘没有放大，排除双指缩放。theme.36 修的是画布取色放大镜，与此无关。
   - **根因（上游设计行为，非主题引入）**：`ColorPanel.kt` 的 `Disc()`/`ModelDisc()` 有隐藏的双击吸附——300ms 内第二次落点距上次 ≤ 2×touchSlop 就判定双击，`colourModelDiscSnap` 把饱和度/明度吸到最近的 0/0.5/1（中心+边缘 8 点，中间一大片都吸到正中心），且吸附状态下拖动不发送位置（原注释 “a double-tap's second touch stays snapped”），圆点粘在吸附点。主人的 M-Pencil 有随机断触史，拖动中断触马上重新落下就会被误判双击。另一条同类逻辑：拖动中第二指落下（手掌边缘/另一指）立即恢复拖动前颜色并转入 pinch 缩放，表现为跳回之前取过的颜色。
   - **修复（`ColorPanel.kt` 两处同步 + `PickerTouch.kt`）**：判定规则抽成纯函数 `discSnapHolds(snapped, dragged, touchSlop)` 与 `discPinchConfirmed(startSpread, spread, touchSlop)`。吸附只在第二次触摸停留在 touchSlop 内时保持，故意双击松手仍吸附定点；拖过 touchSlop 立刻退出吸附、圆点跟手。第二指落下先不回滚颜色，由新增的 `awaitDiscPinch` 等双指间距变化超过 touchSlop 确认真 pinch 后，才恢复拖动前颜色并走原 `discPinch` 缩放；第二指先抬起（误蹭）则原拖动继续取色、颜色不回滚。新增 `PickerTouchTest` 覆盖吸附保持/拖动退出、第二指落下非 pinch、间距真变才 pinch。未改笔压/绘画手感，未新增主题。
   - **上游合并**：合入 `upstream/main` 至 `e7e5fe7b`，共 46 个提交（官方仍无新 Release，版本仍为 `0.0.9-beta`）。主要内容：官方修复我们提的 issue #635（`a7725df4`，取色读取重写为 `PickReads.kt`）、取色时另一指点按切换画布/当前图层取色、插件商店 27 种语言文案与插件更新/搜索、历史记录与撤销的内存/保存可靠性、调色板色块长按菜单、Pocket/桌面/iPad 一堆修复等。
   - **冲突处理（3 个文件）**：`CanvasViewModel.kt` 采用上游 `PickReads` 重写，取代 fork 的 theme.36 `pickAt` 修复——语义核对一致：放大镜立刻跟手、旧读取只更新颜色不拉回位置、松手等最后位置读完才落色、取消不复活、参考图取色 `giveWay()` 不被画布旧结果覆盖。`LoupeTest.kt` 保留双方测试，fork 的慢读取回归测试改到新 API（`at()`/`read(..., fromLayer)`）。`simplified_chinese.rs` 保留 fork 既有译文（与上游 29 条措辞不同者以 fork 为准，如 `Core plugins` 仍译「内置插件」），只补入上游新增 22 条（插件更新、彻底删除、Drawing Guide 开关、正在从当前图层取色等）。六主题、简体中文、应用内更新、笔刷收藏、默认图层名汉化、modify 方框实心/空心、构建防覆盖/签名 fail-closed 均保留。
   - **验证**：`theme_contrast.py` 150 项 0 failed、0 warnings；`check_i18n.py --catalog --complete` 中 zh-Hans 无 missing/unknown（完整检查仍因其他语言缺 fork 专有文案而非零退出，非本次引入）；`cargo fmt --check` 通过。本地无 Java，Android 单元测试靠 CI：CI run 7（`51287323576`）首跑 Android job 因合并 `LoupeTest.kt` 时漏了 fork 回归测试的闭合括号而编译失败（仅测试代码，APK 本体不受影响），已修复并重跑（结果以 Actions 为准）；Rust/Linux plugin undo/Linux WebKit 成功，macOS/iPadOS Clippy 因 runner 排队未分配被取消（与本次改动无关）。Theme APK run 37（`51287273575`）成功，发布 `theme-0.0.9-theme.37-37`（2026-12-23 下午），APK `procraft-theme-0.0.9-theme.37-arm64.apk`（335,806,687 字节，SHA-256 `fcbbdaa7eee163efc46f6a68b2b2ba61ccc3eae8ef10a19f976cf57177927bd1`），workflow 已把 `update.json` 更新到 `0.0.9-theme.37`（manifest 提交 `259ef8a7`）。旧 queued run 26 仍在排队，未取消、未影响本次发布。主人更新后请真机确认：色盘里用笔拖动圆点不再跳中心/粘住、故意快速双击仍能吸附定点、拖动时另一指误蹭不跳回旧颜色、画布拖动取色放大镜跟手、图层面板中文默认名、收藏页笔刷正确。

28. **选区后变换框拖不动修复（2026-12-24，Muse；主人拍视频报告并批准出新版测）**
   - **现象**：选了一个窄长区域进变换后，在框里用笔拖动想移动内容，拖不动：轻点弹数字键盘，拖起来变缩放，框还越拖越小。视频里框宽约 57px。
   - **根因（上游原版逻辑，fork 未改过；核实上游最新代码同样如此）**：`crates/core/src/transform.rs` 的 `handle_at()` 规定最近节点距离 ≤ `GRAB_RADIUS`（37.5pt）就抓节点、否则才是 Move。窄框内部几乎所有点都在某个角/边节点的 37.5pt 内，Move 不可达。另外 `crates/core/src/touch.rs` 的变换拖动要先拖过 15pt 才识别，且从识别点起算位移，前 15pt 没反应、位移被吃掉，小幅挪动尤其难受。
   - **修复**：`handle_at()` 先判断触点是否在变换框四边形内（射线法，框旋转/扭曲都成立）。框内节点抓取半径改为 `min(24pt, 框短边/3)`，框越窄半径越小、中间始终留得出移动区；框外保持 37.5pt 不变，手指从框外抓节点、旋转/转框节点不受影响。`touch.rs` 新增变换专用阈值 `TRANSFORM_DRAG_SLOP = 8pt`（选区共用的 `TRANSFORM_SLOP = 15pt` 未动），识别后用落点 `down_at` 做 `transform_grab` 再拖到当前点，总位移不被吃掉、内容跟手；点节点弹数字、点 Move 微移 1px 的 tap 判定不变。warp 的 `mesh_handle_at` 半径本就是 15pt，未动；Pocket 共用同一套 core 触摸逻辑，自动受益。未改笔压/绘画手感，未新增主题，未合并上游（上游领先的约 110 个提交留给周检单独处理）。
   - **测试**：新增 `a_narrow_box_can_still_be_dragged_by_its_inside`（40×300 窄框中心及内部多点为 Move、贴近角/边仍抓节点、框外近边仍为 Edge、大框内距角 30pt 为 Move 而框外 30pt 为 Corner）与 `a_short_drag_inside_a_narrow_box_moves_it_the_whole_way`（窄框内拖 10pt 移动整整 10pt、轻点仍是微移不弹数字）；既有 `after_a_warp_the_other_kinds_drag_the_box_s_nodes` 预期按新行为更新（角点跟随整段位移，不再少走识别前的距离）。本地 `cargo fmt --check` 通过，低内存参数定向 Rust 测试通过；本地无 Java，Android 靠 CI/Theme APK 构建验证。
   - **发布**：提交 `6f6a9c38`；Theme APK run 38（`51605973518`）成功，发布 `theme-0.0.9-theme.38-38`（2026-12-24 晚），APK `procraft-theme-0.0.9-theme.38-arm64.apk`（335,798,863 字节，SHA-256 `b2b63fd9347357f41f9590074a4f2e5c7918550519749bc33c4257c605e53300`），workflow 已把 `update.json` 更新到 `0.0.9-theme.38`（manifest 提交 `d41b0b39`），latest Release 已核实为该 tag。旧 queued run 26 未动。已给上游提 issue #650（https://github.com/bearcraft-studios/procraft/issues/650，含复现/根因/修法，未附主人视频）。主人更新后请真机确认：窄选区进变换后在框内拖动能直接移动、贴近角点拖动仍能缩放、框外抓节点照常、小幅挪动跟手不迟滞。

29. **合并上游 128 个提交（2026-12-25，Muse；主人批准出 theme.39 测）**
   - **背景**：官方连夜修了我们提的两个 issue——`063e8f70` 修 #650（窄变换框拖不动）、`44574e13` 修 #651（自由选区未闭合时复制/羽化/保存选区先自动闭合路径）。上游领先 128 个提交（至 `0c29d4d1`，合并基点 `e7e5fe7b`），主要内容：笔刷/组/库改按编号（id）调用的大重构（`brush_numbers.rs`，位置不再作身份）、插件页与商店界面重做、3D 模型、双指缩放性能、图层删除/清空修复、保存可靠性等。官方正式版仍为 `0.0.9-beta`。
   - **#650 采用决定**：官方修法与 fork 的 theme.38 修法同思路（框内节点抓取半径随短边缩小为短边/3），区别只在上限：官方 `min(37.5pt, 短边/3)`，fork 是 `min(24pt, 短边/3)`——窄框行为一致，宽框内距角 24–37.5pt 官方仍抓角点。采用官方实现，删掉 fork 的 `inside_box`/`INSIDE_GRAB_RADIUS`，fork 回归测试的宽框预期改按官方语义。官方未动拖动阈值（仍 15pt 且位移被吃），故**保留 fork 的 `TRANSFORM_DRAG_SLOP = 8pt` + 从落点起算位移**（`touch.rs` 自动合并保留，短拖测试仍在）。
   - **冲突处理（8 个文件）**：`transform.rs` 如上；`brush_library.rs` 上游把按位置的 pub API 挪成 `State` 的 `pub(crate)` 方法 + `brush_numbers.rs` 的 by-id API，收藏随之移植：新增 `State::set_favorite_brush(place, …)`、`CanvasSession::favorite_brushes()` 与 `set_favorite_brush_by_id()`（`brush_numbers.rs`，含 `#[cfg(test)]` 按位置包装供既有收藏测试用），Kotlin 切换收藏与旧数据迁移改走 by-id（迁移时按旧 `set:index` 查 id）。上游 `State::delete_brush` 不摘收藏星、星会转给补位的笔刷，已补 `favorite_brushes.retain` 保住 fork 语义；收藏测试里 `origins.fill(None)` 改按新 `slots[].origin = None`。`CanvasViewModel.kt`：`newBrush` 采用上游 by-id 版但保留 fork 的 `shownSet < 0` 守卫（收藏页 -2 也不是能建笔刷的组），组移动时 `shownSet >= 0` 才跟随（上游只排除 Recent -1），`lastBrush` 已是 id 不再重映射。`Theme.kt`：保留六主题浅色侧栏/滑杆轨道色，轨道改走上游 `trackLook`（插件可改轨道颜色+不透明度，原 fork 只应用不透明度）。`PluginStoreUi.kt`：采用上游浅色适配的 `SearchHint`，删已无引用的 `RemoveRed`。`simplified_chinese.rs`：13 处冲突取并集、重复 key 保留 fork 译文；上游新增 7 条已译（插件 app_values 说明 6 条 + 只读打开 1 条），上游已删文案的 13 条死条目移除（Core plugins、Removed core plugins、Support the author、Randomise 等，代码中均无引用），`check_i18n.py --catalog --complete` zh-Hans 无 missing/unknown。`ibis-brushes.craft-plugin` 采用上游包、把合并后的 locales 重新打入（manifest 与 README 核对与上游包一致），`sources.txt` 其余行用上游摘要、ibis 行按合并后目录重算（`918e1e24…`）。
   - **验证**：`cargo fmt --check` 通过；低内存参数定向 Rust 测试 7/7 通过（官方+fork 两个窄框测试、短拖全位移、收藏 3 个、内置插件包与目录一致）；`theme_contrast.py` 150 项 0 failed；本地无 Java，Android 靠 Theme APK 构建验证。未改笔压/绘画手感，未新增主题（芋泥波波仍暂缓）。
   - **发布**：合并提交 `42a2dbbd`；Theme APK run 39（`51788177618`）成功，发布 `theme-0.0.9-theme.39-39`（2026-12-25 晚），APK `procraft-theme-0.0.9-theme.39-arm64.apk`（336,566,287 字节，SHA-256 `4822ce64a29533de1848562117d713f4ccf0834681e1bdb02a1a1a88bc53d26c`），workflow 已把 `update.json` 更新到 `0.0.9-theme.39`（manifest 提交 `3ecf9562`），latest Release 已核实为该 tag。issue #650/#651 官方已修代码但未关闭，不代关。主人更新后请真机确认：窄选区框内拖动移动、贴近角点仍缩放、自由选区不闭合直接点复制能复制、色盘拖动不跳点、图层面板、收藏页笔刷与星标切换。

30. **色盘拖动跳点（断触误判双击）+ 小选区拖不了修复（2026-12-26，Muse；主人拍视频报告并批准两个一起修）**
   - **现象一（色盘）**：theme.39 真机测色盘，笔在色盘左边缘里面慢慢拖，圆点在笔尖位置（空心圈）与左边缘吸附点（实心点）之间来回跳。主人确认其 M-Pencil 有断触。根因：`ColorPanel.kt` 的 `Disc()`/`ModelDisc()` 双击吸附判定只要求上次触摸没拖过 touchSlop（`!moved`），不看那次触摸持续了多久，也不要求两次之间有真实间隔——慢拖中断触、瞬间重连就被误判双击触发吸附，拖过 slop 又解除（theme.37 的 `discSnapHolds`），于是来回跳。核实上游 `upstream/main` 同样逻辑（且上游吸附后拖动不解除，更粘），是上游可复现的问题；**未给上游提 issue、未在 #650 下留言，等主人批准再说**。
   - **修复一**：判定抽成纯函数（`PickerTouch.kt`）：`discTapArmsSnap(durationMs, moved, doubleTapTimeoutMs)`——只有短促（≤ doubleTapTimeout，约 300ms）且没拖动的触摸才算「第一次点击」、才武装吸附，长按慢拖后断触不算；`discDoubleTapSnaps(gapMs, distance, touchSlop, minGapMs, doubleTapTimeoutMs)`——第二次落点须在上次抬起后 > minGap 且 ≤ doubleTapTimeout、距离 ≤ 2×touchSlop 才吸附，minGap 取 `maxOf(viewConfiguration.doubleTapMinTimeMillis, DISC_DOUBLE_TAP_MIN_GAP_MS=50ms)`（Android 双击最小间隔 40ms，断触重连是瞬间的，故意双击的抬手再点间隔更长）。`Disc()` 与 `ModelDisc()` 两处同步改，`discSnapHolds`（拖过 slop 解除吸附）与 pinch 判定不变。`PickerTouchTest` 新增 3 个测试：短促静止才武装、故意双击吸附、瞬间重连/慢第二击/落点太远不吸附。本地无 Java，Kotlin 单元测试靠 CI 的 Android job（CI run `51923530361`：Android job 的 clippy/lint/release APK 通过，571 个单元测试中 PickerTouch 新增测试通过，仅 2 个与本次无关的失败——`UprightTest` 的 Robolectric SDK 不支持、`StorePageTest` 的插件商店配色断言，疑似 theme.39 合并插件商店重做后与主题色的既有冲突，留待后续处理；Rust job 失败于上游既有 clippy 错误 `unreadable_tests.rs` 的 non_octal_unix_permissions，非本次引入；Linux WebKit 与 plugin undo 通过，macOS/iPadOS clippy 失败）。
   - **现象二（小选区）**：选的区域过小就拖不了。theme.39 采用的官方 #650 修法框内节点抓取半径 = `min(37.5pt, 短边/3)`，框越小中间移动条越窄（短边/3），小到笔尖稍微偏一点就抓到角/边节点变缩放。
   - **修复二（与官方 #650 修法的分歧，仅限小框）**：`crates/core/src/transform.rs` 新增 `TINY_BOX_SIDE = 40.0`pt——框短边（对边中点距离，旋转/扭曲按所见量，乘 density 换算像素）小于 40pt 时，框内任何落点都返回 Move（包括贴近角点，旋转/转框节点也不吞框内），节点改从框外抓（框外 37.5pt 抓取半径不变）或放大画布后再缩放。阈值理由：短边 40pt 时移动条约 13pt，是笔尖能瞄准的下限；再小移动条窄过瞄准精度。短边 ≥40pt 的窄框/正常框保持官方语义不变（theme.39 的 40×300 窄框测试原样通过），fork 的 8pt 变换拖动阈值 + 从落点起算位移保留。
   - **测试**：新增 Rust 回归 `a_tiny_box_moves_wherever_inside_it_the_pen_lands`（30×30 框内中心/近角/近边均为 Move、框外近角仍 Corner、框外旋转节点仍 Rotate；20×200 长条框内近角 Move、框外旁仍 Edge）。`cargo fmt --check` 通过；低内存参数定向 Rust 测试 4/4 通过（tiny、narrow、nodes、short-drag）。未改笔压/绘画手感，未新增主题，未合并上游（上游与 fork 持平于 `0c29d4d1`）。
   - **发布**：提交 `4eacf892`；Theme APK run 40（`51921377177`）成功，发布 `theme-0.0.9-theme.40-40`（2026-12-26 下午），APK `procraft-theme-0.0.9-theme.40-arm64.apk`（336,566,799 字节，SHA-256 `ba408be9333c42f930baad520c2571e17f1a0b47e8617adad3dd38bc55668231`），workflow 已把 `update.json` 更新到 `0.0.9-theme.40`（manifest 提交 `13fd6d58`），latest Release 已核实为该 tag，update.json 的 sha 与 Release 资产 digest 一致。主人更新后请真机确认：色盘里用笔贴边慢慢拖圆点不跳吸附点、故意快速双击仍能吸附定点、选个很小的区域进变换后框内拖动能直接移动、正常大小框贴近角点拖仍缩放、框外抓节点照常。

31. **第七主题 蜂蜜柚子 Honey Yuzu（2026-12-29，Muse；主人看过实际布局预览后批准「喜欢，做吧」）**
   - 背景：现有六主题粉/蓝/绿/桃橙/紫/彩虹，缺黄色系；预览图（浅色/深色实际布局 + 小巧思实际尺寸）在主人工作区 `your_files/honey-yuzu-*-preview.png`，未进仓库。芋泥波波仍暂缓未做。
   - `Theme.kt` 新增 `PcTheme.YUZU("yuzu")` 及全部 token 分支：ramp 浅 `#4A3B22 → #FCF6E3` / 深 `#241A0E → #F7EED6`（面板约 `#F2EBD8` / `#2E2315`，接近预览的 `#FBF3DC` / `#2B2114`）；强调色 浅 `#96690A`（预览原色）/ 深 `#B57F1F`（预览 `#E3B341` 太亮，白字填充对比只有 1.95，已压深到白字 ≥3.0；菜单色点仍用预览金 `#E3B341`）；SelectedRow 深 `#6B551F` / 浅 `#D9B356`、PickedRow 深 `#57451F`（预览选中底）/ 浅 `#E6C87C`、SelectedRowInk 深 `#F7EED6` / 浅 `#4A3208`——浅色选中行比预览的浅蜂蜜底 `#F0DCA8` 深两档，因为与普通图层行差距不够（对比度脚本 ratio 1.28 < 1.35），深色选中行同理提亮一档；BarGlyph 深 `#D8C08A` / 浅 `#7A6742`（预览次要文字色）、ColorRing 深 `#E8C877` / 浅 `#B08A3E`；浅 Bar `0xE6F8EFD2`、SideBar `0xF0F7EBC8`、Track `0xF2EAD9A8`、Edge `0x334A3B22`；圆角 侧栏 23 / 滑杆 15 / 工具底托 15（预览药丸 15dp）。
   - `ThemeMotif.kt`：滑块=蜂蜜滴宽椭圆（32×18dp 框内约 30×15dp）+ 左上小高光点（新增 `themeThumbHighlight`，仅 YUZU 画，`Chrome.kt` 在滑块填充后调用）；轨道晕染=蜂蜜沉降渐变（顶部白 0.38 → 中段强调色 0.12 → 底部 0.38）；收藏图标 `yuzuSlice()`=柚子片（果皮圈 + 六瓣 + 中心点 + 小叶子，23dp 单色剪影，与花/桃/芋头同一套路）。选中行左侧 4dp 竖条走既有 `selectionMark`（强调色），工具药丸走既有 `ToolPill` 淡洗，均与预览一致，无需新代码。
   - `ActionsPanel.kt`：`themeName` → `tr("Honey Yuzu")`，`themeSwatches` → `#E3B341 / #D9B356 / #F7EBC8`；zh 词条 `("Honey Yuzu","蜂蜜柚子")`（其他 27 语言缺此条，与其余主题名现状一致）；workflow 头部注释、Release notes、`update.json` notes 补蜂蜜柚子。
   - 验证：`tools/theme_contrast.py` 的 `THEMES` 加 `YUZU`，**175 checks · 0 failed · 0 warnings**（含 modify 方框实心填充在侧栏的对比）；`check_i18n.py --catalog --complete` zh-Hans 无 missing/unknown（完整检查仍因其他语言缺 fork 专有文案非零退出）；遍历全部主题的 `SideBarLookTest`/`ModesInkTest` 断言按新色值手算均满足，靠 CI 的 Android job 实跑。未改笔压/绘画手感，未合并上游（上游仍停在 `0c29d4d1`，自 12-24 无新提交）。
   - **发布**：提交 `de0488bd`；Theme APK run 42（`52457470544`）成功——版本号按 run 号算，周一的定时检查占了 run 41（无变化未出包），所以这一版是 **theme.42 不是 theme.41**：发布 `theme-0.0.9-theme.42-42`（2026-12-29 下午），APK `procraft-theme-0.0.9-theme.42-arm64.apk`（336,583,215 字节，SHA-256 `44eb0dd5e7e3ae45d336353a15e6bfab851595a04d7a2cb7252fe6f7cc7e76ae`），workflow 已把 `update.json` 更新到 `0.0.9-theme.42`（manifest 提交 `d2fa3340`），latest Release 已核实为该 tag，update.json 的 sha 与 Release 资产 digest 一致。主人更新后请真机确认：扳手 › 偏好设置 › 主题切到蜂蜜柚子，浅色/深色都看一遍，收藏页柚子片图标、侧边蜂蜜滴滑块、图层选中行、modify/取色方框开启实心/关闭空心是否清楚。

32. **笔刷库打开时跳到当前笔刷所在分组（收藏/最近页找不到笔刷修复，2026-12-31，Muse；主人截图报告并批准简单版）**
   - **现象**：笔刷库上次停在「收藏」页时，切换到涂抹工具（其笔刷不在收藏里）再打开笔刷库，仍停在收藏页，当前选中的笔刷不在列表里、无高亮，找不到。主人明确说不用记住收藏偏好，停在找不到笔刷的页面更糟心。
   - **根因**：`CanvasViewModel.libraryOpens()` 原规则——上次停在普通分组（`shownSet >= 0`）就跳到当前笔刷的分组；停在收藏（-2）或最近（-1）就原地不动，不看当前笔刷在不在这个视图里。
   - **修复**：判定抽成纯函数 `libraryOpensOn(shownSet, currentSet, currentListed)`（`CanvasViewModel.kt`，与 `isBrushInUse` 相邻）：普通分组→当前笔刷的分组（原行为）；收藏/最近且当前笔刷在列表里→留在原视图；不在→跳到当前笔刷的分组；尚无当前笔刷→保持原样。`libraryOpens()` 打开时先刷新收藏列表（`session.favoriteBrushes()`）与最近列表，再按 `isBrushFavorite`（set+index）/最近列表 set+index 判定。跳走后 `shownSet` 变为普通分组，收藏偏好不保留（主人批准的简单版）；因打开的分组与关闭时不同，`libraryStart()` 返回空，列表自动把当前笔刷滚入视野并高亮。所有打开路径（工具按钮/手势/QuickMenu）都走 `toggle(Panel.BRUSHES)`→`libraryOpens()`，一处生效；浮动笔刷面板常开时不走此路径，未改。未改笔压/绘画手感，未新增主题（芋泥波波仍暂缓），未合并上游（上游仍停在 `0c29d4d1`，自 12-24 无新提交，fork 与上游持平）。
   - **测试**：新增 `LibraryOpensOnTest` 4 个测试（收藏/最近不含当前笔刷→跳其分组；含→留原视图；普通分组→当前笔刷分组；无笔刷→保持）。CI run `52872750718`：Android job 575 个单元测试仅 2 个既有失败（`UprightTest` Robolectric SDK 不支持、`StorePageTest` 插件商店配色断言，theme.40 时已记录，与本次无关），新增 4 个通过；Rust job 失败于上游既有 clippy 错误，macOS/iPadOS clippy 被取消，Linux plugin undo 与 WebKit 通过。
   - **发布**：提交 `9295e0e1`；Theme APK run 43（`52872712247`）成功，发布 `theme-0.0.9-theme.43-43`（2026-12-31 上午，版本号紧接 42 无跳号），APK `procraft-theme-0.0.9-theme.43-arm64.apk`（336,583,215 字节，SHA-256 `9497c076619a4a1f2b4876a61f7fc9aed1681ec259da5e36cce6630ce5201d91`），workflow 已把 `update.json` 更新到 `0.0.9-theme.43`（manifest 提交 `cec8bb44`），latest Release 已核实为该 tag，update.json 的 sha 与 Release 资产 digest 一致。主人更新后请真机确认：笔刷库停在收藏页、切涂抹工具（笔刷未收藏）打开笔刷库应直接跳到涂抹笔刷所在分组并高亮；绘画笔刷已收藏时打开仍停收藏页；停在最近使用页且当前笔刷不在最近里时同样跳走、在则留下。

33. **记住收藏页偏好 + 阶段汇总发布（2026-12-31，Muse；主人真机测 theme.43 后报告，并选「版本号不动，做大版本汇总发布」）**
   - **现象**：theme.43 后，收藏页切涂抹工具（笔刷未收藏）打开笔刷库会跳到涂抹笔刷的分组；再切回笔刷已收藏的工具打开，落在该笔刷原本的分组，回不到收藏页。主人先前说不用记住偏好，实际用下来还是记着顺手。
   - **修复**：新增收藏页偏好 `favoritesPreferred`（`CanvasViewModel.kt`，存 interfacePrefs 键 `brush_favorites_preferred`）。只有用户手动在笔刷库点页才改变它：`showSet(FAVORITES_SET)` 置位，点最近/普通分组清除；`libraryOpens()` 的自动跳转不清除；程序化改 `shownSet` 的路径（新建/复制/导入/删除/移动分组等）不触碰。启动迁移：无此键时默认取持久化的 `shownSet == FAVORITES_SET`。纯函数 `libraryOpensOn` 新增参数 `favoritesPreferred`/`currentFavorite`：偏好开且当前笔刷已收藏→收藏页（不管上次落在哪组）；偏好开但未收藏→笔刷自己的分组（偏好保留）；偏好关时与 theme.43 完全一致（最近页含则留、不含则跳）。`libraryOpens()` 在偏好开时也刷新收藏列表再判定。浮动笔刷面板未改；未改笔压，未新增主题（芋泥波波仍暂缓），未合并上游（仍停在 `0c29d4d1`，自 12-24 无新提交）。
   - **测试**：`LibraryOpensOnTest` 新增 3 个测试（偏好开+已收藏→回收藏页；偏好开+未收藏→跳其分组；偏好关+已收藏→其分组、最近页含则留）。CI run `52898503963`：Android 578 个单元测试仅 2 个既有失败（`UprightTest`、`StorePageTest`，theme.40 起已记录），新增 3 个通过；Rust job 失败于上游既有 clippy 错误，macOS/iPadOS clippy 因 runner 未分配被取消，Linux 两项通过。
   - **阶段汇总发布**：主人明确不升 0.1.0，版本号规则不变（流水号不能归零，安卓会判降级）。提交 `08439e18`；Theme APK run 44（`52898474901`）成功，发布 `theme-0.0.9-theme.44-44`（2026-12-31 中午），APK `procraft-theme-0.0.9-theme.44-arm64.apk`（336,583,215 字节，SHA-256 `72649c93e1e5e87955112e0c633d5e9f3e34343da640ed0a49a19cab9f42e664`），latest Release 已核实，`update.json` 已指向 `0.0.9-theme.44` 且 sha 与资产 digest 一致。workflow 的 notes 是模板（每版相同），故发布后用 `gh release edit` 把标题改为「…theme.44 · 阶段汇总…」、正文改成阶段汇总（七主题/汉化/收藏/应用内更新/历次修复/上游 issue #635/#650/#651/#659/#661 状态，保留末尾 `APK SHA-256:` 行供更新器解析）；`update.json` 的 notes 同步改成汇总式并单独提交（不触发构建，workflow 仅手动/定时触发）。注意：下次 workflow 发布会把 `update.json` notes 写回模板文案，属预期。
   - 主人更新后请真机确认：收藏页→切涂抹（未收藏）打开跳其分组→切回绘画（已收藏）打开回收藏页；手动点普通分组后重开行为与以前一致（不回收藏页）；重启应用后收藏偏好仍在。

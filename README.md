# Whack-A-Mole (COMPX202/Y05853 Assignment Two)

一个完全按照作业说明书（Appendix A 布局图、Appendix C 状态图、Appendix D 类图）实现的
Android「打地鼠」应用。

- 3×3 共 9 个地鼠洞，地鼠每 1 秒随机换洞
- 30 秒倒计时，点中地鼠得 1 分，点空洞不得分、同一只地鼠不会重复计分
- 倒计时结束自动进入结算页，输入名字、选择头像颜色
- 排行榜保存前 5 名（头像 + 名字 + 分数），按分数从高到低排序
- 返回键行为与 UML 状态图一致（GameActivity / PlayerActivity 设置了 `noHistory`）

## 运行环境

| 项目 | 值 |
|---|---|
| Android Studio | Ladybug 及以上（Gradle 8.7 / AGP 8.5.0） |
| JDK | 17 |
| compileSdk / targetSdk | 34 |
| minSdk | 24 |
| 测试设备 | Pixel 6 模拟器（与作业截图一致），也可用真机 |

## 如何运行

1. Android Studio → **File > Open**，选择本工程根目录（含 `settings.gradle` 的那一层）。
2. 等待 Gradle Sync 完成（首次会自动下载 Gradle 8.7 与依赖）。
3. 选择 `app` 运行配置，设备选 Pixel 6 模拟器，点击 **Run**。
4. 也可以用命令行打包 Debug APK：

```bash
./gradlew assembleDebug          # Windows: gradlew.bat assembleDebug
# 产物：app/build/outputs/apk/debug/app-debug.apk
```

## 目录结构

```
app/src/main/
├── AndroidManifest.xml                  # 四个 Activity 注册，Game/Player 加 noHistory
├── java/com/example/whackamole/
│   ├── MainActivity.java                # 首页：Play Game / Leaderboard
│   ├── GameActivity.java                # 游戏页：把 9 个洞交给 GameLogic
│   ├── PlayerActivity.java              # 结算页：分数、名字、头像颜色、Submit
│   ├── LeaderboardActivity.java         # 排行榜：显示前 5 名
│   ├── GameLogic.java                   # 游戏规则：地鼠循环 + 倒计时 + 计分
│   ├── Mole.java                        # 单个洞：index / imageView / isVisible
│   ├── Player.java                      # 一条成绩：name / avatar / score
│   └── Leaderboard.java                 # 单例：排序并只保留 5 条
└── res/
    ├── layout/                          # 四个 Activity 的布局（严格对照 Appendix A）
    ├── drawable/                        # 作业提供的 10 张图片素材
    └── values/                          # 颜色（#6750A4）、字符串、主题
```

## 关键实现说明

- **地鼠循环**：`Handler + Runnable + postDelayed`（Appendix E 第 1 条），不使用 `Thread.sleep`，
  UI 线程不会被阻塞。`stopMoleLoop()` 会 `removeCallbacks`，退出页面不会留下回调。
- **倒计时**：`CountDownTimer(30000, 1000)`，`onTick` 刷新 `Timer: xx`，`onFinish` 结束本局并用
  `Intent` 把分数传给 `PlayerActivity`。
- **计分**：9 个 ImageView 都注册了点击监听，只有 `Mole.isVisible()` 为 true 时才 `+1`，
  加分后立刻隐藏，避免同一只地鼠被连点。
- **排行榜**：`Leaderboard` 是单例，`PlayerActivity` 写入、`LeaderboardActivity` 读取，
  每次插入后按分数降序排序并截断到 5 条；不足 5 条时把空行设为 `GONE`。
- **返回键**：`GameActivity`、`PlayerActivity` 在 Manifest 中设置 `android:noHistory="true"`，
  和 UML 状态图里「Back → MainActivity」的迁移一致。

## 与评分表对照

| 占比 | 要求 | 本工程的实现 |
|---|---|---|
| 10% | Git 提交 | 按功能分 8 次提交，见 `git log` |
| 20% | 界面 | 四个布局的层级、weight、margin、ID、textAppearance 对照 Appendix A |
| 20% | Activity 功能 | 首页跳转、分数传递、提交后刷新排行榜、返回键行为 |
| 40% | 游戏玩法 | 随机地鼠、30 秒倒计时、计分与防重复、结束跳转 |
| 10% | 代码质量 | 类/字段/方法与类图一致，注释与命名统一 |

> 补充挑战（Bonus，不计分）：排行榜目前用 5 个 LinearLayout 实现（与 Appendix A 一致）。
> 若想再练手，可改成 `ListView + 自定义 ArrayAdapter`。

## 提交到 GitHub / GitLab

```bash
# 1. 在 GitHub / GitLab 新建仓库，名字必须是：<你的学号>-AssignmentTwo
git remote add origin <仓库地址>
git push -u origin main
```

2. 打开网页确认所有代码、图片都已上传。
3. 换一个目录 `git clone` 下来，用 Android Studio 重新打开、重新运行一遍（作业要求里的自检步骤）。
4. 把仓库 URL 提交到 Canvas。

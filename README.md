# 树洞 TreeHole

一个以图文记录为主的轻量 Android 树洞应用。当前版本将动态和图片保存在本机，不需要注册账号。

## 功能

- 发布文字和多张图片（每条最多 9 张）
- 按时间倒序查看自己的记录
- 删除记录
- 图片和文字保存在应用私有目录及本地偏好设置中
- 不申请网络权限，内容不会上传服务器

## 构建 APK

仓库已配置 GitHub Actions。推送代码或手动运行 Android APK Build 工作流后，在 Actions 对应运行记录的 Artifacts 中下载 `TreeHole-debug-apk`。

## 技术栈

Kotlin、Jetpack Compose、Material 3、Android Gradle Plugin。

最低支持 Android 7.0（API 24）。

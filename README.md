# 本地 Agent

聊天 App，连 Termux 里的 llama-server（默认 http://127.0.0.1:8080/v1，设置页可改端口），
模型输出 {"tool":"bash","cmd":"..."} 时展示工具卡片，经 Termux RUN_COMMAND intent 执行并回传结果。

## Termux 侧准备
1. 启动模型：llama-server -m 模型.gguf --host 127.0.0.1 --port 8080
2. 允许外部 App 调用：echo "allow-external-apps=true" >> ~/.termux/termux.properties，然后重启 Termux
3. 首次执行命令时 Termux 可能弹授权，点允许

## 结构
单文件 app.html + WebView 壳（com.minis.localagent），GitHub Actions 出 APK（同 forex 模板）。

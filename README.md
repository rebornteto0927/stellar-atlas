# 星屿 · Stellar Atlas

把照片变成星系的 3D 星空相册。

同一片星空里可以建立多个星系。每个星系有一颗中心恒星和一串行星；照片成为行星，以各自的轨道和周期持续环绕。星图共享同一片星云、星团和深空背景，可以随时拉远看见所有星系。

![星屿全景](web/preview.jpg)

## 演示

![星屿演示](media/demo.gif)

- [剪辑版 MP4](media/demo.mp4)
- [完整操作版 MP4](media/demo-full.mp4)

## 仓库内容

```text
web/                    H5 / Web 源码
  index.html            源码版入口
  stellar-atlas.html    单文件版，可离线双击打开
  app.js                渲染、相机、星系和照片逻辑
  style.css             视觉样式
  server.js             零依赖 Node 星云服务
  README.md             完整功能说明

platforms/
  android/              Android WebView 壳层源码
  harmony/              HarmonyOS NEXT ArkWeb 壳层源码
  README.md             三端桥接约定
```

## 运行

### 单文件版

双击 `web/stellar-atlas.html`。离线可用，联网按钮会尝试连接 `http://127.0.0.1:8787`。

### 源码版 + 星云服务

需要 Node.js 18 或更高版本：

```bash
cd web
node server.js
```

打开 `http://127.0.0.1:8787/`。

服务会在 `web/data/` 中创建 `db.json` 和 `media/`。这些是运行时数据，已被 `.gitignore` 排除，不应提交。

## 三端

- **Android**：`platforms/android`，WebView 加载 `assets/www/stellar-atlas.html`，通过 `StellarNative` 桥接复制文本和系统图片选择。
- **HarmonyOS NEXT**：`platforms/harmony`，ArkWeb 加载 `rawfile/stellar-atlas.html`，通过 `javaScriptProxy` 提供同名桥接。
- **iOS**：共用 `web/stellar-atlas.html` 与同一套 `StellarNative` 约定，壳层使用 `WKWebView` + `WKUserScript`；本仓库不包含签名证书或商店材料。

三端只负责系统能力，渲染与业务逻辑只维护 `web/` 这一份。

## 功能

- WebGL 点精灵主星场，Canvas 2D 回退
- 多星系、行星轨道、球面照片纹理
- 主题恒星封面、行星命名、时间、卫星记录
- 星系索引、照片编辑、缩放和镜头巡航
- 星云公共池、私密 / 密钥 / 公开可见性
- 空间跃迁动画、远程只读相册
- 桌面版本地相册持久化和沉浸全屏

更完整的功能说明见 [`web/README.md`](web/README.md)。

## 桌面版

Windows 桌面版单独维护在：

https://github.com/rebornteto0927/stellar-atlas-desktop

## 数据与安全

- 本地照片默认只在浏览器内存中处理，不会自动上传。
- 只有主动发布到星云时，才会把 JPEG 副本写入服务端 `data/media/`。
- 服务端只保存发布者令牌和密钥的 SHA-256 哈希，不保存明文。
- 仓库不包含任何用户相册、密钥、签名证书或生产环境数据。

## License

MIT。见 [LICENSE](LICENSE)。

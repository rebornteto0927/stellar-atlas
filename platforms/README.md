# 三端壳层

三端共用 `web/stellar-atlas.html`，业务与渲染只维护一份 Web 页面。

| 端 | 容器 | 页面来源 | 桥接 |
| --- | --- | --- | --- |
| Android | WebView | `android/assets/www/stellar-atlas.html` | `addJavascriptInterface(..., "StellarNative")` |
| HarmonyOS NEXT | ArkWeb | `harmony/entry/src/main/resources/rawfile/stellar-atlas.html` | `javaScriptProxy`，对象名 `StellarNative` |
| iOS | WKWebView | `web/stellar-atlas.html` | `WKUserScript` 注入 `StellarNative` |

共同桥接：

```js
window.StellarNative.copyText(text)
```

图片选择继续使用标准 `<input type="file" multiple accept="image/*">`，由壳层打开系统图片选择器。

本目录不包含：

- APK / HAP / IPA 签名产物
- keystore、证书、Provisioning Profile
- 应用商店账号或密钥

签名材料需要在本机构建环境中单独配置。

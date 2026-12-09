# HarmonyOS NEXT 壳层

这是 ArkTS + ArkWeb 的工程骨架，页面文件为：

```text
entry/src/main/resources/rawfile/stellar-atlas.html
```

## 构建

1. 用 DevEco Studio 打开本目录，或把本目录作为 HarmonyOS Stage 工程导入。
2. 在 `build-profile.json5` 里配置 HAP 签名。
3. 确认 `module.json5` 保留 `ohos.permission.INTERNET`，HTTPS 星云服务要能从设备访问。
4. Sync 后运行到 HarmonyOS NEXT 真机或模拟器。

## 已接的桥

- `Web` 组件加载 rawfile 单文件；
- `domStorageAccess` 开启，服务地址和发布者 token 可持久化；
- `javaScriptProxy` 暴露 `StellarNative.copyText`；
- `onShowFileSelector` 使用系统图片选择器，最多 25 张；
- `mixedMode(All)` 兼容 HTTPS/HTTP 星云服务地址，正式环境建议只填 HTTPS。

## 已在本机构建

本机 DevEco Studio 26 / HarmonyOS 26 SDK 已成功执行：

```text
hvigorw assembleHap --mode module -p product=default -p module=entry@default
```

产物为 `entry/build/default/outputs/default/entry-default-unsigned.hap`，约 312 KB。  
这是**未签名 HAP**；DevEco 中配置签名后才能安装到真机：

1. 连接手机并打开开发者模式；
2. DevEco → Project Structure → Signing Configs，自动生成签名；
3. 运行 entry，或对 unsigned HAP 签名后再安装。

HAP 使用系统 ArkWeb，不携带 GeckoView/Chromium；WebGL 不可用时页面会自动回退 Canvas 2D。

## 注意

- ArkWeb 是系统 Web 引擎，HAP 不携带 GeckoView/Chromium，所以包体很小。
- 页面里的 WebGL2/WebGL1 会走 ArkWeb 的 GPU 实现；不支持时自动回退 Canvas 2D。
- 如果当前 DevEco SDK 的 `onShowFileSelector` 事件字段与示例不同，按本机 SDK 的类型提示调整 `event.result` 的赋值即可。

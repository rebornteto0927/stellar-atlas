import { webview } from '@kit.ArkWeb';
import { pasteboard } from '@kit.BasicServicesKit';
import { photoAccessHelper } from '@kit.MediaLibraryKit';

@Entry
@Component
struct Index {
  controller: webview.WebviewController = new webview.WebviewController();

  private copyText(text: string): void {
    const data = pasteboard.createData(pasteboard.MIMETYPE_TEXT_PLAIN, text);
    pasteboard.getSystemPasteboard().setData(data).catch(() => {
      // The Web UI still shows the manual-copy fallback.
    });
  }

  build() {
    Column() {
      Web({ src: $rawfile('stellar-atlas.html'), controller: this.controller })
        .javaScriptAccess(true)
        .domStorageAccess(true)
        .fileAccess(true)
        .imageAccess(true)
        .mixedMode(MixedMode.All)
        .javaScriptProxy({
          object: { copyText: (text: string) => this.copyText(text) },
          name: 'StellarNative',
          methodList: ['copyText'],
          controller: this.controller
        })
        .onShowFileSelector((event) => {
          if (!event) return false;
          const picker = new photoAccessHelper.PhotoViewPicker();
          const options = new photoAccessHelper.PhotoSelectOptions();
          options.MIMEType = photoAccessHelper.PhotoViewMIMETypes.IMAGE_TYPE;
          options.maxSelectNumber = 25;
          picker.select(options).then((result) => {
            event.result.handleFileList(result.photoUris);
          }).catch(() => {
            event.result.handleFileList([]);
          });
          return true;
        })
    }
    .width('100%')
    .height('100%')
    .backgroundColor('#04050D');
  }
}

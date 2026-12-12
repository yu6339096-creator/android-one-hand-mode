# TouchEngine

[中文](README.md) ｜ **日本語** ｜ [English](README.en.md)

**大画面スマホ、片手では届かない？ 親指でジョイスティックを倒すだけで、届かない場所もタップできます。**

TouchEngine は Android 用の片手操作支援アプリです。画面を縮小したり、ずらしたりはしません。親指のそばに置いたフローティングジョイスティックを倒すと、その方向へ選択枠が移動し、指を離して 1 回タップすると選択した対象をタップできます。

<p align="center">
  <img src="docs/images/demo-joystick.gif" height="440" alt="アニメーション：ジョイスティックを倒すと選択枠が上部の検索ボタンまで順に移動し、1 回タップして確定する">
  &nbsp;&nbsp;
  <img src="docs/images/demo-real.gif" height="440" alt="実機の録画：ジョイスティックで上部のアイコンを選び、次に商品を選んで 1 回タップで開く">
</p>
<p align="center"><sub>左：操作イメージのアニメーション　右：v50 の実機録画</sub></p>

<p align="center">
  <a href="https://github.com/yu6339096-creator/android-one-hand-mode/releases/tag/test-v50"><b>⬇ テスト版 v50 をダウンロード（APK、約 163 MB）</b></a><br>
  <sub>Android 7.0 以上 · <a href="https://github.com/yu6339096-creator/android-one-hand-mode/releases">すべてのバージョン</a></sub>
</p>

> [!NOTE]
> 現在はテスト版です。主に Redmi K70 Ultra を対象としており、他の端末での動作は保証できません。

## 特長

- **画面はそのまま**：一般的な片手モードのように、画面を縮小したり下げたりしません。
- **アプリが公開する情報だけに頼らない**：アクセシビリティ情報、画像認識、文字認識を組み合わせて、タップできる場所を探します。
- **余分な対象を削減**：アイコンと下の文字を 1 つの対象にまとめ、少ない操作で目的の場所に届きます。
- **図付きガイド**：アプリ内で 1 ステップずつ図で説明。日本語・中国語・英語に対応しています。
- **調整できる**：ジョイスティックの大きさと透明度、選択枠の色と太さを変更できます。

## 使い方

<p align="center">
  <img src="docs/images/usage-ja.png" width="640" alt="4 つの図解：ドラッグして選択、指を離して 1 回タップ、端で倒し続けてスクロール、未選択なら 1 回タップで戻る・2 回タップでホームへ">
</p>

| 操作 | 動作 |
| --- | --- |
| 短く倒す | 選択枠が 1 つ移動 |
| 同じ方向に倒し続ける | 連続で移動し、だんだん速くなる |
| 指を離して 6 秒以内に 1 回タップ | 選択中の対象をタップ |
| 画面の端まで選択し、さらに倒し続ける | スクロールまたはページ送り |
| 未選択の状態で 1 回タップ | 戻る |
| 未選択の状態で 2 回タップ | ホーム画面へ |
| 約 0.5 秒長押ししてからドラッグ | ジョイスティックを移動 |

## インストール

1. スマートフォンで [APK をダウンロード](https://github.com/yu6339096-creator/android-one-hand-mode/releases/tag/test-v50)してインストールします。テスト版は、ホーム画面に **「TouchEngine 流畅度验证」** という名前で表示されます。
2. アプリを開き、図付きガイドに従ってユーザー補助（アクセシビリティ）サービスを有効にします。
3. アプリに戻り、ホームのサービススイッチをオンにすると、ジョイスティックが表示されます。

**スイッチが灰色で押せない場合**：Android 13 以降の一部の端末では、APK からインストールしたアプリが制限されます。端末の設定で本アプリの「アプリ情報」を開き、右上のメニューから「制限付き設定を許可」を選んでから、もう一度有効にしてください。アプリ内のガイドでも図で説明しています。

## プライバシー

- 画面上の要素の読み取り、画面のキャプチャ、タップの代行のために、ユーザー補助の権限が必要です。
- 画像認識（YOLO）と文字認識（OCR）は端末内で処理されます。本アプリ自身のコードが画面の内容をアップロードすることはありません。
- APK には、使用している外部コンポーネントに由来するネットワークなどの権限が含まれます。そのうち Google ML Kit は、利用状況や性能の統計を Google に送信する場合があります。詳しくは [ML Kit の説明](https://developers.google.com/ml-kit/android-data-disclosure)をご覧ください。

## 仕組み

1. **認識**：アクセシビリティノード、YOLO による UI 要素検出、ML Kit による文字認識を併用します。
2. **統合**：重複した結果を取り除き、同じボタンに属するアイコンと文字をまとめます。
3. **ナビゲーション**：対象をつないでナビゲーションメッシュを作り、倒した方向と強さから次の対象を決めます。
4. **実行**：確定すると、ユーザー補助サービスを通じてタップやスクロールを行います。

<details>
<summary>システム構成図を見る</summary>

![TouchEngine システム全体構成](docs/architecture/system-architecture.png)

</details>

その他の図：[ナビゲーションメッシュの構築](docs/architecture/navigation-mesh-construction.png) · [目標感染ナビゲーションアルゴリズム](docs/architecture/contagion-navigation-flow.png) · [連続ナビゲーションの状態遷移](docs/architecture/continuous-navigation-state-machine.png) · [融合エンジンの説明](docs/updates/2026-08-12-fusion-overlap/README.md)

## ビルド方法

1. このリポジトリをクローンし、Android Studio でルートフォルダを開きます。
2. Gradle の同期が終わるまで待ちます。初回はインターネット接続が必要ですが、Gradle を別途インストールする必要はありません。
3. 端末を接続し、`app` を実行します。

認識モデルは `app/src/main/assets/yolo/` に含まれているため、別途ダウンロードする必要はありません。

## フィードバック

不具合やご提案は [Issue](https://github.com/yu6339096-creator/android-one-hand-mode/issues) からお寄せください。端末の機種、Android のバージョン、問題が起きたアプリをお書きください。スクリーンショットを添付する場合は、個人情報を隠してください。

## ライセンスと謝辞

本プロジェクトは [AGPL-3.0](LICENSE) で公開しています。自由に利用・改変・再配布できますが、改変版を配布する場合や、ネットワークサービスとして提供する場合は、同じライセンスでソースコードを公開する必要があります。

UI 検出モデルは、yasirfaizahmed 氏の [android_ui_detection_yolov8](https://huggingface.co/yasirfaizahmed/android_ui_detection_yolov8)（[Ultralytics YOLOv8](https://github.com/ultralytics/ultralytics) をもとに学習）を、形式のみ変換して使用しています。公開してくださった作者に感謝します。

文字認識に使用している Google ML Kit はオープンソースではなく、独自の利用規約が適用されます。詳しくは[第三者コンポーネントについて（英語）](THIRD_PARTY_NOTICES.md)をご覧ください。

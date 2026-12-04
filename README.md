# Dot Widget v0.1.0

ChatGPTのDot（初期表示名 Lunoa）をAndroidホーム画面から開く非公式・独立アプリです。Android 9以上。OpenAI APIキー不要。

## インストール
[Releases](https://github.com/automationseDev/dotwidget/releases) から APK を取得し、端末にインストール。設定画面で起動テストを行い、ホーム画面にウィジェットを追加してください。

- 1×1、2×2、4×2のリサイズ対応ウィジェット
- 表示名、画像、4テーマ、起動URLの変更
- ChatGPTの通知をキーワードで絞り込む任意の通知プレビュー（初期OFF）
- 設定・画像・通知は端末内に保存、外部送信なし
- Dots直接起動は非公式であり、実機確認が必要。失敗時は通常リンクを開きます。
- 音声・タスク進捗・会話APIは未対応。

## Build
JDK 17、Android SDK 35、Gradle 8.9。
`gradle :app:assembleDebug :app:lintDebug`
Actions で APK を生成し、署名検証後にプレリリースを作成します。初版はデバッグ署名です。将来のビルドとは署名が異なる可能性があるため、正式配布前に継続用署名鍵を設定してください。

非公式アプリ。OpenAIとは無関係です。

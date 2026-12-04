# Dot Widget v0.2.0

非公式の Android 9+ ホーム画面用 Dots ウィジェット。APIキー不要。外部送信なし。

[Releases](https://github.com/automationseDev/dotwidget/releases) から APK を取得します。

- 1×1、2×2、4×2、リサイズ、名前とテーマ変更。
- 画像選択・Androidの画像共有・通知画像候補（初期OFF、手動確認して採用）。
- 通知の本文プレビューも初期OFF。ChatGPTパッケージ名と設定キーワードに一致する場合のみ端末内に保存。
- 公式のDots画像取得APIは未確認。通知画像は実際のDot画像とは限りません。スクリーンショットをギャラリーで切り抜いて共有する方法も使用できます。
- Dots直接起動は実機検証が必要。音声、会話、タスク進捗APIは未対応。

## 永続署名の初期設定（1回のみ）

Linux / WSL で GitHub CLI (gh)、JDK 17、openssl、coreutils を準備し、リポジトリへの管理権限を持つアカウントで `gh auth login` を行ってください。

```bash
git clone https://github.com/automationseDev/dotwidget.git
cd dotwidget
bash tools/setup-signing.sh
```

鍵とパスワードはデフォルトで `~/.local/share/dotwidget-signing/` に生成され、GitHub Secrets に登録されます。公開リポジトリに鍵をコミットしないでください。別途暗号化バックアップを保存してください。既存の完全なSecretsは上書きしません。設定完了後は Actions が正式署名APKをビルドし、証明書と前回リリースのversionCodeを検証して公開します。鍵未設定時はコンパイル・Lintのみ行い、APKを公開しません。

v0.1.0は一時デバッグ鍵で署名したプレリリースであり、新しい鍵との互換性はありません。既に初版を入れている場合はv0.2.0で一度だけアンインストールが必要です（設定・ウィジェット配置は失われます）。以降はApplication ID、署名、versionCodeの単調増加を維持し、上書き更新します。正式署名の実機検証は未実施です。

## Build
JDK17、Android SDK35、Gradle8.9: `gradle :app:assembleRelease :app:lintRelease`

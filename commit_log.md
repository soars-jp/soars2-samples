# commit_log.md

作業コミットを記録し，ログのみの更新は省略する．

## 2026-12-19 - 空間サンプルの依存を1.2.0へ更新

- 作業コミット　`ed79db4`
- ログ更新コミット　別コミットで記録
- ブランチ　`main`

### 前回との差分

POMと導入手順を更新し，実施済み計画に採用版を追記した．

### 今回できるようになったこと

6例を正式版で実行できる．基本例の168ステップと他5例の出力が移行前後で一致した．

### まだできないこと・残課題

別環境での依存取得は未検証である．

### 関連する計画・仕様・根拠文書

登録済みの文書に直接該当するものはない．[changePlans/spatial_samples_plan.md](changePlans/spatial_samples_plan.md) を参照．

### 主な変更ファイル

- `.codex-commit-log.yml`
- `changePlans/spatial_samples_plan.md`
- `pom.xml`
- `src/main/java/jp/soars/onolab/spatial/README.md`

### 作業コミットに戻る方法

```bash
git show ed79db4
git switch --detach ed79db4
git switch -c restore-ed79db4 ed79db4
```

# 検証記録

## 環境と比較対象

2026-12-19にmacOS 26.5.2（aarch64），Homebrew JDK 25.0.2，Maven 3.9.14で検証した．コンパイル設定はJava 11．JDK 11での実行は未確認．移行前はコミット `4844776` のソースと，依存バージョン更新済みの作業中の [pom.xml](../../pom.xml) を組み合わせた．移行前後で同じ依存関係とシード0を使用した．

|依存先|バージョン|
|---|---|
|soars-core|2.5.3|
|onolab-cell-module|1.1.2|
|onolab-spatial-spot-module|1.2.0-SNAPSHOT|

空間モジュールのJARのSHA-256は `7a737960aea51de0bcabeea5469330134fd0c0c7a2b6f973975647c380cc60b6` だった．比較中はMavenをオフラインで実行し，移行後に `shasum -a 256 -c` で一致を確認した．

## 実行手順

リポジトリの既存ログを保護するため，移行前と移行後で別々の一時ディレクトリに `src/` と `pom.xml` をコピーした．次のコマンドの `cp` ファイルには，それぞれのビルドログの `compilePath` から取得したクラスパスを保存した．

移行前の作業ディレクトリで実行した．

```sh
mkdir -p logs/spatial
mvn -o -B -X compile >build.log 2>&1
sed -n 's/.*compilePath = \[\(.*\)\]/\1/p' build.log | head -1 | sed 's/, /:/g' > cp
java -cp "$(cat cp)" jp.soars.onolab.spatial.TMain
```

移行後は以下を実行した．

```sh
mvn -o -B -X clean verify >build.log 2>&1
sed -n 's/.*compilePath = \[\(.*\)\]/\1/p' build.log | head -1 | sed 's/, /:/g' > cp
for name in basic movement grid neighbors attributes occupancy; do
  java -cp "$(cat cp)" jp.soars.onolab.spatial.$name.TMain
  mvn -o -q compile exec:java -Dexec.mainClass=jp.soars.onolab.spatial.$name.TMain
done
javadoc -quiet -private -Xdoclint:all -encoding UTF-8 -d ../javadoc \
  -classpath "$(cat cp)" src/main/java/jp/soars/onolab/spatial/*/*.java
```

クリーンビルドは成功した．既存チュートリアルに非推奨APIの通知がある．自動テストのソースはないため，6例を個別に起動し，Java直接実行とMaven経由の標準出力が一致することも確認した．対象パッケージのJavadoc検査は警告・エラーともに0件だった．

## basicの回帰比較

168ステップを実行し，最終時刻は `6/23:00:00` だった．Pythonで移行前後の `logs/spatial/` を比較した．

|ログ|行数|結果|
|---|---:|---|
|spot_log.csv|169|バイト単位で一致|
|distance_log.txt|13,186|バイト単位で一致|
|rule_log.csv|3,381|時刻・ステージの順を保ち，各グループ内で全列の組と出現回数が一致|
|runtime_log.csv|169|`ExecutionTimeInNanoSec` のみ除外して一致．`NoOfExecutedRules` の合計は3,360|

距離ログは所属者の列挙順に依存する．別環境で相違した場合は[計画書](plan.md)の第3.1節に従って調査する．

## 新規例の検証

各例の `logs/spatial/<パッケージ名>/result.txt` は実行時に生成する．ログとビルド生成物は履歴に含めない．

|例|確認結果|
|---|---|
|movement|右回転・前進・左回転・後退後は(7, 4)で北向き．境界比較はOffで失敗して(9, 5)，Onで成功して(1, 5)|
|grid|両教室の25個の中心が一致．定位置のxは毎回2.25，累積では2.25，2.50，2.75．2回目で列3に入り，中心移動後は(3, 2)|
|neighbors|4近傍と8近傍は中央で4件と8件，左下でOffは2件と3件，Onは4件と8件．2×2のOnでは2件と3件|
|attributes|座席1だけを予約し，他の24席が空きのままであることを確認|
|occupancy|5ステージを2ステップ実行．移動直後は配置が(1, 2, 0)，一覧が(2, 1, 0)．再準備で一覧も(1, 2, 0)となり，旧時点の取得は想定どおり例外になった|

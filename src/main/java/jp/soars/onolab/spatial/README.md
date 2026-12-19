# スポット内空間モジュール

連続座標で移動する人を，格子上の座席とどう結び付けるかを6つの例で紹介します．格子はスポットごとに選択できます．最初の2例は格子を使いません．どの例も単独で実行できます．

|順番|サンプル|観察すること|
|---|---|---|
|1|[basic](basic/)|20人の所属スポット，連続座標，距離の変化|
|2|[movement](movement/)|方位と移動，境界を越える前進の成否|
|3|[grid](grid/)|座席へ毎回戻る場合と，現在位置から進み続ける場合の違い|
|4|[neighbors](neighbors/)|格子の隅の近傍数とトーラス境界の関係|
|5|[attributes](attributes/)|セルごとに独立した座席の予約状態|
|6|[occupancy](occupancy/)|実際の配置と，準備した時点の所属者一覧の違い|

従来の起動クラス `jp.soars.onolab.spatial.TMain` は `jp.soars.onolab.spatial.basic.TMain` に移動しました．既存例のログ出力先は従来どおり `logs/spatial/` です．

## 実行準備

Java 11向けにコンパイルします．[pom.xml](../../../../../../../pom.xml) で指定するSOARS Core 2.5.3，セル空間モジュール1.1.2，スポット内空間モジュール1.2.0が必要です．このページの格子セルはスポット内空間モジュールの機能です．別のセル空間モジュールの例は [cell](../cell/) にあります．

SOARS Core 2.5.3を利用できる環境で，スポット内空間モジュールの正式版1.2.0をソースからローカルに導入するには，両リポジトリを同じ親ディレクトリに置き，`soars2-samples` 直下で次を実行します．GitHub Packagesから依存関係を取得する場合は，Mavenの設定でリポジトリID `github` の認証情報を設定してください．

```sh
mvn -f ../soars2-onolab-modules/pom.xml -pl onolab-spatial-spot-module -am clean install
mvn clean verify
```

各READMEの起動コマンドは `soars2-samples` 直下で実行します．同じ例を再実行するとその例のログを上書きします．必要なログは事前に保存してください．

## コードの読み方

`basic` と `occupancy` ではルールをステージで実行します．中間の4例は初期化後にAPIを直接呼び出し，操作と結果の対応を追えるようにしています．新しい5例はシード0で動作し，期待値を実行中に検証します．結果は画面と各例の `result.txt` に出力します．

# 座席の予約状態をセルごとに持つ

[サンプル一覧と準備手順](../README.md) ｜ [起動クラス](TMain.java)

NetLogoの `patches-own` に相当する属性を [TSeat](TSeat.java) にまとめます．5列×5行の左下から行ごとに座席番号を付け，`TGridCellAttributes<TSeat>` の初期化関数でセルごとに別の座席を生成します．`registerAttributes` で教室に登録し，`getAttributes` で取り出します．

座席1を予約しても，座席2を含む残り24席は空きのままです．予約は逐次更新します．この状態は実際の在席人数とは独立しています．人数の集計は [occupancy](../occupancy/) を参照してください．

```text
予約前 座席1=空き，座席2=空き
予約後 座席1=予約済み，座席2=空き
```

## 実行方法

`soars2-samples` 直下で実行します．出力先は `logs/spatial/attributes/result.txt` です．

```sh
mvn -q compile exec:java -Dexec.mainClass=jp.soars.onolab.spatial.attributes.TMain
```

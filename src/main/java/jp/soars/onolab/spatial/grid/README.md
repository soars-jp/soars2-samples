# 座席を起点にする移動と累積移動

[サンプル一覧と準備手順](../README.md) ｜ [起動クラス](TMain.java)

5列×5行の教室を2つ作ります．`createWithGrid` は左下セル中心(0, 0)を指定し，別の教室は各軸の外縁を−0.5～4.5に設定して `initializeGrid(1.0)` で分割します．`hasGrid()` で設定の有無を確認できます．設定後は外縁が固定されます．

`moveToRandomCell` で別の教室へ移り，`moveToCell` で元の教室の指定席に移ります．同じ列・行でも，セルは所属する格子から取得します．NetLogoのpatchに相当するセルはスポット内の領域です．

## 前進直後の比較

座席(2, 2)から東へ0.25ずつ進みます．定位置の例だけ，毎回の前進の直前に `moveInCurrentSpotToCell` で指定席に戻ります．

|回数|定位置のx|累積のx|累積のセル（列，行）|
|---|---|---|---|
|1|2.25|2.25|(2, 2)|
|2|2.25|2.50|(3, 2)|
|3|2.25|2.75|(3, 2)|

`getCellAt` は内部境界を右側・上側に含めます．xが2.50で列3となり，3回目の測定後に `moveToCurrentCellCenter` を呼ぶと(3, 2)に移ります．

## 実行方法

`soars2-samples` 直下で実行します．出力先は `logs/spatial/grid/result.txt` です．

```sh
mvn -q compile exec:java -Dexec.mainClass=jp.soars.onolab.spatial.grid.TMain
```

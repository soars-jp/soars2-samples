# 格子の隅で近傍を調べる

[サンプル一覧と準備手順](../README.md) ｜ [起動クラス](TMain.java)

`getNeighbors4` は上下左右，`getNeighbors` は斜めも含む近傍を返します．NetLogoの `neighbors4` と `neighbors` に対応し，ここでは北から時計回りに表示します．

|格子と基準セル|トーラス|4近傍|8近傍|
|---|---|---|---|
|5×5の中央|Off／On|4|8|
|5×5の左下|Off|2|3|
|5×5の左下|On|4|8|
|2×2の左下|On|2|3|

左下から `getRelativeCell(corner, -1, 0)` で西隣を探すと，5×5ではOffなら空，Onなら(4, 0)です．一方，`getCellAt(-1, 0)` はOnでも範囲外の座標を拒否します．小さい格子で近傍数が減る理由は，同じセルと基準セル自身を除くためです．

## 実行方法

`soars2-samples` 直下で実行します．出力先は `logs/spatial/neighbors/result.txt` です．

```sh
mvn -q compile exec:java -Dexec.mainClass=jp.soars.onolab.spatial.neighbors.TMain
```

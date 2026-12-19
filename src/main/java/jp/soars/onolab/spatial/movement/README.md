# 方位と境界処理

[サンプル一覧と準備手順](../README.md) ｜ [起動クラス](TMain.java)

格子なしの教室で，北を0度，東を90度とするNetLogoと同じ方位系を使います．`setHeading` で北を向き，右回転，前進，左回転，後退の順に操作します．

|操作|座標|方位|
|---|---|---|
|初期配置|(5, 5)|0度|
|`turnRight` 90度|(5, 5)|90度|
|`moveForwardInCurrentSpot` 2|(7, 5)|90度|
|`turnLeft` 90度|(7, 5)|0度|
|`moveBackwardInCurrentSpot` 1|(7, 4)|0度|

両軸0～10の空間で(9, 5)から東へ2進みます．`setToroidal(false)` では移動が失敗して(9, 5)に留まり，Onでは(1, 5)に折り返します．NetLogoの `forward` は途中まで進める場合がありますが，このAPIは最終座標で一度に判定します．

## 実行方法

`soars2-samples` 直下で実行します．出力先は `logs/spatial/movement/result.txt` です．

```sh
mvn -q compile exec:java -Dexec.mainClass=jp.soars.onolab.spatial.movement.TMain
```

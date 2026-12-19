# 移動と所属者一覧の更新を分ける

[サンプル一覧と準備手順](../README.md) ｜ [起動クラス](TMain.java)

教室の3セルを左からA，B，Cとします．AにAgent1とAgent2，BにAgent3を置き，次のステップでAgent2がBへ移ります．Cは空のままです．NetLogoの `turtles-here` に相当する一覧は，ここではスポット側で明示的に準備します．

## 5ステージの順序

1. `AgentMoving` でステップ1だけAgent2を移動させます．
2. `PreviousOccupancyCheck` で準備前の配置を確認します．ステップ1では旧時点のAを `getAgentsInCell(cellA, 0, 0)` で指定します．移動後の現在セルはBです．
3. `PrepareCellOccupancy` で `prepareCellOccupancy(step, 0)` を実行します．
4. `CheckCellOccupancy` で [TStageRule](TStageRule.java) の正常終了と `isCellOccupancyPrepared` の両方を逐次確認します．
5. `ObserveCellOccupancy` で `getAgentsInCurrentCell` と `getNumberOfAgentsInCurrentCell` をスポット側の一覧と人数に照らします．自分を含むID昇順で，全セルの合計は3人です．

## 出力の読み方

```text
0 準備前 配置=[2, 1, 0] 一覧=未準備
0 準備後 配置=[2, 1, 0] 一覧=[2, 1, 0]
1 再準備前 配置=[1, 2, 0] 一覧=[2, 1, 0]
1 準備後 配置=[1, 2, 0] 一覧=[1, 2, 0]
旧時点(0, 0)の再取得を拒否
```

移動直後は配置だけが変わります．一覧の構成は準備時点で固定されますが，各エージェントの状態は共有されます．再準備成功後に旧時点を問い合わせると `IllegalStateException` が発生します．この例はその例外を確認して正常終了します．

## 実行方法

`soars2-samples` 直下で実行します．出力先は `logs/spatial/occupancy/result.txt` です．

```sh
mvn -q compile exec:java -Dexec.mainClass=jp.soars.onolab.spatial.occupancy.TMain
```

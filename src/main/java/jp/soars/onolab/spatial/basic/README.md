# 連続座標とランダム移動

[サンプル一覧と準備手順](../README.md) ｜ [起動クラス](TMain.java)

格子を使わず，スポット間の移動と同じスポット内での移動を比較します．10スポットに20人を配置し，1時間ごとに20%の確率で全10スポットから移動先を選びます．現在と同じスポットが選ばれることもあります．残り80%では所属を維持します．どちらも移動後の座標はランダムです．各軸は−5～5で，トーラス境界を使います．

NetLogoのturtleの位置に相当する連続座標を，SOARSでは所属スポットの空間内で扱います．`moveTo` は所属も変更でき，`moveInCurrentSpot` は現在スポット内で座標を更新します．

## 実行方法

`soars2-samples` 直下で実行します．出力先は `logs/spatial/` です．

```sh
mvn -q compile exec:java -Dexec.mainClass=jp.soars.onolab.spatial.basic.TMain
```

## 期待結果

シード0で7日間，168ステップを実行します．最終表示時刻は `6/23:00:00` です．

|出力|確認する内容|
|---|---|
|`spot_log.csv`|各時刻の20人の所属と座標|
|`distance_log.txt`|各スポットの座標一覧と同じスポット内の個体間距離|
|`rule_log.csv`|移動ルールの登録と実行|
|`runtime_log.csv`|`NoOfExecutedRules` の合計が3,360回|

## シミュレーション定数の定義

エージェントタイプとしてエージェント，
スポットタイプとしてスポット，
ステージとしてエージェント移動ステージ，
役割名としてエージェント役割を定義する．


[EAgentType.java](EAgentType.java)

[ESpotType.java](ESpotType.java)

[EStage.java](EStage.java)

[ERoleName.java](ERoleName.java)

## ルールの定義

### TRuleOfAgentRandomMoving:エージェントランダム移動ルール

エージェントランダム移動ルールはコンストラクタで受け取ったスポットタイプ間もしくはスポット内座標をランダムに移動する．
TRuleOf2DCoordinateAgentはスポット間/スポット内座標の移動をサポートするTAgentRuleの継承クラスである．

TRuleOf2DCoordinateAgentの基本的なメソッドとして以下のものが実装されている．
- moveTo(spot)
  - 指定したスポットに移動する．スポット内座標はNaNで初期化される．
- moveTo(spot, random)
  - 指定したスポットのランダムな座標に移動する．
- moveTo(spot, x, y)
  - 指定したスポットの指定した座標に移動する．
- moveInCurrentSpot(spotManager, random)
  - 現在いるスポットのランダムな座標に移動する．
- moveInCurrentSpot(x, y, spotManager)
  - 現在いるスポットの指定した座標に移動する．
- moveRelativeInCurrentSpot(dx, dy, spotManager)
  - 現在いるスポットの現在座標から相対座標指定で移動する．

[TRuleOfAgentRandomMoving.java](TRuleOfAgentRandomMoving.java)

## 役割の定義

### TRoleOfAgent:エージェント役割

エージェント役割はエージェントランダム移動ルールを1つだけ持つ役割．
エージェントランダム移動ルールは時刻指定せず，ステージ実行ルールとして登録する．
ステージ実行ルールはステージに設定された実行タイミングで定期的に実行される．
ステージ実行ルールを登録するための定期実行ステージの設定はメインクラスで行う．

[TRoleOfAgent.java](TRoleOfAgent.java)

## メインクラスの定義

メインクラスでは，スポットに対してTRoleOf2DCoordinateSpot役割，エージェントに対してTRoleOf2DCoordinateAgent役割を生成して持たせておく必要がある．これらの役割は座標情報を保存するための役割である．また，TRoleOf2DCoordinateAgent役割を生成した時点でスポット内座標はNaNで初期化されるため，明示的に初期化する必要がある．

[TMain.java](TMain.java)

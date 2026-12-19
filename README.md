# SOARS toolkit ver.2 samples <!-- omit in toc -->

SOARS toolkit ver.2のサンプルプログラム

- SOARSチュートリアル
  - [SOARSの基本概念](src/main/java/jp/soars/tutorials/sample00/)
  - [sample01:最も簡単なプログラム](src/main/java/jp/soars/tutorials/sample01/)
  - [sample02:臨時実行ルールによる相対時刻指定](src/main/java/jp/soars/tutorials/sample02/)
  - [sample03:確率的なルールの定義](src/main/java/jp/soars/tutorials/sample03/)
  - [sample04:曜日概念の導入](src/main/java/jp/soars/tutorials/sample04/)
  - [sample05-1:役割のアクティブ制御](src/main/java/jp/soars/tutorials/sample05_1/)
  - [sample05-2:ルールの汎化](src/main/java/jp/soars/tutorials/sample05_2/)
  - [sample06:子役割による役割のアクティブ制御](src/main/java/jp/soars/tutorials/sample06/)
  - [sample07:ステージ実行ルールによるルールの定期実行](src/main/java/jp/soars/tutorials/sample07/)
  - [sample08:レイヤ機能の利用](src/main/java/jp/soars/tutorials/sample08/)
  - [sample09:グローバル共有変数集合の利用](src/main/java/jp/soars/tutorials/sample09/)
  - [sample10:ステージのロールバック](src/main/java/jp/soars/tutorials/sample10/)
  - [sample11:ステージのアクティブ制御](src/main/java/jp/soars/tutorials/sample11/)
  - [sample12:モジュール合成](src/main/java/jp/soars/tutorials/sample12/)
  - [sample13:ルールの上書きと追加](src/main/java/jp/soars/tutorials/sample13/)
  - [sample14:ルールの並列実行](src/main/java/jp/soars/tutorials/sample14/)
  - [sample15:大規模実験のための最適化設定](src/main/java/jp/soars/tutorials/sample15/)
  - [sample16:オブジェクトの動的追加・削除](src/main/java/jp/soars/tutorials/sample16/)
- 小野研モジュール
  - [セル空間モジュール](src/main/java/jp/soars/onolab/cell)
  - [スポット内空間モジュール（連続座標，方位，格子セルの6例）](src/main/java/jp/soars/onolab/spatial/)
- セルオートマトン
  - [ライフゲーム](src/main/java/jp/soars/ca/gol/)
- 強化学習
  - [迷路問題](src/main/java/jp/soars/q_learning/maze)

<!-- - NetLogo
  - [シロアリ](src/main/java/jp/soars/netlogo/termites) -->

## SOARS2 APIs (JavaDoc) <!-- omit in toc -->
- http://www.ic.dis.titech.ac.jp/soars/soars2-apidocs_2_4_0/index.html

## ver.1からの変更点

- [ver.1からの変更点](#ver1からの変更点)
  - [並列化機能](#並列化機能)
  - [ステージ実行ルール](#ステージ実行ルール)
  - [ステージのロールバック](#ステージのロールバック)
  - [ステージのアクティブ制御](#ステージのアクティブ制御)
  - [モジュール合成機能](#モジュール合成機能)
    - [ステージ名, オブジェクトタイプ, 役割名の定数化(Enum)](#ステージ名-オブジェクトタイプ-役割名の定数化enum)
    - [ステージマージ機能](#ステージマージ機能)
  - [アクティブ役割の仕様変更](#アクティブ役割の仕様変更)
  - [TModelの廃止とBuilderパターンの導入](#tmodelの廃止とbuilderパターンの導入)
  - [時間に秒を追加](#時間に秒を追加)
  - [レイヤ機能](#レイヤ機能)
  - [ランタイムログの導入](#ランタイムログの導入)
  - [ルールログのデバッグ情報出力の仕様変更](#ルールログのデバッグ情報出力の仕様変更)
  - [ルールが自動的にシャッフルされるように仕様変更](#ルールが自動的にシャッフルされるように仕様変更)
- [ver.1から移行する場合の注意点](#ver1から移行する場合の注意点)
- [TSOARSBuilderの使い方](#tsoarsbuilderの使い方)
- [最適化のための設定項目](#最適化のための設定項目)
  - [TRoleの設定項目](#troleの設定項目)
  - [TAgentManager, TSpotManagerの設定項目](#tagentmanager-tspotmanagerの設定項目)
  - [TSOARSBuilderの設定項目](#tsoarsbuilderの設定項目)


### 並列化機能

ルールの並列実行のサポート．
ステージごとにルールを並列実行するか逐次実行するかを指定することで，並列化を簡単に実装できる機能を導入した．

### ステージ実行ルール

定時実行ルール，臨時実行ルールのほかにステージ実行ルールを導入する．
ステージ実行ルールは定期実行ステージに登録され，定期実行ステージの設定によって定期的に実行される．
例えば，1時間ごとにルールを実行する定期実行ステージを作成してルールを登録した場合，登録されているルールが1時間ごとに定期的に実行される．(当然役割がアクティブな場合のみ)

### ステージのロールバック

TRuleExecutor.rollbackStage(stage)メソッドでステージを巻き戻す機能を導入する．
制限として，巻き戻されるステージは全て定期実行ステージでなければならず，ステップを超えることはできない(時間stepを戻すことはできない)．
この機能を利用することで，スポットの定員などのルールの実行順序の依存関係が発生するモデルを実装することができる．
(スポットの定員はエージェントが動く順番に依存する(先にルールが実行されたエージェントがスポットに入れる)ためSOARSの基本理念に反する．)

### ステージのアクティブ制御

TRuleExecutor.activateStage(stage), TRuleExecutor.deactivateStage(stage)メソッドでステージのアクティブ制御ができる機能を導入する．
役割のアクティブ制御と違いステージそのものがスキップされ，臨時実行ルールは実行されずに破棄されるため使い方には注意が必要．

### モジュール合成機能

作成した役割，ルールをライブラリモジュールとして公開して他ユーザーが利用するためのモジュール合成機能を導入する．
モジュール合成のために導入された機能は以下の2つ．

#### ステージ名, オブジェクトタイプ, 役割名の定数化(Enum)

ステージ名, オブジェクトタイプ, 役割名をEnum型で定義するように変更．
Enum型は同じ名前を定義したとしても，定義場所が異なれば別物と判定されるため名前解決のために導入．

#### ステージマージ機能

ステージをマージする機能を追加．
あるステージ stage1 に stage2 をマージした場合，シミュレーション中で stage2 を指定しても全て stage1 として解釈され，実行設定なども stage1 の設定で実行される．

### アクティブ役割の仕様変更

- オブジェクトがアクティブ役割を複数持てるように仕様変更．
- この変更に伴って，[ver.1から移行する場合の注意点](#ver1から移行する場合の注意点)があるためそちらを参照．

### TModelの廃止とBuilderパターンの導入

- TModelを廃止し，シミュレーションに必要なインスタンスを作成するためのビルダーパターンを導入する．
- 実際のTSOARSBuilderの使い方については[TSOARSBuilderの使い方](#tsoarsbuilderの使い方), [SOARSサンプルプログラム](https://github.com/soars-jp/soars2-samples)を参照．

### 時間に秒を追加

- TTimeの最小単位を分から秒に変更．
- この変更に伴って，[ver.1から移行する場合の注意点](#ver1から移行する場合の注意点)があるためそちらを参照．

### レイヤ機能

- スポットをレイヤごとに作成して管理することができる機能．
- 例えば，Real, SNSというレイヤを作成してそれぞれのレイヤ上にスポットを作成する．エージェントはレイヤごとに現在スポットをもち，スポットの移動は同じレイヤ上のみで行われる．

### ランタイムログの導入

- 時刻・ステージごとの実行時間と実行ルール数のログをcsvファイルに出力する．
- TSOARSBuilder.setRuntimeLoggingEnabled(String runtimeLogCsvFilePath)メソッドによって出力の設定ができる．
- csvファイルのカラム名はERuntimeLogKeyで定義される．

### ルールログのデバッグ情報出力の仕様変更
- ルールログのデバッグ情報出力はver1ではdebugInfoメソッドをオーバーライドすることで実装していたが，ver2ではappendToDebugInfo(String, boolean)を呼ぶだすように変更された．
- ルールはデバッグ情報文字列を持っており，appendToDebugInfo(String, boolean)はそこに文字列を追記するメソッドである．第2引数は，実際に追記するか否かを指定する．
- デバッグ情報文字列は，ルールログに吐き出されるたびにクリアされるため，ユーザーの文字的なクリアは不要．
- また，builder.setRuleDebugModeでデバッグモードを選択でき，ONで強制出力，OFFで強制非出力，LOCALでローカル設定に従う．

### ルールが自動的にシャッフルされるように仕様変更
- SOARS ver.2では，デフォルトでルールが実行前にシャッフルされるように変更された．
- 実行性能を求める場合，builder.setRulesNotShuffledBeforeExecuted(stage)でステージごとに実行前のルールシャッフルをオフにすることができる．

## ver.1から移行する場合の注意点

- 時刻に秒が追加されたことに伴う注意点
  - TRule.setTimeAndStageの引数に秒が追加．定時実行ルールはsetTimeAndStage(hour, minute, second, stage)，臨時実行ルールはsetTimeAndStage(day, hour, minute, second, stage)に変更されている．特に，ver.1で臨時実行ルールはsetTimeAndStage(day, hour, minute, stage)で設定するが，この入力はver.2では定時実行ルールになるので注意が必要．
- アクティブ役割の仕様変更に伴う注意点
  - ver.1まではアクティブ役割はオブジェクトに対して1つのみで，複数役割のアクティブ化は子役割で定義する仕様だったが，ver2からはオブジェクトが複数の役割をアクティブ化することができる．これに伴って，ver.1ではある役割をアクティブ化すると今までアクティブだった役割が自動的にディアクティブ化されていたが，ver.2からはユーザーが明示的にディアクティブしなければならない．また，子役割の機能は役割のマージではなく，アクティブフラグの一括管理的立ち位置になっている．


## TSOARSBuilderの使い方

TSOARSBuilderは，設定を入力してbuildメソッドを実行することで，以下のシミュレーション用インスタンスを作成する．

- ルール実行器(TRuleExecutor)
- エージェント管理(TAgentManager)
- スポット管理(TSpotManager)
- マスター乱数発生器(ICRandom)
- グローバル共有変数集合(Map<String, Object>)


基本的な使い方の流れは以下の通り．

- TSOARSBuilderのインスタンスを作成．
- setterメソッドを利用してシミュレーションの設定を入力．
- TSOARSBuilder.build()メソッドを実行して，シミュレーション用インスタンスを作成．
- getterメソッドで作成したインスタンスを取得．
- シミュレーションの実行．
- シミュレーションの実行後に，ルール実行器(TRuleExecutor)のshutdown()メソッドを必ず実行する．

TSOARSBuilderのコンストラクタ

- TSOARSBuilder(int tick, List<Enum<?>> stages, Set<Enum<?>> agentTypes, Set<Enum<?>> spotTypes, Set<Enum<?>> layers, Enum<?> defaultLayer):
- TSOARSBuilder(int tick, List<Enum<?>> stages, Set<Enum<?>> agentTypes, Set<Enum<?>> spotTypes):
  - tick: シミュレーションの時間間隔．単位は秒．例えば，tick=60に設定すると1ステップが60秒(1分)間隔のシミュレーションに設定される．
  - stages: シミュレーションで使用するステージリスト．
  - agentTypes: シミュレーションで使用するエージェントタイプ集合．
  - spotTypes: シミュレーションで使用するスポットタイプ集合．
  - layers: シミュレーションで使用するレイヤ集合．入力しない場合は，コアライブラリで定義されるデフォルトレイヤのみ．
  - defaultLayer: layersでデフォルトレイヤとして設定するレイヤ．入力しない場合は，コアライブラリで定義されるデフォルトレイヤ．

インスタンスの作成と取得用メソッド

- build():
  - シミュレーション用の各種インスタンスを作成．
- getRuleExecutor():
  - ルール実行器を取得．
- getAgentManager():
  - エージェント管理を取得．
- getSpotManager():
  - スポット管理を取得．
- getRandom():
  - マスター乱数発生器を取得．
- getGlobalSharedVariableSet():
  - グローバル共有変数集合を取得．



基本的な設定項目

- setRandomSeed(long seed):
  - マスター乱数発生器のシード値を指定する．
- setParallelizationStages(int noOfThreads, Enum<?>... stages):
  - [並列化機能](#並列化機能)の導入に基づく設定項目．
  - 引数で指定したステージに登録されているルールを並列に実行する．並列数は第1引数で指定する．
- mergeStages(Enum<?>... stages):
  - [ステージマージ機能](#ステージマージ機能)の導入に基づく設定項目．
  - 第1引数のステージと第2引数以降のステージを同一視し，ルールの登録や実行などで第2引数以降で入力したステージを指定しても第1引数で入力したステージ上で実行される．
  - 並列化や定期実行ステージの設定などは，第1引数で入力したステージの設定に統一される．
- setPeriodicallyExecutedStage(Enum<?> stage, String startTime, String interval):
  - [ステージ実行ルール](#ステージ実行ルール)の導入に基づく設定項目．
  - 引数で指定したステージを定期実行ステージとして登録する．第2,第3引数は定期実行の開始時刻と時間間隔を指定する．
- setRuleLoggingEnabled(String ruleLogCsvFilePath):
- setRuntimeLoggingEnabled(String runtimeLogCsvFilePath):
  - [ランタイムログの導入](#ランタイムログの導入)に基づく設定項目．
  - ルールログ, ランタイムログを出力するように設定する．
- setFlagOfCreatingRandomForEachAgent(boolean flagOfCreatingRandomForEachAgent):
- setFlagOfCreatingRandomForEachSpot(boolean flagOfCreatingRandomForEachSpot):
  - 各エージェント, スポットに個別に乱数発生器を持たせるかを指定する．
  - 並列化機能を利用する場合に，乱数発生器のインスタンスが1つしかないと待機が発生するため個別に生成する必要がある．
  - デフォルトでtrueになっているため，個別生成したくない場合に利用する．
- setWarningFlag(boolean flag):
  - 警告メッセージを表示するかを設定する．
  - 警告メッセージを抑制したい場合に使用する．
- setRuleDebugMode(ERuleDebugMode debugMode):
  - ルールログへのデバッグ情報の吐き出し設定をする．
  - ONで強制出力，OFFで強制非出力，LOCALでローカル設定に従う．

## 最適化のための設定項目

以下では，必須設定項目ではないが設定した場合にSOARSシミュレーションの高速化・省メモリ化に繋がる設定項目について解説する．
基本的には，SOARS toolkit ライブラリ内で使用している List や Map の初期サイズを指定するものが多く，
これを適切に設定することで容量拡大に伴うメモリの余分な確保や，参照コピーの発生を最小限に抑えることができる．

### TRoleの設定項目

TRoleのコンストラクタ引数．

- noOfRules: 役割が持つルール数．(10)
- noOfChildRoles: 役割が持つ子役割数．(5)

これらは，それぞれのマップの初期化サイズを指定するパラメータである(括弧内はデフォルト値)．
このとき，実際にはマップの負荷係数を考慮したサイズが設定される．
例えば，役割が持つルール数として10を指定した場合，javaのマップの負荷係数0.75を考慮して実際には14でマップサイズが初期化される．

### TAgentManager, TSpotManagerの設定項目

TAgentManager, TSpotManagerでエージェント，スポットを作成するときにエージェント，スポットが持つ役割数を指定することができる．
また，スポットを作成する場合はさらに，スポットに滞在するエージェント数の最大値の予測値を設定することができる．

### TSOARSBuilderの設定項目

TSOARSBuilderのメソッド．

- setRulesNotShuffledBeforeExecuted(Enum<?> stage)
  - 引数で指定したステージを実行する前に，ルールをシャッフルしないように設定する．
- setExpectedNoOfRulesPerStage(Enum<?> stage, int expectedNoOfRules):
  - ある時刻のステージ(stage)に登録されるルールの配列の初期サイズを指定する．
  - ルールの配列は，その時刻・ステージにルールが登録されるときに初めて作成される．
  - ある時刻・ステージに登録されるルール数の最大値の予測値を指定するのがよい．
- setExpectedSizeOfTemporaryRulesMap(int expectedSizeOfTemporaryRulesMap):
  - 臨時実行ルールの配列を保持するマップの初期サイズを指定する．
  - 臨時実行ルールが発行される時刻・ステージ数の予測値を指定するのがよい．
- setExpectedNoOfDeletedObjects(int expectedNoOfDeletedObjects):
  - 削除されるオブジェクトを一時的に保持するリストの初期サイズを指定する．
  - ある時刻・ステージのルールの実行で削除されるオブジェクト数の最大値の予測値を指定するのがよい．
- setExpectedNoOfAgents(Enum<?> agentType, int expectedMaxNoOfAgents):
  - エージェントタイプごとにエージェントを保持するリストの初期サイズを指定する．
  - エージェントタイプごとのシミュレーションで作成されるエージェント数の最大値の予測値を指定するのがよい．
- setExpectedNoOfSpots(Enum<?> layer, Enum<?> spotType, int expectedMaxNoOfSpots):
- setExpectedNoOfSpots(Enum<?> spotType, int expectedMaxNoOfSpots):
  - レイヤとスポットタイプごとにスポットを保持するリストの初期サイズを指定する．
  - レイヤを入力しない場合は，デフォルトレイヤが指定される．
  - レイヤとスポットタイプごとのシミュレーションで作成されるスポット数の最大値の予測値を指定するのがよい．

## 更新履歴

|日付|更新内容|詳細|
|---|---|---|
|2026-12-19|スポット内空間の既存例をbasicへ移行し，方位と格子セルの5例を追加|[更新記録](update_history/2026-12-19_spatial-samples/)|

package jp.soars.onolab.spatial.basic;

import java.util.List;
import java.util.Map;
import jp.soars.core.TAgentManager;
import jp.soars.core.TRole;
import jp.soars.core.TSpot;
import jp.soars.core.TSpotManager;
import jp.soars.core.TTime;
import jp.soars.modules.onolab.spatial.TRuleOf2DCoordinateAgent;
import jp.soars.utils.random.ICRandom;

/**
 * エージェントランダム移動ルール
 *
 * @author nagakane
 */
public final class TRuleOfAgentRandomMoving extends TRuleOf2DCoordinateAgent {

  /** 移動先の候補をスポットマネージャから取得する際のスポット種別． */
  private final Enum<?> fSpotType;

  /** 移動先を全候補から抽選する確率．現在のスポットも候補に含む． */
  private static final double MOVING_PROBABILITY = 0.2;

  /**
   * 指定種別のスポット間と現在スポット内をランダムに移動するルールを作成する．
   *
   * @param name ルール名
   * @param owner このルールを持つ役割
   * @param spotType 移動先の候補とするスポット種別
   */
  public TRuleOfAgentRandomMoving(String name, TRole owner, Enum<?> spotType) {
    super(name, owner);
    fSpotType = spotType;
  }

  /**
   * 移動先を抽選するか現在の所属を維持するかを決め，移動後の座標を抽選する．
   *
   * @param currentTime 現在時刻（このルールでは使用しない）
   * @param currentStage 現在ステージ（このルールでは使用しない）
   * @param spotManager 移動先の候補とデフォルトレイヤーを取得するスポットマネージャ
   * @param agentManager エージェント管理（このルールでは使用しない）
   * @param globalSharedVariables グローバル共有変数集合（このルールでは使用しない）
   */
  @Override
  public final void doIt(
      TTime currentTime,
      Enum<?> currentStage,
      TSpotManager spotManager,
      TAgentManager agentManager,
      Map<String, Object> globalSharedVariables) {
    // 現在スポットとは別のスポットへ移動する場合．(通常のスポット間移動) スポット内座標はNaNに設定される．
    // ICRandom random = getRandom(); // 乱数発生器
    // List<TSpot> spots = spotManager.getSpots(fSpotType);
    // TSpot spot = spots.get(getRandom().nextInt(spots.size())); // 移動先スポットをランダムに選択
    // moveTo(spot); // 移動後にスポット内座標を初期化しない．スポット内座標はNaNに設定される．

    // 現在スポットとは別のスポットのランダムなスポット内座標に移動する場合．
    // ICRandom random = getRandom(); // 乱数発生器
    // List<TSpot> spots = spotManager.getSpots(fSpotType);
    // TSpot spot = spots.get(getRandom().nextInt(spots.size())); // 移動先スポットをランダムに選択
    // moveTo(spot, random); // 移動後にランダムなスポット内座標に設定する場合．

    // 現在スポットとは別のスポットの指定したスポット内座標に移動する場合．
    // ICRandom random = getRandom(); // 乱数発生器
    // List<TSpot> spots = spotManager.getSpots(fSpotType);
    // TSpot spot = spots.get(getRandom().nextInt(spots.size())); // 移動先スポットをランダムに選択
    // var space = get2DSpace(spot); // スポット内2次元座標系
    // double lowerBoundX = space.getLowerBoundX(); // X座標の下限
    // double upperBoundX = space.getUpperBoundX(); // X座標の上限
    // double lowerBoundY = space.getLowerBoundY(); // Y座標の下限
    // double upperBoundY = space.getUpperBoundY(); // Y座標の上限
    // // 中心座標を計算
    // double x = lowerBoundX + (upperBoundX - lowerBoundX) / 2.0;
    // double y = lowerBoundY + (upperBoundY - lowerBoundY) / 2.0;
    // moveTo(spot, x, y); // 移動後に指定したスポット内座標に設定する場合．

    // 現在スポットのランダムなスポット内座標に移動する場合．
    // moveInCurrentSpot(spotManager, getRandom()); // スポット内座標のランダム移動

    // 現在スポットの指定したスポット内座標に移動する場合．
    // var space = get2DSpaceOfCurrentSpot(spotManager); // 現在スポット内2次元座標系
    // double lowerBoundX = space.getLowerBoundX(); // X座標の下限
    // double upperBoundX = space.getUpperBoundX(); // X座標の上限
    // double lowerBoundY = space.getLowerBoundY(); // Y座標の下限
    // double upperBoundY = space.getUpperBoundY(); // Y座標の上限
    // // 中心座標を計算
    // double x = lowerBoundX + (upperBoundX - lowerBoundX) / 2.0;
    // double y = lowerBoundY + (upperBoundY - lowerBoundY) / 2.0;
    // moveInCurrentSpot(x, y, spotManager); // 移動

    // 現在スポットのスポット内座標に相対座標指定で移動する場合．
    // var space = get2DSpaceOfCurrentSpot(spotManager); // 現在スポット内2次元座標系
    // double lowerBoundX = space.getLowerBoundX(); // X座標の下限
    // double upperBoundX = space.getUpperBoundX(); // X座標の上限
    // double lowerBoundY = space.getLowerBoundY(); // Y座標の下限
    // double upperBoundY = space.getUpperBoundY(); // Y座標の上限
    // // 移動量 (dx, dy) を計算
    // double dx = (upperBoundX - lowerBoundX) / 3.0;
    // double dy = (upperBoundY - lowerBoundY) / 3.0;
    // moveRelativeInCurrentSpot(dx, dy, spotManager); // 移動量を指定して移動

    ICRandom random = getRandom(); // このルールで移動先と座標を抽選するための乱数源．
    if (random.nextDouble() < MOVING_PROBABILITY) { // 20%の確率で所属先を選び直す．
      List<TSpot> spots = spotManager.getSpots(fSpotType); // 現在のスポットも候補に含む．
      TSpot spot = spots.get(getRandom().nextInt(spots.size())); // 候補から一様に抽選する．
      moveTo(spot, random); // 所属先が同じでも座標を選び直す．
    } else { // 残り80%は所属先を維持する．
      moveInCurrentSpot(spotManager, random); // 移動
    }
  }
}

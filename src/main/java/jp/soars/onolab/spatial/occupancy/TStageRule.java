package jp.soars.onolab.spatial.occupancy;

import java.util.Map;
import java.util.function.LongConsumer;
import jp.soars.core.TAgentManager;
import jp.soars.core.TRole;
import jp.soars.core.TRule;
import jp.soars.core.TSpotManager;
import jp.soars.core.TTime;

/** ステージごとに処理を実行し，正常終了したステップだけを記録する． */
final class TStageRule extends TRule {
  /** ルールの実行時に現在のステップ番号を渡して呼び出す処理． */
  private final LongConsumer fAction;

  /** 処理が最後に正常終了したステップ番号．初回の正常終了までは {@code -1}． */
  private long fCompletedStep = -1;

  /**
   * 指定した役割にステージ実行ルールを登録する．
   *
   * @param owner 生徒または教室の座標役割
   * @param stage 実行ステージ（このルールでは使用しない）
   * @param action 現在のステップ番号を引数に取る処理
   */
  TStageRule(TRole owner, Enum<?> stage, LongConsumer action) {
    super(stage.name(), owner);
    fAction = action;
    setStage(stage);
  }

  /**
   * ステージの処理が正常に戻った場合に限り，完了ステップを更新する．
   *
   * @param time 登録した処理に渡すステップ番号を取得するシミュレーション時刻
   * @param stage 実行ステージ（このルールでは使用しない）
   * @param spotManager スポット管理（このルールでは使用しない）
   * @param agentManager エージェント管理（このルールでは使用しない）
   * @param globals 共有変数（このルールでは使用しない）
   */
  @Override
  public void doIt(
      TTime time,
      Enum<?> stage,
      TSpotManager spotManager,
      TAgentManager agentManager,
      Map<String, Object> globals) {
    long step = time.getStep(); // 処理と完了記録に同じステップ番号を使う．
    fAction.accept(step);
    fCompletedStep = step; // 処理が例外で中断した場合は完了扱いにしない．
  }

  /**
   * 指定したステップの処理が完了したか確認する．
   *
   * @param step 完了を確認する0以上のステップ番号
   * @return 最後に正常終了したステップが指定値と一致すれば {@code true}，それ以外は {@code false}
   */
  boolean completed(long step) {
    return fCompletedStep == step;
  }
}

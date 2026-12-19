package jp.soars.onolab.spatial.attributes;

/** 在席人数とは独立した予約状態を持つ座席． */
final class TSeat {
  /** 左下を1とし，各行を左から右に数えた座席番号． */
  private final int fNumber;

  /** 予約済みなら {@code true}．初期値は {@code false} で，在席の有無とは独立する． */
  private boolean fReserved;

  /**
   * 空いている座席を作る．
   *
   * @param number 1から始まる座席番号
   */
  TSeat(int number) {
    fNumber = number;
  }

  /** この座席を予約する． */
  void reserve() {
    fReserved = true;
  }

  /**
   * 予約状態を調べる．
   *
   * @return 予約済みなら {@code true}，空きなら {@code false}
   */
  boolean isReserved() {
    return fReserved;
  }

  /**
   * 表示用の座席情報を返す．
   *
   * @return 座席番号に「予約済み」または「空き」を付けた表示用文字列
   */
  @Override
  public String toString() {
    return "座席" + fNumber + "=" + (fReserved ? "予約済み" : "空き");
  }
}

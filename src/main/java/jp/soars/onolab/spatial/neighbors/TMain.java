package jp.soars.onolab.spatial.neighbors;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import jp.soars.core.TSOARSBuilder;
import jp.soars.core.TSpot;
import jp.soars.core.TSpotManager;
import jp.soars.modules.onolab.spatial.TGridCell;
import jp.soars.modules.onolab.spatial.TGridSpace;
import jp.soars.modules.onolab.spatial.TRoleOf2DCoordinateSpot;

/** 中央と隅の近傍を周期境界の有無で比較する． */
public final class TMain {
  /** 起動専用のためインスタンス化しない． */
  private TMain() {}

  /** サンプルのレイヤー． */
  private enum ELayer {
    /** 教室を配置するレイヤー． */
    Main
  }

  /** エージェントの種別． */
  private enum EAgentType {
    /** 生徒． */
    Student
  }

  /** スポットの種別． */
  private enum ESpotType {
    /** 教室． */
    Room
  }

  /** 実行順に並べたステージ． */
  private enum EStage {
    /** 初期化時に操作を確認するためのステージ． */
    Setup
  }

  /**
   * 格子の中央と隅で，トーラス設定と格子の大きさが近傍に与える影響を調べる．
   * 検証結果を標準出力と {@code logs/spatial/neighbors/result.txt} に出力する．
   *
   * @param args 使用しない
   * @throws IOException 環境の構築またはログの出力に失敗した場合
   * @throws IllegalStateException 検証結果が期待値と異なる場合
   */
  public static void main(String[] args) throws IOException {
    Path directory = Files.createDirectories(Path.of("logs", "spatial", "neighbors"));
    List<String> log = new ArrayList<>(); // 基準セルごとに近傍の件数と列・行を記録する．
    TSOARSBuilder builder =
        new TSOARSBuilder(
            "0/00:00:00",
            "0/00:00:02",
            "00:00:01",
            List.of(EStage.values()),
            Set.of(EAgentType.Student),
            Set.of(ESpotType.Room),
            Set.of(ELayer.Main),
            ELayer.Main);
    builder.setRandomSeed(0L);

    builder.build();
    try {
      TSpotManager manager = builder.getSpotManager();
      ELayer layer = ELayer.Main;
      TSpot room = manager.createSpot(ESpotType.Room, "Room", layer);
      TRoleOf2DCoordinateSpot roomRole =
          TRoleOf2DCoordinateSpot.createWithGrid(room, 0, 0, 5, 5, 1.0, false);
      TGridSpace grid = roomRole.getGridSpace();

      TGridCell corner = grid.getCell(0, 0); // 西と南が外縁に接する左下のセル．
      for (boolean toroidal : new boolean[] {false, true}) { // 同じ格子で折り返しの効果を比較する．
        roomRole.get2DSpace().setToroidal(toroidal);
        log.add("5×5 トーラス=" + toroidal);
        inspect(log, grid, grid.getCell(2, 2), 4, 8);
        inspect(log, grid, corner, toroidal ? 4 : 2, toroidal ? 8 : 3); // 折り返さない隅では2件と3件．
        var west = grid.getRelativeCell(corner, -1, 0); // 西へ1列ずらし，境界を越える場合を調べる．
        check(toroidal ? west.orElseThrow() == grid.getCell(4, 0) : west.isEmpty(), "左下の西隣");
        log.add("西隣=" + west.map(TMain::position).orElse("なし"));
      }
      // 相対変位と違い，連続座標の直接検索は境界で折り返さない．
      try {
        grid.getCellAt(-1, 0);
        throw new IllegalStateException("範囲外の座標が受理された");
      } catch (IllegalArgumentException expected) {
        log.add("範囲外の直接検索を拒否");
      }
      TSpot small = manager.createSpot(ESpotType.Room, "Small", layer); // 複数方向が同じセルを指す例．
      TGridSpace tiny =
          TRoleOf2DCoordinateSpot.createWithGrid(small, 0, 0, 2, 2, 1, true).getGridSpace();
      log.add("2×2 トーラス=true");
      inspect(log, tiny, tiny.getCell(0, 0), 2, 3); // 東西と南北がそれぞれ同じセルに重なる．

    } finally {
      builder.getRuleExecutor().shutdown();
    }
    Files.write(directory.resolve("result.txt"), log);
    log.forEach(System.out::println);
  }

  /**
   * 期待値と異なる場合に実行を中止する．
   *
   * @param condition 実測値が期待どおりなら {@code true} となる検証結果
   * @param message 条件を満たさなかった場合に例外に含める説明
   * @throws IllegalStateException {@code condition} が {@code false} の場合
   */
  private static void check(boolean condition, String message) {
    if (!condition) {
      throw new IllegalStateException(message);
    }
  }

  /**
   * 基準セル自身と重複がないことを確認し，北から時計回りに列挙する．
   *
   * @param log 基準セルと各近傍の件数・位置を追記するリスト
   * @param grid 基準セルが属し，境界条件を決める格子
   * @param cell 基準セル
   * @param four 期待する4近傍の件数
   * @param eight 期待する8近傍の件数
   * @throws IllegalStateException 件数が異なるか，近傍に基準セル自身または重複が含まれる場合
   */
  private static void inspect(
      List<String> log, TGridSpace grid, TGridCell cell, int four, int eight) {
    log.add("基準=" + position(cell));
    for (int directions : new int[] {4, 8}) { // 4近傍は上下左右，8近傍は斜めも含む．
      List<TGridCell> cells = directions == 4 ? grid.getNeighbors4(cell) : grid.getNeighbors(cell);
      List<String> labels = new ArrayList<>(); // 取得順を保ったまま表示用の列・行に変換する．
      for (TGridCell neighbor : cells) {
        labels.add(position(neighbor));
      }
      String line = directions + "近傍 " + cells.size() + "件 " + labels;
      check(
          cells.size() == (directions == 4 ? four : eight)
              && !cells.contains(cell) // 折り返しても基準セル自身は除く．
              && Set.copyOf(cells).size() == cells.size(), // 集合に変換して件数が減れば重複がある．
          line);
      log.add(line);
    }
  }

  /**
   * セルを列と行で表す．
   *
   * @param cell 表示するセル
   * @return 0始まりの列番号と行番号を {@code (列, 行)} の形で表した文字列
   */
  private static String position(TGridCell cell) {
    return "(" + cell.getColumn() + ", " + cell.getRow() + ")";
  }
}

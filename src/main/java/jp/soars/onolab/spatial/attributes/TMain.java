package jp.soars.onolab.spatial.attributes;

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
import jp.soars.modules.onolab.spatial.TGridCellAttributes;
import jp.soars.modules.onolab.spatial.TGridSpace;
import jp.soars.modules.onolab.spatial.TRoleOf2DCoordinateSpot;

/** セルごとに異なる座席を登録し，隣席と独立に予約する． */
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
   * 座席1を予約し，ほかの全座席の予約状態が変わらないことを確認する．
   * 検証結果を標準出力と {@code logs/spatial/attributes/result.txt} に出力する．
   *
   * @param args 使用しない
   * @throws IOException 環境の構築またはログの出力に失敗した場合
   * @throws IllegalStateException 検証結果が期待値と異なる場合
   */
  public static void main(String[] args) throws IOException {
    Path directory = Files.createDirectories(Path.of("logs", "spatial", "attributes"));
    List<String> log = new ArrayList<>(); // 同じ2席の予約前後を比較する．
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

      TGridCellAttributes<TSeat> seats =
          new TGridCellAttributes<>(
              grid, // この格子の各セルに独立した座席を作る．
              cell -> new TSeat(1 + cell.getRow() * grid.getColumnCount() + cell.getColumn()));
      roomRole.registerAttributes(TSeat.class, seats); // 座席の型をキーにして教室に登録する．
      TGridCellAttributes<TSeat> registered = roomRole.getAttributes(TSeat.class);
      TSeat first = registered.get(grid.getCell(0, 0)); // 左下の座席だけを予約する．
      TSeat second = registered.get(grid.getCell(1, 0)); // 予約の影響を確認するための隣席．
      log.add("予約前 " + first + "，" + second);
      check(!first.isReserved() && !second.isReserved(), "初期状態");
      first.reserve();
      log.add("予約後 " + first + "，" + second);
      for (TGridCell cell : grid.getCells()) { // 隣席以外も含め，全25席を検証する．
        boolean selected = cell == grid.getCell(0, 0); // 左下のセルだけが予約済みのはず．
        check(registered.get(cell).isReserved() == selected, "予約は1席のみ"); // セル間で座席を共有すると失敗する．
      }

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
}

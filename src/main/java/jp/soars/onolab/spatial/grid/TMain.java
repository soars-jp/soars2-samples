package jp.soars.onolab.spatial.grid;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import jp.soars.core.TAgent;
import jp.soars.core.TSOARSBuilder;
import jp.soars.core.TSpot;
import jp.soars.core.TSpotManager;
import jp.soars.modules.onolab.spatial.TGridCell;
import jp.soars.modules.onolab.spatial.TGridSpace;
import jp.soars.modules.onolab.spatial.TRoleOf2DCoordinateAgent;
import jp.soars.modules.onolab.spatial.TRoleOf2DCoordinateSpot;

/** 格子の生成方法と移動の起点による違いを比較する． */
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
   * 2通りの格子生成と教室間の移動を試し，定位置からの移動と累積移動を比較する．
   * 検証結果を標準出力と {@code logs/spatial/grid/result.txt} に出力する．
   *
   * @param args 使用しない
   * @throws IOException 環境の構築またはログの出力に失敗した場合
   * @throws IllegalStateException 検証結果が期待値と異なる場合
   */
  public static void main(String[] args) throws IOException {
    Path directory = Files.createDirectories(Path.of("logs", "spatial", "grid"));
    List<String> log = new ArrayList<>(); // 各移動直後の座標と所属セルを記録する．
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
          TRoleOf2DCoordinateSpot.createWithGrid(room, 0, 0, 5, 5, 1.0, false); // 左下セルの中心は原点．
      TGridSpace grid = roomRole.getGridSpace();

      TSpot other = manager.createSpot(ESpotType.Room, "Other", layer);
      var otherRole = new TRoleOf2DCoordinateSpot(other, -0.5, 4.5, -0.5, 4.5, false); // 半セル外側が外縁．
      check(!otherRole.hasGrid(), "分割前");
      otherRole.initializeGrid(1.0);
      TGridSpace otherGrid = otherRole.getGridSpace(); // 既存の空間を分割して得た比較用の格子．
      check(
          otherRole.hasGrid() && otherGrid.getColumnCount() == 5 && otherGrid.getRowCount() == 5,
          "分割後");
      for (TGridCell cell : grid.getCells()) {
        TGridCell match = otherGrid.getCell(cell.getColumn(), cell.getRow()); // 別の教室の同じ列・行のセル．
        check(
            Math.abs(cell.getCenterX() - match.getCenterX()) <= EPSILON
                && Math.abs(cell.getCenterY() - match.getCenterY()) <= EPSILON,
            "中心の一致");
      }
      TGridCell seat = grid.getCell(2, 2); // 定位置への移動で毎回使う座席．
      check(grid.getCellAt(1.5, 2.1) == seat, "内部境界"); // 内部境界のx=1.5は右側の列2に入る．
      log.add("両教室とも5列×5行．(1.5, 2.1)はセル(2, 2)．");

      TAgent student = builder.getAgentManager().createAgent(EAgentType.Student, "Student");
      student.initializeCurrentSpot(room);
      TRoleOf2DCoordinateAgent role = new TRoleOf2DCoordinateAgent(student, manager);

      role.moveToRandomCell(other, builder.getRandom());
      check(student.getCurrentSpot(layer) == other, "抽選先の教室");
      TGridCell randomSeat = role.getCurrentCell(layer); // 移動先の格子から抽選された座席を取得する．
      observe(log, role, "抽選先 Other", randomSeat, randomSeat.getCenterX());
      role.moveToCell(room, seat);
      check(student.getCurrentSpot(layer) == room, "指定先の教室");
      observe(log, role, "指定先 Room", seat, 2.0);

      for (boolean fixed : new boolean[] {true, false}) { // 定位置からの移動と累積移動を同じ初期条件で比べる．
        String mode = fixed ? "定位置" : "累積";
        check(role.moveInCurrentSpotToCell(layer, seat), "初期配置");
        role.setHeading(layer, 90);
        observe(log, role, mode + " 初期", seat, 2.0);
        for (int i = 1; i <= 3; i++) {
          if (fixed) { // 定位置の場合だけ，前進の直前に座席へ戻す．
            check(role.moveInCurrentSpotToCell(layer, seat), "座席へ戻る");
          }
          check(role.moveForwardInCurrentSpot(layer, 0.25), "前進");
          TGridCell expected = fixed || i == 1 ? seat : grid.getCell(3, 2); // 累積2回目で列3に入る．
          observe(log, role, mode + " " + i + "回目", expected, fixed ? 2.25 : 2.0 + 0.25 * i);
        }
      }
      check(role.moveToCurrentCellCenter(layer), "現在セルの中心へ"); // 累積移動後のセルの中心へ戻る．
      observe(log, role, "累積後の中心", grid.getCell(3, 2), 3.0);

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

  /** X座標とY座標の各成分で許容する絶対誤差の上限． */
  private static final double EPSILON = 1.0e-9;

  /**
   * セルと連続座標を移動直後に記録する．この例では東にだけ前進する．
   *
   * @param log 検証に成功した操作の観測結果を末尾に追加するリスト
   * @param role メインレイヤーで位置を観測する生徒の座標役割
   * @param action ログの先頭に表示する操作名
   * @param expected 期待する所属セル．その中心のY座標を比較に使用する
   * @param x 操作直後に期待する連続座標のX成分
   * @throws IllegalStateException 所属セルが異なるか，座標の誤差が許容値を超えた場合
   */
  private static void observe(
      List<String> log,
      TRoleOf2DCoordinateAgent role,
      String action,
      TGridCell expected,
      double x) {
    var point = role.getCoordinate(ELayer.Main); // 次の移動で値が変わるため，この時点で座標を読み取る．
    TGridCell cell = role.getCurrentCell(ELayer.Main);
    String line =
        action
            + " 座標=("
            + point.getX()
            + ", "
            + point.getY()
            + ") セル=("
            + cell.getColumn()
            + ", "
            + cell.getRow()
            + ")";
    check(
        cell == expected // 同じ列・行でも別の格子のセルは区別する．
            && Math.abs(point.getX() - x) <= EPSILON
            && Math.abs(point.getY() - expected.getCenterY()) <= EPSILON,
        line);
    log.add(line);
  }
}

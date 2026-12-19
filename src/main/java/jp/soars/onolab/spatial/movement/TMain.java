package jp.soars.onolab.spatial.movement;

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
import jp.soars.modules.onolab.spatial.TRoleOf2DCoordinateAgent;
import jp.soars.modules.onolab.spatial.TRoleOf2DCoordinateSpot;

/** 格子を使わずに方位，前進，後退と境界処理を比較する． */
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
   * 格子のない空間で回転と前後移動を行い，境界を越える前進の成否を比較する．
   * 検証結果を標準出力と {@code logs/spatial/movement/result.txt} に出力する．
   *
   * @param args 使用しない
   * @throws IOException 環境の構築またはログの出力に失敗した場合
   * @throws IllegalStateException 検証結果が期待値と異なる場合
   */
  public static void main(String[] args) throws IOException {
    Path directory = Files.createDirectories(Path.of("logs", "spatial", "movement"));
    List<String> log = new ArrayList<>(); // 各操作直後の座標と方位を実行順に記録する．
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
      TSpot room = manager.createSpot(ESpotType.Room, "Room", layer); // 両方の境界条件を同じ教室で試す．

      TRoleOf2DCoordinateSpot roomRole = new TRoleOf2DCoordinateSpot(room, 0, 10, 0, 10, false);

      TAgent student = builder.getAgentManager().createAgent(EAgentType.Student, "Student");
      student.initializeCurrentSpot(room);
      TRoleOf2DCoordinateAgent role = new TRoleOf2DCoordinateAgent(student, manager);

      check(!roomRole.hasGrid(), "格子なしの空間を使用する");
      check(role.moveInCurrentSpot(layer, 5, 5), "初期配置");
      role.setHeading(layer, 0); // 北を0度とし，時計回りを正とする．
      observe(log, role, "北向き", 5, 5, 0);
      role.turnRight(layer, 90);
      observe(log, role, "右90度", 5, 5, 90);
      check(role.moveForwardInCurrentSpot(layer, 2), "前進");
      observe(log, role, "前進2 成功", 7, 5, 90);
      role.turnLeft(layer, 90);
      observe(log, role, "左90度", 7, 5, 0);
      check(role.moveBackwardInCurrentSpot(layer, 1), "後退"); // 北向きのまま南へ1進む．
      observe(log, role, "後退1 成功", 7, 4, 0);

      for (boolean toroidal : new boolean[] {false, true}) { // 折り返しの有無だけを変えて比較する．
        roomRole.get2DSpace().setToroidal(toroidal);
        check(role.moveInCurrentSpot(layer, 9, 5), "境界比較の初期配置");
        role.setHeading(layer, 90);
        observe(log, role, "トーラス=" + toroidal + " 開始", 9, 5, 90);
        boolean moved = role.moveForwardInCurrentSpot(layer, 2); // 東へ2進むと上限10を越える．
        check(moved == toroidal, "境界での成否"); // 折り返す場合だけ移動が成功する．
        observe(log, role, "前進2 成否=" + moved, toroidal ? 1 : 9, 5, 90);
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

  /** 各座標成分と方位（度）の比較で許容する絶対誤差の上限． */
  private static final double EPSILON = 1.0e-9;

  /**
   * 操作後の座標と方位を検証する．
   *
   * @param log 検証に成功した操作の観測結果を末尾に追加するリスト
   * @param role メインレイヤーで位置を観測する生徒の座標役割
   * @param action ログの先頭に表示する操作名
   * @param x 操作直後に期待する連続座標のX成分
   * @param y 期待するY座標
   * @param heading 北を0度，時計回りを正とする期待方位（度）
   * @throws IllegalStateException 座標または方位の誤差が許容値を超えた場合
   */
  private static void observe(
      List<String> log,
      TRoleOf2DCoordinateAgent role,
      String action,
      double x,
      double y,
      double heading) {
    var point = role.getCoordinate(ELayer.Main);
    double actual = role.getHeading(ELayer.Main); // 回転後も移動後も同じレイヤーの方位を調べる．
    String line = action + " 座標=(" + point.getX() + ", " + point.getY() + ") 方位=" + actual;
    check(
        Math.abs(point.getX() - x) <= EPSILON // 三角関数による丸め誤差を許容する．
            && Math.abs(point.getY() - y) <= EPSILON
            && Math.abs(actual - heading) <= EPSILON,
        line);
    log.add(line);
  }
}

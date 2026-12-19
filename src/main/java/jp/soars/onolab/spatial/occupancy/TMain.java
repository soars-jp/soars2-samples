package jp.soars.onolab.spatial.occupancy;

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
import jp.soars.modules.onolab.spatial.ESpatialSpotModuleRoleName;
import jp.soars.modules.onolab.spatial.TGridCell;
import jp.soars.modules.onolab.spatial.TGridSpace;
import jp.soars.modules.onolab.spatial.TRoleOf2DCoordinateAgent;
import jp.soars.modules.onolab.spatial.TRoleOf2DCoordinateSpot;

/** 実際の配置と準備済みの一覧を2ステップで比較する． */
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
    /** 生徒の移動． */
    AgentMoving,
    /** 移動後の旧一覧の参照． */
    PreviousOccupancyCheck,
    /** 所属者の準備． */
    PrepareCellOccupancy,
    /** 準備完了の逐次確認． */
    CheckCellOccupancy,
    /** 新しい一覧の観測． */
    ObserveCellOccupancy
  }

  /**
   * 5ステージを2ステップ実行し，移動前後の配置と準備済みの所属者一覧を比較する．
   * 検証結果を標準出力と {@code logs/spatial/occupancy/result.txt} に出力する．
   *
   * @param args 使用しない
   * @throws IOException 環境の構築またはログの出力に失敗した場合
   * @throws IllegalStateException 検証結果が期待値と異なる場合
   */
  public static void main(String[] args) throws IOException {
    Path directory = Files.createDirectories(Path.of("logs", "spatial", "occupancy"));
    List<String> log = new ArrayList<>(); // 各時点の実際の配置と準備済み一覧を並べて記録する．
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
    for (EStage stage : EStage.values()) { // 5ステージすべてを毎ステップ実行する．
      builder.setPeriodicallyExecutedStage(stage, "0/00:00:00", "00:00:01");
    }

    builder.build();
    try {
      TSpotManager manager = builder.getSpotManager();
      ELayer layer = ELayer.Main;
      TSpot room = manager.createSpot(ESpotType.Room, "Room", layer);

      var roomRole = TRoleOf2DCoordinateSpot.createWithGrid(room, 0, 0, 3, 1, 1.0, false);
      TGridSpace grid = roomRole.getGridSpace(); // 左からA，B，Cの3セル．Cは空セルの検証用．
      TGridCell cellA = grid.getCell(0, 0);
      TGridCell cellB = grid.getCell(1, 0);
      List<TRoleOf2DCoordinateAgent> students = new ArrayList<>(); // 現在位置から人数を集計するため，生徒ごとの役割を保持する．
      for (int i = 1; i <= 3; i++) {
        TAgent agent = builder.getAgentManager().createAgent(EAgentType.Student, "Agent" + i);
        agent.initializeCurrentSpot(room);
        var role = new TRoleOf2DCoordinateAgent(agent, manager);
        check(role.moveInCurrentSpotToCell(layer, i == 3 ? cellB : cellA), "初期配置"); // Aに2人，Bに1人．
        students.add(role);
      }
      var moving = students.get(1); // 2人目のAgent2だけがAからBへ移動する．
      new TStageRule(
          moving,
          EStage.AgentMoving,
          step -> {
            if (step == 1) { // ステップ0では初期配置を維持する．
              check(moving.moveInCurrentSpotToCell(layer, cellB), "Agent2の移動");
            }
          });
      ((TAgent) moving.getOwner())
          .activateRole(ESpatialSpotModuleRoleName.TwoDimensionalCoordinateAgent);

      new TStageRule(
          roomRole,
          EStage.PreviousOccupancyCheck,
          step -> {
            List<Integer> actual = positions(students, grid); // 一覧を使わず，現在座標から集計する．
            check(actual.equals(expected(step)), "実際の配置");
            if (step == 0) { // 初回は比較できる過去の一覧がない．
              check(!roomRole.isCellOccupancyPrepared(0, 0), "初回準備前");
              log.add("0 準備前 配置=" + actual + " 一覧=未準備");
              return;
            }
            // 移動後の現在セルはB．旧時点のAをセル指定で参照する．
            List<TAgent> previous = roomRole.getAgentsInCell(cellA, 0, 0); // 初回準備時のAを指定する．
            check(previous.contains(moving.getOwner()), "旧一覧のAgent2");
            List<Integer> counts = countsAt(roomRole, 0); // 再準備前なのでステップ0の一覧を読む．
            check(counts.equals(expected(0)), "再準備前の一覧");
            log.add("1 再準備前 配置=" + actual + " 一覧=" + counts);
          });
      TStageRule prepare =
          new TStageRule(
              roomRole,
              EStage.PrepareCellOccupancy,
              step -> roomRole.prepareCellOccupancy(step, 0));
      new TStageRule(
          roomRole,
          EStage.CheckCellOccupancy,
          step -> {
            check(prepare.completed(step) && roomRole.isCellOccupancyPrepared(step, 0), "準備未完了");
          });
      TStageRule observe =
          new TStageRule(
              roomRole,
              EStage.ObserveCellOccupancy,
              step -> {
                List<Integer> counts = countsAt(roomRole, step); // 更新後の一覧を参照する．
                check(
                    counts.equals(expected(step)) && counts.equals(positions(students, grid)),
                    "準備後の人数");
                for (var student : students) { // 各生徒の視点で教室側の集計と照合する．
                  TGridCell cell = student.getCurrentCell(layer);
                  List<TAgent> members = student.getAgentsInCurrentCell(layer, step, 0);
                  check(
                      members.contains(student.getOwner()) // 自分自身も人数に含む．
                          && members.equals(roomRole.getAgentsInCell(cell, step, 0))
                          && student.getNumberOfAgentsInCurrentCell(layer, step, 0)
                              == members.size(),
                      "両役割の照合");
                }
                log.add(step + " 準備後 配置=" + positions(students, grid) + " 一覧=" + counts);
                if (step == 1) { // 再準備が成功すると旧時点は参照できなくなる．
                  try {
                    roomRole.getAgentsInCell(cellA, 0, 0);
                  } catch (IllegalStateException expected) {
                    log.add("旧時点(0, 0)の再取得を拒否");
                    return;
                  }
                  throw new IllegalStateException("旧時点が残っている");
                }
              });
      room.activateRole(ESpatialSpotModuleRoleName.TwoDimensionalCoordinateSpot);
      for (int step = 0; step < 2; step++) { // 初期配置と移動後を1回ずつ観測する．
        check(builder.getRuleExecutor().executeStep() && observe.completed(step), "観測未完了");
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

  /**
   * 教室内で期待する人数を返す．
   *
   * @param step 初期配置では0，Agent2の移動後は1
   * @return セルA，B，Cの順に並べた期待人数．初期配置は[2, 1, 0]，移動後は[1, 2, 0]
   */
  private static List<Integer> expected(long step) {
    return step == 0 ? List.of(2, 1, 0) : List.of(1, 2, 0);
  }

  /**
   * 連続座標から実際の配置を集計する．
   *
   * @param students 現在位置を調べる全生徒の座標役割
   * @param grid セルA，B，Cを左から順に配置した教室の格子
   * @return 呼び出し時の現在セルから求めたA，B，Cの順の人数．空セルは0
   */
  private static List<Integer> positions(List<TRoleOf2DCoordinateAgent> students, TGridSpace grid) {
    List<Integer> counts = new ArrayList<>(); // 呼び出し時点の生徒の配置から求めた人数．
    for (TGridCell cell : grid.getCells()) {
      int count = 0;
      for (var role : students) {
        if (role.getCurrentCell(ELayer.Main) == cell) { // 生徒の現在セルが集計対象と一致する場合だけ数える．
          count++;
        }
      }
      counts.add(count);
    }
    return counts;
  }

  /**
   * 指定時点の所属者を読み，ID順と人数を検証する．
   *
   * @param roomRole 教室の座標役割
   * @param step 参照する所属者一覧を準備したステップ番号．フェーズは0に固定する
   * @return 指定時点でのセルA，B，Cの順の所属人数．準備後の移動は反映しない
   * @throws IllegalStateException 指定時点の一覧が無効な場合，またはID順や人数が条件を満たさない場合
   */
  private static List<Integer> countsAt(TRoleOf2DCoordinateSpot roomRole, long step) {
    List<Integer> counts = new ArrayList<>(); // 指定ステップの準備時点に固定された人数．
    int total = 0; // 全セルを合算し，生徒の過不足を検出する．
    for (TGridCell cell : roomRole.getGridSpace().getCells()) {
      List<TAgent> members = roomRole.getAgentsInCell(cell, step, 0);
      for (int i = 1; i < members.size(); i++) { // 隣り合うIDを比較して昇順と重複の有無を調べる．
        check(members.get(i - 1).getAgentID() < members.get(i).getAgentID(), "ID昇順");
      }
      int count = roomRole.getNumberOfAgentsInCell(cell, step, 0); // 一覧の件数を人数取得APIと照合する．
      check(count == members.size(), "一覧と人数");
      counts.add(count);
      total += count;
    }
    check(total == 3 && counts.get(2) == 0, "合計3人，Cは空席"); // 移動後もCは空のまま．
    return counts;
  }
}

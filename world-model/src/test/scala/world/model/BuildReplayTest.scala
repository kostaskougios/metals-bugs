package world.model

import scala.language.implicitConversions

import game.AbstractFunSuite
import world.model.BuildExample1.*
import world.model.CommonExamples.Player1
import world.model.CommonExamples.Player1Ref
import world.model.CommonExamples.Player2Ref
import world.model.MapExamples.*
import world.model.WorldBuilders.*
import world.util.CoordsXZCache

class BuildReplayTest extends AbstractFunSuite:
  val buildReplay = BuildReplay(CoordsXZCache())

  test("build when engineer can fully build"):
    val diMap  = designInstancesMap(Engineer1With2UnitsOfWorkPerTurn.withCoords(5, 1, 5), ToBuildTank1Design1UnitOfWork.withCoords(6, 1, 6))
    val rDiMap = replayEndState(troopsGame(map = FlatGrassWorld10x10AtHeight1, diMap = diMap)).diMap
    rDiMap(6, 1, 6).head.isFullyBuild should be(true)

  test("doesn't build other players builds"):
    val diMap  =
      designInstancesMap(Engineer1With2UnitsOfWorkPerTurn.withCoords(5, 1, 5), ToBuildTank1Design1UnitOfWork.withPlayer(Player2Ref).withCoords(6, 1, 6))
    val rDiMap = replayEndState(troopsGame(map = FlatGrassWorld10x10AtHeight1, diMap = diMap)).diMap
    rDiMap(6, 1, 6).head.isFullyBuild should be(false)

  test("di.building is empty when finished building"):
    val diMap  = designInstancesMap(Engineer1With2UnitsOfWorkPerTurn.withCoords(5, 1, 5), ToBuildTank1Design1UnitOfWork.withCoords(6, 1, 6))
    val rDiMap = replay(troopsGame(map = FlatGrassWorld10x10AtHeight1, diMap = diMap))(ReplayTime(700)).diMap
    rDiMap(5, 1, 5).head.rootPartInstance.orders.building should be(None)

  test("build when engineer can build partially"):
    val diMap  = designInstancesMap(Engineer1With2UnitsOfWorkPerTurn.withCoords(5, 1, 5), ToBuildTank2Design4UnitOfWork.withCoords(6, 1, 6))
    val rDiMap = replayEndState(troopsGame(map = FlatGrassWorld10x10AtHeight1, diMap = diMap)).diMap
    rDiMap(6, 1, 6).head.isFullyBuild should be(false)
    rDiMap(6, 1, 6).head.rootPartInstance.workDone should be(2.0 +- 0.01)

  test("build when 2 engineers can complete the same build"):
    val diMap  = designInstancesMap(
      Engineer1With2UnitsOfWorkPerTurn.withCoords(5, 1, 5),
      Engineer2With2UnitsOfWorkPerTurn.withCoords(5, 1, 6),
      ToBuildTank2Design4UnitOfWork.withCoords(6, 1, 6)
    )
    val rDiMap = replayEndState(troopsGame(map = FlatGrassWorld10x10AtHeight1, diMap = diMap)).diMap
    rDiMap(6, 1, 6).head.rootPartInstance.workDone should be(4.0 +- 0.0001)
    rDiMap(6, 1, 6).head.isFullyBuild should be(true)

  test("build consumes builder resources"):
    val diMap   = designInstancesMap(Engineer1With2UnitsOfWorkPerTurn.withCoords(5, 1, 5), ToBuildTank1Design1UnitOfWork.withCoords(6, 1, 6))
    val builder = replayEndState(troopsGame(map = FlatGrassWorld10x10AtHeight1, diMap = diMap, players = Seq(Player1))).ref(Engineer1With2UnitsOfWorkPerTurn)
    builder.rootPartInstance.ref(ResourceDef.Wood).count should be(9.0 +- 0.01)
    builder.rootPartInstance.ref(ResourceDef.Stone).count should be(8.0 +- 0.01)
    builder.rootPartInstance.ref(ResourceDef.Iron).count should be(7.0 +- 0.01)
    builder.rootPartInstance.ref(ResourceDef.Coal).count should be(6.0 +- 0.01)

  test("build consumes money"):
    val diMap = designInstancesMap(Engineer1With2UnitsOfWorkPerTurn.withCoords(5, 1, 5), ToBuildTank1Design1UnitOfWork.withCoords(6, 1, 6))
    val uTg   = replayEndState(troopsGame(map = FlatGrassWorld10x10AtHeight1, diMap = diMap, players = Seq(Player1)))
    uTg.ref(Player1Ref).money should be(997.0 +- 1)

  test("build will stop if no resources left"):
    val diMap   = designInstancesMap(
      Engineer1With2UnitsOfWorkPerTurnNoLoad
        .loadItemIgnoreRemaining(ResourceDef.Wood, 1)
        .loadItemIgnoreRemaining(ResourceDef.Iron, 1)
        .loadItemIgnoreRemaining(ResourceDef.Stone, 1)
        .loadItemIgnoreRemaining(ResourceDef.Coal, 1)
        .withCoords(5, 1, 5),
      ToBuildTank1Design1UnitOfWork.withCoords(6, 1, 6)
    )
    val tg      = replayEndState(
      troopsGame(map = FlatGrassWorld10x10AtHeight1, diMap = diMap, players = Seq(Player1))
    )
    val builder = tg.ref(Engineer1With2UnitsOfWorkPerTurnNoLoad)
    builder.rootPartInstance.ref(ResourceDef.Wood).count should be(0.75 +- 0.01)
    builder.rootPartInstance.ref(ResourceDef.Stone).count should be(0.50 +- 0.01)
    builder.rootPartInstance.ref(ResourceDef.Iron).count should be(0.25 +- 0.01)
    builder.rootPartInstance.ref(ResourceDef.Coal).count should be(0.0 +- 0.01)
    tg.diMap((6, 1, 6)).head.rootPartInstance.workDone should be(0.24 +- 0.01)

  test("converts a damaged part to a build-in-progress part if markToFixIfDestroyed=true"):
    val diWithDamagedPart = designInstance(
      id = 200,
      rootPartInstance = partInstance(1, "start", damage = 0.5, orders = orders(markToFix = true)),
      player = Player1Ref,
      coords = (6, 1, 6)
    ).fullyBuild
    val diMap             = designInstancesMap(Engineer1With2UnitsOfWorkPerTurn.withCoords(5, 1, 5), diWithDamagedPart)
    val rep               = replay(troopsGame(map = FlatGrassWorld10x10AtHeight1, diMap = diMap))
    val rDiMap            = rep(ReplayTime.Start).diMap
    val uDi               = rDiMap(6, 1, 6).head
    uDi.rootPartInstance.damage should be(0)
    uDi.rootPartInstance.workDone should be(0.502)

  test("converts a destroyed part to a build-in-progress part if markToFixIfDestroyed=true"):
    val diWithDestroyedPart = designInstance(
      id = 200,
      rootPartInstance = partInstance(1, "start", damage = 1, orders = orders(markToFix = true)),
      player = Player1Ref,
      coords = (6, 1, 6)
    ).fullyBuild
    val diMap               = designInstancesMap(Engineer1With2UnitsOfWorkPerTurn.withCoords(5, 1, 5), diWithDestroyedPart)
    val rep                 = replay(troopsGame(map = FlatGrassWorld10x10AtHeight1, diMap = diMap))
    val rDiMap              = rep(ReplayTime.Start).diMap
    val uDi                 = rDiMap(6, 1, 6).head
    uDi.rootPartInstance.damage should be(0)
    uDi.rootPartInstance.workDone should be(0.002)

  test("doesn't convert a destroyed part to a build-in-progress part if markToFixIfDestroyed=false"):
    val diWithDestroyedPart = designInstance(
      id = 200,
      rootPartInstance = partInstance(1, "start", damage = 1, orders = orders(markToFix = false)),
      player = Player1Ref,
      coords = (6, 1, 6)
    ).fullyBuild
    val diMap               = designInstancesMap(Engineer1With2UnitsOfWorkPerTurn.withCoords(5, 1, 5), diWithDestroyedPart)
    val rep                 = replay(troopsGame(map = FlatGrassWorld10x10AtHeight1, diMap = diMap))
    val rDiMap              = rep(ReplayTime.Start).diMap
    val uDi                 = rDiMap(6, 1, 6).head
    uDi.rootPartInstance.damage should be(1)
    uDi.rootPartInstance.workDone should be(1)

  test("doesn't convert a destroyed part to a build-in-progress part if on self"):
    val diMap  = designInstancesMap(
      designInstance(
        id = 100,
        coords = (5, 1, 5),
        player = Player1Ref,
        rootPartInstance = partInstance(
          partDef = partDef(engineeringCapability = EngineeringCapability2UnitsOfWorkPerTurn, slots = List(slot("start"))),
          children = Seq(
            partInstance(2, damage = 0.5).withMarkToFix(true)
          )
        )
      ).withCoords(6, 1, 6)
    )
    val rep    = replay(troopsGame(map = FlatGrassWorld10x10AtHeight1, diMap = diMap))
    val rDiMap = rep(ReplayTime.Start).diMap
    val uPi    = rDiMap(6, 1, 6).head.getById(2)
    uPi.damage should be(0.5)
    uPi.workDone should be(1)

  test("builder sticks to building the same build"):
    val diMap = designInstancesMap(Engineer1With2UnitsOfWorkPerTurn.withCoords(5, 1, 5), ToBuildTank1Design1UnitOfWork.withCoords(6, 1, 6))
    val tg    = troopsGame(map = FlatGrassWorld10x10AtHeight1, diMap = diMap)
    val tg0   = buildReplay.calcFrame(tg, ReplayCache(tg))
    tg0.diMap(5, 1, 5).head.rootPartInstance.orders.building.map(_.buildCoords) should be(Some(coords(6, 1, 6)))
    val uTg   = tg0 |+ ToBuildTank1Design1UnitOfWork.withId(300).withCoords(4, 1, 4)
    val tg1   = buildReplay.calcFrame(uTg, ReplayCache(uTg))
    tg1.diMap(5, 1, 5).head.rootPartInstance.orders.building.map(_.buildCoords) should be(Some(coords(6, 1, 6)))

  def replay(troopsGame: TroopsGame): Map[ReplayTime, TroopsGame] =
    val tgl = (0 to 1000).foldLeft(List(troopsGame)):
      case (tgl, _) =>
        val tg  = tgl.head
        val tg1 = buildReplay.calcFrame(tg, ReplayCache(tg))
        tg1 :: tgl
    val l   = tgl.reverse.tail
    l.zipWithIndex
      .map: (tg, idx) =>
        (ReplayTime(idx), tg)
      .toMap
  def replayEndState(troopsGame: TroopsGame)                      = replay(troopsGame)(ReplayTime(1000))

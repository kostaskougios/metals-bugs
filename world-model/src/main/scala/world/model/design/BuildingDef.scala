package world.model.design

import org.easygame.model.ModelLevel
import org.easygame.model.Vector3d
import world.model.BuildCost
import world.model.capabilities.*
import world.model.capabilities.CarryCapability.DefaultTroopLogisticsPriority

final case class BuildingDef(
    id: Int,
    name: String,
    modelName: String,
    override val armourCapability: ArmourCapability,
    override val carryCapability: CarryCapability,
    override val logisticsCapability: LogisticsCapability,
    override val economyCapability: EconomyCapability,
    override val manufacturingCapability: ManufacturingCapability,
    cost: BuildCost,
    techLevel: Int,
    scale: Vector3d = Vector3d.One,
    canBePainted: Boolean = true,
    override val designerScale: Double = 1,
    designerPanelScale: Double = 1,
    override val gatherCapability: GatherCapability = GatherCapability.None
) extends PartDef:
  override def slotType          = SlotType.Building
  override def isWeapon: Boolean = false
  override def isTrack: Boolean  = false
  override def isStaticBuilding  = true
  override def isBody            = true

object BuildingDef:
  val MkIFactory                       =
    BuildingDef(
      50000,
      "Construction Factory Mk I",
      "mk1-construction-factory",
      ArmourCapability.MinBuildingArmour * 2,
      CarryCapability.TurretCarryHigh,
      LogisticsCapability.None,
      EconomyCapability.None,
      ManufacturingCapability.None,
      BuildCost(50, 100, 25, 15, 50, 200),
      1,
      designerPanelScale = 0.5,
      designerScale = 0.5
    )
  val MkISupplyDepot                   =
    BuildingDef(
      50001,
      "Supply Depot Mk I",
      "mk1-supply-depot",
      ArmourCapability.MinBuildingArmour * 2,
      CarryCapability.SupplyDepotCarry,
      LogisticsCapability.SupplyDepotMin,
      EconomyCapability.None,
      ManufacturingCapability.None,
      BuildCost(100, 100, 50, 15, 100, 120),
      1,
      designerPanelScale = 0.5
    )
  val MkIResourceExtractorBase         =
    BuildingDef(
      50002,
      "Resource extractor base Mk I",
      "mk1-resource-extractor-base-lvl1",
      ArmourCapability.MinBuildingArmour * 2,
      CarryCapability.ProductionBuildingsCarryMin,
      LogisticsCapability.Default,
      EconomyCapability.None,
      ManufacturingCapability.None,
      BuildCost(50, 100, 25, 15, 50, 150),
      1,
      designerPanelScale = 0.5
    )
  val MkIResourceExtractorBasePlus     =
    BuildingDef(
      50003,
      "Resource extractor base Mk I+",
      "mk1-resource-extractor-base-lvl2",
      ArmourCapability.MinBuildingArmour * 2,
      CarryCapability.ProductionBuildingsCarryMin * 2,
      LogisticsCapability.Default,
      EconomyCapability.None,
      ManufacturingCapability.None,
      BuildCost(100, 110, 35, 25, 100, 180),
      2,
      designerPanelScale = 0.5
    )
  val MkIResourceExtractorBasePlusPlus =
    BuildingDef(
      50004,
      "Resource extractor base Mk I++",
      "mk1-resource-extractor-base-lvl3",
      ArmourCapability.MinBuildingArmour * 3,
      CarryCapability.ProductionBuildingsCarryMin * 3,
      LogisticsCapability.Default,
      EconomyCapability.None,
      ManufacturingCapability.None,
      BuildCost(120, 130, 45, 30, 150, 210),
      3,
      designerPanelScale = 0.5
    )

  val MkILumberYard =
    BuildingDef(
      50005,
      "Lumber Yard MkI",
      "mk1-lumber-yard",
      ArmourCapability.MinBuildingArmour,
      CarryCapability.ProductionBuildingsCarryMin,
      LogisticsCapability.Default,
      EconomyCapability.None,
      ManufacturingCapability.None,
      BuildCost(200, 180, 0, 0, 40, 50),
      1,
      designerPanelScale = 0.5,
      gatherCapability = GatherCapability.MinWood
    )

  private val MinHouseCarryCap          = CarryCapability(20, DefaultTroopLogisticsPriority)
  private val MinHouseEconomyCapability = EconomyCapability(0.001)
  val House                             =
    BuildingDef(
      50006,
      "House",
      "house",
      ArmourCapability.MinBuildingArmour,
      MinHouseCarryCap,
      LogisticsCapability.None,
      MinHouseEconomyCapability,
      ManufacturingCapability.None,
      BuildCost(150, 0, 0, 0, 30, 40),
      1,
      designerPanelScale = 0.5
    )

  private val MinFactoryManufacturingCapability = ManufacturingCapability(0.1)
  val ManufacturingFactory                      =
    BuildingDef(
      50007,
      "Manufacturing Factory",
      "manufacturing-factory",
      ArmourCapability.MinBuildingArmour,
      CarryCapability.ProductionBuildingsCarryMin,
      LogisticsCapability.None,
      EconomyCapability.None,
      MinFactoryManufacturingCapability,
      BuildCost(450, 150, 1000, 0, 300, 600),
      1,
      designerPanelScale = 0.5
    )
  val All                                       = List(
    MkIFactory,
    MkISupplyDepot,
    MkIResourceExtractorBase,
    MkIResourceExtractorBasePlus,
    MkIResourceExtractorBasePlusPlus,
    MkILumberYard,
    House,
    ManufacturingFactory
  )

  def ModelLevels = List(
    ModelLevel("mk1-resource-extractor-base", "mk1-resource-extractor-base-lvl1", 1),
    ModelLevel("mk1-resource-extractor-base", "mk1-resource-extractor-base-lvl2", 2),
    ModelLevel("mk1-resource-extractor-base", "mk1-resource-extractor-base-lvl3", 3)
  )

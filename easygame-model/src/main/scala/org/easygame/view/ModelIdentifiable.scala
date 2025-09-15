package org.easygame.view

import game.collections.toFastGroupByWithNilDefault
import game.model.Children
import game.model.Id
import game.model.IdTree
import game.model.Prop
import game.utils.Statistics
import org.easygame.maths.MathExt.abs
import org.easygame.model.*
import org.easygame.model.feedback.ReturnProperties
import org.easygame.view.ui.*

trait ModelIdentifiable extends Product with Id[String, ModelIdentifiable] with Children[ModelIdentifiable] with IdTree[String, ModelIdentifiable]:
  def id: String
  def children: Seq[ModelIdentifiable] = Nil
  def withChildren(children: Seq[ModelIdentifiable]): ModelIdentifiable

  def allDeepIncludingThis: Seq[ModelIdentifiable] = Seq(this) ++ children.flatMap(_.allDeepIncludingThis)

  /** don't create node in scene if it already exists, useful for modifiers (MI's that modify an existing node)
    */
  def createIfNotInScene: Boolean       = true
  def leaveInSceneAfterRemoval: Boolean = false

  /** Always send the node for rendering even if it's the same as the one on the previous frame
    */
  def alwaysRender: Boolean       = false
  def warnIfNodeNotFound: Boolean = true

  def toSummaryString: String                  = s"${getClass.getSimpleName}($id)"
  def userData: Any                            = null
  def props: List[MiProp]
  def createProps: List[MiProp]
  def returnProperties: List[ReturnProperties] = Nil
  def unchanged: Boolean                       = false

extension (s: Seq[ModelIdentifiable])
  def groupById: Map[String, Seq[ModelIdentifiable]] = s.groupBy(_.id)
  def safeMapById: Map[String, ModelIdentifiable]    = s
    .groupBy(_.id)
    .map: (id, models) =>
      if models.size != 1 then throw IllegalStateException(s"found this models for id [$id] : $models")
      (id, models.head)
  def idSet: Set[String]                             = s.map(_.id).toSet
  def ids: Seq[String]                               = s.map(_.id)

  def partitionToRootNodes(prefix: String, numOfPartitions: Int, leaveInSceneAfterRemoval: Boolean = false): Seq[ModelIdentifiable] =
    s.toFastGroupByWithNilDefault(mi => abs(mi.id.hashCode) % numOfPartitions)
      .toSeq
      .map: (idx, mis) =>
        EmptyNode3D(s"$prefix-$idx", leaveInSceneAfterRemoval = leaveInSceneAfterRemoval, children = mis)

  def partitionTo2LevelRootNodes(
      prefix: String,
      numOfPartitionsLevel1: Int,
      numOfPartitionsLevel2: Int,
      leaveInSceneAfterRemoval: Boolean = false
  ): Seq[ModelIdentifiable] =
    s.toFastGroupByWithNilDefault(mi => abs(mi.id.hashCode / 31) % numOfPartitionsLevel1)
      .toSeq
      .map: (idx, mis) =>
        EmptyNode3D(
          s"g-$idx",
          leaveInSceneAfterRemoval = leaveInSceneAfterRemoval,
          children = mis.partitionToRootNodes(prefix, numOfPartitionsLevel2, leaveInSceneAfterRemoval)
        )
  def instructionStatistics(): Unit                                                                                                 =
    for mi <- s do
      Statistics.inc(s"MI-${mi.getClass.getSimpleName}")
      mi.children.instructionStatistics()

enum MiPropType:
  case NoOp
  case Position
  case Position2d
  case Rotation
  case PositionRotation
  case Scale
  case Paint
  case Material
  case Visibility
  case Texture
  case Disabled
  case ButtonPressed // for checkboxes
  case ButtonIcon
  case Color
  case Text
  case SizeFlagsHorizontal
  case SizeFlagsVertical
  case ThemeStyleboxOverride
  case ThemeConstantOverride
  case HorizontalAlignment
  case PlaySound
  case ListItems
  case Selected
  case Columns
  case SurfaceOverrideMaterial
  case MaterialOverlay
  case NextPassMaterial
  case SliderValue
  case ProgressBarValue
  case Tooltip
  case MouseFilterValue
  case LayoutPreset
  case FitContent
  case Tab
  case FocusMode
  case ThemeColorOverride
  case Shortcut
  case LabelSettingsDef
  case ExpandIcon
  case CustomRenderExisting
  case ThemeDef
  case Modulate
  case Handler
  case FinishEditingHandler

// WARNING: whatever extends this is equals-checked in Diff a lot
trait MiProp extends Prop[MiPropType]:
  def propTypeId: MiPropType
  def renderOnceOnly: Boolean = true

object MiProp:
  def append(txt: String, props1: MiProp | List[MiProp], props2: List[MiProp]): List[MiProp] =
    val l = append(props1, props2)
    if txt == null then l else TextProp(txt) :: l

  def append(prop: MiProp, props1: MiProp | List[MiProp], props2: List[MiProp]): List[MiProp] =
    val l = append(props1, props2)
    if prop == null then l else prop :: l

  def append(props1: MiProp | List[MiProp], props2: List[MiProp]): List[MiProp] =
    props1 match
      case null            => props2
      case mi: MiProp      => mi :: props2
      case l: List[MiProp] => l ::: props2

object NoOpProp extends MiProp:
  override def propTypeId = MiPropType.NoOp

case class PositionProp private (value: Vector3d) extends MiProp:
  override def propTypeId = MiPropType.Position

object PositionProp:
  val ZeroPositionProp                     = new PositionProp(Vector3d.Zero)
  def apply(value: Vector3d): PositionProp =
    if value == Vector3d.Zero then ZeroPositionProp
    else new PositionProp(value)

case class Position2dProp(value: Vector2d) extends MiProp:
  override def propTypeId = MiPropType.Position2d

case class RotationProp private (value: Vector3d) extends MiProp:
  override def propTypeId = MiPropType.Rotation

object RotationProp:
  private val ZeroRotationProp             = new RotationProp(Vector3d.Zero)
  def apply(value: Vector3d): RotationProp =
    if value == Vector3d.Zero then ZeroRotationProp
    else new RotationProp(value)
  val NormalOnX                            = RotationProp(Vector3d.NormalOnX)

// very commonly used
case class PositionRotationProp(pos: Vector3d, rot: Vector3d) extends MiProp:
  override def propTypeId = MiPropType.PositionRotation

case class ScaleProp private (value: Vector3d) extends MiProp:
  override def propTypeId = MiPropType.Scale

object ScaleProp:
  private val OneScaleProp              = new ScaleProp(Vector3d.One)
  def apply(value: Vector3d): ScaleProp =
    if value == Vector3d.One then OneScaleProp
    else new ScaleProp(value)

case class MaterialProp(value: Material)           extends MiProp:
  override def propTypeId = MiPropType.Material
case class VisibilityProp private (value: Boolean) extends MiProp:
  override def propTypeId = MiPropType.Visibility

object VisibilityProp:
  val Visible                               = new VisibilityProp(true)
  val NonVisible                            = new VisibilityProp(false)
  def apply(value: Boolean): VisibilityProp = if value then Visible else NonVisible

case class DisabledProp(value: Boolean)                                    extends MiProp:
  override def propTypeId = MiPropType.Disabled
case class ButtonPressedProp(value: Boolean)                               extends MiProp:
  override def propTypeId = MiPropType.ButtonPressed
case class ColorProp(value: ColorRGBA)                                     extends MiProp:
  override def propTypeId = MiPropType.Color
case class TextProp(value: String)                                         extends MiProp:
  override def propTypeId = MiPropType.Text
case class TooltipProp(value: String)                                      extends MiProp:
  override def propTypeId = MiPropType.Tooltip
case class SizeFlagsHorizontalProp(value: SizeFlags)                       extends MiProp:
  override def propTypeId = MiPropType.SizeFlagsHorizontal
case class SizeFlagsVerticalProp(value: SizeFlags)                         extends MiProp:
  override def propTypeId = MiPropType.SizeFlagsVertical
case class ThemeStyleboxOverrideProp(value: Map[String, ThemeStyleboxDef]) extends MiProp:
  override def propTypeId = MiPropType.ThemeStyleboxOverride
case class ThemeConstantOverrideProp(name: String, value: Int)             extends MiProp:
  override def propTypeId = MiPropType.ThemeConstantOverride
case class PlaySoundProp(value: Option[String])                            extends MiProp:
  override def propTypeId = MiPropType.PlaySound
case class ListItemsProp(value: Seq[Item])                                 extends MiProp:
  override def propTypeId = MiPropType.ListItems
case class SelectedProp(value: Seq[Int])                                   extends MiProp:
  override def propTypeId = MiPropType.Selected
case class ColumnsProp(value: Int)                                         extends MiProp:
  override def propTypeId = MiPropType.Columns
case class SurfaceOverrideMaterialProp(value: Seq[MaterialDef])            extends MiProp:
  override def propTypeId = MiPropType.SurfaceOverrideMaterial
case class MaterialOverlayProp(value: MaterialDef)                         extends MiProp:
  override def propTypeId = MiPropType.MaterialOverlay
case class NextPassMaterialProp(value: MaterialDef)                        extends MiProp:
  override def propTypeId = MiPropType.NextPassMaterial
case class SliderValueProp(value: Double)                                  extends MiProp:
  override def propTypeId = MiPropType.SliderValue
case class ProgressBarValueProp(value: Double)                             extends MiProp:
  override def propTypeId = MiPropType.ProgressBarValue
case class ButtonIconProp(value: TextureDef)                               extends MiProp:
  override def propTypeId = MiPropType.ButtonIcon
case class FitContentProp(value: Boolean)                                  extends MiProp:
  override def propTypeId = MiPropType.FitContent
case class ExpandIconProp(value: Boolean)                                  extends MiProp:
  override def propTypeId = MiPropType.ExpandIcon
case class TabProp(value: Int)                                             extends MiProp:
  override def propTypeId = MiPropType.Tab
case class ThemeColorOverrideProp(value: Map[String, ColorRGBA])           extends MiProp:
  override def propTypeId = MiPropType.ThemeColorOverride
case class CustomRenderExistingProp[N](value: N => Unit)                   extends MiProp:
  override def propTypeId = MiPropType.CustomRenderExisting
case class ModulateProp(value: ColorRGBA)                                  extends MiProp:
  override def propTypeId = MiPropType.Modulate

case class FinishEditingHandlerProp(value: Handler) extends MiProp:
  override def propTypeId = MiPropType.FinishEditingHandler
  if value == null then throw NullPointerException()

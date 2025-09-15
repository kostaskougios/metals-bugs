package godotlib

import scala.annotation.unused
import scala.jdk.CollectionConverters.*

import game.collections.UnboundedCache
import godot.api.Material
import godot.api.MeshInstance3D
import godot.api.Node
import godot.api.Node3D
import godot.core.*
import org.easygame.model.ColorRGBA
import org.easygame.model.Vector2d
import org.easygame.model.Vector3d
import org.easygame.view.ui.FocusMode
import org.easygame.view.ui.HorizontalAlignment
import org.easygame.view.ui.SizeFlags

private val kotlinUnit = kotlin.Unit.INSTANCE

extension (v: Vector2d) def toGodot: Vector2 = Vector2(v.x, v.y)

extension (v: Vector3d) def toGodot: Vector3 = Vector3(v.x, v.y, v.z)

extension (v: Vector3) def toEasyGame: Vector3d = Vector3d(v.getX, v.getY, v.getZ)

extension (v: Vector2) def toEasyGame: Vector2d = Vector2d(v.getX, v.getY)

private val pathCache = UnboundedCache[String, NodePath](60000, 100000)
extension (s: String)
  def asStringName: StringName = StringName.Companion.getOrCreateStringName(s)
  def asNodePath: NodePath     = pathCache.getOrElseUpdate(s, NodePath(s))

extension (c: Color) def toEasyGame: ColorRGBA = ColorRGBA(c.getR, c.getG, c.getB, c.getA)
extension (c: ColorRGBA) def toGodot: Color    = Color(c.r, c.g, c.b, c.a)

extension (@unused n: Node) // @unused = compiler bug?
  def metaConvertedToScala[T](sn: String): T     = toScalaType(n.getMeta(sn)).asInstanceOf[T]
  def metaConvertedToScala[T](sn: StringName): T = toScalaType(n.getMeta(sn)).asInstanceOf[T]

  private def toScalaType(a: Any): Any = a match
    case sn: StringName                 => sn.toString
    case d: godot.core.Dictionary[_, _] =>
      d.entrySet()
        .asScala
        .map: e =>
          (e.getKey, e.getValue)
        .toMap
    case _                              => a

  def allNodesDeep[A <: Node](filter: PartialFunction[Node, A]): Iterable[A] =
    val children = allChildren.flatMap(_.allNodesDeep(filter).collect(filter))
    val result   = if filter.isDefinedAt(n) then Iterable(filter(n)) ++ children else children
    result
  def nodeOpt[N <: Node](path: String): Option[N]                            = Option(n.getNodeOrNull(path.asNodePath).asInstanceOf[N])
  def nodeAs[N <: Node](path: String) = n.nodeOpt(path).getOrElse(throw IllegalArgumentException(s"can't find $path")).asInstanceOf[N]

  def allMeshesDeep: Iterable[MeshInstance3D] = n.allNodesDeep:
    case m: MeshInstance3D => m

  def allChildren: Iterable[Node]                  = n.getChildren.asScala
  def thisAndAllChildrenDeep: Iterable[Node]       = Iterable(n) ++ n.getChildren.asScala.flatMap(_.thisAndAllChildrenDeep)
  def allChildrenIncludingInternal: Iterable[Node] = n.getChildren(true).asScala
  def allChildrenByName: Map[String, Node]         = n.allChildren.map(c => (c.getNameAsString, c)).toMap

  def allChildren[A <: Node](filter: PartialFunction[Node, A]): Iterable[A] =
    n.allChildren.collect(filter)
  def getNameAsString: String                                               = n.getName.toString
  def metaAs[A](name: StringName): A                                        = n.getMeta(name).asInstanceOf[A]

extension (n: godot.api.Control)
  def mutatePosition(v: Vector2d): Unit =
    n.setPosition(v.toGodot)

//import godot.internal.memory.TransferContext
//private val TC   = TransferContext.INSTANCE
//private val buff = TC.getBuffer
//private val BIND = Node3D.MethodBindings.INSTANCE.getSetPositionPtr$godot_api_library
//private val ID   = VariantParser.VECTOR3.getId

extension (n: Node3D)
  // setPosition: PositionProp                │ 40   │ 15.053.521 │ 202.629 │ 74291         │
  // low level:   PositionProp              │ 28   │ 13.577.108 │ 206.846 │ 65638
  def position(v: Vector3d): Unit =
    n.setPosition(v.toGodot)
//      buff.rewind()
//      buff.putInt(1)
//      buff.putInt(ID)
//      buff.putFloat(v.x.toFloat)
//      buff.putFloat(v.y.toFloat)
//      buff.putFloat(v.z.toFloat)
//      TC.callMethod(n.getPtr, BIND, VariantParser.NIL)

  def scale(v: Vector3d): Unit =
    n.setScale(v.toGodot)

  def rotate(v: Vector3d): Unit =
    n.setRotation(v.toGodot)

extension (m: MeshInstance3D)
  def allActiveMaterial: Seq[Material] =
    val cnt = m.getSurfaceOverrideMaterialCount
    for i <- 0 until cnt yield m.getActiveMaterial(i)

extension (ha: HorizontalAlignment)
  def toGodot = ha match
    case HorizontalAlignment.Left   => godot.core.HorizontalAlignment.LEFT
    case HorizontalAlignment.Right  => godot.core.HorizontalAlignment.RIGHT
    case HorizontalAlignment.Fill   => godot.core.HorizontalAlignment.FILL
    case HorizontalAlignment.Center => godot.core.HorizontalAlignment.CENTER

extension (fm: FocusMode)
  def toGodot = fm match
    case FocusMode.None  => godot.api.Control.FocusMode.NONE
    case FocusMode.Click => godot.api.Control.FocusMode.CLICK
    case FocusMode.All   => godot.api.Control.FocusMode.ALL

extension (sf: SizeFlags)
  def toGodot = sf match
    case SizeFlags.SizeExpand       => godot.api.Control.SizeFlags.EXPAND
    case SizeFlags.SizeExpandFill   => godot.api.Control.SizeFlags.EXPAND_FILL
    case SizeFlags.SizeFill         => godot.api.Control.SizeFlags.FILL
    case SizeFlags.SizeShrinkCenter => godot.api.Control.SizeFlags.SHRINK_CENTER

object Interoperability:
  // For kotlin
  def toEasyGame(color: Color): ColorRGBA = color.toEasyGame
  def toEasyGame(v: Vector3): Vector3d    = v.toEasyGame

case class MeshExtracted(mesh: MeshInstance3D, position: Vector3, rotation: Vector3, scale: Vector3)

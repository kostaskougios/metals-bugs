package org.easygame.view

import game.utils.*
import game.utils.LoggerFactory.loggerFor
import org.easygame.util.Diff
import org.easygame.util.Diff.EmptyPropDiff
import org.easygame.util.Diff.emptyQuickStringSet
import org.easygame.util.Diff.foreach
import org.easygame.util.Diff.toMapFast
import org.easygame.util.PropDiff

class RenderState:
  private val logger = loggerFor(this)

  def createRenderTree(name: String, prevFrameInstructions: RenderInstructions, currFrame: List[ModelIdentifiable]): RenderInstructions =
    Timings.trackTimingStats(name):
      val rc = doRender(prevFrameInstructions.toRender, currFrame)
      RenderInstructions(currFrame, rc)

  // performance optimized
  private[view] def doRender(
      prevRc: RenderChild,
      currFrame: List[ModelIdentifiable]
  ): RenderChild =
    if prevRc.toRender.isEmpty && currFrame.isEmpty then RenderChild.Empty
    else
      if Environment.isDebug then checkForDuplicateIds(currFrame)
      val dr = DoRender(this)
      dr.runDiff(prevRc, currFrame)

      val remove    = dr.toRemove.result()
      val toRenderA = dr.toRender.result()
      val canSkip   =
        dr.addedIsEmpty && remove.isEmpty && toRenderA.forall(rn => rn.changedProps.isEmpty && rn.mi.returnProperties.isEmpty && rn.children.canSkip)
      RenderChild(remove, toRenderA, canSkip)

  private def checkForDuplicateIds(mis: List[ModelIdentifiable]): Unit =
    if mis.distinctBy(_.id).size != mis.size then
      mis
        .groupBy(_.id)
        .foreach:
          case (id, mis) =>
            if mis.size > 1 then logger.warn(s"Duplicate IDs in current frame: $id :\n--->${mis.mkString("\n--->")}")

class DoRender(rs: RenderState):
  // really optimized
  val toRender     = List.newBuilder[RenderNode]
  val toRemove     = List.newBuilder[ModelIdentifiable]
  var addedIsEmpty = true

  def addF(newMi: ModelIdentifiable): Unit                       =
    addedIsEmpty = false
    toRender += RenderNode(
      newMi,
      newMi.createIfNotInScene,
      PropDiff(newMi.createProps ::: newMi.props, Nil, Nil),
      rs.doRender(RenderChild.Empty, newMi.children.toList)
    )
  def existingF(old: RenderNode, newMi: ModelIdentifiable): Unit =
    toRender += includeToRender(old, newMi)

  def removeF(removed: RenderNode): Unit =
    if removed.mi.createIfNotInScene then
      if !removed.mi.leaveInSceneAfterRemoval then toRemove += removed.mi
    else toRender += includeToRender(removed, removed.mi.withChildren(Nil))

  def runDiff(prevRc: RenderChild, newItems: List[ModelIdentifiable]): Unit =
    val old = prevRc.toRender
    if prevRc.toRender.nonEmpty || newItems.nonEmpty then
      if old.sizeCompare(1) == 0 && newItems.sizeCompare(1) == 0 then diffMis1To1(old.head, newItems.head)
      else if old.sizeCompare(32) < 0 then diffMisSmall(old, newItems)
      else diffMisLarge(old, newItems)

  inline private def diffMis1To1(old: RenderNode, newMi: ModelIdentifiable): Unit =
    val oldMi = old.mi
    if oldMi.id == newMi.id then existingF(old, newMi)
    else
      addF(newMi)
      removeF(old)

  inline private def diffMisSmall(
      old: List[RenderNode],
      newItems: List[ModelIdentifiable]
  ): Unit =
    // newItems/oldItems is always a list, foreach is faster
    foreach(newItems): ni =>
      find(old, ni.id) match
        case null => addF(ni)
        case oi   => existingF(oi, ni)

    foreach(old): oi =>
      if !newItems.exists(_.id.equals(oi.mi.id)) then removeF(oi)

  private def find(l: List[RenderNode], id: String): RenderNode =
    var these = l
    while !these.isEmpty do
      if (these.head.mi.id.equals(id)) return these.head
      these = these.tail
    null

  inline private def diffMisLarge(
      old: List[RenderNode],
      newItems: List[ModelIdentifiable]
  ): Unit =
    // newItems/oldItems is always a list, foreach is faster
    val oldById = toMapFast(old)
    val newById = emptyQuickStringSet
    foreach(newItems): ni =>
      val oldO = oldById.get(ni.id)
      oldO match
        case Some(oi) =>
          newById += ni.id
          existingF(oi, ni)
        case None     => addF(ni)

    foreach(old): oi =>
      if !newById.contains(oi.mi.id) then removeF(oi)

  private def includeToRender(old: RenderNode, newMi: ModelIdentifiable): RenderNode =
    val oldMi = old.mi
    if newMi.unchanged then old.toUnchanged
    else if oldMi.unchanged then
      val rn = RenderNode(newMi, false, PropDiff(Nil, Nil, newMi.props), rs.doRender(old.children, newMi.children.toList))
      rn.setRenderNode(old.getRenderNode)
      rn
    else
      val propDiff = Diff.diffProps(oldMi.props, newMi.props)
      val rn       = RenderNode(newMi, false, propDiff, rs.doRender(old.children, newMi.children.toList))
      rn.setRenderNode(old.getRenderNode)
      rn

case class RenderNode(mi: ModelIdentifiable, create: Boolean, changedProps: PropDiff, children: RenderChild):
  @volatile private var renderNode: Any = null
  def setRenderNode(node: Any): Unit    =
    if !mi.leaveInSceneAfterRemoval then renderNode = node
  def getRenderNode: Any                = renderNode
  def toUnchanged: RenderNode           =
    val rn = copy(create = false, changedProps = PropDiff.Empty, children = children.copy(toRemove = Nil, canSkip = true))
    rn.setRenderNode(renderNode)
    rn

case class RenderChild(toRemove: List[ModelIdentifiable], toRender: List[RenderNode], canSkip: Boolean):
  def totalInstructions: Int        = toRemove.size + toRender.size + toRender.map(n => n.children.totalInstructions).sum
  def instructionStatistics(): Unit =
    if canSkip then () // render controller skips those
    else
      Statistics.inc("RenderChild.toRemove", toRemove.size)
      Statistics.inc("RenderChild.toRender", toRender.size)
      toRender.foreach: n =>
        n.children.instructionStatistics()

case class RenderInstructions(
    currFrame: List[ModelIdentifiable],
    toRender: RenderChild
):
  def totalInstructions: Int        = toRender.totalInstructions
  def instructionStatistics(): Unit = toRender.instructionStatistics()

object RenderInstructions:
  val Empty = RenderInstructions(Nil, RenderChild.Empty)

object RenderChild:
  val Empty = RenderChild(Nil, Nil, true)

import com.softwaremill.macwire.*
trait RenderStateBeans:
  lazy val renderState = wire[RenderState]

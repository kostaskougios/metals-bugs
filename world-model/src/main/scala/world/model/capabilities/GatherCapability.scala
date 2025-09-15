package world.model.capabilities

import org.easygame.maths.MathExt.max
import world.model.ResourceDef
import world.model.Types.DistanceInHexes
import world.model.Types.GatherSpeed

// drill speed ranges from 0 to 1
case class GatherCapability(gatherSpeedPerResource: Map[ResourceDef, GatherSpeed], range: DistanceInHexes) extends Capability:
  override def name = "Gather"

  override def isEmpty: Boolean = gatherSpeedPerResource.isEmpty

  val canGatherResources: List[ResourceDef]           = gatherSpeedPerResource.keys.toList
  val canGatherResourceIds                            = canGatherResources.map(_.id).toSet
  val gatherSpeedPerResourceId: Map[Int, GatherSpeed] = gatherSpeedPerResource.map: (rd, speed) =>
    (rd.id, speed)

  def +(c: GatherCapability): GatherCapability =
    val dspr = ResourceDef.All.map: r =>
      val speed = (gatherSpeedPerResource.getOrElse(r, 0.0) + c.gatherSpeedPerResource.getOrElse(r, 0.0)) / 2
      (r, speed)
    GatherCapability(dspr.filterNot(_._2 <= 0.0).toMap, max(range, c.range))

  override def asTable =
    CapabilityRowValue(
      CapabilityIcons.WorkRange,
      "Range (hexes)",
      range,
      "The range (in hexes) that this part can gather resources from."
    ) :: gatherSpeedPerResource.toList.map: (res, speed) =>
      CapabilityRowValue(res.icon, res.name, speed, s"How quickly it mines ${res.name}")

object GatherCapability:
  def summarize(caps: List[GatherCapability]): GatherCapability = caps.foldLeft(None)(_ + _)

  val None     = GatherCapability(Map.empty, 0)
  val MinDrill = GatherCapability(
    Map(
      ResourceDef.Iron  -> 1,
      ResourceDef.Coal  -> 3,
      ResourceDef.Stone -> 2
    ),
    1
  )

  val MinWood = GatherCapability(
    Map(
      ResourceDef.Wood -> 2
    ),
    2
  )

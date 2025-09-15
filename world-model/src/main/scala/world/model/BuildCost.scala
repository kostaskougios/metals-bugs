package world.model

import world.model.ResourceDef.*
import world.model.Types.*
final case class BuildCost(
    resources: List[ResourceCost],
    work: CostToBuild,
    money: Money
):
  export resources.*
  def +(c: BuildCost): BuildCost =
    val summed = ResourceDef.All.map: rd =>
      val c1 = resources.find(_.resource.id == rd.id).map(_.cost).getOrElse(0.0)
      val c2 = c.resources.find(_.resource.id == rd.id).map(_.cost).getOrElse(0.0)
      ResourceCost(rd, c1 + c2)
    BuildCost(summed.filter(_.cost > 0), work + c.work, money + c.money)

  def *(d: Double): BuildCost = BuildCost(resources.map(_ * d), work * d, money * d)
  def toSummaryString: String = s"BuildCost(work: $work, ${resources.map(r => s"${r.resource.name} : ${r.cost}")})"

object BuildCost:
  val Zero = BuildCost(Nil, 0, 0)

  def apply(wood: Double = 0, stone: Double = 0, iron: Double = 0, coal: Double = 0, work: Double = 1, money: Double): BuildCost =
    BuildCost(List(ResourceCost(Wood, wood), ResourceCost(Stone, stone), ResourceCost(Iron, iron), ResourceCost(Coal, coal)).filter(_.cost > 0), work, money)

  def sum(costs: Seq[BuildCost]): BuildCost = if costs.isEmpty then BuildCost.Zero else costs.reduce(_ + _)

case class ResourceCost(resource: ResourceDef, cost: Double):
  def *(d: Double): ResourceCost = copy(cost = cost * d)

trait HasCost:
  def cost: BuildCost

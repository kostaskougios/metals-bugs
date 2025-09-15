package world.model.capabilities

import game.collections.FastList.listOf
import game.utils.to2DigitDecimalPointString
import world.model.Types.ManufactureSpeed

case class ManufacturingCapability(manufacturingSpeed: ManufactureSpeed) extends Capability:
  override def name = "Manufacturing"

  override def isEmpty: Boolean = manufacturingSpeed <= 0.0

  override def asTable: List[CapabilityRow] = listOf(
    CapabilityRowValue(
      CapabilityIcons.ManufacturingSpeed,
      "Manufacturing speed",
      manufacturingSpeed.to2DigitDecimalPointString,
      "How fast can it manufacture items."
    )
  )

object ManufacturingCapability:
  val None = ManufacturingCapability(0)

  def summarize(caps: List[ManufacturingCapability]): ManufacturingCapability = ManufacturingCapability(caps.map(_.manufacturingSpeed).sum)

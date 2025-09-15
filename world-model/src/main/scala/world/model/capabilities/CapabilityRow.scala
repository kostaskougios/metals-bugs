package world.model.capabilities

import org.easygame.model.TextureDef

trait CapabilityRow
case class CapabilityRowHeader(
    name: String
) extends CapabilityRow

case class CapabilityRowValue[V](
    icon: TextureDef,
    name: String,
    value: V,
    hint: String
) extends CapabilityRow

package world.model

import game.model.Id
import world.model.design.EngineeringPartDef

case class Building(builderPartRef: PartInstanceRef, buildCoords: Coords) extends Id[Int, Building]:
  override def id = builderPartRef.id

  def builderPartDef(di: DesignInstance): EngineeringPartDef =
    val pi = di.ref(builderPartRef)
    pi.partDef.asInstanceOf[EngineeringPartDef]

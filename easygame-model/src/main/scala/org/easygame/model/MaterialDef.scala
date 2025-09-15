package org.easygame.model

final case class MaterialDef(resource: String /* godot res: resource */ ):
  val id: Int                             = ResourceTempIdGenerator.nextId()
  override def equals(that: Any): Boolean = that match
    case m: MaterialDef => id == m.id
    case _              => false
  override def hashCode(): Int            = id.hashCode()

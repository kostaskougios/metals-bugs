package world.model

import org.easygame.model.Model

object TroopsHitBoxes:
  val CollisionNodeNames                        = List("col", "col1", "col2", "col3", "col4")
  def toHitBoxModels(model: Model): List[Model] = {
    CollisionNodeNames.flatMap(model.findChildWithId)
  }

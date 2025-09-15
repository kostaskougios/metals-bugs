package world.model

import org.easygame.model.TextureDef

final case class Orders(
    markToFix: Boolean,
    attackOrder: AttackOrder,
    attackPart: AttackPart,
    lastTarget: Option[DiPiRef],
    logisticsPriority: Option[Int],
    building: Option[Building] = None,
    manufacture: Manufacture = Manufacture.Empty
)

object Orders:
  val Empty = Orders(false, AttackOrder.Closest, AttackPart.Body, None, None)

enum AttackOrder(val text: String, val icon: TextureDef):
  case Closest          extends AttackOrder("Closest", TextureDef("res://assets/images/closest-target.png"))
  case MostDangerous    extends AttackOrder("Most dangerous", TextureDef("res://assets/images/dangerous-enemy.png"))
  case EasiestToDestroy extends AttackOrder("Easiest to destroy", TextureDef("res://assets/images/easiest-to-destroy.png"))

enum AttackPart(val text: String, val icon: TextureDef):
  case Any     extends AttackPart("Any", TextureDef("res://assets/images/any-part.png"))
  case Body    extends AttackPart("Body", TextureDef("res://assets/images/body-part.png"))
  case Tracks  extends AttackPart("Tracks", TextureDef("res://assets/images/closest-target.png"))
  case Weapons extends AttackPart("Weapons", TextureDef("res://assets/images/closest-target.png"))

package game.model

trait Prop[Id]:
  def propTypeId: Id // unique per subclass of Prop

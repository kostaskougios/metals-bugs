package game.model

trait Key[K, V]:
  def key(v: V): K
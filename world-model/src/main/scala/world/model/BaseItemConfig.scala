package world.model

trait BaseItemConfig:
  def item: ItemLike[?]
  def max: Int

  def id: Int = item.id

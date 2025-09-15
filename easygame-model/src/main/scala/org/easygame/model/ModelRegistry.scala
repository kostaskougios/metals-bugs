package org.easygame.model

final class ModelRegistry(models: Iterable[Model]):
  private val byName                = models.map(m => (m.name, m)).toMap
  def exists(name: String): Boolean = byName.contains(name)
  def apply(name: String): Model    = byName(name)

object ModelRegistry:
  val Empty = ModelRegistry(Nil)

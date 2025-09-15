package world.model

import world.model.WorldBuilders.*

object MapExamples:
  val EmptyMap10x10                = map3D()
  val FlatGrassWorld10x10AtHeight1 = Map3D.empty(10, 10).fill(0, 0, 10, 10, 1, HexDef.Grass)

package world.model

import game.AbstractFunSuite
import world.model.WorldBuilders.*

class GridTest extends AbstractFunSuite:
  for
    x <- 5 to 7
    y <- 10 to 12
    z <- 15 to 17
  do
    test(s"toCoordsXZ($x,$y,$z)"):
      coords(x, y, z).toWorldXYZ.toCoordsXZ should be(coordsXZ(x, z))
    test(s"toCoords($x,$y,$z)"):
      coords(x, y, z).toWorldXYZ.toCoords should be(coords(x, y, z))
    test(s"toCoords($x,$y,$z) x adj"):
      coords(x, y, z).toWorldXYZ.addX(Grid.Dx / 3).toCoords should be(coords(x, y, z))
    test(s"toCoords($x,$y,$z) -x adj"):
      coords(x, y, z).toWorldXYZ.addX(-Grid.Dx / 3).toCoords should be(coords(x, y, z))
    test(s"toCoords($x,$y,$z) y adj"):
      coords(x, y, z).toWorldXYZ.addY(Grid.Dy / 3).toCoords should be(coords(x, y, z))
    test(s"toCoords($x,$y,$z) -y adj"):
      coords(x, y, z).toWorldXYZ.addY(-Grid.Dy / 3).toCoords should be(coords(x, y-1, z))
    test(s"toCoords($x,$y,$z) z adj"):
      coords(x, y, z).toWorldXYZ.addZ(Grid.Dz / 3).toCoords should be(coords(x, y, z))
    test(s"toCoords($x,$y,$z) -z adj"):
      coords(x, y, z).toWorldXYZ.addZ(-Grid.Dz / 3).toCoords should be(coords(x, y, z))

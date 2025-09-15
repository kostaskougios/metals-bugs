package org.easygame.model

import game.AbstractFunSuite
import org.easygame.maths.MathExt.Pi
import org.easygame.model.EasyGameModelBuilders.hitBox

class HitBoxTest extends AbstractFunSuite:
  test("isInside"):
    hitBox(Vector3d.Two, Vector3d.Zero, Vector3d.One).isInside(Vector3d(2.5, 2.5, 2.5)) should be(true)

  test("isInside rotated"):
    hitBox(Vector3d.Two, Vector3d.onY(Pi / 2), Vector3d(1, 1, 2)).isInside(Vector3d(1.5, 2.5, 2.5)) should be(true)

  test("isInside negative"):
    hitBox(Vector3d.Two, Vector3d.Zero, Vector3d.One).isInside(Vector3d(0.5, 2.5, 2.5)) should be(false)
    hitBox(Vector3d.Two, Vector3d.Zero, Vector3d.One).isInside(Vector3d(2.5, 0.5, 2.5)) should be(false)
    hitBox(Vector3d.Two, Vector3d.Zero, Vector3d.One).isInside(Vector3d(2.5, 2.5, 0.5)) should be(false)

  test("isInside bug 1"):
    val chassisHb = hitBox(
      Vector3d(1672.6481337055563, 51.243999934196474, 695.9189988020808),
      Vector3d(0.0, 1.5707963267948966, 0.0),
      Vector3d(5.506979942321777, 3.002609968185425, 17.03288984298706)
    )
    chassisHb.isInside(Vector3d(1679.5747, 51.0868, 695.5693)) should be(true)

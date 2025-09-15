package org.easygame.model

import game.AbstractFunSuite
import org.easygame.maths.MathExt.HalfPi

class Vector3dTest extends AbstractFunSuite:
  test("~= positive"):
    (Vector3d(2, 4, 8) ~= (Vector3d(2.1, 4.1, 8.1), 0.2)) should be(true)

  test("~= negative"):
    (Vector3d(2, 4, 8) ~= (Vector3d(2.1, 4.1, 8.1), 0.1)) should be(false)

  test("dSpeed"):
    Vector3d(1, 1, 1).dSpeed(Vector3d(2, 3, 4), 1) should be((Vector3d(1.0 / 3.0, 2.0 / 3.0, 1)), 3)

  test("rotated"):
    (Vector3d(2, 4, 8).positionRotated(Vector3d(0, HalfPi, 0)) ~= (Vector3d(8, 4, -2), 0.01)) should be(true)

  test("stepsToPassBy"):
    Vector3d(5, 5, 5).stepsToPassBy(Vector3d(10, 10, 10), Vector3d(1, 1, 1)) should be(5)

  test("stepsToPassBy other direction"):
    Vector3d(10, 10, 10).stepsToPassBy(Vector3d(5, 5, 5), Vector3d(-1, -1, -1)) should be(5)

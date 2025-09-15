package org.easygame.model

import game.AbstractFunSuite
import org.easygame.maths.MathExt.Pi
import org.easygame.model.EasyGameModelBuilders.hitBox

class HitBoxesTest extends AbstractFunSuite:
  test("hits"):
    val hb = hitBox(Vector3d.Two, Vector3d.Zero, Vector3d.One)
    val at = Vector3d(2.5, 2.5, 2.5)
    hb.isInside(at) should be(true)
    HitBoxes(Seq(hb)).hits(at) should be(Seq(hb))

  test("hits rotated"):
    val hb = hitBox(Vector3d.Two, Vector3d.onY(Pi / 2), Vector3d(1, 1, 2))
    HitBoxes(Seq(hb)).hits(Vector3d(1.5, 2.5, 2.5)) should be(Seq(hb))

  test("hits negative"):
    HitBoxes(Seq(hitBox(Vector3d.Two, Vector3d.Zero, Vector3d.One))).hits(Vector3d(0.9, 2.5, 2.5)) should be(Nil)
    HitBoxes(Seq(hitBox(Vector3d.Two, Vector3d.Zero, Vector3d.One))).hits(Vector3d(2.5, 0.9, 2.5)) should be(Nil)
    HitBoxes(Seq(hitBox(Vector3d.Two, Vector3d.Zero, Vector3d.One))).hits(Vector3d(2.5, 2.5, 0.9)) should be(Nil)

  test("raycast returns hits in hit order"):
    val hits = HitBoxes.raycast(Vector3d.Zero, Vector3d(1, 0.5, 0), 0.1): v =>
      if v == Vector3d(0.2, 0.1, 0) then List("hit1")
      else if v == Vector3d(0.4, 0.2, 0) then List("hit2")
      else Nil
    hits.toList should be(List("hit1", "hit2"))

  test("raycastFirstCollision returns hits in hit order"):
    val hits = HitBoxes.raycastFirstCollision(Vector3d.Zero, Vector3d(1, 0.5, 0), 0.1): v =>
      if v == Vector3d(0.2, 0.1, 0) then Some("hit1")
      else if v == Vector3d(0.4, 0.2, 0) then Some("hit2")
      else None
    hits should be(Option("hit1"))

  test("raycast is lazy"):
    val hits = HitBoxes.raycast(Vector3d.Zero, Vector3d(1, 0.5, 0), 0.1): v =>
      if v == Vector3d(0.2, 0.1, 0) then List("hit1")
      else if v == Vector3d(0.4, 0.2, 0) then fail("should not reach here")
      else Nil
    hits.take(1).toList should be(List("hit1"))

package org.easygame.util

import game.AbstractFunSuite
import org.easygame.model.EasyGameModelBuilders.vector3d
import org.easygame.view.PositionProp
import org.easygame.view.RotationProp

class DiffTest extends AbstractFunSuite:
  val p1  = PositionProp(vector3d())
  val p2  = RotationProp(vector3d(2))
  val p2c = RotationProp(vector3d(3))

  test("diffProps-add"):
    val d = Diff.diffProps(List(p1), List(p1, p2))
    d.added should be(Seq(p2))
    d.removed should be(Nil)
    d.updated should be(Nil) // props are not reapplied

  test("diffProps-1-same-prop type"):
    val d = Diff.diffProps(List(p1), List(p1))
    d.added should be(Nil)
    d.removed should be(Nil)
    d.updated should be(Nil) // props are not reapplied

  test("diffProps-1-same-prop type diff value"):
    val d = Diff.diffProps(List(p2), List(p2c))
    d.added should be(Nil)
    d.removed should be(Nil)
    d.updated should be(List(p2c)) // props are not reapplied

  test("diffProps-remove"):
    val d = Diff.diffProps(List(p1, p2), List(p1))
    d.added should be(Nil)
    d.removed should be(Seq(p2))
    d.updated should be(Nil)

  test("diffProps-1-add-and-remove"):
    val d = Diff.diffProps(List(p2), List(p1))
    d.added should be(List(p1))
    d.removed should be(Seq(p2))
    d.updated should be(Nil)

  test("diffProps-change"):
    val d = Diff.diffProps(List(p1, p2), List(p1, p2c))
    d.added should be(Nil)
    d.removed should be(Nil)
    d.updated.toSet should be(Set(p2c))

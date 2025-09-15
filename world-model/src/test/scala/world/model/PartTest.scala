package world.model
import game.AbstractFunSuite
import world.model.WorldBuilders.part

class PartTest extends AbstractFunSuite:
  test("trace depth 1"):
    val p = part(1)
    p.trace(p) should be(List(p))

  test("trace with depth 2"):
    val p2 = part(2)
    val p3 = part(3)
    val p1 = part(1, children = Seq(p2, p3))
    p1.trace(p2) should be(List(p1, p2))
    p1.trace(p3) should be(List(p1, p3))

  test("parentsOf depth 1"):
    val p = part(1)
    p.parentsOf(p) should be(Nil)

  test("parentsOf with depth 2"):
    val p2 = part(2)
    val p3 = part(3)
    val p1 = part(1, children = Seq(p2, p3))
    p1.parentsOf(p2) should be(List(p1))

  test("deleteInTree when part is the topmost part"):
    val p2 = part(2)
    val p3 = part(3)
    val p1 = part(1, children = Seq(p2, p3))
    p1 |- p1 should be(None)

  test("deleteInTree when part is a child"):
    val p2 = part(2)
    val p3 = part(3)
    val p1 = part(1, children = Seq(p2, p3))
    p1 |- p2 should be(Some(part(1, children = Seq(p3))))

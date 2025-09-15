package game.fibers

import game.fibers.RangeOps.fiberMap
import org.scalatest.funsuite.AnyFunSuiteLike
import org.scalatest.matchers.should.Matchers.*

class FiberRangeOpsTest extends AnyFunSuiteLike:
  test("range debug test"):
    val rangeSz = 4
    createRange(rangeSz).fiberMap(3, 0)(_ * 2) should be(createRange(rangeSz).map(_ * 2))
  for
    rangeSz              <- 2 to 20
    fibersNum            <- 1 to 10
    minSizeToParallelize <- Seq(0, 100)
  do
    test(s"range of size $rangeSz with $fibersNum fibers and minSizeToParallelize $minSizeToParallelize"):
      createRange(rangeSz).fiberMap(fibersNum, minSizeToParallelize)(_ * 2) should be(createRange(rangeSz).map(_ * 2))

  test("exception thrown by map function"):
    an[IllegalStateException] should be thrownBy:
      createRange(2).fiberMap[Int](4, 0)(throw IllegalStateException())

  def createRange(size: Int) =
    (-2 to size - 2)

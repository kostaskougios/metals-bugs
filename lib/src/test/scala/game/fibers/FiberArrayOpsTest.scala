package game.fibers

import game.fibers.ArrayOps.fiberMap
import game.fibers.ArrayOps.toArrayAndFiberMap
import org.scalatest.funsuite.AnyFunSuiteLike
import org.scalatest.matchers.should.Matchers.*

class FiberArrayOpsTest extends AnyFunSuiteLike:
  for
    rangeEnd             <- -10 to 20
    fibersNum            <- 1 to 10
    minSizeToParallelize <- Seq(0, 100)
  do
    test(s"range of size $rangeEnd with $fibersNum fibers and minSizeToFiberise $minSizeToParallelize"):
      createArray(rangeEnd).fiberMap(fibersNum, minSizeToParallelize)(_ * 2) should be(createArray(rangeEnd).map(_ * 2))
    test(s"range of size $rangeEnd with $fibersNum fibers and minSizeToFiberise $minSizeToParallelize with toArrayAndFiberMap"):
      createSeq(rangeEnd).toArrayAndFiberMap(fibersNum, minSizeToParallelize)(_ * 2) should be(createArray(rangeEnd).map(_ * 2))

  test("exception thrown by map function"):
    an[IllegalStateException] should be thrownBy:
      createArray(2).fiberMap[Int](4, 0)(throw IllegalStateException())

  def createArray(size: Int) =
    (-10 to size).toArray

  def createSeq(size: Int) =
    (-10 to size)

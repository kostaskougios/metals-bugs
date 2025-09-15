package world.generator

import org.scalatest.funsuite.AnyFunSuiteLike
import org.scalatest.matchers.should.Matchers.*

class RandomNumberGeneratorTest extends AnyFunSuiteLike:
  val rng0 = new RandomNumberGenerator:
    override def next() = 0.5

  val rng = RecordingRandomNumberGenerator()

  test("nextInt"):
    rng0.nextInt(10) should be(4)
  test("pickOne"):
    rng0.pickOne((1 to 10).map(_ * 2)) should be(10)

  test("nextInt includes all numbers up to maximum"):
    val all = (for _ <- 0 to 100000 yield RNG.nextInt(100)).toSet
    all should be((0 until 100).toSet)

  test("pickOne includes all items"):
    val s   = Seq(5, 10, 15)
    val all = (for _ <- 0 to 10000 yield rng.pickOne(s)).toSet
    all should be(Set(5, 10, 15))

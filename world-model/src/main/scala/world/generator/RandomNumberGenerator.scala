package world.generator

import scala.util.Random

import org.easygame.maths.MathExt.max

trait RandomNumberGenerator:
  /** Returns the next pseudorandom, uniformly distributed double value between 0.0 and 1.0 from this random number generator's sequence. Or a previously
    * generated one if this is a PreRecordedRandomNumberGenerator
    */
  def next(): Double

  /** Returns a pseudorandom, uniformly distributed int value between 0 (inclusive) and the specified value (exclusive), drawn from this random number
    * generator's sequence.
    */
  def nextInt(maximum: Int): Int =
    val r = max(0, next() - 0.0001)
    (maximum * r).toInt

  def nextBoolean: Boolean = nextInt(2) == 0

  def pickOne[T](s: Seq[T]): T =
    val idx = nextInt(s.size)
    s(idx)

object RNG extends RandomNumberGenerator:
  private val r               = Random()
  override def next(): Double = r.nextDouble()

class RecordingRandomNumberGenerator extends RandomNumberGenerator:
  private val r                   = Random()
  private var b                   = List.empty[Double]
  override def next()             =
    val n = r.nextDouble()
    b = n :: b
    n
  def allGenerated: Array[Double] = b.reverse.toArray

class PreRecordedRandomNumberGenerator(numbers: Array[Double]) extends RandomNumberGenerator:
  @volatile private var i = 0
  override def next()     =
    val n = numbers(i)
    i += 1
    n

  def allGenerated: Array[Double] = numbers

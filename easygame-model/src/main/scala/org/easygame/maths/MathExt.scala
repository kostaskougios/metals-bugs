package org.easygame.maths

import game.utils.Timings
import org.apache.commons.math3.util.FastMath
import org.easygame.maths.MathExt.PiBy180

object MathExt:
  val Pi: Double = math.Pi
  val HalfPi     = Pi / 2
  val QuarterPi  = Pi / 4
  val TwoPi      = Pi * 2
  val ThreePi    = Pi * 3
  val PiBy180    = Pi / 180

  private val Cos0            = math.cos(0)
  def cos(th: Double): Double =
    if th == 0.0 then Cos0
    else FastMath.cos(th)

  private val Sin0            = math.sin(0)
  def sin(th: Double): Double =
    if th == 0.0 then Sin0
    else FastMath.sin(th)

  def abs(f: Double): Double                       = math.abs(f)
  def abs(i: Int): Int                             = math.abs(i)
  def max(a: Int, b: Int): Int                     = math.max(a, b)
  def max(a: Long, b: Long): Long                  = math.max(a, b)
  def max(a: Double, b: Double): Double            = math.max(a, b)
  def max(a: Double, b: Double, c: Double): Double = math.max(math.max(a, b), c)
  def min(a: Double, b: Double): Double            = math.min(a, b)
  def min(a: Int, b: Int): Int                     = math.min(a, b)
  def min(a: Int, b: Int, c: Int): Int             = min(min(a, b), c)
  def min(a: Double, b: Double, c: Double): Double = min(min(a, b), c)
  def sqrt(a: Double): Double                      = FastMath.sqrt(a)
  def pow(a: Double, p: Double): Double            = FastMath.pow(a, p)
  def powOf2(a: Double): Double                    = a * a
  def powOf2(a: Int): Int                          = a * a

  def atan2(y: Double, x: Double): Double = math.atan2(y, x)

  def deg2rad(degrees: Double): Double                       = degrees * Pi / 180.0
  def clamp(value: Double, min: Double, max: Double): Double = math.max(min, math.min(max, value))

  def minAboveEqualZero(a: Double, b: Double): Double =
    val r = math.min(a, b)
    if r >= 0.0 then r else 0.0

extension (i: Int) def degreesToRadians: Double = i.toDouble * PiBy180

@main
def stressTestMath(): Unit =
  def runStressTest(times: Int): Unit = for i <- 1 to times do
    val x = 0.5 + i
    MathExt.cos(x)
    MathExt.cos(x)
    MathExt.cos(x)
    MathExt.cos(x)
    MathExt.cos(x)

  runStressTest(100000)
  Timings.logTime:
    runStressTest(100000000)

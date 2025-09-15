package game.collections

import java.util

import scala.compiletime.uninitialized
import scala.reflect.ClassTag

trait MutableArray2DCache[V]:
  def apply(x: Int, y: Int): V
  def add(x: Int, y: Int, value: V): Unit

object Array2DCache:
  def prepopulated[A: ClassTag](maxW: Int, maxH: Int, factory: (Int, Int) => A): (Int, Int) => A =
    val a = new Array[Array[A]](maxW)
    for i <- 0 until maxW do
      val ia = new Array[A](maxH)
      for j <- 0 until maxH do ia(j) = factory(i, j)
      a(i) = ia
    (i: Int, j: Int) => a(i)(j)

  def manuallyPopulate[V <: AnyRef: ClassTag](defaultValue: V): MutableArray2DCache[V]                   = ManuallyPopulate[V](defaultValue)
  def manuallyPopulateAllowingNegativeXY[V <: AnyRef: ClassTag](defaultValue: V): MutableArray2DCache[V] =
    new MutableArray2DCache[V]:
      private var positiveXY: ManuallyPopulate[V]         = uninitialized
      private var positiveXNegativeY: ManuallyPopulate[V] = uninitialized
      private var negativeXPositiveY: ManuallyPopulate[V] = uninitialized
      private var negativeXNegativeY: ManuallyPopulate[V] = uninitialized

      def neg(a: Int): Int = -a - 1

      override def apply(x: Int, y: Int): V =
        if x >= 0 then
          if y >= 0 then
            // x>0, y>0
            if positiveXY == null then positiveXY = ManuallyPopulate(defaultValue)
            positiveXY(x, y)
          else
            // x>0, y<0
            if positiveXNegativeY == null then positiveXNegativeY = ManuallyPopulate(defaultValue)
            positiveXNegativeY(x, neg(y))
        else if y >= 0 then
          // x<0, y>0
          if negativeXPositiveY == null then negativeXPositiveY = ManuallyPopulate(defaultValue)
          negativeXPositiveY(neg(x), y)
        else
          // x<0, y<0
          if negativeXNegativeY == null then negativeXNegativeY = ManuallyPopulate(defaultValue)
          negativeXNegativeY(neg(x), neg(y))

      override def add(x: Int, y: Int, value: V): Unit =
        if x >= 0 then
          if y >= 0 then
            // x>0, y>0
            if positiveXY == null then positiveXY = ManuallyPopulate(defaultValue)
            positiveXY.add(x, y, value)
          else
            // x>0, y<0
            if positiveXNegativeY == null then positiveXNegativeY = ManuallyPopulate(defaultValue)
            positiveXNegativeY.add(x, neg(y), value)
        else if y >= 0 then
          // x<0, y>0
          if negativeXPositiveY == null then negativeXPositiveY = ManuallyPopulate(defaultValue)
          negativeXPositiveY.add(neg(x), y, value)
        else
          // x<0, y<0
          if negativeXNegativeY == null then negativeXNegativeY = ManuallyPopulate(defaultValue)
          negativeXNegativeY.add(neg(x), neg(y), value)

private class ManuallyPopulate[V <: AnyRef: ClassTag](defaultValue: V) extends MutableArray2DCache[V]:
  private var a = Array.empty[Array[V]]

  override def add(x: Int, y: Int, value: V): Unit =
    if x >= a.length then a = util.Arrays.copyOf(a, (x + 1) * 2)
    var yA = a(x)
    if yA == null then
      yA = new Array[V]((y + 1) * 2)
      a(x) = yA
    else if y >= yA.length then
      yA = util.Arrays.copyOf[V](yA, (y + 1) * 2)
      a(x) = yA
    yA(y) = value

  override def apply(x: Int, y: Int) =
    if a.length <= x then defaultValue
    else
      val ax = a(x)
      if ax == null || ax.length <= y then defaultValue
      else
        val ay = ax(y)
        if ay == null then defaultValue else ay

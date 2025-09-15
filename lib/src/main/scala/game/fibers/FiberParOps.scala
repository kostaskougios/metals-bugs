package game.fibers

import scala.reflect.ClassTag

import game.fibers.FiberExecutor.NumOfCpuCores
import game.fibers.FiberExecutor.fiberExecutor

// note: heavily optimized
object ArrayOps:
  inline private def runUsingFibers[A, B](len: Int, numOfFibers: Int, a: Array[A], b: Array[B], op: A => B): Unit =
    val increments = len / numOfFibers
    val fibers     = for i <- 0 until numOfFibers yield fiberExecutor.submit:
      var j = i * increments
      val e = j + increments
      while j < e do
        b(j) = op(a(j))
        j += 1
    var i          = numOfFibers * increments
    while i < len do
      b(i) = op(a(i))
      i += 1
    fibers.awaitAll()

  extension [A](a: Array[A])
    def fiberMap[B: ClassTag](numOfFibers: Int = NumOfCpuCores, minSizeToParallelize: Int = 100)(op: A => B): Array[B]           =
      val len = a.length
      val b   = Array.ofDim[B](len)
      if len >= minSizeToParallelize then runUsingFibers(len, numOfFibers, a, b, op)
      else
        var idx = 0
        while idx < len do
          b(idx) = op(a(idx))
          idx += 1
      b
  extension [A: ClassTag](s: Seq[A])
    def toArrayAndFiberMap[B: ClassTag](numOfFibers: Int = NumOfCpuCores, minSizeToParallelize: Int = 100)(op: A => B): Array[B] =
      val len = s.length
      val b   = Array.ofDim[B](len)
      if len >= minSizeToParallelize then
        val a = s.toArray
        runUsingFibers(len, numOfFibers, a, b, op)
      else
        val it  = s.iterator
        var idx = 0
        while it.hasNext do
          b(idx) = op(it.next())
          idx += 1
      b

object RangeOps:
  extension (r: Range)
    def fiberMap[B: ClassTag](numOfFibers: Int = NumOfCpuCores * 2, minSizeToParallelize: Int = 100)(op: Int => B): Array[B] =
      val len = r.size
      val b   = Array.ofDim[B](len)
      val min = r.head
      if len >= minSizeToParallelize then
        val increments = len / numOfFibers
        val fibers     = for i <- 0 until numOfFibers yield fiberExecutor.submit:
          for j <- (i * increments) until (i + 1) * increments do b(j) = op(j + min)
        for i <- numOfFibers * increments until len do b(i) = op(i + min)
        fibers.awaitAll()
      else
        r.foreach: i =>
          b(i - min) = op(i)
      b

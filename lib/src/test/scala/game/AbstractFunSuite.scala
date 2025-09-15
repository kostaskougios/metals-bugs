package game

import java.io.File

import scala.reflect.ClassTag

import org.apache.commons.io.FileUtils
import org.scalatest.concurrent.Eventually
import org.scalatest.funsuite.AnyFunSuiteLike
import org.scalatest.matchers.should.Matchers
import org.scalatest.time.Millis
import org.scalatest.time.Span

abstract class AbstractFunSuite extends AnyFunSuiteLike with Eventually with Matchers:
  given PatienceConfig = PatienceConfig(timeout = Span(4000, Millis))

  def tmpDir: File                         = FileUtils.getTempDirectory
  extension [A](s: Seq[A])
    def allTyped[B <: A: ClassTag]: Seq[B] =
      s.collect:
        case b: B => b

  def scope(f: => Unit): Unit = f

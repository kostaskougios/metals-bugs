package world.model

import world.model.ReplayTime.Never

case class ReplayTime private (time: Int) extends Ordered[ReplayTime]:
  def compare(y: ReplayTime) = time - y.time

  def -(v: Int): ReplayTime                    = ReplayTime(time - v)
  def +(v: Int): ReplayTime                    = ReplayTime(time + v)
  def -(t: ReplayTime): ReplayTime             = ReplayTime(time - t.time)
  def >=(v: Int): Boolean                      = time >= v
  def >(v: Int): Boolean                       = time > v
  def <=(v: Int): Boolean                      = time <= v
  def <(v: Int): Boolean                       = time < v
  def %(v: Int): Int                           = time % v
  def isDefined: Boolean                       = time != Never.time
  def isAfter(t: ReplayTime, dt: Int): Boolean =
    val d = time - t.time
    isDefined && t.isDefined && d >= 0 && d < dt

object ReplayTime:
  val Never = new ReplayTime(-Int.MaxValue)
  val Start = new ReplayTime(0)

  def apply(time: Int) =
    if time == ReplayTime.Never.time then ReplayTime.Never else if time == 0 then Start else new ReplayTime(time)

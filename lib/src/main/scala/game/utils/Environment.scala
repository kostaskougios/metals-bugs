package game.utils

object Environment:
  val isDebug: Boolean = "on" == System.getProperty("EasygameDebug")

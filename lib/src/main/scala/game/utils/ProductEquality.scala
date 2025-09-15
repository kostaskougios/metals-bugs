package game.utils

object ProductEquality:
  def partialCompareIfEquals(a: Product, b: Product, dontCompareFields: Set[String]): Boolean =
    if a.getClass != b.getClass then throw new IllegalArgumentException(s"param 'a' is $a but 'b' is different type of $b")
    val notEquals = a.productElementNames
      .zip(a.productIterator.zip(b.productIterator))
      .exists:
        case (field, (av, bv)) =>
          if dontCompareFields(field) then false
          else av != bv
    !notEquals

  def createComparableListOfValues(a: Product, dontCompareFields: Set[String]): List[Any] =
    a.productElementNames
      .zip(a.productIterator)
      .filterNot: (field, _) =>
        dontCompareFields(field)
      .map: (_, value) =>
        value
      .toList

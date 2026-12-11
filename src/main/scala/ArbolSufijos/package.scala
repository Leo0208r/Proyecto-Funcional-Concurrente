package object ArbolSufijos {

  // Definiendo otra estructura para manipular Seq[Seq[Char]]
  abstract class Trie

  case class Nodo(car: Char, marcada: Boolean, hijos: List[Trie]) extends Trie

  case class Hoja(car: Char, marcada: Boolean) extends Trie

  def raiz(t: Trie): Char = {
    t match {
      case Nodo(c, _, _) => c
      case Hoja(c, _)    => c
    }
  }

  def cabezas(t: Trie): Seq[Char] = {
    t match {
      case Nodo(_, _, lt) => lt.map(t => raiz(t))
      case Hoja(c, _)     => Seq[Char](c)
    }
  }

  def pertenece(s: Seq[Char], t: Trie): Boolean = {
    (s, t) match {
      case (Seq(), Nodo(_, marcada, _)) => marcada
      case (Seq(), Hoja(_, marcada))    => marcada

      case (_ +: _, Hoja(_, _)) => false

      case (c +: resto, Nodo(_, _, hijos)) =>
        hijos.find(hijo => raiz(hijo) == c) match {
          case None       => false
          case Some(hijo) => pertenece(resto, hijo)
        }
    }
  }

  def crearRama(seq: Seq[Char]): Trie = {
    seq match {
      case Seq(c)     => Hoja(c, true)
      case c +: resto => Nodo(c, false, List(crearRama(resto)))
    }
  }

  def adicionar(s: Seq[Char], t: Trie): Trie = {
    t match {

      case Hoja(car, marcada) =>
        adicionar(s, Nodo(car, marcada, Nil))

      case Nodo(car, marcada, hijos) =>
        s match {

          case Seq() =>
            Nodo(car, true, hijos)

          case Seq(c) =>
            if (hijos.exists(h => raiz(h) == c)) {
              Nodo(car, marcada, hijos.map {
                case Nodo(ch, _, nietos) if ch == c => Nodo(ch, true, nietos)
                case Hoja(ch, _) if ch == c        => Hoja(ch, true)
                case otro                           => otro
              })
            } else {
              Nodo(car, marcada, Hoja(c, true) :: hijos)
            }

          case c +: resto =>
            if (hijos.exists(h => raiz(h) == c)) {
              Nodo(
                car,
                marcada,
                hijos.map(h =>
                  if (raiz(h) == c) adicionar(resto, h)
                  else h
                )
              )
            } else {
              Nodo(car, marcada, crearRama(s) :: hijos)
            }
        }
    }
  }

  def arbolDeSufijos(ss: Seq[Seq[Char]]): Trie = {
    val sufijos = ss.flatMap(g => g.tails).filter(_.nonEmpty)

    sufijos.foldLeft[Trie](Nodo(' ', false, Nil)) {
      (acc, n) => adicionar(n, acc)
    }
  }

}
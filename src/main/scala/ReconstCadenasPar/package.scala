import common._
import scala.collection.parallel.CollectionConverters._
import Oraculo._
import ArbolSufijos._

package object ReconstCadenasPar {

  def reconstruirCadenaIngenuoPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
    // Usa paralelismo de tareas
    ???
  }

  def reconstruirCadenaMejoradoPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
    // Usa paralelismo de tareas y/o datos
    ???
  }

  def reconstruirCadenaTurboPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
    // n es potencia de 2
    // Usa paralelismo de tareas y/o datos
    ???
  }

  def reconstruirCadenaTurboMejoradaPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
    def filtrarPar(partes: Seq[Seq[Char]], todas: Seq[Seq[Char]], k: Int): Seq[Seq[Char]] =
      if (partes.length <= umbral) {
        for {
          a <- partes
          b <- todas
          s = a ++ b
          if (0 to s.length - k).map(i => s.drop(i).take(k)).forall(todas.contains(_))
        } yield s
      } else {
        val mitad = partes.length / 2
        val (izq, der) = parallel(
          filtrarPar(partes.take(mitad), todas, k),
          filtrarPar(partes.drop(mitad), todas, k))
        izq ++ der
      }
    def filtrarOraculoPar(candidatas: Seq[Seq[Char]]): Seq[Seq[Char]] =
      if (candidatas.length <= umbral) candidatas.filter(o)
      else {
        val mitad = candidatas.length/2
        val (izq, der) = parallel(
          filtrarOraculoPar(candidatas.take(mitad)),
          filtrarOraculoPar(candidatas.drop(mitad)))
        izq ++ der
      }
    def recursion(k: Int, sc: Seq[Seq[Char]]): Seq[Char] = {
      if (k == n) sc.head
      else {
        val candidatas = filtrarPar(sc,sc,k)
        val confirmadas = filtrarOraculoPar(candidatas)
        recursion(k * 2, confirmadas)
      }
    }
    recursion(1, alfabeto.filter(c => o(Seq(c))).map(x => Seq(x)))
  }

  def reconstruirCadenaTurboAceleradaPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
  def bucle(sc: Seq[Seq[Char]], k: Int): Seq[Char] = {
    if (k == n) sc.head
    else {
      val trie = arbolDeSufijos(sc)
      val siguienteSc =
        if (sc.length >= umbral) {
          val candidatas = for {
            s1 <- sc.par
            s2 <- sc
            s = s1 ++ s2
            if s.sliding(k).forall(sub => pertenece(sub, trie))
          } yield s
          candidatas.filter(o).seq
        } else {
          val candidatas = for {
            s1 <- sc
            s2 <- sc
            s = s1 ++ s2
            if s.sliding(k).forall(sub => pertenece(sub, trie))
          } yield s
          candidatas.filter(o)
        }
      bucle(siguienteSc, 2 * k)
    }
  }

  val sc1 = alfabeto.map(c => Seq(c)).filter(o)
  bucle(sc1, 1)
}
}
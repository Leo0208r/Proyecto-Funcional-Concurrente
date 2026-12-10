import common._
import scala.collection.parallel.CollectionConverters._
import Oraculo._
import ArbolSufijos._

package object ReconstCadenasPar {

  def reconstruirCadenaIngenuoPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
    def generarCadenas(i: Int, sc: Seq[Char]): Seq[Seq[Char]] = {
      if (i == n) Seq(sc)
      else for {
        a <- alfabeto
        s <- generarCadenas(i + 1, sc :+ a)
      } yield s
    }

    def buscarConOraculo(cands: Seq[Seq[Char]]): Option[Seq[Char]] = {
      if (cands.size <= umbral) cands.find(o)
      else {
        val mid = cands.size / 2
        val (izq, der) = cands.splitAt(mid)
        val (resIzq, resDer) = parallel(buscarConOraculo(izq), buscarConOraculo(der))
        resIzq.orElse(resDer)
      }
    }

    if (n <= 0) Seq()
    else {
      val candidatas = generarCadenas(0, Seq())
      buscarConOraculo(candidatas).getOrElse(Seq())
    }
  }

  def reconstruirCadenaMejoradoPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
    def generarCandidatas(subSc: Seq[Seq[Char]]): Seq[Seq[Char]] = {
      if (subSc.size <= umbral) {
        for {
          prev <- subSc
          a <- alfabeto
        } yield prev :+ a
      } else {
        val mid = subSc.size / 2
        val (izq, der) = subSc.splitAt(mid)
        val (cIzq, cDer) = parallel(generarCandidatas(izq), generarCandidatas(der))
        cIzq ++ cDer
      }
    }

    def filtrarConOraculo(cands: Seq[Seq[Char]]): Seq[Seq[Char]] = {
      if (cands.size <= umbral) cands.filter(o)
      else {
        val mid = cands.size / 2
        val (izq, der) = cands.splitAt(mid)
        val (fIzq, fDer) = parallel(filtrarConOraculo(izq), filtrarConOraculo(der))
        fIzq ++ fDer
      }
    }

    def bucle(k: Int, sc: Seq[Seq[Char]]): Seq[Char] = {
      if (k == n) sc.headOption.getOrElse(Seq())
      else {
        val candidatas = generarCandidatas(sc)
        val confirmadas = filtrarConOraculo(candidatas)
        bucle(k + 1, confirmadas)
      }
    }

    if (n <= 0) Seq()
    else bucle(0, Seq(Seq()))
  }

  def reconstruirCadenaTurboPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
    // n es potencia de 2
    // Usa la propiedad de que si s = s1 ++ s2 entonces s1 y s2 también son subsecuencias de s
    def combinarPares(izqSc: Seq[Seq[Char]], totalSc: Seq[Seq[Char]]): Seq[Seq[Char]] = {
      if (izqSc.size <= umbral) {
        for {
          s1 <- izqSc
          s2 <- totalSc
        } yield s1 ++ s2
      } else {
        val mid = izqSc.size / 2
        val (p1, p2) = izqSc.splitAt(mid)
        val (r1, r2) = parallel(combinarPares(p1, totalSc), combinarPares(p2, totalSc))
        r1 ++ r2
      }
    }

    def filtrarConOraculo(cands: Seq[Seq[Char]]): Seq[Seq[Char]] = {
      if (cands.size <= umbral) cands.filter(o)
      else {
        val mid = cands.size / 2
        val (izq, der) = cands.splitAt(mid)
        val (fIzq, fDer) = parallel(filtrarConOraculo(izq), filtrarConOraculo(der))
        fIzq ++ fDer
      }
    }

    def bucle(k: Int, sc: Seq[Seq[Char]]): Seq[Char] = {
      if (k > n) sc.headOption.getOrElse(Seq())
      else {
        val candidatas = combinarPares(sc, sc)
        val confirmadas = filtrarConOraculo(candidatas)
        bucle(k * 2, confirmadas)
      }
    }

    if (n <= 0) Seq()
    else {
      val sc1 = alfabeto.map(c => Seq(c)).filter(o)
      bucle(2, sc1)
    }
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
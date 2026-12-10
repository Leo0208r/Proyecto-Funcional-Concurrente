import ArbolSufijos._
import Oraculo._

package object ReconstCadenas {

  def reconstruirCadenaIngenuo(n: Int, o: Oraculo): Seq[Char] = {
    def generarCadenas(i: Int, sc: Seq[Char]): Seq[Seq[Char]] = {
      if (i == n) Seq(sc)
      else for {
        a <- alfabeto
        s <- generarCadenas(i+1, sc:+a)
      } yield s
    }

    generarCadenas(0, Seq()).find(o) match {
      case Some(cadena) => cadena
      case None         => Seq()
    }
  }

  def reconstruirCadenaMejorado(n: Int, o: Oraculo): Seq[Char] = {

    def bucle(k: Int, sc: Seq[Seq[Char]]): Seq[Char] = {
      if (k == n) sc.headOption.getOrElse(Seq())
      else {
        val candidatas = for {
          prev <- sc
          a <- alfabeto
        } yield prev :+ a
        val confirmadas = candidatas.filter(o)
        bucle(k+1, confirmadas)
      }
    }

    bucle(0, Seq(Seq()))
  }

  def reconstruirCadenaTurbo(n: Int, o: Oraculo): Seq[Char] = {
    // n es potencia de 2
    // Usa la propiedad de que si s = s1 ++ s2 entonces s1 y s2 también son subsecuencias de s
    def bucle(k: Int, sc: Seq[Seq[Char]]): Seq[Char] = {
      if (k > n) sc.headOption.getOrElse(Seq())
      else {
        val candidatas = for {
          s1 <- sc
          s2 <- sc
        } yield s1 ++ s2
        val confirmadas = candidatas.filter(o)
        bucle(k * 2, confirmadas)
      }
    }

    if (n <= 0) Seq()
    else {
      val sc1 = alfabeto.map(c => Seq(c)).filter(o)
      bucle(2, sc1)
    }
  }

  def reconstruirCadenaTurboMejorada(n: Int, o: Oraculo): Seq[Char] = {
    def filtrar(Sc: Seq[Seq[Char]], k: Int):Seq[Seq[Char]] = {
      for {
        a <- Sc
        b <- Sc
        s= a ++ b
        if (0 to s.length - k).map(i => s.drop(i).take(k)).forall(Sc.contains(_))
      } yield s
    }
    def recursion(k: Int, sc: Seq[Seq[Char]]): Seq[Char] = {
      if (k==n) sc.head
      else{
        val candidatas= filtrar(sc,k)
        val confirmadas=candidatas.filter(o)
        recursion(k*2,confirmadas)
      } 
    }
    recursion(1,alfabeto.filter(c => o(Seq(c))).map(x => Seq(x)))
  }

  def reconstruirCadenaTurboAcelerada(n: Int, o: Oraculo): Seq[Char] = {
  def bucle(sc: Seq[Seq[Char]], k: Int): Seq[Char] = {
    if (k == n) sc.head
    else {
      val trie = arbolDeSufijos(sc)
      val candidatas = for {
        s1 <- sc
        s2 <- sc
        s = s1 ++ s2
        if s.sliding(k).forall(sub => pertenece(sub, trie))
      } yield s
      val siguienteSc = candidatas.filter(o)
      bucle(siguienteSc, 2 * k)
    }
  }

  val sc1 = alfabeto.map(c => Seq(c)).filter(o)
  bucle(sc1, 1)
}
}
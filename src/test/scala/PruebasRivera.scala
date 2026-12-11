import Oraculo.*
import ReconstCadenas.*
import ReconstCadenasPar.*
import scala.util.Random

object PruebasRivera {

  def secAlAzar(long: Int): Seq[Char] =
    Seq.fill(long)(alfabeto(Random.nextInt(4)))

  def medir[T](f: => T): (T, Long) = {
    val t0 = System.nanoTime()
    val r = f
    (r, (System.nanoTime() - t0) / 1000000)
  }

  def main(args: Array[String]): Unit = {
    val s4 = secAlAzar(4)
    val s8 = secAlAzar(8)
    val o4 = crearOraculo(1)(s4)
    val o8 = crearOraculo(1)(s8)

    println(s"Esperado n=4: $s4")
    println(s"Ingenuo:     ${medir(reconstruirCadenaIngenuo(4, o4))}")
    println(s"IngenuoPar:  ${medir(reconstruirCadenaIngenuoPar(4)(4, o4))}")
    println(s"Esperado n=8: $s8")
    println(s"Mejorado:    ${medir(reconstruirCadenaMejorado(8, o8))}")
    println(s"MejoradoPar: ${medir(reconstruirCadenaMejoradoPar(4)(8, o8))}")
    println(s"Turbo:       ${medir(reconstruirCadenaTurbo(8, o8))}")
    println(s"TurboPar:    ${medir(reconstruirCadenaTurboPar(4)(8, o8))}")
  }
}

object PruebasCasosIA {

  def verificar(nombre: String, obtenido: Seq[Char], esperado: Seq[Char]): Unit = {
    val estado = if (obtenido == esperado) "OK   " else "FALLO"
    println(s"[$estado] $nombre -> ${obtenido.mkString} (esperado ${esperado.mkString})")
  }

  def main(args: Array[String]): Unit = {

    // Caso 1: cadena minima, n = 1
    println("--- Caso 1: n = 1 ---")
    val s1 = Seq('g')
    val o1 = crearOraculo(1)(s1)
    verificar("Ingenuo",     reconstruirCadenaIngenuo(1, o1),       s1)
    verificar("Mejorado",    reconstruirCadenaMejorado(1, o1),      s1)
    verificar("Turbo",       reconstruirCadenaTurbo(1, o1),         s1)
    verificar("IngenuoPar",  reconstruirCadenaIngenuoPar(1)(1, o1), s1)
    verificar("MejoradoPar", reconstruirCadenaMejoradoPar(1)(1, o1), s1)
    verificar("TurboPar",    reconstruirCadenaTurboPar(1)(1, o1),   s1)

    // Caso 2: un solo simbolo repetido, n = 4
    println("--- Caso 2: aaaa ---")
    val s2 = Seq('a', 'a', 'a', 'a')
    val o2 = crearOraculo(1)(s2)
    verificar("Mejorado",    reconstruirCadenaMejorado(4, o2),       s2)
    verificar("Turbo",       reconstruirCadenaTurbo(4, o2),          s2)
    verificar("MejoradoPar", reconstruirCadenaMejoradoPar(1)(4, o2), s2)
    verificar("TurboPar",    reconstruirCadenaTurboPar(1)(4, o2),    s2)

    // Caso 3: concatenar subcadenas validas no garantiza una subcadena valida
    println("--- Caso 3: acac ---")
    val s3 = Seq('a', 'c', 'a', 'c')
    val o3 = crearOraculo(1)(s3)
    verificar("Turbo",    reconstruirCadenaTurbo(4, o3),       s3)
    verificar("TurboPar", reconstruirCadenaTurboPar(1)(4, o3), s3)
    // Candidatas de longitud 4 que el oraculo debe rechazar
    val rechazadas = Seq("acca", "caac", "caca").map(_.toSeq)
    println(s"Oraculo rechaza acca, caac, caca: ${rechazadas.forall(c => !o3(c))}")

    // Caso 4: independencia del umbral
    println("--- Caso 4: umbral 1, 4 y 1000 ---")
    val s4 = Seq('g', 'a', 'a', 't', 'c', 'c', 'a', 'g')
    val o4 = crearOraculo(1)(s4)
    for (u <- Seq(1, 4, 1000)) {
      verificar(s"MejoradoPar umbral=$u", reconstruirCadenaMejoradoPar(u)(8, o4), s4)
      verificar(s"TurboPar umbral=$u",    reconstruirCadenaTurboPar(u)(8, o4),    s4)
    }
  }
}
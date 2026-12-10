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
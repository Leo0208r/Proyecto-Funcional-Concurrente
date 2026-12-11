# Reconstrucción de cadenas (PRC)

Proyecto de curso de Fundamentos de Programación Funcional y Concurrente,
Escuela de Ingeniería de Sistemas y Computación, Universidad del Valle.

**Autores:** [Joan Rivera], [Leonardo Rosero], [Santiago Torrez]

El proyecto reconstruye una cadena de ADN `S` de longitud `n` sobre el alfabeto
`{a, c, g, t}` haciendo preguntas a un oráculo `Ψ_S(s)`, que responde si `s` es
subcadena de `S`. Hay cinco algoritmos, cada uno con versión secuencial y paralela.

## Requisitos

- JDK 17 o superior
- sbt
- Scala 3.9.0 (según `build.sbt`)
- Dependencia `scala-parallel-collections`. Los paquetes paralelos importan
  `scala.collection.parallel.CollectionConverters._`. [Verificar que esté en `build.sbt`]

## Estructura

```
src/main/scala/
├── ArbolSufijos/        trie y árbol de sufijos
├── common/              task y parallel (provisto por el curso)
├── Oraculo/             alfabeto, tipo Oraculo y crearOraculo (provisto)
├── ReconstCadenas/      versiones secuenciales
└── ReconstCadenasPar/   versiones paralelas
src/test/scala/
├── PruebasRivera.scala  verificación y tiempos básicos, y casos de prueba
└── Pruebas.sc           banco de pruebas con tablas de tiempos
```

## Paquetes y funciones

| Paquete | Funciones |
|---|---|
| `ArbolSufijos` | `pertenece`, `adicionar`, `arbolDeSufijos` (y los tipos `Trie`, `Nodo`, `Hoja`) |
| `ReconstCadenas` | `reconstruirCadenaIngenuo`, `reconstruirCadenaMejorado`, `reconstruirCadenaTurbo`, `reconstruirCadenaTurboMejorada`, `reconstruirCadenaTurboAcelerada` |
| `ReconstCadenasPar` | las mismas cinco con sufijo `Par`, con firma `f(umbral: Int)(n: Int, o: Oraculo)` |

**Notas de uso**

- Las versiones Turbo, TurboMejorada y TurboAcelerada exigen que `n` sea potencia de 2.
- En las versiones paralelas, `umbral` es el tamaño de colección a partir del cual
  deja de dividirse en tareas. Debe ser `>= 1`; con `umbral <= 0` la división
  recursiva puede no terminar.
- El resultado de cada versión paralela coincide con el de su versión secuencial.

## Cómo ejecutar

Desde la raíz del proyecto, en la terminal de sbt:

```
compile
Test/runMain PruebasRivera       # verifica las versiones simples y mide tiempos
Test/runMain PruebasCasosIA      # casos de prueba (cada línea sale [OK] o [FALLO])
```

Ejemplo de uso en código:

```scala
import Oraculo.*
import ReconstCadenas.*
import ReconstCadenasPar.*

val s = Seq('g','a','a','t','c','c','a','g')
val o = crearOraculo(1)(s)          // 1 ms de costo por consulta
reconstruirCadenaTurbo(8, o)        // List(g, a, a, t, c, c, a, g)
reconstruirCadenaTurboPar(4)(8, o)  // mismo resultado, con paralelismo
```

`Pruebas.sc` es un worksheet de IntelliJ. Con Scala 3.9.0 el modo REPL falla
(`NoClassDefFoundError: dotty/tools/repl/ReplDriver`); cámbialo a **Plain** en
*Settings → Languages & Frameworks → Scala → Worksheet*.

## Técnicas usadas

- Estructuras inmutables: `Seq[Seq[Char]]` y `Trie` como jerarquía de `case class`.
- Recursión (de cola en Mejorado y Turbo), pattern matching, expresiones `for`
  y funciones de orden superior (`filter`, `find`, `flatMap`, `foldLeft`).
- Paralelismo de tareas con `parallel`, dividiendo las colecciones por `umbral`.
- Paralelismo de datos con `.par` en `TurboAceleradaPar`.

## Entrega

El informe en PDF, los cinco paquetes y este archivo se empaquetan en un único
archivo comprimido con los apellidos de los autores.

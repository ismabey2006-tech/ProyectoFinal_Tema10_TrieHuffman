# Proyecto Final - Tema 10: Trie y codificación de Huffman

Aplicación de consola (USFQ, Estructuras de Datos) que carga documentos de
texto, indexa las **palabras de su contenido** en un Trie para búsqueda por
prefijo, y comprime/descomprime documentos con codificación de Huffman.

## Estructura

```
ProyectoFinal_Tema10_TrieHuffman/
├── src/
│   ├── TDA/                              (copia íntegra de los TDAs del curso, sin modificar)
│   └── com/usfq/proyectofinal/
│       ├── modelo/Documento.java
│       ├── estructuras/trie/NodoTrie.java, TrieDocumentos.java
│       ├── estructuras/huffman/NodoHuffman.java, CodificadorHuffman.java
│       └── app/Main.java
├── bin/            (clases compiladas)
├── ejemplos/        documento1.txt, documento2.txt (para probar el menú)
└── README.md
```

`src/TDA` es una **copia** de `C:\Users\ismab\eclipse-workspace\ED_2026010\src\TDA`
(no se modificó el original). Se copió completa, sin `module-info.java`, para
que el proyecto sea autocontenido y compilable con `javac` o desde VS Code
sin depender del proyecto de Eclipse.

## TDAs del curso reutilizados

| Necesidad | TDA usado | Dónde |
|---|---|---|
| Mapa | `TDA.Map` / `TDA.ChainHashMap` | hijos del Trie, frecuencias y códigos de Huffman, resultados de búsqueda |
| Lista | `TDA.DoublyLinkedList` | documentos asociados a una palabra, lista de documentos cargados en `Main` |
| Cola de prioridad mínima | `TDA.PriorityQueue` / `TDA.HeapPriorityQueue` | construcción del árbol de Huffman |

No se usó `HashMap`, `ArrayList` ni `PriorityQueue` de `java.util` en ningún
punto donde existiera un TDA del curso adecuado.

## Decisiones de diseño que vale la pena poder explicar en clase

1. **Normalización de palabras**: minúsculas + se quitan tildes de vocales
   (á,é,í,ó,ú,ü → a,e,i,o,u). La **ñ se conserva** porque es una letra propia
   del español, no una "n con tilde" (ver `TrieDocumentos.quitarTilde`).
   Los signos de puntuación y espacios nunca son parte de una palabra; solo
   delimitan dónde empieza y termina cada token. El contenido original del
   documento (con tildes, mayúsculas y signos) nunca se altera; solo se usa
   una copia normalizada para construir las claves del Trie.

2. **`DoublyLinkedList.find()` no es confiable para "¿contiene este elemento?"**.
   Al leerlo se nota que nunca devuelve `null`: para lista vacía devuelve el
   nodo `header`, y cuando el elemento buscado no está presente devuelve el
   último nodo real sin comparar su contenido. No se modificó ese archivo
   (es un TDA del curso); en su lugar:
   - `TrieDocumentos.indexarDocumento` evita duplicados en el origen,
     registrando por documento qué palabras normalizadas ya se procesaron,
     así nunca se llama dos veces `agregarDocumento` para el mismo par
     (palabra, documento).
   - Cualquier recorrido de solo lectura de una `DoublyLinkedList` (por
     ejemplo, para pasar sus documentos a un `Map` de resultados, o para
     listar/buscar documentos en `Main`) se hace con el patrón seguro
     `removeFirst()` + `addLast()` dentro de un ciclo de tamaño fijo
     (`size()` iteraciones): cada elemento se retira y se reinserta de
     inmediato, dejando la lista intacta.

3. **`AbstractHashMap` usa una función de hash con `scale`/`shift`
   aleatorios por instancia** (ver su constructor). Esto significa que el
   orden de iteración de un `Map` (p. ej. `frecuencias.keySet()`) puede
   variar entre dos instancias distintas de `ChainHashMap` — como la que
   arma las frecuencias al comprimir y la que se reconstruye al
   descomprimir. Si dos símbolos tienen la misma frecuencia, insertarlos en
   distinto orden en la cola de prioridad produciría árboles de Huffman con
   formas distintas (y por lo tanto códigos distintos), rompiendo la
   recuperación exacta del texto. Por eso `CodificadorHuffman.construirArbol`
   ordena los símbolos por código de carácter **antes** de insertarlos en la
   cola de prioridad: así el árbol construido depende solo del mapa de
   frecuencias (contenido), nunca del orden interno aleatorio del `Map` que
   lo entregó.

4. **Formato del archivo comprimido** (binario, no texto con "0"/"1"):
   ```
   int   numeroDeSimbolosDistintos
   por cada símbolo: char simbolo (2 bytes) + int frecuencia (4 bytes)
   int   totalDeBitsCodificados
   bits empaquetados en bytes (8 bits por byte; el último byte puede
        tener relleno, que se ignora gracias a totalDeBitsCodificados)
   ```
   Al descomprimir se reconstruyen las frecuencias y, con el punto 3
   garantizado, el mismo árbol — así el archivo puede descomprimirse en
   otra ejecución (incluso en otra sesión de VS Code) sin depender de
   ningún estado en memoria del programa que lo comprimió.

5. **Casos especiales de Huffman**: texto vacío (0 símbolos, 0 bits, archivo
   mínimo) y texto con un único símbolo distinto (el árbol es una sola hoja;
   se le asigna el código "0" para que cada ocurrencia use al menos un bit).

6. **Métricas**: `Documento` guarda el tamaño original en bytes (UTF-8) y el
   tamaño del archivo comprimido **completo, incluidos sus metadatos**
   (porque se mide `datosComprimidos.length`, el arreglo que ya incluye la
   tabla de frecuencias). El porcentaje de ahorro puede ser negativo en
   documentos pequeños; el programa lo advierte explícitamente en el menú de
   compresión.

7. **Separación de responsabilidades**: `Documento`, `NodoTrie`,
   `TrieDocumentos`, `NodoHuffman` y `CodificadorHuffman` no usan
   `System.out` ni `Scanner`. Toda la interacción con el usuario y el manejo
   de archivos (lectura de `.txt`, escritura/lectura de `.huff`) está en
   `Main`. No se encontró consigna/rúbrica del profesor en el espacio de
   trabajo que exigiera una controladora separada, así que se mantuvo la
   estructura fija pedida (sin agregar clases adicionales).

## ⚠️ Estado de verificación

Esta máquina solo tiene instalado un **JRE 1.8** (`java -version` →
`1.8.0_411`), sin `javac` en el PATH (Eclipse compila con su propio
compilador interno, no con `javac` del sistema). **No se pudo compilar ni
ejecutar el proyecto en esta sesión** para confirmar en la práctica la
inserción, la búsqueda sin duplicados y la recuperación exacta tras
comprimir/descomprimir; el código fue revisado línea por línea contra las
firmas reales de los TDAs, pero usted debe compilarlo y probarlo antes de
entregarlo. El código usa únicamente API disponible desde Java 7/8 en
adelante (no requiere Java 11+), así que debería funcionar con cualquier JDK
moderno que instale.

Lista de pruebas sugeridas (usando `ejemplos/documento1.txt` y
`ejemplos/documento2.txt`):

1. Cargar ambos documentos (opción 1).
2. Listarlos (opción 2) y confirmar los tamaños en bytes.
3. Buscar por prefijo "prog" → debe devolver solo documento1 (contiene
   "programación"/"programar"). Buscar "estruct" → debe devolver **ambos**
   documentos, cada uno una sola vez. Buscar "xyz" → debe informar que no
   hay coincidencias.
4. Comprimir documento1 y documento2 a archivos `.huff` distintos; observar
   que un texto tan corto puede no ahorrar espacio (metadatos de la tabla de
   frecuencias pesan proporcionalmente más en textos pequeños).
5. Descomprimir cada `.huff` a un `.txt` nuevo y comparar (por ejemplo con
   `fc` en PowerShell o abriendo ambos archivos) que el contenido recuperado
   es **idéntico** al original, incluidas tildes, "ñ", mayúsculas y signos
   de puntuación.
6. Mostrar métricas (opción 6) y revisar tamaño original vs. comprimido y
   porcentaje de ahorro (puede ser negativo).

## Cómo ejecutar desde VS Code

**Requisito:** un JDK instalado (11+ recomendado, aunque el código compila
desde Java 7/8) y la extensión **Extension Pack for Java** (Microsoft) en
VS Code.

1. Abra la carpeta `ProyectoFinal_Tema10_TrieHuffman` en VS Code
   (`File > Open Folder...`). La extensión de Java detecta automáticamente
   `src/` como carpeta fuente y `bin/` como salida (no hace falta `pom.xml`
   ni `build.gradle`).
2. Abra `src/com/usfq/proyectofinal/app/Main.java`.
3. Haga clic en **Run** (▶) sobre el método `main`, o use el panel
   "Run and Debug" (F5). La consola integrada de VS Code hace de terminal
   para el menú (Scanner lee de ahí).

### Alternativa por terminal (sin la extensión)

Desde la carpeta del proyecto, en PowerShell:

```powershell
Get-ChildItem -Recurse -Filter *.java -Path src | ForEach-Object { $_.FullName } | Set-Content sources.txt
javac -encoding UTF-8 -d bin "@sources.txt"
java -cp bin com.usfq.proyectofinal.app.Main
```

o en una terminal bash/Git Bash:

```bash
find src -name "*.java" > sources.txt
javac -encoding UTF-8 -d bin @sources.txt
java -cp bin com.usfq.proyectofinal.app.Main
```

## Registro de uso de IA (plantilla - revise y ajuste antes de entregar)

- **Herramienta usada:** Claude Code (Anthropic), modelo Sonnet 5.
- **Fecha:** 2026-12-02.
- **Alcance de la asistencia:** lectura de los TDAs del curso
  (`C:\Users\ismab\eclipse-workspace\ED_2026010\src\TDA`) para reutilizar sus
  APIs reales; diseño e implementación de `Documento`, `NodoTrie`,
  `TrieDocumentos`, `NodoHuffman`, `CodificadorHuffman` y `Main` sobre esos
  TDAs; detección y documentación de dos comportamientos no obvios de los
  TDAs (`DoublyLinkedList.find()` y el hash aleatorio de
  `AbstractHashMap`) y las adaptaciones mínimas para trabajar con ellos sin
  modificarlos; redacción de este README e instrucciones de ejecución.
- **Lo que el estudiante debe confirmar antes de entregar:** compilar el
  proyecto, ejecutar las pruebas sugeridas arriba, y poder explicar en clase
  cada decisión de diseño (especialmente los puntos 2 y 3 de esta
  sección y por qué el código no pudo verificarse automáticamente en la
  sesión de asistencia).

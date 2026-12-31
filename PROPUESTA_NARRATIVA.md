# Propuesta de enfoque narrativo para niños de 8+ años

Este documento plantea la mejor forma de explicar en **una sola historia** todos los conceptos definidos en [CONTENIDO_EDUCATIVO.md](CONTENIDO_EDUCATIVO.md) para niños a partir de 8 años, priorizando la intuición concreta antes de los símbolos técnicos.

---

## Principios clave para niños de 8+ años

A partir de los 8 años, los niños entienden muy bien **reglas físicas, causas visibles y juegos de "sí o no"**, pero pierden el hilo cuando se les presentan símbolos abstractos o frases técnicas sin un ejemplo tangible.

1. **Primero lo concreto, luego el símbolo.** Nunca empezar diciendo "esta es la runa `>=`" o "esta es la compuerta `XOR`". Primero ocurre el problema físico, el niño entiende la regla con palabras cotidianas, y recién al final se muestra el símbolo como un "atajo".
2. **Una sola metáfora de mundo.** Todo funciona como mecanismos claros que se ven y se tocan (cajas con etiqueta, balanzas, botones, lámparas, puertas). Así la mente no tiene que reaprender las reglas del mundo en cada escena.
3. **Separar siempre `=` de `==`.** Es la confusión más común al aprender a programar.
   - `=` siempre se explica como **"guardar"** o **"cambiar lo que hay dentro"**.
   - `==` siempre se explica como **"preguntar si son iguales"** (responde **Sí** o **No**).
4. **Orden correcto: primero Sí/No, después comparaciones combinadas.** Entender `OR` y `AND` con dos botones que encienden una lámpara es mucho más fácil que entenderlos directamente con dos fórmulas numéricas. Por eso conviene explicar la lógica binaria **antes** de combinar comparaciones.
5. **Una escena corta por concepto.** Máximo 3–4 frases por momento, seguidas de una pequeña pregunta o acción para que el niño prediga qué ocurrirá antes de ver el resultado.
6. **Celebrar el "truco", no la confusión.** Evitar diálogos donde alguien dice *"qué confuso"*; en su lugar, hacer que cada regla se sienta como descubrir el secreto de un mecanismo ingenioso.

---

## Estructura de la historia en 4 actos

Una estructura progresiva permite que **cada acto sea la herramienta que hace falta en el siguiente**:

| Acto | Propósito | Conceptos en orden | Idea física central |
|---|---|---|---|
| **Acto 1: Preparar lo necesario** | Entender que las cosas pueden guardarse y cambiar de valor | `=` | **Cajas con etiqueta** donde se guarda un dato |
| **Acto 2: Los mecanismos de Sí/No** | Dominar cómo las señales de encendido/apagado producen un resultado y cómo existe la memoria | `WIRE`, `NOT`, `OR`, `AND`, `XOR`, `LATCH` | **Botones, lámparas y puertas** que se encienden o apagan |
| **Acto 3: Las preguntas con números** | Transformar números en respuestas de **Sí** o **No** | `==`, `!=`, `<`, `>`, `<=`, `>=` | **Balanzas y medidores** que comparan dos valores |
| **Acto 4: Las reglas maestras** | Unir los Actos 2 y 3 para tomar decisiones reales | `&&`, `\|\|` | **Dos preguntas conectadas** a una puerta `AND` o `OR` |

> **Por qué este orden funciona mejor:** cuando el niño llega a `&&` y `||` al final, **no aprende algo nuevo desde cero**; simplemente mete una pregunta de balanza (Acto 3) dentro de una regla de puerta que ya domina desde el Acto 2.

---

## Cómo explicar cada concepto en la historia

### Acto 1 — Guardar y cambiar valores

- **`=` (Asignación)**
  - **Situación:** Antes de partir, hay cajas vacías con una etiqueta (por ejemplo: *Monedas*, *Agua*, *Energía*). Cada vez que se usa `=`, se guarda algo adentro; si la caja ya tenía algo, lo nuevo **reemplaza** a lo viejo.
  - **Frase ancla:** *"Este signo no pregunta; guarda. Lo que había antes se cambia por lo nuevo."*
  - **Detalle clave:** Usar el ejemplo de una caja que pasa de `2` a `5` (y no volver a `2`) para que quede claro que el valor se sobrescribe.

### Acto 2 — Lógica binaria (Encendido / Apagado)

En este acto todo tiene **solo dos estados posibles**: *encendido / apagado* (o *sí / no*).

- **`WIRE` (Cable directo)**
  - **Situación:** Un camino directo entre un botón y una lámpara. Si presionas el botón, la luz se enciende; si lo sueltas, se apaga.
  - **Frase ancla:** *"Copia exactamente lo que haces."*

- **`NOT` (El inversor / llevacontrarias)**
  - **Situación:** Un mecanismo "llevacontrarias" que ilumina cuando **no** lo tocas y se apaga cuando **sí** lo presionas (por ejemplo, una alarma que suena cuando *no* hay peso encima, o una luz que se enciende solo cuando *no* hay sol).
  - **Frase ancla:** *"Siempre hace lo contrario."*

- **`OR` (O inclusivo)**
  - **Situación:** Una lámpara conectada a dos interruptores en distintos lados de la sala. Si enciendes el primero, funciona; si enciendes el segundo, funciona; si enciendes los dos, **también** funciona.
  - **Frase ancla:** *"Con que uno diga que sí (o los dos), se enciende."*

- **`AND` (Y)**
  - **Situación:** Una puerta segura con dos cerraduras que deben girarse juntas. Si solo se gira una, no abre; solo abre cuando **ambas** están activadas al mismo tiempo.
  - **Frase ancla:** *"Tienen que decir que sí los dos al mismo tiempo."*

- **`XOR` (O exclusivo)**
  - **Situación:** Un puente o mecanismo delicado que funciona si **exactamente una** palanca está arriba, pero se traba si nadie la jala o si **ambas** se jalan a la vez (como un sube y baja equilibrado, o una regla de *"elige solo uno"*).
  - **Frase ancla:** *"Uno sí y el otro no. Si hacen lo mismo, no funciona."*
  - **Diferencia con `OR`:** Dedicar un momento corto a mostrar el único caso donde se diferencian: cuando **ambos están encendidos**.

- **`LATCH` (Memoria básica / cerrojo)**
  - **Situación:** Pasar de un timbre (que solo suena mientras lo aprietas) a un **interruptor de cuarto con dos botones**: uno de **Encender** y otro de **Apagar**. Al tocar *Encender* y soltarlo, la luz **se queda encendida** porque el mecanismo "se acuerda". Solo cambia cuando alguien toca *Apagar*.
  - **Frase ancla:** *"No solo responde al ahora: recuerda la última orden."*
  - **Nota importante:** Es el salto conceptual más grande del Acto 2; explicarlo contrastándolo con `WIRE` (que olvida al soltar) lo vuelve inmediato para un niño de 8 años.

### Acto 3 — Comparaciones que responden Sí o No

Aquí conviene usar objetos cotidianos que el niño entiende sin explicación extra: **estatura para un juego, monedas para pagar, fuerza en una balanza**.

- **`==` (Igualdad)**
  - **Situación:** Un espejo o báscula que pregunta si dos montones tienen exactamente la misma cantidad.
  - **Frase ancla:** *"¿Son exactamente iguales? Sí o no."*
  - **Contraste obligatorio:** Recordar en una línea la diferencia con `=` (*"Una rayita guarda; dos rayitas preguntan"*).

- **`!=` (Desigualdad / diferente de)**
  - **Situación:** Un guardia o cerradura que solo deja pasar cuando dos objetos son **distintos** (por ejemplo, dos piezas diferentes para armar una pareja).
  - **Frase ancla:** *"¿Son diferentes? Sí o no."*

- **`<` y `>` (Menor que / Mayor que)**
  - **Situación:** Un solo recurso visual: la **boca abierta** siempre señala al número más grande. Primero mostrar `<` en una escena, luego `>` en la siguiente, nunca ambos amontonados sin pausa.
  - **Ejemplo cercano:** Para un juego de montaña rusa o un puente con peso máximo: *"¿tu altura es mayor que la raya?"* o *"¿el peso es menor que el límite?"*.
  - **Frase ancla:** *"La boca abierta siempre apunta al más grande."*

- **`<=` y `>=` (Menor o igual / Mayor o igual)**
  - **Situación:** El caso del **empate**. Si un puente aguanta hasta 10 kilos, ¿qué pasa si algo pesa *exactamente* 10 kilos? Con `<` no pasa; con `<=` **sí pasa**, porque la rayita extra significa *"o también si empatan"*.
  - **Frase ancla:** *"Igual que antes, pero esta vez el empate también gana."*
  - **Truco pedagógico:** Probar siempre el número exacto del límite (el empate), porque ahí es donde realmente se entiende para qué existen `<=` y `>=`.

### Acto 4 — Combinar reglas (`&&` y `||`)

Ahora la historia presenta un reto real donde **una sola pregunta no alcanza** y el lector conecta las piezas anteriores:

- **`&&` (Y lógico en código)**
  - **Situación:** Un pase que exige **dos condiciones a la vez** (por ejemplo: *"¿tienes 5 monedas o más?"* **Y** *"¿tu llave es distinta de la oxidada?"*). Cada pregunta se resuelve primero como **Sí/No**, y luego se aplica la misma regla `AND` del Acto 2.
  - **Frase ancla:** *"Primero pregunta cada cosa por separado; si las dos dicen Sí, pasas."*

- **`||` (O lógico en código)**
  - **Situación:** Dos formas válidas de entrar (por ejemplo: *"¿tienes boleto?"* **O** *"¿llevas la insignia?"*). Cada pregunta se resuelve como **Sí/No**, y luego se aplica la misma regla `OR` del Acto 2.
  - **Frase ancla:** *"Con que una de las dos preguntas diga Sí, pasas."*

---

## Dinámica recomendada para cada escena (ritmo de lectura)

Para que un niño de 8+ no solo lea, sino que **aprenda razonando**, cada concepto debería seguir este ciclo breve de 4 pasos:

1. **Un problema concreto:** ocurre una situación pequeña que se entiende en 2 segundos (ej. una puerta cerrada, un puente, una luz apagada).
2. **Una predicción:** preguntar al lector *"¿qué crees que va a pasar si...?"* antes de darle la respuesta.
3. **El caso trampa:** probar el caso límite que distingue un concepto de su vecino:
   - `=` vs `==` (cambiar un valor vs preguntar si coincide).
   - `OR` vs `XOR` (los **dos** encendidos al mismo tiempo).
   - `WIRE` vs `LATCH` (**soltar** el botón después de pulsarlo).
   - `<` vs `<=` y `>` vs `>=` (**empatar** exactamente con el límite).
4. **Etiqueta final:** recién cuando ya lo entendió en acción, mostrar el nombre/símbolo (`AND`, `>=`, `!=`, etc.) como el nombre oficial de esa regla.

---

## Errores que conviene evitar

- **No empezar por la definición formal** ni por símbolos sin contexto.
- **No juntar dos comparaciones opuestas (`<` y `>`) en el mismo bloque** sin un respiro ni un ejemplo visual claro; eso es lo que más confunde a los 8 años.
- **No saltar de valores numéricos a `||` y `&&`** sin mostrar antes que una comparación se reduce a un simple **Sí / No**.
- **No presentar `LATCH` como "sostener mientras el otro suelta"** sin explicar la idea de *recordar*: si no queda claro que el estado permanece aunque ya no se toque el botón de encendido, el niño lo percibe como una variante rara de `AND` o `NOT`.
- **No exagerar el lenguaje técnico** (*disyunción*, *expresión booleana*, *lógica secuencial*): esas palabras pueden quedar para un glosario opcional de adultos o docentes, no dentro de la historia.

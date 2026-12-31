# Definición de contenido educativo

Este documento delimita exclusivamente **qué conceptos de programación y lógica computacional** buscan explicar las dos historias del proyecto. No describe la narrativa, los personajes, el formato ni los mecanismos de enseñanza.

---

## Objetivo general

Introducir los fundamentos del razonamiento lógico y condicional que sustentan la programación, cubriendo dos capas complementarias:

1. **Nivel de programación (expresiones y condiciones):** cómo se asignan valores, cómo se comparan entre sí y cómo se combinan condiciones para tomar decisiones.
2. **Nivel de lógica digital (lógica binaria y compuertas):** cómo las entradas binarias (activo/inactivo o verdadero/falso) producen una salida según reglas lógicas básicas y cómo se introduce la retención de estado (memoria).

---

## Historia 1 — *El viaje de las grandes runas* (`runes_book`)

**Qué busca explicar:** los operadores fundamentales para almacenar, comparar y combinar valores al construir expresiones condicionales en programación.

### 1. Asignación de valores (`=`)
- Dar un valor inicial a un espacio o variable vacía.
- Reemplazar o actualizar el valor existente de una variable por uno nuevo.

### 2. Operadores de comparación (relacionales)
Evaluar la relación entre dos valores (izquierdo y derecho) para determinar si una afirmación se cumple o no:

- **Igualdad (`==`):** comprobar si dos valores son iguales.
- **Menor que (`<`):** comprobar si el valor izquierdo es estrictamente menor que el derecho.
- **Mayor que (`>`):** comprobar si el valor izquierdo es estrictamente mayor que el derecho.
- **Mayor o igual que (`>=`):** comprobar si el valor izquierdo es mayor o igual que el derecho.
- **Menor o igual que (`<=`):** comprobar si el valor izquierdo es menor o igual que el derecho.
- **Desigualdad / diferente de (`!=`):** comprobar si dos valores no son iguales.

### 3. Operadores lógicos (booleanos)
Combinar dos expresiones condicionales (resultados de comparaciones previas) para evaluar decisiones compuestas:

- **OR lógico (`||`):** evaluar si se cumple una condición **o** la otra (o ambas).
- **AND lógico (`&&`):** evaluar si se cumplen **ambas** condiciones al mismo tiempo.

---

## Historia 2 — *La maldición de la cueva lógica* (`logic_book`)

**Qué busca explicar:** el comportamiento de los elementos básicos de lógica binaria (compuertas lógicas y un elemento inicial de memoria), donde cada componente transforma una o dos entradas binarias en una salida binaria según una regla definida.

### 1. Cable / identidad (`WIRE`)
- Transmisión directa de una señal de entrada (1 entrada, 1 salida).
- La salida se activa únicamente cuando la entrada está activa; reproduce el mismo estado.

### 2. Negación / inversor (`NOT`)
- Inversión de una señal binaria (1 entrada, 1 salida).
- La salida adopta el estado opuesto al de la entrada: si la entrada está activa, la salida se apaga; si la entrada está inactiva, la salida se enciende.

### 3. Disyunción (`OR`)
- Regla de activación inclusiva con dos entradas (2 entradas, 1 salida).
- La salida se activa si **al menos una** de las entradas está activa, o si ambas lo están.

### 4. Conjunción (`AND`)
- Regla de activación estricta con dos entradas (2 entradas, 1 salida).
- La salida se activa únicamente cuando **ambas** entradas están activas al mismo tiempo.

### 5. Disyunción exclusiva (`XOR`)
- Regla de activación excluyente con dos entradas (2 entradas, 1 salida).
- La salida se activa únicamente cuando las entradas tienen estados **distintos** (una activa y la otra inactiva), nunca cuando ambas están activas o inactivas a la vez.

### 6. Cerrojo / retención de estado (`LATCH`)
- Introducción básica al almacenamiento de estado o memoria binaria de 1 bit (lógica secuencial, 2 entradas, 1 salida).
- A diferencia de las compuertas anteriores, la salida no depende solo del instante actual de una entrada, sino de controlar de forma coordinada el estado activo y su mantenimiento o liberación.

---

## Relación entre ambas historias

| Historia | Enfoque conceptual | Conceptos incluidos |
|---|---|---|
| **El viaje de las grandes runas** | Expresiones y decisiones en código | `=`, `==`, `<`, `>`, `>=`, `<=`, `!=`, `\|\|`, `&&` |
| **La maldición de la cueva lógica** | Operaciones binarias y estado en lógica digital | `WIRE`, `NOT`, `OR`, `AND`, `XOR`, `LATCH` |

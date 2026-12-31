# Override Nexus

Plataformeo 2D educativo multiplataforma (Android e iOS) desarrollado con **Kotlin Multiplatform** y **Compose Multiplatform**, diseñado para enseñar los fundamentos de la lógica booleana, variables, comparaciones y decisiones condicionales a partir de los 8 años.

- **Repositorio:** [OverrideLLC/Override-Nexus](https://github.com/OverrideLLC/Override-Nexus)
- **Paquete base / Bundle ID:** `org.override.nexus`
- **Documentación de diseño:**
  - [CONTENIDO_EDUCATIVO.md](CONTENIDO_EDUCATIVO.md) — conceptos de programación y lógica que abarca el proyecto.
  - [PROPUESTA_NARRATIVA.md](PROPUESTA_NARRATIVA.md) — enfoque pedagógico y progresión en 4 alas.

---

## Arquitectura de módulos

El proyecto sigue **Clean Architecture** y separa responsabilidades en módulos KMP pequeños y mantenibles:

```text
OverrideNexus/
├── androidApp/          # Punto de entrada Android (MainActivity, AppMain, splash, íconos)
├── composeApp/          # Librería KMP raíz, Navigation 3, DI (Koin) y framework ComposeApp (iOS)
├── iosApp/              # Proyecto Xcode que consume el framework ComposeApp
├── shared/              # Contratos y utilidades comunes entre app y juegos
├── resources/           # Recursos compartidos de Compose (sprites, fuentes, sonidos)
└── games/
    ├── (raíz)           # :games — Salas, renderizadores por capa, GameViewModel y GameScreen
    ├── engine/          # :games:engine — Motor 2D reutilizable (física AABB, cámara, partículas, input)
    └── logic/           # :games:logic — Motor lógico puro en Kotlin (compuertas, latch, comparaciones)
```

### Flujo de dependencias

- `:androidApp` → `:composeApp`
- `:composeApp` → `:games`, `:shared`, `:resources`
- `:games` → `:games:engine`, `:games:logic`, `:shared`, `:resources`
- `:games:engine` → `:resources` *(desacoplado de la lógica mediante `SignalEvaluator`)*
- `:games:logic` → Kotlin puro *(sin Compose ni dependencias de física)*

---

## Stack tecnológico

- **Gradle:** `9.7.1` · **AGP:** `9.4.1` · **Kotlin:** `2.5.0`
- **Compose Multiplatform:** `1.13.0` (`compileSdk 37`, `targetSdk 36`, `minSdk 29`, targets `android`, `iosArm64`, `iosSimulatorArm64`)
- **Navegación:** Navigation 3 Multiplatform (`navigation3-ui 1.2.0` + `lifecycle-viewmodel-navigation3 2.11.0`)
- **DI:** Koin `4.2.2` (`koin-compose-viewmodel`, `koin-compose-navigation3`)
- **Utilidades:** `kotlinx-coroutines 1.11.0`, `kotlinx-serialization-json 1.13.0`, `kotlinx-collections-immutable 0.5.2`
- **Audio:** AndroidX Media3 ExoPlayer `1.11.2` (Android) / `AVFoundation` (iOS)

---

## Estado actual (prototipo jugable)

El motor 2D (`:games:engine`) incluye *fixed timestep* a 60 Hz, aceleración/fricción suave, salto variable, *coyote time*, *jump buffer*, plataformas *one-way*, cajas empujables, puentes controlados por señal, cámara con *screen shake*, emisor de partículas, animador de sprites (`SpriteAnimator`), cola de eventos (`GameEvent`) y entrada unificada multitáctil + teclado.

Salas de prototipo incluidas en `:games`:

1. **Sala 1 (`OR`)** — dos palancas; con una o ambas se abre la puerta.
2. **Sala 2 (`XOR`)** — inician ambas encendidas; solo abre con una encendida y la otra apagada.
3. **Sala 3 (`LATCH`)** — placas `ON` / `OFF`; el estado se memoriza tras soltar la placa.
4. **Sala 4 (`AND`)** — caja empujable sobre placa `A` + palanca `B` para activar el puente y la puerta.

---

## Cómo compilar y probar

### Clonar

```bash
git clone git@github.com:OverrideLLC/Override-Nexus.git
cd Override-Nexus
```

### Android (compilar y correr tests unitarios)

```bash
./gradlew :games:logic:testAndroidHostTest :games:engine:testAndroidHostTest :androidApp:compileDebugKotlin
```

### Controles en emulador / teclado físico

- **Moverse:** `←` / `→` o `A` / `D`
- **Saltar:** `Espacio`, `W` o `↑`
- **Usar palanca:** `E` o `Enter`

En móvil, los controles en pantalla son multitáctiles (`←`, `→`, `Usar`, `Saltar`).

### iOS

1. Abre `iosApp/iosApp.xcodeproj` en Xcode.
2. Selecciona un simulador ARM64 (`iosSimulatorArm64`) o un dispositivo físico (`iosArm64`).
3. Ejecuta el proyecto (Xcode invoca `:composeApp:embedAndSignAppleFrameworkForXcode`).

---

## Licencia

Distribuido bajo la licencia definida en [LICENCE.md](LICENCE.md).

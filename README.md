# Prácticas UT3 PMDM - Juanma

Juan Manuel Cuadrado Muñiz · 2º DAM

Prácticas de los codelabs del curso *Android Basics with Compose*. Cada carpeta es un proyecto
de Android Studio (se abre con **File > Open** sobre la carpeta del proyecto).

## TipTime_Juanma → RA2-UT3 Tarea2: estados y recomposición

Calculadora de propinas (codelabs *Introducción al estado en Compose* y *Calcula una propina personalizada*).

- Los valores que escribe el usuario (`amountInput`, `tipInput`) y el interruptor (`roundUp`) son
  estados con `remember { mutableStateOf(...) }`. Cada vez que cambian, Compose **recompone**
  la pantalla y la propina se recalcula sola.
- **Elevación de estado (state hoisting):** `EditNumberField` y `RoundTheTipRow` no guardan estado,
  reciben el valor y una lambda (`onValueChanged`, `onRoundUpChanged`) para avisar del cambio.
- Teclado numérico y acciones del teclado (`ImeAction.Next` / `ImeAction.Done`).
- `Switch` para redondear la propina hacia arriba (`kotlin.math.ceil`).
- Pruebas: `TipCalculatorTests` (pruebas locales de `calculateTip`) y `TipUITests` (prueba de la interfaz).

## Cupcake_Juanma → RA2-UT3 Tarea3: navegar entre pantallas

App para pedir cupcakes con 4 pantallas: cantidad → sabor → fecha de recogida → resumen.

- `CupcakeScreen.kt`: versión del codelab con **NavHostController** (`NavHost`, `composable`,
  `navController.navigate(...)` y `popBackStack`).
- `CupcakeNavDisplay.kt`: el **reto**, la misma app con **NavDisplay (Navigation 3)** como en clase:
  - cada pantalla es una ruta `@Serializable` que implementa `NavKey`;
  - `rememberNavBackStack(StartRoute)` guarda la pila de pantallas;
  - para avanzar `backStack.add(...)`, para volver `backStack.removeLastOrNull()`;
  - cancelar el pedido vacía la pila hasta la primera pantalla.
- La ventaja de NavDisplay es que el estado de la navegación (la pila) está separado de cómo se
  pintan las pantallas.
- En `MainActivity` la constante `USAR_NAVDISPLAY` elige la versión: `true` = NavDisplay,
  `false` = NavHostController.
- El pedido se guarda en `OrderViewModel` con `StateFlow`, así no se pierde al cambiar de pantalla.

# Informe de Implementación, Pruebas y Evidencias — Semana 6
**Asignatura:** Desarrollo App Móviles I (PMY2201) — Experiencia de Aprendizaje 2  
**Actividad:** Avanzando hacia Android Studio  
**Estudiante:** Carolina Delgado  
**Proyecto:** `AppVeterinaria` (Clínica Veterinaria en Kotlin + Jetpack Compose)

---

## 1. Arquitectura Modular con Gradle

El proyecto está organizado en **3 módulos independientes** declarados en `settings.gradle.kts` (`:app`, `:datos` y `:core`) con dependencias gestionadas mediante `implementation(project(":..."))`:

```text
AppVeterinaria/
├── settings.gradle.kts        # Declara :app, :datos y :core
├── core/                      # Módulo librería (com.android.library)
│   ├── Validaciones.kt        # Validación de correo, teléfono, contraseña y mascota
│   ├── Formato.kt             # Formato moneda chilena (.clp())
│   ├── Seguridad.kt           # Hash SHA-256 con salt aleatorio para contraseñas
│   └── src/test/              # ValidacionesTest, FormatoYSeguridadTest
├── datos/                     # Módulo librería (depende de :core)
│   ├── model/                 # Cliente, Mascota, Consulta, Producto, Pedido (EstadoPedido)
│   ├── repository/            # VeterinariaRepository (operaciones centralizadas + corrutinas)
│   └── src/test/              # PedidoCalculosTest, VeterinariaRepositoryTest
└── app/                       # Módulo aplicación (depende de :datos y :core)
    ├── ui/navigation/         # Rutas.kt + NavHost con transiciones Fade In/Out
    ├── ui/components/         # BarraSuperiorConMenu (DropdownMenu), IndicadorProgresoCard,
    │                          # AvisoEstadoAnimado, AnimacionVeterinariaLottie
    ├── ui/screens/            # VeterinariaMainScreen, InicioScreen, RegistroScreen,
    │                          # CatalogoScreen, PedidosScreen, ResumenSistemaCard
    └── ui/viewmodel/          # VeterinariaViewModel (LiveData + try-catch-finally)
```

---

## 2. Funcionalidades Implementadas

1. **Animaciones Fade In/Out con `AnimatedVisibility`**:
   - Animación de entrada **Fade In + desplazamiento vertical** al iniciar `InicioScreen` mediante `LaunchedEffect(Unit)` + `AnimatedVisibility`.
   - Transiciones **Fade In / Fade Out** entre pantallas en `NavHost` (`enterTransition`, `exitTransition`, `popEnterTransition`, `popExitTransition`).
   - Tarjetas expandibles con `AnimatedVisibility(fadeIn + expandVertically / fadeOut + shrinkVertically)` en `PedidosScreen` para desplegar el detalle de servicios, subtotal, IVA (19%) y total.
   - Transiciones suaves con `Crossfade` al cambiar pestañas y filtros, junto con animación vectorial **Lottie JSON** (`lottie-compose`, `res/raw/anim_veterinaria.json`) en el panel principal.
2. **Menú interactivo con `DropdownMenu`**:
   - Menú desplegable `DropdownMenu` accesible mediante el botón `☰` en la barra superior (`TopAppBar`) con `DropdownMenuItem` e íconos vectoriales de Material (`Home`, `Person`, `ShoppingCart`, `List`, `Refresh`, `Check`) para navegar a **Inicio, Gestión de Clientes, Productos y Servicios, Gestión de Pedidos y Generar Resumen**.
   - Menú contextual `DropdownMenu` (`⋮`) por cada pedido en `PedidosScreen` y selectores `ExposedDropdownMenuBox` en Clientes y Productos.
3. **Notificaciones de progreso con `Progress Indicator`**:
   - Indicador global animado (`IndicadorProgresoCard`) con `CircularProgressIndicator`, `LinearProgressIndicator` y mensajes contextuales dinámicos controlados con `LiveData` (`cargando`, `mensajeCarga`).
   - `LinearProgressIndicator` determinado animado (`animateFloatAsState`) en `PedidosScreen` para mostrar el avance de etapas (`1. Registrado → 2. En preparación → 3. Completado`).
   - `SnackbarHost` + `showSnackbar` en `Scaffold` para retroalimentación inmediata.
4. **Integración y arquitectura de negocio**:
   - Registro de múltiples mascotas para un dueño existente sin duplicar los datos del cliente.
   - Selección explícita de Cliente y Mascota antes de confirmar cada pedido.
   - Operaciones centralizadas en `VeterinariaRepository`, manejo de excepciones `try-catch-finally` en todas las operaciones asíncronas y almacenamiento seguro de contraseñas con **SHA-256 + salt**.

---

## 3. Resultados de Pruebas y Ajustes Realizados

### A. Pruebas Unitarias (JUnit — Gradle)
Ejecución mediante `.\gradlew.bat testDebugUnitTest`:
- `:core:testDebugUnitTest` — **APROBADO** (`ValidacionesTest`, `FormatoYSeguridadTest`: correos, teléfonos, rangos de edad, formato `.clp()`, verificación y salt de hash SHA-256).
- `:datos:testDebugUnitTest` — **APROBADO** (`PedidoCalculosTest`, `VeterinariaRepositoryTest`: subtotal, IVA 19%, total, avance de etapas, registro con hash, rechazo de correo duplicado, múltiples mascotas sin duplicar dueño y asignación explícita de cliente y mascota en pedido).
- `:app:testDebugUnitTest` — **APROBADO** (`ExampleUnitTest`).
- **Resultado global**: `BUILD SUCCESSFUL` (67 tareas ejecutadas, 0 fallos — evidencia en `evidencias/09_Estructura_Modulos_y_Tests.jpg`).

### B. Pruebas Funcionales en Emulador (Pixel 5 — Android 15 / API 35)

| Caso de prueba | Condición / Pantalla | Resultado | Evidencia |
|---|---|---|---|
| Carga de resumen con indicador de progreso | Pixel 5 Vertical — Inicio | Aprobado (`CircularProgressIndicator` + `LinearProgressIndicator` + mensaje contextual) | `evidencias/01_Notificacion_Progreso_Resumen.png` |
| Fade In inicial, animación Lottie y `Snackbar` | Pixel 5 Vertical — Inicio | Aprobado (transición fluida, aviso animado y `Snackbar`) | `evidencias/02_Inicio_FadeIn_Lottie_y_Snackbar.png` |
| Menú desplegable superior con íconos | Pixel 5 Vertical — TopAppBar | Aprobado (`DropdownMenu` con 5 opciones e íconos navegables) | `evidencias/03_Menu_Desplegable_DropdownMenu.png` |
| Asociar mascota a dueño existente sin duplicar | Pixel 5 Vertical — Clientes | Aprobado (`ExposedDropdownMenuBox` + `AnimatedVisibility`) | `evidencias/04_Clientes_Dueno_Existente.png` |
| Selección explícita de cliente y mascota en pedido | Pixel 5 Vertical — Productos | Aprobado (selectores sincronizados + cálculo IVA 19%) | `evidencias/05_Productos_Selector_Cliente_Mascota.png` |
| Detalle expandible y barra de etapas del pedido | Pixel 5 Vertical — Pedidos | Aprobado (`AnimatedVisibility` + `LinearProgressIndicator`) | `evidencias/06_Pedidos_AnimatedVisibility_Expandido.png` |
| Menú contextual por pedido (`⋮`) | Pixel 5 Vertical — Pedidos | Aprobado (`DropdownMenu` con opciones de detalle, etapa y nuevo pedido) | `evidencias/07_Pedidos_Menu_Contextual.png` |
| Responsividad y conservación de estado al rotar | Pixel 5 Horizontal — Inicio | Aprobado (sin recortes ni pérdida de estado) | `evidencias/08_Prueba_Responsiva_Horizontal.png` |

### C. Ajustes realizados a partir de las pruebas
1. **Visibilidad y duración del indicador de progreso**: se ubicó como componente global fijo bajo la `TopAppBar` en `VeterinariaMainScreen`, se ajustó la duración simulada de carga (2 a 2,5 s) y se conservó el último mensaje durante el *Fade Out* para evitar parpadeos al cerrar.
2. **Claridad de textos en la interfaz**: se ajustaron todos los mensajes visibles a lenguaje natural orientado al usuario de la clínica veterinaria.
3. **Animación Lottie y responsividad de `TopAppBar`**: se validó el recurso vectorial en `res/raw/anim_veterinaria.json`, se ajustó a `84.dp` y se configuró `maxLines = 1` con `TextOverflow.Ellipsis` en la barra superior.
4. **Compatibilidad en Windows**: se configuró `android.overridePathCheck=true` en `gradle.properties` y se validaron las pruebas unitarias en entorno limpio.

---

## 4. Índice de Evidencias (`evidencias/`)
- `01_Notificacion_Progreso_Resumen.png` — Notificación de progreso activa (`CircularProgressIndicator` + `LinearProgressIndicator` + mensaje personalizado).
- `02_Inicio_FadeIn_Lottie_y_Snackbar.png` — Pantalla principal con animación Fade In, Lottie JSON, aviso animado y `Snackbar`.
- `03_Menu_Desplegable_DropdownMenu.png` — Menú interactivo `DropdownMenu` desplegado en barra superior con íconos.
- `04_Clientes_Dueno_Existente.png` — Gestión de clientes con selector de dueño existente para múltiples mascotas.
- `05_Productos_Selector_Cliente_Mascota.png` — Catálogo de productos/servicios con selección de cliente y mascota + orden con IVA.
- `06_Pedidos_AnimatedVisibility_Expandido.png` — Gestión de pedidos con detalle expandido vía `AnimatedVisibility` y progreso determinado por etapas.
- `07_Pedidos_Menu_Contextual.png` — Menú `DropdownMenu` contextual por fila en pedidos.
- `08_Prueba_Responsiva_Horizontal.png` — Validación de responsividad en orientación horizontal.
- `09_Estructura_Modulos_y_Tests.jpg` — Entorno Android Studio mostrando los 3 módulos Gradle (`app`, `core`, `datos`), las pruebas unitarias aprobadas (`BUILD SUCCESSFUL`, 67 tareas ejecutadas) y el emulador Pixel 5 (API 35) ejecutando la app con múltiples mascotas por cliente.

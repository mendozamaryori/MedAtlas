# MedAtlas

Atlas de anatomía para estudiantes de medicina: cursos con lecciones, **estructuras anatómicas en múltiples ángulos** (galería deslizable tipo modelo), **asistente de IA en vivo con Google Gemini**, quizzes, seguimiento de progreso, logros y certificados. Proyecto final universitario desarrollado en **Android (Jetpack Compose)** con **Clean Architecture + MVVM/MVI**.

> 🎬 **Video (YouTube):** _<pegar enlace aquí>_
> 👥 **Integrantes:** _<Nombre completo 1>, <Nombre completo 2>, <Nombre completo 3>_

---

## Características

| Módulo | Descripción |
|---|---|
| **Autenticación** | Splash, login y registro (Firebase Auth o mock). |
| **Dashboard** | Progreso general, racha de estudio, accesos rápidos, "continuar aprendiendo" y logros. |
| **Cursos** | Catálogo con categoría, duración, nº de lecciones, progreso, estado y favoritos. |
| **Lecciones** | Contenido, visor de estructura anatómica por ángulos, preguntar/resumir con IA y marcar como completada. |
| **Visor de estructuras** | Galería de imágenes desde varios ángulos (frontal, lateral, posterior…) que se deslizan para simular un modelo 3D. Imágenes generadas e incluidas en la app (carga instantánea y offline). |
| **Asistente IA** | Chat y "preguntar/resumir" con **Google Gemini** en tiempo real, con estado de carga visible y manejo de errores. Si la red o la API fallan, degrada a un tutor local **claramente etiquetado** (no se presenta como IA real). |
| **Quiz** | Preguntas por curso, puntaje, aciertos/errores, explicaciones y guardado de resultados. |
| **Historial** | Tiempo de estudio, racha, lecciones completadas y quizzes realizados. |
| **Logros** | Insignias calculadas (primer paso, 10 h, racha de 7 días, quiz perfecto, etc.). |
| **Certificados** | Al completar un curso al 100%, con fecha y opción de compartir. |
| **Buscador** | Búsqueda en tiempo real de cursos, lecciones y estructuras anatómicas. |
| **Favoritos** | Cursos favoritos persistentes en local. |
| **Notificaciones** | Recordatorio diario de estudio con WorkManager (respeta el ajuste del usuario). |
| **Offline** | Caché local con Room para cursos y lecciones (funciona sin conexión). |
| **Perfil** | Avatar, datos reales, estadísticas, accesos a logros/historial/certificados. |
| **Configuración** | Modo oscuro real y persistente, idioma, notificaciones, acerca de y logout. |

---

## Arquitectura

El proyecto sigue **Clean Architecture** con separación estricta de capas y modularización por feature en Gradle.

```
app                     → punto de entrada, navegación raíz, DI bootstrap
core/
  common                → AppResult, constantes, utilidades
  theme                 → tema M3, componentes reutilizables, visor de imágenes por ángulos
  navigation            → NavHost, rutas, scaffold con bottom bar
  network               → cliente Ktor, GeminiService
  di                    → módulos de Koin (data, domain, presentation)
  security              → utilidades de seguridad
domain                  → modelos, interfaces de repositorio, casos de uso (puro Kotlin)
data                    → implementaciones (Firebase, mocks, Room, SharedPreferences)
features/
  authentication        → splash, login, registro
  courses               → dashboard, catálogo, detalle, lección, buscador
  anatomy               → biblioteca de modelos 3D
  chat                  → asistente de IA
  quiz                  → quizzes por curso
  profile               → perfil, ajustes, historial, logros, certificados
  notifications         → WorkManager (recordatorio diario)
  offline               → soporte offline
```

### Reglas de arquitectura aplicadas
- La **UI nunca accede a Firebase** directamente; toda la lógica vive en *casos de uso*.
- Cada pantalla tiene su **ViewModel** con estado y eventos (patrón MVI).
- Los **repositorios** se declaran como interfaz en `domain` y se implementan en `data`.
- Los errores se modelan con **`AppResult<T>`** (sin excepciones sin capturar).
- Las llamadas de red y base de datos son **`suspend`** con corrutinas y `Flow`.
- **Inyección de dependencias con Koin**; sin estado global.

---

## Stack tecnológico

- **Kotlin** 2.2 · **Jetpack Compose** (BOM 2026.02) · **Material 3**
- **Koin** (DI) · **Coroutines / Flow**
- **Firebase** Auth + Firestore (con *fallback* a datos mock)
- **Ktor** client (Gemini API) · **kotlinx.serialization**
- **Room** (caché offline) · **WorkManager** (notificaciones)
- **Coil** (carga de imágenes) · **Navigation Compose** · **Timber** (logging)

---

## Componente de IA — cómo funciona

El asistente usa el **API REST de Google Gemini** (`gemini-2.5-flash`) a través de un cliente **Ktor**.

- **Integrado en el flujo principal**, no como un botón aislado: desde cualquier **lección** puedes *“Preguntar a la IA”* sobre la lección o *“Resumir esta lección con IA”*, y existe además una pestaña de **chat** dedicada.
- **Datos reales en vivo:** el prompt se construye con el contenido real de la lección/consulta y se envía a Gemini; la respuesta se muestra en pantalla.
- **Estado de carga visible:** mientras responde se muestra un indicador (`isAsking`).
- **Manejo de errores visible:** si Gemini devuelve un error (cuota, clave inválida, contenido bloqueado) se muestra el mensaje real del API; si no hay conexión, se degrada a un **tutor local claramente etiquetado** como “sin conexión” para no interrumpir el estudio (nunca se presenta como respuesta real de la IA).

Flujo: `LessonScreen / ChatScreen` → `ViewModel` → `AskQuestionUseCase` → `AiRepository` → `GeminiService` (Ktor) → Gemini API.

La API key se inyecta desde `local.properties` vía `BuildConfig.GEMINI_API_KEY` (**nunca** se escribe en el código).

---

## Capturas de pantalla

> Añade aquí al menos 3 capturas (Dashboard, Lección con IA respondiendo en vivo, Biblioteca/Quiz).

| Dashboard | Lección + IA | Biblioteca |
|---|---|---|
| _<captura1.png>_ | _<captura2.png>_ | _<captura3.png>_ |

---

## Configuración

### Requisitos
- Android Studio (con JDK 17)
- `compileSdk 36`, `minSdk 29`

### 1. Clonar y abrir
Abre el proyecto en Android Studio y deja que sincronice Gradle.

### 2. `local.properties`
Crea/edita `local.properties` en la raíz (no se versiona):

```properties
sdk.dir=C\:\\Users\\<usuario>\\AppData\\Local\\Android\\Sdk
GEMINI_API_KEY=tu_api_key_de_google_ai_studio
```

**Obtener la API key (Gemini):**
1. Crea la clave en [Google AI Studio](https://aistudio.google.com/app/apikey) (las nuevas tienen prefijo `AQ.`; las antiguas `AIza...`, ambas válidas).
2. La clave debe pertenecer a un proyecto de **Google Cloud con facturación habilitada** y la **Generative Language API** activada; de lo contrario la cuota gratuita puede ser 0 y las consultas fallarán.
3. Pega la clave en `local.properties` (este archivo está en `.gitignore` y **no** se versiona).

> Si `GEMINI_API_KEY` está vacía o la red falla, el asistente degrada a un tutor local **etiquetado como sin conexión** (no se usa como IA real en la demo).

### 3. Firebase (opcional)
El modo de datos se controla con `MedAtlasConstants.USE_FIREBASE`:
- **`false`** → usa datos mock locales (no requiere configuración; ideal para demo rápida).
- **`true`** → requiere `app/google-services.json` de tu proyecto Firebase.

**Primer arranque con Firebase:** el seeder solo escribe colecciones vacías. Para poblar `courses`, `models`, `lessons` y `questions`:
1. Pon las reglas de Firestore en modo escritura (prueba).
2. Si ya tenías `courses` con formato antiguo, bórrala para que se regenere con los campos nuevos.
3. Lanza la app (revisa Logcat con el filtro `MedAtlas-Seed`).
4. Vuelve a publicar tus reglas seguras (solo lectura del contenido).

### 4. Compilar
```bash
./gradlew :app:assembleDebug
```

---

## Estructura de datos (Firestore)

| Colección | Contenido |
|---|---|
| `courses` | Cursos (título, categoría, duración, nº lecciones, etc.). |
| `lessons` | Lecciones por curso (contenido, orden, duración, modelo 3D). |
| `models` | Estructuras anatómicas (categoría, órganos, imágenes por ángulos). El catálogo se sirve localmente con imágenes incluidas en la app. |
| `questions` | Preguntas de quiz por curso. |
| `quizResults` | Resultados de quiz por usuario. |
| `progress` | Progreso del usuario (tiempo, racha, lecciones completadas). |

Datos locales: favoritos, ajustes y fechas de certificados en **SharedPreferences**; caché de cursos/lecciones en **Room**.

---

## Licencia

Proyecto académico. Uso educativo.

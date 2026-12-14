# EduFix: Gestión de incidencias de infraestructura escolar (App Android)

Aplicación móvil nativa para Android, desarrollada en **Kotlin** con **Jetpack Compose** (Material 3) y arquitectura **MVVM**. Permite a docentes, funcionarios, personal de mantenimiento, supervisores y administradores del Colegio San Bernardo reportar y dar seguimiento a fallas de infraestructura. Funciona **sin conexión** (modo avión): los cambios se guardan localmente y se envían al backend al recuperar la red.

Proyecto de la Evaluación Final Transversal (EFT), asignatura Desarrollo de Aplicaciones Móviles.

## Integrantes

- **Rodrigo Pérez** (`ironpi1`): app Android.
- **Héctor Villacura** (`hector-941D`): backend y microservicios.

## Repositorios y planificación

- Aplicación Android: [ironpi1/EduFix](https://github.com/ironpi1/EduFix)
- Backend (microservicios Spring Boot): [hector-941D/EduFix-Back](https://github.com/hector-941D/EduFix-Back)
- Tablero Trello: [Caso Desarrollo Móvil](https://trello.com/b/qubNraLq/caso-desarrollo-movil)

## Funcionalidades

- **Usuarios y sesión:** registro, inicio de sesión, sesión persistente, recuperación de contraseña con clave temporal, cambio obligatorio de clave y edición de perfil.
- **Roles con permisos distintos:** `SOLICITANTE`, `MANTENIMIENTO`, `SUPERVISOR` y `ADMINISTRADOR` (ver tabla más abajo).
- **Tickets de incidencia:** crear con título, ubicación, descripción y foto (cámara o galería), listar, cambiar estado (`Pendiente`, `En proceso`, `Resuelto`) y eliminar según el rol.
- **Gestión de usuarios (administrador):** listar cuentas y cambiar el rol de cada una.
- **Validación por campo:** cada formulario muestra ícono y mensaje de error junto al campo. La validación está en `util/Validadores.kt` y en los ViewModels, no en la interfaz.
- **Modo sin conexión:** cola de sincronización con Room. Al reconectar, los pendientes se envían automáticamente sin duplicarse.
- **API externa:** temperatura actual en San Bernardo desde [Open-Meteo](https://open-meteo.com/), mostrada en la lista de tickets.
- **Animaciones:** transiciones entre pantallas, aparición de mensajes de error y cambios de color de estado.

## Roles y permisos

### Características Técnicas Destacadas:
* **Offline-First con Cola de Sincronización**: Todos los tickets y datos de usuario se persisten localmente en **Room/SQLite** (`TicketLocal`, `UsuarioLocal`). Cuando la conexión falla (por ejemplo, al activar el **Modo Avión**), las operaciones de creación, edición y borrado quedan registradas con estados de sincronización (`PENDIENTE_CREAR`, `PENDIENTE_ACTUALIZAR`, `PENDIENTE_ELIMINAR`).
* **Sincronización Automática con Mutex**: Mediante `NetworkObserver` (`ConnectivityManager.NetworkCallback`), la app detecta cuando se restablece la red y ejecuta la sincronización de pendientes en segundo plano sin duplicar registros.
* **Consumo de Microservicios**: Conexión vía **Retrofit2 + Gson** a microservicios Spring Boot independientes.
* **API Externa Integrada**: Consulta en vivo de la temperatura en San Bernardo mediante la API pública de **Open-Meteo**.
* **Pruebas Unitarias Robustas**: 123 pruebas unitarias (JUnit 4, MockK, Coroutines Test). Cobertura de líneas (JaCoCo): **88.80%** en `viewmodel` y **85.16%** en `data.repository` (ambos ≥ 80%).
---

  Solo para desarrollo y demostración. Cámbiala antes de cualquier uso real.

## Arquitectura del código

```
com.example.eduffixx
├── data
│   ├── local                 # Persistencia local con Room
│   │   ├── dao               # TicketLocalDao, UsuarioLocalDao
│   │   ├── entity            # TicketLocal (con estado de sincronización), UsuarioLocal
│   │   └── AppDatabase.kt
│   ├── model                 # Modelos de dominio: Ticket, Usuario, RolUsuario (jerarquía POO)
│   ├── remote                # Retrofit: servicios y cliente HTTP
│   │   ├── dto               # Objetos de transferencia (DTO)
│   │   ├── TicketApiService.kt
│   │   ├── UsuarioApiService.kt
│   │   ├── ClimaApiService.kt
│   │   └── RetrofitClient.kt
│   └── repository            # Lógica offline-first: TicketRepository, UsuarioRepository, ClimaRepository
├── ui
│   ├── screens               # Pantallas Compose (login, registro, lista, formulario, perfil, gestión, recuperación...)
│   └── theme                 # Colores, tipografía y tema Material 3
├── util
│   ├── Validadores.kt        # Reglas de validación (funciones puras)
│   └── NetworkObserver.kt    # Detección de conexión
├── viewmodel                 # AuthViewModel, TicketViewModel, ClimaViewModel, AppViewModelFactory
└── MainActivity.kt           # Navegación entre pantallas
```

**Flujo de datos:** pantalla → ViewModel → Repository → (Room y/o Retrofit) → microservicio → MySQL/PostgreSQL. La pantalla solo observa `StateFlow` y envía eventos; no contiene lógica de datos.

**Principios de POO:** la jerarquía `RolUsuario` define una operación por permiso (`puedeCrearTicket()`, `puedeEliminarTicket()`, etc.). Cada rol la sobrescribe con sus propios valores, y la interfaz consulta el rol sin conocer los detalles de cada uno.

## Contrato de endpoints

### Microservicio de usuarios (puerto `8081`)

| Método | Ruta | Descripción |
|---|---|---|
| `POST` | `/api/usuarios` | Registra una cuenta (siempre `SOLICITANTE`). |
| `POST` | `/api/usuarios/login` | Inicia sesión. Devuelve el usuario sin contraseña y con `debeCambiarContrasena`. |
| `POST` | `/api/usuarios/recuperar` | Genera una clave temporal para el RUT indicado. |
| `PUT` | `/api/usuarios/{rut}/contrasena` | Cambia la contraseña verificando la actual. |
| `GET` | `/api/usuarios` | Lista usuarios. Requiere rol `ADMINISTRADOR` (header `X-Rol`). |
| `GET` | `/api/usuarios/{rut}` | Busca un usuario por RUT. |
| `PUT` | `/api/usuarios/{rut}` | Actualiza nombre, rol y, si se envía, contraseña. |
| `PUT` | `/api/usuarios/{rut}/rol` | Cambia el rol de un usuario. Requiere `ADMINISTRADOR`. |
| `DELETE` | `/api/usuarios/{rut}` | Elimina una cuenta. |

### Microservicio de tickets (puerto `8082`)

| Método | Ruta | Descripción |
|---|---|---|
| `GET` | `/api/tickets` | Lista tickets. Acepta `?creadoPor={rut}` para filtrar. |
| `GET` | `/api/tickets/{id}` | Busca un ticket por ID. |
| `POST` | `/api/tickets` | Crea un ticket. La imagen viaja en Base64 dentro de `imagenUri`. |
| `PUT` | `/api/tickets/{id}` | Actualiza un ticket completo. |
| `PATCH` | `/api/tickets/{id}/estado` | Cambia el estado. Requiere `MANTENIMIENTO`, `SUPERVISOR` o `ADMINISTRADOR` (header `X-Rol`). |
| `DELETE` | `/api/tickets/{id}` | Elimina un ticket. Requiere `ADMINISTRADOR` (header `X-Rol`). |

El backend valida el rol con el header `X-Rol` que envía la app. Es un control simple para la demostración, **no** es seguridad de producción (no hay tokens ni JWT).

### API externa (Open-Meteo)

`GET https://api.open-meteo.com/v1/forecast?latitude=-33.5922&longitude=-70.6996&current_weather=true`

## Instalación y ejecución

### Requisitos
- Android Studio Ladybug / Koala o superior.
- JDK 17 configurado en el proyecto.
- SDK de Android API 34 o superior.
- Conexión a Internet (para los servicios en Render) o los microservicios corriendo en local.

### 1. Clonar
```bash
git clone https://github.com/ironpi1/EduFix.git
git clone https://github.com/hector-941D/EduFix-Back.git
```

### 2. Backend
Los microservicios están desplegados en Render:
- Usuarios: `https://edufix-back.onrender.com/`
- Tickets: `https://edufix-back-ticket.onrender.com/`

> **Importante:** el plan gratuito de Render se duerme tras un rato sin uso. La primera petición puede tardar cerca de un minuto. Abre las URLs en el navegador antes de usar la app.

Para correrlos en local, sigue el README del backend. Para el emulador, la app debe apuntar a `http://10.0.2.2:8081/` y `http://10.0.2.2:8082/`.

### 3. Ejecutar la app
1. Abre la carpeta del proyecto en Android Studio.
2. Espera a que termine la sincronización de Gradle.
3. Elige un emulador o un dispositivo físico.
4. Presiona **Run** (`Shift + F10`).

Las direcciones de los servicios están en `data/remote/RetrofitClient.kt` (`USUARIOS_BASE_URL`, `TICKETS_BASE_URL`).

## Pruebas unitarias y cobertura

## Pruebas Unitarias y Cobertura

El proyecto cuenta con **123 pruebas unitarias** (`@Test`) en `app/src/test` (8 archivos), ejecutadas con JUnit 4 + MockK + Coroutines Test. Cobertura de **líneas** medida con JaCoCo (reporte `:app:jacocoTestReport`): **viewmodel 88.80%** (349 cubiertas / 393 líneas, paquete `com.example.eduffixx.viewmodel`) y **data.repository 85.16%** (241 cubiertas / 283 líneas, paquete `com.example.eduffixx.data.repository`).

### Ejecutar las Pruebas Unitarias:
En la terminal de Android Studio (PowerShell):
```powershell
.\gradlew testDebugUnitTest
```

Cobertura medida en Android Studio (*Run with Coverage*), sobre `viewmodel` y `data.repository`:
- `viewmodel`: **80%** de líneas.
- `data`: **79%** de líneas.

> Completar con la cifra final tras la última ejecución antes de entregar.

Reporte JaCoCo:
```powershell
.\gradlew :app:jacocoTestReport
```
Se genera en `app/build/reports/jacoco/jacocoTestReport/html/index.html`.

## Firma y APK release

## Generación de APK Firmado (Release)

La firma de `release` se configura en `app/build.gradle.kts` con `signingConfigs`, leyendo las claves desde `local.properties` (archivo local, **no versionado**). Si las claves no existen, el build `release` compila sin firma y `debug` no cambia.

Claves esperadas en `local.properties` (sin valores reales):

```properties
edufix.storeFile=../release/edufix-release.jks
edufix.storePassword=TU_PASSWORD_DEL_KEYSTORE
edufix.keyAlias=edufix
edufix.keyPassword=TU_PASSWORD_DE_LA_CLAVE
```

- `edufix.storeFile`: ruta relativa al archivo `.jks` (lo genera/entrega el compañero).
- Las contraseñas y el `.jks` **no** se suben al repositorio.

Para generar el APK firmado (cuando el `.jks` y las claves estén disponibles):
```powershell
.\gradlew assembleRelease
```
El APK queda en `app/build/outputs/apk/release/`.

Verificación de firma (con `apksigner` del Android SDK):
```powershell
apksigner verify --verbose app\build\outputs\apk\release\app-release.apk
```

- `INTERNET` y `ACCESS_NETWORK_STATE`: consultas a los servicios y detección de conexión.
- Cámara: se usa la app de cámara del sistema (`TakePicture`) y la foto se comparte mediante `FileProvider`.
- Galería: selector de imágenes del sistema (`PickVisualMedia`), sin permisos adicionales.

## Commits y colaboración

Cada integrante tiene commits en ambos repositorios. El detalle de tareas y responsables está en el tablero de Trello enlazado arriba.

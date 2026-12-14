# EduFix - Gestión de Incidencias e Infraestructura Escolar

**EduFix** es una aplicación móvil nativa para Android desarrollada en **Kotlin** con la interfaz declarativa **Jetpack Compose** y arquitectura **MVVM (Model-View-ViewModel)**. La aplicación permite a solicitantes y personal de mantenimiento del Colegio San Bernardo reportar, gestionar y dar seguimiento a fallas de infraestructura en tiempo real, contando con capacidad **Offline-First** (modo sin conexión) y consumo de microservicios distribuidos.

---

## 🏛️ Arquitectura del Proyecto (MVVM + Offline-First)

La aplicación implementa una arquitectura limpia (*Clean Architecture*) estructurada en tres capas principales:

```
┌───────────────────────────────────────────────────────────┐
│                    UI (Jetpack Compose)                   │
│   Pantallas: Bienvenida, Login, Registro, Lista, Form, Perfil │
└─────────────────────────────┬─────────────────────────────┘
                              │ Observa StateFlow / Envía Eventos
┌─────────────────────────────▼─────────────────────────────┐
│                         ViewModel                         │
│       AuthViewModel | TicketViewModel | ClimaViewModel      │
└─────────────────────────────┬─────────────────────────────┘
                              │ Lógica de Negocio
┌─────────────────────────────▼─────────────────────────────┐
│                         Repository                        │
│     UsuarioRepository | TicketRepository | ClimaRepository  │
└──────────────┬──────────────────────────────┬─────────────┘
               │ Local                        │ Remoto
┌──────────────▼─────────────┐ ┌──────────────▼─────────────┐
│    Caché / Cola Local      │ │    Microservicios REST    │
│    (Room / SQLite DAO)     │ │   (Retrofit2 + Spring)    │
└────────────────────────────┘ └────────────────────────────┘
```

### Características Técnicas Destacadas:
* **Offline-First con Cola de Sincronización**: Todos los tickets y datos de usuario se persisten localmente en **Room/SQLite** (`TicketLocal`, `UsuarioLocal`). Cuando la conexión falla (por ejemplo, al activar el **Modo Avión**), las operaciones de creación, edición y borrado quedan registradas con estados de sincronización (`PENDIENTE_CREAR`, `PENDIENTE_ACTUALIZAR`, `PENDIENTE_ELIMINAR`).
* **Sincronización Automática con Mutex**: Mediante `NetworkObserver` (`ConnectivityManager.NetworkCallback`), la app detecta cuando se restablece la red y ejecuta la sincronización de pendientes en segundo plano sin duplicar registros.
* **Consumo de Microservicios**: Conexión vía **Retrofit2 + Gson** a microservicios Spring Boot independientes.
* **API Externa Integrada**: Consulta en vivo de la temperatura en San Bernardo mediante la API pública de **Open-Meteo**.
* **Pruebas Unitarias Robustas**: 123 pruebas unitarias (JUnit 4, MockK, Coroutines Test). Cobertura de líneas (JaCoCo): **88.80%** en `viewmodel` y **85.16%** en `data.repository` (ambos ≥ 80%).
---

## 🛠️ Estructura del Código (`com.example.eduffixx`)

```text
com.example.eduffixx
├── data
│   ├── local                # Persistencia local con Room
│   │   ├── dao              # TicketLocalDao, UsuarioLocalDao
│   │   ├── entity           # TicketLocal (con SyncEstado), UsuarioLocal
│   │   └── AppDatabase.kt   # Singleton de Room Database
│   ├── model                # Modelos de Dominio (Ticket, Usuario)
│   ├── remote               # Interfaces Retrofit y Cliente HTTP
│   │   ├── dto              # LoginRequest, TicketDto, UsuarioDto, ClimaResponse
│   │   ├── TicketApiService.kt
│   │   ├── UsuarioApiService.kt
│   │   ├── ClimaApiService.kt
│   │   └── RetrofitClient.kt
│   └── repository           # Repositorios con lógica Offline-First
│       ├── TicketRepository.kt
│       ├── UsuarioRepository.kt
│       ├── ClimaRepository.kt
│       └── Resultado.kt     # Sealed class (Exito, Error, Cargando)
├── ui
│   ├── screens              # Pantallas en Jetpack Compose
│   │   ├── PantallaBienvenida.kt
│   │   ├── PantallaLogin.kt
│   │   ├── PantallaRegistro.kt
│   │   ├── PantallaListaTickets.kt
│   │   ├── PantallaFormulario.kt
│   │   └── PantallaEditarPerfil.kt
│   └── theme                # Sistema de diseño Material3 (Color, Theme, Type)
├── util                     # Monitoreo de Red (NetworkObserver)
├── viewmodel                # ViewModels e UI States con StateFlow
│   ├── AuthViewModel.kt
│   ├── TicketViewModel.kt
│   ├── ClimaViewModel.kt
│   └── AppViewModelFactory.kt
└── MainActivity.kt          # Actividad Principal y Navegación con Animaciones
```

---

## 🔌 Contrato de Endpoints REST

### 1. Microservicio de Usuarios (Spring Boot - Puerto `8081`)
* `POST /api/usuarios/login` -> Inicia sesión con `LoginRequest(rut, contrasena)`.
* `POST /api/usuarios` -> Registra una nueva cuenta de usuario (`SOLICITANTE` o `MANTENIMIENTO`).
* `GET /api/usuarios/{rut}` -> Obtiene los datos del usuario por RUT.
* `PUT /api/usuarios/{rut}` -> Actualiza el perfil del usuario.
* `DELETE /api/usuarios/{rut}` -> Elimina la cuenta de usuario.

### 2. Microservicio de Tickets (Spring Boot - Puerto `8082`)
* `GET /api/tickets` -> Obtiene la lista completa de tickets de mantenimiento.
* `GET /api/tickets/{id}` -> Obtiene el detalle de un ticket por ID.
* `POST /api/tickets` -> Crea un nuevo ticket de incidencia (acepta imagen en Base64).
* `PUT /api/tickets/{id}` -> Actualización completa del ticket.
* `PATCH /api/tickets/{id}/estado` -> Cambia el estado del ticket (`"Pendiente"` / `"Resuelto"`).
* `DELETE /api/tickets/{id}` -> Elimina un ticket de la base de datos MySQL.

### 3. API Externa Pública (Open-Meteo)
* `GET https://api.open-meteo.com/v1/forecast?latitude=-33.5922&longitude=-70.7025&current_weather=true` -> Consulta la temperatura actual en San Bernardo.

---

## 🚀 Guía de Instalación y Ejecución

### Requisitos Previos:
* Android Studio Ladybug / Koala o superior.
* JDK 17 configurado en el proyecto.
* SDK de Android (API 34 o 37).
* Microservicios Spring Boot ejecutándose en local (puertos 8081 y 8082).

### 1. Clonar los Repositorios:
```bash
# Repositorio de la App Android
git clone https://github.com/ironpi1/EduFix.git

# Repositorio del Backend (Microservicios Spring Boot)
git clone https://github.com/hector-941D/EduFix-Back.git
```

### 2. Ejecutar el Backend:
Inicia los microservicios de Usuarios y Tickets en tu entorno Spring Boot (asegurándote de tener la base de datos MySQL configurada).

### 3. Ejecutar la App en Android Studio:
1. Abre la carpeta del proyecto en Android Studio.
2. Espera a que la sincronización de Gradle finalice automáticamente.
3. Selecciona un emulador de Android o un dispositivo físico conectado vía USB.
4. Presiona **Run** (`Shift + F10`).

> **Nota para Emulador**: El emulador conecta al backend de tu equipo utilizando `http://10.0.2.2:8081/` y `http://10.0.2.2:8082/`.

---

## Pruebas Unitarias y Cobertura

El proyecto cuenta con **123 pruebas unitarias** (`@Test`) en `app/src/test` (8 archivos), ejecutadas con JUnit 4 + MockK + Coroutines Test. Cobertura de **líneas** medida con JaCoCo (reporte `:app:jacocoTestReport`): **viewmodel 88.80%** (349 cubiertas / 393 líneas, paquete `com.example.eduffixx.viewmodel`) y **data.repository 85.16%** (241 cubiertas / 283 líneas, paquete `com.example.eduffixx.data.repository`).

### Ejecutar las Pruebas Unitarias:
En la terminal de Android Studio (PowerShell):
```powershell
.\gradlew testDebugUnitTest
```

### Generar Reporte de Cobertura JaCoCo:
```powershell
.\gradlew :app:jacocoTestReport
```
El reporte HTML navegable se generará en:
`app/build/reports/jacoco/jacocoTestReport/html/index.html`

---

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

---

## 🔗 Repositorios Oficiales

* **Frontend Android**: [https://github.com/ironpi1/EduFix.git](https://github.com/ironpi1/EduFix.git)
* **Backend Spring Boot**: [https://github.com/hector-941D/EduFix-Back.git](https://github.com/hector-941D/EduFix-Back.git)

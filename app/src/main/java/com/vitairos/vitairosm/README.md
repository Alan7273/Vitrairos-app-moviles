# VITAIROS-M · Experiencia móvil de orientación y acompañamiento

App móvil Android (Kotlin + Jetpack Compose) para VITAIROS SpA, desarrollada para
DSY1105 Desarrollo de Aplicaciones Móviles, Duoc UC Valparaíso.
Usa solo datos ficticios. No entrega diagnósticos ni reemplaza la atención profesional.

## 1. Nombre del proyecto
VITAIROS-M (paquete `com.vitairos.vitairosm`)

## 2. Integrantes
| Nombre | Rol |
|---|---|
| <Alan Cubillos Neira> | < App móvil y pruebas> | 
|< Microservicios y documentación> |

Tablero Trello: <enlace al tablero>

## 3. Funcionalidades
- Onboarding con límites éticos y aceptación explícita.
- Acceso simulado con rol (persona usuaria / profesional) y botón de usuario demo.
- Home de continuidad: check-in de hoy, racha, próximo paso, próxima cita.
- Check-in emocional (solo el ánimo es obligatorio), con edición y eliminación.
- Bitácora e historial con resumen de los últimos 7 días.
- Orientación conversacional guiada (árbol determinístico) con tarjeta "Tu próximo paso".
- Respiración guiada con temporizador.
- Biblioteca de recursos con búsqueda, filtros y favoritos (offline).
- Profesionales ficticios, agenda de citas (solicitar, reprogramar, cancelar) y panel profesional demo.
- Protocolo de crisis: detección de señales, pantalla de ayuda urgente y botón permanente.
- Perfil, PIN opcional de 4 dígitos y recordatorios (simulados).
- Offline-first con Room y sincronización con microservicios (Pendiente / Sincronizando / Datos respaldados).
- API externa: clima de Open-Meteo para la tarjeta "Tu pausa al aire libre".

**Arquitectura:** MVVM. `Screen → ViewModel → Repository → Room / Retrofit`.

## 4. Endpoints utilizados

### Microservicio `checkins` (puerto 8081, H2)
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/checkins?usuarioEmail=` | Lista los check-ins de un usuario |
| GET | `/api/checkins/{id}` | Obtiene un check-in |
| POST | `/api/checkins` | Crea un check-in |
| PUT | `/api/checkins/{id}` | Actualiza un check-in |
| DELETE | `/api/checkins/{id}` | Elimina un check-in |

### Microservicio `citas` (puerto 8082, H2)
| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/citas?usuarioEmail=` | Lista las citas de un usuario |
| GET | `/api/citas/{id}` | Obtiene una cita |
| POST | `/api/citas` | Crea una cita |
| PUT | `/api/citas/{id}` | Actualiza una cita (estado, fecha) |
| DELETE | `/api/citas/{id}` | Elimina una cita |

### API externa (Retrofit)
| Método | URL | Uso |
|---|---|---|
| GET | `https://api.open-meteo.com/v1/forecast?latitude=-33.0472&longitude=-71.6127&current=temperature_2m,weather_code,is_day` | Clima actual de Valparaíso |

## 5. Pasos para ejecutar
1. Clonar el repositorio.
2. Levantar los microservicios (Java 17+). En cada carpeta (`checkins` y `citas`):
   ```
   .\mvnw.cmd spring-boot:run
   ```
   Deben quedar corriendo en los puertos 8081 y 8082.
3. Abrir la carpeta de la app en Android Studio y esperar el Gradle Sync.
4. Elegir un emulador (API 24 o superior) y presionar Run.
   El emulador accede al PC con `10.0.2.2`. En un celular real, cambiar las URLs en
   `data/remote/ApiClient.kt` por la IP del PC.
5. Credenciales demo:
    - Persona usuaria: `demo@vitairos.cl` / `demo123`
    - Profesional: `profesional@vitairos.cl` / `demo123`
6. Pruebas unitarias y cobertura:
   ```
   .\gradlew.bat testDebugUnitTest
   .\gradlew.bat createDebugUnitTestCoverageReport
   ```
   Reporte: `app/build/reports/coverage/test/debug/index.html`
7. APK firmado:
   ```
   .\gradlew.bat assembleRelease
   ```
   Resultado: `app/build/outputs/apk/release/app-release.apk` (copia en `vitairos-m-firmado.apk`).

## 6. APK firmado y .jks
- APK: `vitairos-m-firmado.apk`
- Llave: `app/vitairos-release.jks` (alias `vitairos`, contraseña de uso académico)
- Configuración: bloque `signingConfigs` en `app/build.gradle.kts`

<Pegar aquí la captura del APK generado, del archivo .jks en el proyecto y de la verificación con apksigner.>

## Evidencias
- Trello: <captura del tablero con tareas distribuidas>
- Cobertura: <captura del reporte JaCoCo>
- CRUD de los microservicios: <capturas de Postman o Thunder Client>

## Aviso
Proyecto académico con datos ficticios. VITAIROS-M no realiza diagnósticos, no prescribe
tratamientos, no entrega terapia y no reemplaza la atención de profesionales de salud.
Los números de ayuda urgente deben verificarse antes de cualquier despliegue real.
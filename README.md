# VetApp - Sistema de Gestión Hospitalaria Veterinaria

**VetApp** es una aplicación móvil nativa desarrollada en **Kotlin** y **Jetpack Compose** para la administración de clínicas veterinarias. La aplicación se conecta a un backend desarrollado con **Django REST Framework** y una base de datos **PostgreSQL**, permitiendo gestionar pacientes, turnos médicos y vacunas en tiempo real.

---

## Tecnologías Utilizadas

### Frontend Móvil

* Kotlin
* Jetpack Compose
* Retrofit
* Navigation Compose
* ViewModel

### Backend

* Django REST Framework
* PostgreSQL
* JWT Authentication

---

## Requisitos de Instalación

Para abrir, compilar y ejecutar este proyecto necesitas:

| Requisito      | Versión                     |
| -------------- | --------------------------- |
| Android Studio | Koala (2024.1.1) o superior |
| JDK            | 17                          |
| SDK Mínimo     | API 24 (Android 7.0 Nougat) |
| SDK Objetivo   | API 34 (Android 14)         |

---

## Configuración de la URL Base del Backend

Para conectar la aplicación con tu servidor Django, modifica la URL base en la capa de red del proyecto (por ejemplo en `NetworkModule.kt` o archivo de constantes).

### Emulador Android Studio

```kotlin
const val BASE_URL = "http://10.0.2.2:8000/api/"
```

### Dispositivo Físico

```kotlin
const val BASE_URL = "http://paucar-veterinaria.uaeftt.site/api/"
```

---

## Usuarios de Prueba

El sistema implementa control de acceso basado en roles.

| Usuario   | Contraseña | Rol                          |
| --------- | ---------- | ---------------------------- |
| admin     | admin   | Staff Médico (Administrador) |
| user_test | user123    | Usuario Normal               |

### Staff Médico (Administrador)

* Crear registros
* Consultar información
* Actualizar registros
* Eliminar registros
* Acceso completo al sistema

### Usuario Normal

* Consulta de información
* Búsquedas
* Visualización de datos
* Sin permisos de modificación

---

## Entidades Implementadas

La aplicación está organizada en siete módulos principales:

### 1. Autenticación

Gestión de inicio de sesión y almacenamiento seguro del token JWT.

### 2. Usuarios

Administración de perfiles y permisos.

### 3. Mascotas

Registro de pacientes veterinarios:

* Nombre
* Especie
* Raza
* Fecha de nacimiento
* Dueño
* Teléfono

### 4. Servicios

Catálogo de servicios médicos disponibles.

### 5. Items Clínicos

Control de:

* Medicamentos
* Insumos médicos
* Insumos quirúrgicos

### 6. Tickets de Atención

Gestión de turnos y sala de espera.

### 7. Vacunas

Historial médico y calendario de vacunación.

---

## Pantallas Implementadas

### Login

Formulario seguro para autenticación de usuarios.

### Dashboard Clínico

Panel principal con accesos rápidos y navegación.

### Catálogo de Mascotas

* Listado paginado
* Búsqueda por nombre
* Integración con API REST

### Detalle de Mascota

Visualización completa de:

* Datos del paciente
* Información del propietario
* Historial asociado

### CRUD de Mascotas

Creación y edición de registros.


### Control de Vacunas

Consulta del historial de vacunación.

---

## Consumo de API con JWT

Todos los endpoints protegidos requieren enviar el token JWT en la cabecera HTTP.

### Servicio Retrofit

```kotlin
interface MascotaApi {

    @GET("mascotas/")
    suspend fun getMascotas(
        @Header("Authorization") token: String,
        @Query("search") query: String?,
        @Query("page") page: Int
    ): Response<Map<String, Any>>

    @POST("mascotas/")
    suspend fun createMascota(
        @Header("Authorization") token: String,
        @Body payload: MascotaPayload
    ): Response<Mascota>
}
```

---

## Pruebas con Postman

### Headers requeridos

```http
Content-Type: application/json
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6...[TOKEN_JWT]
```

---

## ⚠️ Manejo de Errores HTTP

La aplicación contempla los principales escenarios de error:

### Error 400 - Datos Inválidos

Campos obligatorios vacíos o formatos incorrectos.

### Error 401 / 403 - No Autorizado

Sesión expirada o permisos insuficientes.

### Error 404 - No Encontrado

El recurso solicitado no existe.

### Error 500 - Error Interno del Servidor

Fallo temporal en el backend.

### Error de Conectividad

Sin acceso a internet o servidor no disponible.

---

## Ejecución del Proyecto

### 1. Clonar el repositorio

```bash
git clone https://github.com/Arielp22/kotlin-vet-paucar
```

### 2. Abrir el proyecto

Abrir Android Studio y seleccionar:

```text
Open Project
```

### 3. Sincronizar Gradle

Esperar que finalice la descarga de dependencias.

### 4. Configurar Backend

Actualizar la constante:

```kotlin
BASE_URL
```

con la dirección IP correspondiente.

### 5. Ejecutar la aplicación

* Conectar un dispositivo físico con Depuración USB habilitada.
* O iniciar un emulador Android.

Presionar:

```text
Run 'app'
```

---

## Generar APK

En Android Studio:

```text
Build
 └── Build Bundle(s) / APK(s)
      └── Build APK(s)
```

APK generado en:

```text
app/build/outputs/apk/debug/app-debug.apk
```

---

## 📸 Características Destacadas

✅ Autenticación JWT

✅ Gestión de usuarios por roles

✅ CRUD completo de mascotas

✅ Control de vacunas

✅ Sala de espera y tickets

✅ Consumo de API REST con Retrofit

✅ Arquitectura moderna con Jetpack Compose

✅ Integración con Django REST Framework

---

## Ariel Paucar

Proyecto académico desarrollado para la gestión hospitalaria veterinaria utilizando Android Nativo, Django REST Framework y PostgreSQL.

# MEDISOFT Mobile

Aplicación móvil profesional para la gestión médica, administrativa y financiera de obras sociales, prepagas y clínicas.

## 📋 Descripción

MEDISOFT Mobile es una aplicación Android nativa desarrollada como parte de una tesis de la carrera Analista de Sistemas – Escuela Da Vinci. La aplicación se conecta a un backend Laravel 11 con base de datos MySQL 8.

## 🏗️ Arquitectura

- **Arquitectura**: MVVM (Model-View-ViewModel)
- **Lenguaje**: Kotlin (compatible con Java 17)
- **IDE**: Android Studio
- **Backend**: API REST Laravel 11 (PHP 8.3, Sanctum/JWT)
- **Base de datos**: MySQL 8 (remoto) + Room + SQLCipher (local)
- **Diseño**: Material Design 3 (modo claro/oscuro)
- **Seguridad**: AES-256 + HTTPS (TLS 1.3) + JWT Tokens

## 🔧 Configuración

### Requisitos Previos

- Android Studio Hedgehog o superior
- JDK 17
- Android SDK (minSdk 26, targetSdk 34)
- Firebase Project configurado

### Instalación

1. Clonar el repositorio
2. Abrir el proyecto en Android Studio
3. Configurar `google-services.json` en `app/`
4. Actualizar `Constants.kt` con la URL de tu API Laravel
5. Sincronizar dependencias de Gradle
6. Compilar y ejecutar

## 📦 Módulos Principales

### 1. Autenticación
- Login por DNI o Email + Contraseña
- Registro con activación por correo electrónico
- Recuperación de contraseña
- Manejo de JWT + Refresh Tokens
- Sesión segura con EncryptedSharedPreferences

### 2. Facturación
- Listar facturas por estado (Pagadas / Adeudadas / Futuras)
- Filtros por período (mes/año)
- Visualizar detalles y descargar PDF

### 3. Pagos
- Integración Mercado Pago Checkout Pro
- Confirmación automática mediante webhook
- Cambio de estado de factura tras el pago

### 4. Soporte Técnico
- Crear tickets con mensaje + imagen
- Ver estado del ticket (pendiente, en curso, resuelto)
- Enlace con WhatsApp Business API

### 5. Perfil de Usuario
- Editar datos personales
- Subir foto de perfil
- Cambiar idioma y modo oscuro

### 6. Notificaciones Push
- Firebase Cloud Messaging (FCM)
- Alertas sobre vencimientos, pagos confirmados, respuestas de soporte

### 7. Modo Offline
- Cache local con Room (cifrado SQLCipher)
- Sincronización automática al reconectarse

## 🔐 Seguridad

- Cifrado AES-256 en almacenamiento local
- HTTPS obligatorio (TLS 1.3)
- Validación de certificados (Certificate Pinning)
- Autenticación JWT (Bearer Token)
- Cumplimiento Ley 25.326 / GDPR

## 🌍 Internacionalización

- Español (Argentina, Paraguay, Uruguay)
- Detección automática de región

## 📱 Compatibilidad

- Android 8.0 (API 26) → Android 14 (API 34)
- Optimizado para Android 11-15

## 🧪 Pruebas

- Cobertura ≥ 75% (JUnit + Espresso)
- Pruebas unitarias y de integración

## 📄 Licencia

Este proyecto es parte de una tesis académica.

## 👥 Autor

Desarrollado como parte de la tesis de la carrera Analista de Sistemas – Escuela Da Vinci.

## 📞 Soporte

Para soporte técnico, crear un ticket desde la aplicación o contactar vía email.

---

**Nota**: Este es un proyecto académico. Para uso en producción, configurar adecuadamente Firebase, Mercado Pago, y el backend Laravel.


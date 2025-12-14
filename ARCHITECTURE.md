# Arquitectura MEDISOFT Mobile

## Estructura del Proyecto

```
app/
├── ui/                    # Activities y Fragments
│   ├── LoginActivity.kt
│   ├── RegisterActivity.kt
│   └── MainActivity.kt
├── viewmodel/            # ViewModels con LiveData
│   ├── LoginViewModel.kt
│   ├── RegisterViewModel.kt
│   └── FacturaViewModel.kt
├── repository/           # Capa de datos (API + Room)
│   ├── AuthRepository.kt
│   ├── FacturaRepository.kt
│   ├── PagoRepository.kt
│   └── TicketRepository.kt
├── network/              # Retrofit, OkHttp, Interceptors
│   ├── ApiService.kt
│   ├── RetrofitClient.kt
│   └── AuthInterceptor.kt
├── model/                # POJOs (Data Classes)
│   ├── Usuario.kt
│   ├── Factura.kt
│   ├── Pago.kt
│   ├── Ticket.kt
│   └── Plan.kt
├── db/                   # Room Database
│   ├── entity/
│   ├── dao/
│   └── MedisoftDatabase.kt
├── utils/                # Utilidades
│   ├── Constants.kt
│   ├── SessionManager.kt
│   ├── NetworkUtils.kt
│   └── DateUtils.kt
└── service/              # Servicios (Firebase, etc.)
    └── FirebaseMessagingService.kt
```

## Flujo de Datos MVVM

```
UI (Activity/Fragment)
    ↓
ViewModel (LiveData)
    ↓
Repository (Single Source of Truth)
    ↓
    ├── API Service (Retrofit) → Backend Laravel
    └── Room Database → Cache Local (SQLCipher)
```

## Seguridad

1. **EncryptedSharedPreferences**: Almacenamiento seguro de tokens JWT
2. **SQLCipher**: Base de datos local cifrada
3. **TLS 1.3**: Comunicación segura con el servidor
4. **Certificate Pinning**: Validación de certificados (configurar en producción)
5. **JWT Tokens**: Autenticación con refresh tokens

## Modo Offline

- Los datos se almacenan en Room Database con SQLCipher
- Los repositorios intentan primero obtener datos de la API
- Si falla, obtienen datos de la base de datos local
- WorkManager sincroniza datos cuando hay conexión

## Notificaciones Push

- Firebase Cloud Messaging (FCM)
- Servicio: `FirebaseMessagingService`
- Tipos de notificaciones:
  - Vencimientos de facturas
  - Pagos confirmados
  - Respuestas de soporte

## Integraciones

- **Mercado Pago**: Checkout Pro SDK
- **Firebase**: Cloud Messaging y Analytics
- **WhatsApp Business API**: Para soporte técnico


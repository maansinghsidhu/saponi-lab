# Política de Privacidad — SaponiLab

**Fecha de vigencia:** 27 de diciembre de 2026  
**Aplicación:** SaponiLab (`com.northfield.saponilab`)  
**Desarrollador:** Northfield Software LTD  
**Dirección registrada:** 89 Queens Head Road, Birmingham, Reino Unido  
**Correo electrónico de contacto:** maanindersinghsidhu@gmail.com

---

## 1. Arquitectura Fuera de Línea (Offline-First)

SaponiLab está diseñado como un libro de formulación botánica de jabones y velas fuera de línea. Todas las funciones principales—incluidos los cálculos de sosa para saponificación (NaOH, KOH, híbridos de sosa dual), perfiles de ácidos grasos de 86 aceites, escalado de carga de fragancia de velas, cuentas regresivas del panel de curado, cálculos de COGS unitarios, widgets de pantalla de inicio Glance, copias de seguridad CSV/JSON y tarjetas de banco imprimibles—operan localmente en su dispositivo Android sin requerir conexión a internet ni cuenta de usuario.

## 2. Datos Almacenados Localmente en su Dispositivo

De manera predeterminada, sus formulaciones guardadas, especificaciones personalizadas de aceites/ceras, fechas de inicio de curado y preferencias de estudio (nombre de marca del estudio, unidades de masa/temperatura, símbolo de moneda y configuraciones de tema) se almacenan exclusivamente en el almacenamiento local de Android (base de datos SQLite de Room y Jetpack DataStore) dentro del sandbox privado de la aplicación SaponiLab.

- **Cero SDKs de Publicidad:** SaponiLab no contiene redes publicitarias de terceros ni rastreadores de comportamiento.
- **Cero Venta de Datos:** Northfield Software LTD nunca vende, alquila ni comparte sus formulaciones o información personal con corredores de datos.

## 3. Escáner Opcional de Documentos IA SDS e IFRA (Atelier Pro)

Si desbloquea **Atelier Pro** y elige analizar una Hoja de Datos de Seguridad (SDS) de un proveedor, extracto de certificado IFRA o factura de ingredientes:

- **Selección de Fotos sin Permisos Amplios:** SaponiLab utiliza el selector de fotos del sistema Android (`PickVisualMedia`), por lo que la aplicación nunca solicita acceso amplio a su galería de fotos o almacenamiento de la cámara.
- **Procesamiento Efímero:** Solo el extracto de texto específico o la foto del documento que envíe explícitamente se transmite por TLS a **Firebase AI Logic (Gemini 2.5 Flash)** únicamente para extraer campos estruturados de seguridad de formulación (carga máxima segura para la piel, carga de velas, punto de inflamación y costo unitario). SaponiLab no retiene imágenes SDS subidas en servidores externos.

## 4. Copia de Seguridad Opcional en la Nube y Sincronización Multidispositivo (Atelier Pro)

La sincronización en la nube es estrictamente **opcional**:

- Si elige **Iniciar sesión con Google** a través del Administrador de Credenciales de Android, SaponiLab autentica su cuenta a través de **Firebase Authentication** utilizando un inquilino aislado de Identity Platform (`saponi-lab-4km8q`).
- Cuando toca **Copia de seguridad en la nube**, sus registros de lotes guardados se encriptan en tránsito (HTTPS/TLS) y se almacenan bajo su ID de usuario autenticado (`users/{uid}/batches`) en una base de datos isolada de Cloud Firestore (`saponi-lab`).
- Puede cerrar sesión en cualquier momento desde **Atelier Pro -> Sincronización opcional de estudio en la nube** o solicitar la eliminación permanente de los registros sincronizados en la nube enviando un correo a `maanindersinghsidhu@gmail.com`.

## 5. Facturación de Google Play

Las suscripciones opcionales de **Atelier Pro** y las compras de por vida se procesan directamente a través de **Google Play Billing**. Northfield Software LTD nunca recibe ni almacena los números de su tarjeta de crédito, detalles bancarios o credenciales de pago.

## 6. Sus Derechos y Eliminación de Datos

- **Datos Locales:** Puede eliminar lotes guardados individuales dentro del espacio de trabajo de Curado y COGS o borrar todos los datos locales de la aplicación en cualquier momento a través de **Configuración de Android -> Aplicaciones -> SaponiLab -> Almacenamiento -> Borrar datos** (o desinstalando la aplicación).
- **Datos en la Nube y Consultas:** Para solicitar acceso o eliminación de datos de respaldo opcionales en la nube, o para cualquier pregunta sobre privacidad bajo UK GDPR / EU GDPR / CCPA, contacte a **Northfield Software LTD** en `maanindersinghsidhu@gmail.com`.

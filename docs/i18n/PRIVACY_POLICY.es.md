# Política de Privacidad — GrainSpec

**Fecha de vigencia:** 28 de diciembre de 2026  
**Desarrollador:** Northfield Software LTD (Maani Singh)  
**Dirección:** 89 Queens Head Road, Birmingham, Reino Unido  
**Contacto:** support@northfieldsoftware.co.uk  
**URL de la política pública:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#grain-spec

## 1. Datos Locales Offline
GrainSpec opera sin conexión por defecto sin requerir cuentas o inicios de sesión. Sus registros de lotes de madera, lecturas de humedad y preferencias se almacenan localmente en su dispositivo mediante Android Room y Jetpack DataStore.

## 2. Inspección por Cámara y Fotos
El permiso de cámara (`android.permission.CAMERA`) se utiliza exclusivamente dentro de la pantalla de la Lupa Macro 10x para visualización de contraveta en vivo. Las imágenes seleccionadas o compartidas mediante Share Target permanecen en su dispositivo a menos que active explícitamente una inspección fotográfica Pro con IA Gemini.

## 3. Sincronización Cloud e IA (GrainSpec Pro)
- **Gemini 2.5 Flash (Firebase AI Logic):** Cuando presiona **Inspeccionar Contraveta** como usuario Pro activo, la imagen seleccionada y el prompt macroscópico se transmiten de forma segura a Google Firebase AI Logic para devolver el análisis de especies y defectos.
- **Google Sign-In y Cloud Firestore:** El respaldo opcional de taller utiliza Google Credential Manager y Firebase Auth aislado (`grain-spec-6x5bc`) para sincronizar únicamente sus lotes guardados en nuestra base de datos dedicada (`grain-spec`). Puede cerrar sesión o eliminar datos locales en cualquier momento.

## 4. Facturación y Anuncios
GrainSpec contiene **cero SDKs de publicidad de terceros**. Las suscripciones y compras vitalicias se procesan estrictamente mediante Google Play Billing.

## 5. Eliminación de Datos y Contacto
Para solicitar la eliminación de registros de respaldo en la nube, envíe un correo a `support@northfieldsoftware.co.uk` con el correo de su cuenta o cierre sesión y elimine los registros sincronizados en Ajustes.
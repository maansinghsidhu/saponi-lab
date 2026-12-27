# SaponiLab

**SaponiLab** (`com.northfield.saponilab`) es un libro de registro de botica botánica y calculadora de formulación de precisión fuera de línea, diseñado para artesanos fabricantes de jabón y velas.

---

## Características Principales

### 1. Calculadora de Saponificación (Jabón)
- **Soporte para NaOH, KOH y Sosa Dual**: Formule lotes de proceso en frío y en caliente con absoluta precisión química.
- **Más de 85 aceites base**: Base de datos integral de aceites con perfil automático de ácidos grasos.
- **Radar de calidad de barra de 6 ejes**: Visualice instantáneamente las características de la barra (dureza, limpieza, acondicionamiento, espuma, cremosidad, índice de yodo).
- **Descuentos de sobreengrasado y agua**: Relaciones agua-aceite y porcentajes de sobreengrasado totalmente personalizables.

### 2. Estudio de Formulación de Velas
- **Cálculo de carga de fragancia**: Relaciones exactas de cera a fragancia ($W = T / (1 + f)$).
- **Escalado multi-recipiente**: Escale los pesos de cera y mecha sin problemas en múltiples moldes.
- **Guías de temperatura de vertido de cera**: Datos de referencia en más de 14 familias de cera (soja, abeja, parafina, coco, palma).

### 3. Superpoderes Nativos de Android
- **Widget de cuenta regresiva del panel de curado (Glance)**: Monitoree las cuentas regresivas de curado para lotes activos de jabón y velas directamente en su pantalla de inicio.
- **Azulejo de Configuración Rápida (Quick Settings Tile)**: Inicie instantáneamente los temporizadores de lotes.
- **Accesos directos de aplicaciones**: Inicie rápidamente nuevas formulaciones de jabón o velas desde su lanzador.

### 4. Herramientas de Negocio y Exportación
- **Libro de COGS de lotes**: Realice un seguimiento de los costos unitarios de aceites, sosa, aceites de fragancia y envases.
- **Precios de margen**: Calcule precios mayoristas y minoristas con márgenes sugeridos.
- **Exportación**: Exporte fórmulas y registros de lotes a CSV, JSON y tarjetas de banco imprimibles.

### 5. Atelier Pro (Actualización Opcional)
- **Escáner AI SDS / IFRA**: Impulsado por Gemini 2.5 Flash para analizar hojas de seguridad de fragancias.
- **Hojas INCI de Estudio con Marca**: Genere hojas profesionales de formulación en PDF.
- **Sincronización Multidispositivo**: Copia de seguridad segura en la nube a través de Firebase Firestore.

---

## Privacidad y Garantía Fuera de Línea
- **100% Fuera de Línea**: Los cálculos principales y el libro de lotes no requieren conexión a internet.
- **Cero Anuncios**: Espacio de trabajo artesanal limpio y sin distracciones.
- **Sin Inicio de Sesión Forzado**: Úselo instantáneamente sin muros de registro de cuentas.

---

## Compilación desde el Código Fuente

```bash
# Clone u abra el repositorio en D:\App Factory\apps\saponi-lab
./gradlew assembleDebug
./gradlew testDebugUnitTest
```

---

## Licencia
Licenciado bajo la **Licencia Apache 2.0**. Desarrollado por **Northfield Software LTD**.

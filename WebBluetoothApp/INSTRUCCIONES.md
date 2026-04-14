# Web & Impresora Bluetooth — App Android
### Tecnologías CIWS

---

## ✅ Cómo obtener el APK (SIN instalar Android Studio)

Sigue estos pasos — son gratuitos y solo necesitas un navegador web:

### Paso 1 — Crea una cuenta en GitHub (gratis)
1. Ve a **https://github.com** y haz clic en **Sign up**
2. Regístrate con tu correo (es gratis)

### Paso 2 — Crea un repositorio y sube el proyecto
1. En GitHub, haz clic en el botón verde **"New"** (nuevo repositorio)
2. Ponle un nombre, ej: `web-bluetooth-app`
3. Déjalo en **Public**, haz clic en **Create repository**
4. Haz clic en **"uploading an existing file"**
5. **Arrastra y suelta TODOS los archivos de la carpeta `WebBluetoothApp`** al área que aparece
   - Incluye la carpeta `.github` (si no la ves, activa "mostrar archivos ocultos")
6. Escribe un mensaje como `primer commit` y haz clic en **Commit changes**

### Paso 3 — Espera que GitHub compile el APK (automático, ~5 minutos)
1. Ve a la pestaña **"Actions"** en tu repositorio
2. Verás un proceso corriendo llamado **"Compilar APK Android"**
3. Espera a que aparezca el ✅ verde (~3-5 minutos)

### Paso 4 — Descarga el APK
1. Haz clic en el proceso completado
2. Baja hasta la sección **"Artifacts"**
3. Haz clic en **"WebBluetooth-APK"** para descargar el APK
4. Instálalo en tu Android (ver instrucciones abajo)

---

## 📱 Instalar el APK en tu celular Android

1. En tu Android ve a: **Ajustes → Seguridad** (o Privacidad)
2. Activa **"Fuentes desconocidas"** o **"Instalar apps desconocidas"**
3. Copia el APK descargado a tu teléfono (USB, WhatsApp, etc.)
4. Toca el archivo APK para instalar

---

## 🚀 Cómo usar la app

### Navegador Web
- Toca la barra de URL arriba → escribe la dirección → toca **IR**
- Ejemplos: `192.168.1.10` · `miservidor.com/pos` · `https://mi-sistema.com`
- El botón Atrás del celular navega el historial

### Conectar Impresora Bluetooth
1. **Primero:** empareja la impresora en Ajustes del celular → Bluetooth
2. En la app: toca el ícono Bluetooth (arriba derecha)
3. Selecciona tu impresora de la lista
4. La barra inferior mostrará el nombre de la impresora en verde ✅

### Desconectar
- Toca el ícono Bluetooth → botón **Desconectar**

---

## 🖨️ Compatibilidad de impresoras

| Compatible | No compatible |
|---|---|
| ✅ Impresoras térmicas 58mm/80mm genéricas | ❌ Impresoras BLE (Bluetooth Low Energy) |
| ✅ Perfil SPP (Serial Port Profile) | ❌ Impresoras solo WiFi |
| ✅ Impresoras POS genéricas | |

---

## 🔒 Permisos que solicita la app

| Permiso | Uso |
|---|---|
| INTERNET | Cargar páginas web |
| BLUETOOTH_CONNECT | Conectar con la impresora |
| BLUETOOTH_SCAN | Ver dispositivos emparejados |

---

*Paquete: `com.ciws.webbluetooth` · Compatible con Android 5.0+*

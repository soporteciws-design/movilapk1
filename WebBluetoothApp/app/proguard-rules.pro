# Reglas ProGuard para WebBluetoothApp
# Mantener clases de Bluetooth
-keep class android.bluetooth.** { *; }
# Mantener Activity principal
-keep class com.ciws.webbluetooth.** { *; }

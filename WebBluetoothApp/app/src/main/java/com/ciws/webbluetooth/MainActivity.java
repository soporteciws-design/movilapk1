package com.ciws.webbluetooth;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebSettings;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class MainActivity extends AppCompatActivity {

    // Constantes
    private static final int REQUEST_BLUETOOTH_PERMISSIONS = 1001;
    private static final int REQUEST_ENABLE_BT = 1002;
    // UUID estándar SPP (Serial Port Profile) para impresoras Bluetooth genéricas
    private static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    // Vistas
    private WebView webView;
    private EditText urlEditText;
    private ProgressBar progressBar;
    private ImageButton bluetoothButton;
    private TextView statusText;

    // Bluetooth
    private BluetoothAdapter bluetoothAdapter;
    private BluetoothSocket bluetoothSocket;
    private BluetoothDevice connectedDevice;
    private OutputStream outputStream;
    private boolean isConnected = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializar vistas
        webView        = findViewById(R.id.webView);
        urlEditText    = findViewById(R.id.urlEditText);
        progressBar    = findViewById(R.id.progressBar);
        bluetoothButton = findViewById(R.id.bluetoothButton);
        statusText     = findViewById(R.id.statusText);

        setupWebView();
        setupUrlBar();

        // Inicializar Bluetooth
        bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        bluetoothButton.setOnClickListener(v -> handleBluetoothClick());

        // Página de inicio
        loadUrlInWebView("https://www.google.com");
    }

    // ─────────────────────────────────────────────
    //  WEBVIEW
    // ─────────────────────────────────────────────

    private void setupWebView() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setBuiltInZoomControls(true);
        settings.setDisplayZoomControls(false);
        settings.setSupportZoom(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                progressBar.setProgress(newProgress);
                if (newProgress == 100) {
                    progressBar.setVisibility(View.INVISIBLE);
                } else {
                    progressBar.setVisibility(View.VISIBLE);
                }
            }
        });

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                urlEditText.setText(url);
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                view.loadUrl(request.getUrl().toString());
                return true;
            }
        });
    }

    private void setupUrlBar() {
        Button goButton = findViewById(R.id.goButton);
        goButton.setOnClickListener(v -> navigateToUrl());

        urlEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_GO ||
                (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_DOWN)) {
                navigateToUrl();
                return true;
            }
            return false;
        });

        // Seleccionar todo el texto al tocar la barra URL
        urlEditText.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) urlEditText.selectAll();
        });
    }

    private void navigateToUrl() {
        String url = urlEditText.getText().toString().trim();
        if (TextUtils.isEmpty(url)) return;

        // Agregar protocolo si falta
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }

        loadUrlInWebView(url);

        // Ocultar teclado
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(urlEditText.getWindowToken(), 0);
        webView.requestFocus();
    }

    private void loadUrlInWebView(String url) {
        urlEditText.setText(url);
        webView.loadUrl(url);
    }

    // ─────────────────────────────────────────────
    //  BLUETOOTH
    // ─────────────────────────────────────────────

    private void handleBluetoothClick() {
        if (bluetoothAdapter == null) {
            Toast.makeText(this, "Este dispositivo no soporta Bluetooth", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!bluetoothAdapter.isEnabled()) {
            Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT)
                    == PackageManager.PERMISSION_GRANTED) {
                startActivityForResult(enableBtIntent, REQUEST_ENABLE_BT);
            } else {
                requestBluetoothPermissions();
            }
            return;
        }

        requestBluetoothPermissions();
    }

    private void requestBluetoothPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Android 12+ requiere permisos nuevos
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH_CONNECT)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{
                                Manifest.permission.BLUETOOTH_CONNECT,
                                Manifest.permission.BLUETOOTH_SCAN
                        },
                        REQUEST_BLUETOOTH_PERMISSIONS);
                return;
            }
        } else {
            // Android 11 e inferiores
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.BLUETOOTH)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{
                                Manifest.permission.BLUETOOTH,
                                Manifest.permission.ACCESS_FINE_LOCATION
                        },
                        REQUEST_BLUETOOTH_PERMISSIONS);
                return;
            }
        }
        showBluetoothDeviceDialog();
    }

    private void showBluetoothDeviceDialog() {
        Set<BluetoothDevice> pairedDevices;
        try {
            pairedDevices = bluetoothAdapter.getBondedDevices();
        } catch (SecurityException e) {
            Toast.makeText(this, "Sin permiso para acceder a dispositivos Bluetooth", Toast.LENGTH_SHORT).show();
            return;
        }

        if (pairedDevices == null || pairedDevices.isEmpty()) {
            new AlertDialog.Builder(this)
                .setTitle("Sin dispositivos emparejados")
                .setMessage("No encontré impresoras Bluetooth emparejadas.\n\n" +
                            "1. Ve a Ajustes → Bluetooth\n" +
                            "2. Empareja tu impresora\n" +
                            "3. Regresa y vuelve a intentarlo")
                .setPositiveButton("Ir a Ajustes", (d, w) -> {
                    startActivity(new Intent(android.provider.Settings.ACTION_BLUETOOTH_SETTINGS));
                })
                .setNegativeButton("Cancelar", null)
                .show();
            return;
        }

        final List<BluetoothDevice> deviceList = new ArrayList<>(pairedDevices);
        final String[] deviceNames = new String[deviceList.size()];

        for (int i = 0; i < deviceList.size(); i++) {
            BluetoothDevice device = deviceList.get(i);
            String name;
            try {
                name = device.getName() != null ? device.getName() : "Dispositivo desconocido";
            } catch (SecurityException e) {
                name = "Dispositivo desconocido";
            }
            deviceNames[i] = name + "\n" + device.getAddress();
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(this)
            .setTitle("🖨️  Seleccionar Impresora Bluetooth")
            .setItems(deviceNames, (dialog, which) -> {
                connectToDevice(deviceList.get(which));
            });

        if (isConnected && connectedDevice != null) {
            String currentName;
            try {
                currentName = connectedDevice.getName() != null
                    ? connectedDevice.getName() : connectedDevice.getAddress();
            } catch (SecurityException e) {
                currentName = connectedDevice.getAddress();
            }
            builder.setMessage("Conectado: " + currentName);
            builder.setNeutralButton("Desconectar", (d, w) -> disconnectBluetooth());
        }

        builder.setNegativeButton("Cancelar", null);
        builder.show();
    }

    private void connectToDevice(BluetoothDevice device) {
        String deviceName;
        try {
            deviceName = device.getName() != null ? device.getName() : device.getAddress();
        } catch (SecurityException e) {
            deviceName = device.getAddress();
        }

        final String finalDeviceName = deviceName;
        updateStatus("Conectando a " + finalDeviceName + "...");

        new Thread(() -> {
            try {
                // Cerrar conexión anterior si existe
                if (bluetoothSocket != null) {
                    try { bluetoothSocket.close(); } catch (IOException ignored) {}
                }

                BluetoothSocket socket;
                try {
                    socket = device.createRfcommSocketToServiceRecord(SPP_UUID);
                } catch (SecurityException e) {
                    runOnUiThread(() -> {
                        Toast.makeText(this, "Sin permiso Bluetooth", Toast.LENGTH_SHORT).show();
                        updateStatus("Sin conexión");
                    });
                    return;
                }

                socket.connect();
                bluetoothSocket = socket;
                outputStream    = socket.getOutputStream();
                connectedDevice = device;
                isConnected     = true;

                runOnUiThread(() -> {
                    Toast.makeText(this, "✅ Conectado a: " + finalDeviceName, Toast.LENGTH_SHORT).show();
                    bluetoothButton.setColorFilter(Color.parseColor("#4CAF50")); // Verde
                    updateStatus("🖨️ " + finalDeviceName);
                });

            } catch (IOException e) {
                isConnected = false;
                runOnUiThread(() -> {
                    String msg = e.getMessage() != null ? e.getMessage() : "Error desconocido";
                    Toast.makeText(this, "❌ No se pudo conectar:\n" + msg, Toast.LENGTH_LONG).show();
                    updateStatus("Sin conexión");
                    bluetoothButton.clearColorFilter();
                });
            }
        }).start();
    }

    private void disconnectBluetooth() {
        try {
            if (outputStream != null) outputStream.close();
            if (bluetoothSocket != null) bluetoothSocket.close();
        } catch (IOException ignored) {}

        bluetoothSocket  = null;
        outputStream     = null;
        connectedDevice  = null;
        isConnected      = false;

        bluetoothButton.clearColorFilter();
        updateStatus("Sin conexión");
        Toast.makeText(this, "Bluetooth desconectado", Toast.LENGTH_SHORT).show();
    }

    /**
     * Envía texto plano a la impresora Bluetooth conectada.
     * Puedes llamar a este método desde donde necesites.
     */
    public void sendTextToPrinter(String text) {
        if (!isConnected || outputStream == null) {
            Toast.makeText(this, "⚠️ No hay impresora conectada\nToca el ícono Bluetooth para conectar", Toast.LENGTH_LONG).show();
            return;
        }

        new Thread(() -> {
            try {
                byte[] data = (text + "\n\n\n").getBytes("UTF-8");
                outputStream.write(data);
                outputStream.flush();
                runOnUiThread(() -> Toast.makeText(this, "✅ Enviado a la impresora", Toast.LENGTH_SHORT).show());
            } catch (IOException e) {
                isConnected = false;
                runOnUiThread(() -> {
                    Toast.makeText(this, "❌ Error al imprimir: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    bluetoothButton.clearColorFilter();
                    updateStatus("Conexión perdida");
                });
            }
        }).start();
    }

    // ─────────────────────────────────────────────
    //  UTILIDADES
    // ─────────────────────────────────────────────

    private void updateStatus(String message) {
        runOnUiThread(() -> statusText.setText(message));
    }

    @Override
    public void onBackPressed() {
        if (webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_BLUETOOTH_PERMISSIONS) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                showBluetoothDeviceDialog();
            } else {
                Toast.makeText(this, "Se necesitan permisos de Bluetooth para conectar la impresora", Toast.LENGTH_LONG).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQUEST_ENABLE_BT && resultCode == RESULT_OK) {
            requestBluetoothPermissions();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        try {
            if (outputStream != null) outputStream.close();
            if (bluetoothSocket != null) bluetoothSocket.close();
        } catch (IOException ignored) {}
    }
}

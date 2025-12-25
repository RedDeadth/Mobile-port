package pe.protocolosidie.app;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.util.Base64;
import android.view.View;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import com.getcapacitor.BridgeActivity;
import java.io.File;
import java.io.FileOutputStream;

public class MainActivity extends BridgeActivity {
    
    private static final String MAIN_URL = "https://protocoloanalisis.protocolosidie.pe";
    private long lastBackPressTime = 0;
    private static final long BACK_PRESS_INTERVAL = 2000; // 2 seconds
    
    /**
     * Interfaz para comunicación entre JS y Java
     * Usa fetch dentro del WebView para mantener la sesión autenticada
     */
    public class PDFDownloadInterface {
        
        @JavascriptInterface
        public void downloadPDF(final String urlString) {
            runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    Toast.makeText(MainActivity.this, "Descargando reporte...", Toast.LENGTH_SHORT).show();
                    android.util.Log.d("PDF_DOWNLOAD", "Iniciando descarga via fetch: " + urlString);
                    
                    // Usar JavaScript fetch para descargar el PDF manteniendo la sesión del WebView
                    String jsCode = 
                        "(async function() {" +
                        "  try {" +
                        "    AndroidPDFDownloader.logDebug('Fetch iniciado para: ' + '" + urlString + "');" +
                        "    const response = await fetch('" + urlString + "', {" +
                        "      method: 'GET'," +
                        "      credentials: 'include'," +
                        "      headers: {" +
                        "        'Accept': 'application/pdf,application/json,*/*'," +
                        "        'X-Requested-With': 'XMLHttpRequest'" +
                        "      }" +
                        "    });" +
                        "    AndroidPDFDownloader.logDebug('Response status: ' + response.status);" +
                        "    AndroidPDFDownloader.logDebug('Content-Type: ' + response.headers.get('content-type'));" +
                        "    " +
                        "    // Manejar errores HTTP específicos" +
                        "    if (response.status === 403) {" +
                        "      AndroidPDFDownloader.onDownloadError('No tienes permiso para descargar este reporte.');" +
                        "      return;" +
                        "    }" +
                        "    if (response.status === 404) {" +
                        "      AndroidPDFDownloader.onDownloadError('El proyecto no existe.');" +
                        "      return;" +
                        "    }" +
                        "    if (response.status === 401) {" +
                        "      AndroidPDFDownloader.onDownloadError('Sesión expirada. Por favor, inicia sesión nuevamente.');" +
                        "      return;" +
                        "    }" +
                        "    if (!response.ok) {" +
                        "      AndroidPDFDownloader.onDownloadError('Error del servidor: ' + response.status);" +
                        "      return;" +
                        "    }" +
                        "    " +
                        "    const contentType = response.headers.get('content-type') || '';" +
                        "    if (!contentType.includes('pdf')) {" +
                        "      // Intentar leer como JSON para obtener mensaje de error" +
                        "      if (contentType.includes('json')) {" +
                        "        const json = await response.json();" +
                        "        AndroidPDFDownloader.onDownloadError(json.message || 'Error desconocido');" +
                        "        return;" +
                        "      }" +
                        "      AndroidPDFDownloader.onDownloadError('Error: El servidor no devolvió un PDF.');" +
                        "      return;" +
                        "    }" +
                        "    const blob = await response.blob();" +
                        "    AndroidPDFDownloader.logDebug('Blob size: ' + blob.size + ' bytes');" +
                        "    const reader = new FileReader();" +
                        "    reader.onloadend = function() {" +
                        "      const base64 = reader.result.split(',')[1];" +
                        "      AndroidPDFDownloader.logDebug('Base64 length: ' + base64.length);" +
                        "      AndroidPDFDownloader.onPDFDataReceived(base64);" +
                        "    };" +
                        "    reader.onerror = function() {" +
                        "      AndroidPDFDownloader.onDownloadError('Error procesando el archivo.');" +
                        "    };" +
                        "    reader.readAsDataURL(blob);" +
                        "  } catch (error) {" +
                        "    AndroidPDFDownloader.logDebug('Fetch error: ' + error.message);" +
                        "    AndroidPDFDownloader.onDownloadError('Error de conexión: ' + error.message);" +
                        "  }" +
                        "})();";
                    
                    getBridge().getWebView().evaluateJavascript(jsCode, null);
                }
            });
        }
        
        @JavascriptInterface
        public void onPDFDataReceived(final String base64Data) {
            android.util.Log.d("PDF_DOWNLOAD", "PDF recibido, guardando...");
            new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        byte[] pdfBytes = Base64.decode(base64Data, Base64.DEFAULT);
                        String fileName = "Reporte_" + System.currentTimeMillis() + ".pdf";
                        final File file = new File(getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS), fileName);
                        
                        FileOutputStream os = new FileOutputStream(file);
                        os.write(pdfBytes);
                        os.close();
                        
                        android.util.Log.d("PDF_DOWNLOAD", "PDF guardado: " + file.getAbsolutePath() + " (" + pdfBytes.length + " bytes)");
                        
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                Toast.makeText(MainActivity.this, "¡Reporte descargado!", Toast.LENGTH_SHORT).show();
                                openFile(file);
                            }
                        });
                    } catch (Exception e) {
                        android.util.Log.e("PDF_DOWNLOAD", "Error guardando PDF", e);
                        showError("Error guardando PDF: " + e.getMessage());
                    }
                }
            }).start();
        }
        
        @JavascriptInterface
        public void onDownloadError(final String errorMessage) {
            android.util.Log.e("PDF_DOWNLOAD", "Error: " + errorMessage);
            showError(errorMessage);
        }

        @JavascriptInterface
        public void logDebug(String message) {
            android.util.Log.d("PDF_DOWNLOAD", message);
        }
    }

    private void showError(final String message) {
        runOnUiThread(new Runnable() {
            @Override
            public void run() {
                Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void openFile(File file) {
        try {
            Uri contentUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", file);
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(contentUri, "application/pdf");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (Exception e) {
            showError("No hay una aplicación para abrir PDFs instalada.");
        }
    }
    
    private void injectPDFInterceptor() {
        android.util.Log.d("PDF_DOWNLOAD", "Injecting PDF Interceptor...");
        getBridge().getWebView().evaluateJavascript(
            "(function() {" +
            "  if (window.pdfInterceptorLoaded) {" +
            "    console.log('PDF Interceptor already loaded');" +
            "    return;" +
            "  }" +
            "  window.pdfInterceptorLoaded = true;" +
            "  console.log('PDF Interceptor Initializing...');" +
            "  document.addEventListener('click', function(e) {" +
            "    var anchor = e.target.closest('a');" +
            "    if (anchor && anchor.href) {" +
            "      var href = anchor.href;" +
            "      if (href.includes('/reportes/') || href.includes('/reportes-evaluaciones/')) {" +
            "        e.preventDefault();" +
            "        e.stopPropagation();" +
            "        console.log('PDF Intercepted: ' + href);" +
            "        AndroidPDFDownloader.logDebug('Click detectado en: ' + href);" +
            "        AndroidPDFDownloader.downloadPDF(href);" +
            "      }" +
            "    }" +
            "  }, true);" +
            "  console.log('PDF Interceptor Loaded');" +
            "  AndroidPDFDownloader.logDebug('Interceptor de PDF activado correctamente');" +
            "})();",
            null
        );
    }
    
    /**
     * Inyecta CSS personalizado para arreglar el sidebar en móvil
     * Esto asegura que el sidebar use la altura completa de la pantalla visible
     * y que el botón de cerrar sesión sea siempre visible
     */
    private void injectMobileCSS() {
        android.util.Log.d("MOBILE_CSS", "Injecting mobile CSS fixes...");
        getBridge().getWebView().evaluateJavascript(
            "(function() {" +
            "  if (window.mobileCssInjected) return;" +
            "  window.mobileCssInjected = true;" +
            "  var style = document.createElement('style');" +
            "  style.id = 'android-mobile-fixes';" +
            "  style.textContent = `" +
            // Fix sidebar height para que use la altura visible del viewport
            "    aside.fixed.inset-y-0 {" +
            "      height: 100vh !important;" +
            "      height: 100dvh !important;" +
            "      max-height: -webkit-fill-available !important;" +
            "      display: flex !important;" +
            "      flex-direction: column !important;" +
            "    }" +
            // El header del sidebar no debe comprimirse
            "    aside.fixed.inset-y-0 > div:first-child {" +
            "      flex-shrink: 0 !important;" +
            "      padding: 1rem !important;" +
            "    }" +
            // El nav debe ser scrolleable y ocupar el espacio disponible
            "    aside.fixed.inset-y-0 > nav {" +
            "      flex: 1 !important;" +
            "      min-height: 0 !important;" +
            "      overflow-y: auto !important;" +
            "      padding-top: 1rem !important;" +
            "      padding-bottom: 1rem !important;" +
            "    }" +
            // Reducir espacio entre items del nav
            "    aside.fixed.inset-y-0 > nav > a {" +
            "      padding-top: 0.75rem !important;" +
            "      padding-bottom: 0.75rem !important;" +
            "    }" +
            // El footer (user/logout) no debe comprimirse
            "    aside.fixed.inset-y-0 > div:last-child {" +
            "      flex-shrink: 0 !important;" +
            "      padding: 0.75rem !important;" +
            "    }" +
            // Compactar la tarjeta de usuario
            "    aside.fixed.inset-y-0 > div:last-child > div {" +
            "      padding: 0.75rem !important;" +
            "      border-radius: 0.75rem !important;" +
            "    }" +
            "  `;" +
            "  document.head.appendChild(style);" +
            "  console.log('Mobile CSS fixes injected');" +
            "})();",
            null
        );
    }
 
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Registrar la interfaz para comunicación JS -> Java
        getBridge().getWebView().addJavascriptInterface(new PDFDownloadInterface(), "AndroidPDFDownloader");

        // Force status bar to be visible and add padding for notch
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_FORCE_NOT_FULLSCREEN);
        
        // Apply window insets for notch
        View decorView = getWindow().getDecorView();
        ViewCompat.setOnApplyWindowInsetsListener(decorView, (v, windowInsets) -> {
            Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(insets.left, insets.top, insets.right, insets.bottom);
            return WindowInsetsCompat.CONSUMED;
        });
        
        // Handle back button press
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                WebView webView = getBridge().getWebView();
                if (webView != null && webView.canGoBack()) {
                    webView.goBack();
                } else {
                    long currentTime = System.currentTimeMillis();
                    if (currentTime - lastBackPressTime < BACK_PRESS_INTERVAL) {
                        finish();
                    } else {
                        lastBackPressTime = currentTime;
                        Toast.makeText(MainActivity.this, "Presiona atrás de nuevo para salir", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        // Inyectar interceptor de clics global para capturar descargas de reportes
        getBridge().getWebView().setWebViewClient(new com.getcapacitor.BridgeWebViewClient(getBridge()) {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                android.util.Log.d("PDF_DOWNLOAD", "onPageFinished: " + url);
                injectMobileCSS();
                injectPDFInterceptor();
            }
        });
    }
}

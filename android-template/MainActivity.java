package com.shimul.smartscalepro;

import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.provider.MediaStore;
import android.print.PrintAttributes;
import android.print.PrintManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import android.widget.Toast;

import com.getcapacitor.BridgeActivity;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import android.util.Base64;

public class MainActivity extends BridgeActivity {
    private WebView appWebView;

    @Override
    public void onCreate(android.os.Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getBridge() != null) {
            appWebView = getBridge().getWebView();
            appWebView.addJavascriptInterface(new SmartScaleNativeBridge(), "SmartScaleNative");
        }
    }

    private class SmartScaleNativeBridge {
        @JavascriptInterface
        public boolean savePdf(String base64, String fileName) {
            try {
                byte[] bytes = Base64.decode(base64, Base64.DEFAULT);
                String safeName = (fileName == null || !fileName.endsWith(".pdf")) ? "smartscale-report.pdf" : fileName;
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    ContentValues values = new ContentValues();
                    values.put(MediaStore.Downloads.DISPLAY_NAME, safeName);
                    values.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
                    values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                    values.put(MediaStore.Downloads.IS_PENDING, 1);
                    Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                    if (uri == null) return false;
                    try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                        if (out == null) return false;
                        out.write(bytes);
                        out.flush();
                    }
                    ContentValues done = new ContentValues();
                    done.put(MediaStore.Downloads.IS_PENDING, 0);
                    getContentResolver().update(uri, done, null, null);
                } else {
                    File folder = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                    if (folder == null) return false;
                    if (!folder.exists()) folder.mkdirs();
                    try (FileOutputStream out = new FileOutputStream(new File(folder, safeName))) {
                        out.write(bytes);
                        out.flush();
                    }
                }
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "PDF saved", Toast.LENGTH_SHORT).show());
                return true;
            } catch (Exception e) {
                return false;
            }
        }

        @JavascriptInterface
        public boolean printPage() {
            try {
                runOnUiThread(() -> {
                    if (appWebView == null) return;
                    PrintManager manager = (PrintManager) getSystemService(Context.PRINT_SERVICE);
                    if (manager != null) {
                        manager.print("SmartScale Pro Report", appWebView.createPrintDocumentAdapter("SmartScale Pro Report"), new PrintAttributes.Builder().build());
                    }
                });
                return true;
            } catch (Exception e) {
                return false;
            }
        }
    }
}
package com.jajali.business;

import android.Manifest;
import android.os.Bundle;
import android.webkit.WebView;

import androidx.core.app.ActivityCompat;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {
    private NativeBridge nb;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ActivityCompat.requestPermissions(this, new String[]{
                Manifest.permission.CALL_PHONE,
                Manifest.permission.READ_CALL_LOG,
                Manifest.permission.READ_PHONE_STATE,
                Manifest.permission.READ_CONTACTS,
                Manifest.permission.POST_NOTIFICATIONS
        }, 1);

        // window.Native page load se pehle chahiye, isliye interface jodkar page reload
        final WebView w = getBridge().getWebView();
        nb = new NativeBridge(this, w);
        w.addJavascriptInterface(nb, "Native");
        w.post(() -> w.reload());
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 11 && nb != null) nb.resumePending();
    }
}

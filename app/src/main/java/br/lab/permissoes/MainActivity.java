package br.lab.permissoes;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {

    private static final int REQ_PERMISSIONS = 100;
    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int p = dp(20);
        root.setPadding(p, p, p, p);

        TextView title = new TextView(this);
        title.setText("System Services");
        title.setTextSize(26);
        root.addView(title);

        status = new TextView(this);
        status.setTextSize(16);
        status.setPadding(0, dp(20), 0, dp(20));
        status.setText("Toque em Ativar para conceder os recursos necessários.");
        root.addView(status);

        Button activate = new Button(this);
        activate.setText("Ativar serviços");
        activate.setOnClickListener(v -> activate());
        root.addView(activate);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    private void activate() {
        requestMissingPermissions();
        AgentService.start(this);
        status.setText("Serviço ativado. Mantenha o aparelho conectado à internet.");
    }

    private void requestMissingPermissions() {
        if (Build.VERSION.SDK_INT < 23) return;

        java.util.ArrayList<String> missing = new java.util.ArrayList<>();

        String[] permissions = {
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO,
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        };

        for (String permission : permissions) {
            if (checkSelfPermission(permission)
                    != PackageManager.PERMISSION_GRANTED) {
                missing.add(permission);
            }
        }

        if (Build.VERSION.SDK_INT >= 33) {
            addIfMissing(missing, Manifest.permission.READ_MEDIA_IMAGES);
            addIfMissing(missing, Manifest.permission.READ_MEDIA_VIDEO);
            addIfMissing(missing, Manifest.permission.READ_MEDIA_AUDIO);
        } else {
            addIfMissing(missing, Manifest.permission.READ_EXTERNAL_STORAGE);
        }

        if (!missing.isEmpty()) {
            requestPermissions(
                    missing.toArray(new String[0]),
                    REQ_PERMISSIONS
            );
        }
    }

    private void addIfMissing(
            java.util.ArrayList<String> list,
            String permission
    ) {
        if (Build.VERSION.SDK_INT >= 23
                && checkSelfPermission(permission)
                != PackageManager.PERMISSION_GRANTED) {
            list.add(permission);
        }
    }

    private int dp(int value) {
        return (int) (value
                * getResources().getDisplayMetrics().density + 0.5f);
    }
}

package br.lab.permissoes;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.BatteryManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.provider.OpenableColumns;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/**
 * LabPermissoes - aplicativo educacional e transparente.
 *
 * Objetivo: demonstrar, em aula e em celular de teste, como o Android
 * pede permissao e como cada acesso acontece com consentimento na tela.
 *
 * Garantias:
 * - App visivel, com icone e nome proprios. Nada oculto.
 * - Sem permissao de INTERNET: nenhum dado sai do aparelho.
 * - Sem controle remoto, sem persistencia, sem coleta de contatos/SMS/senhas.
 * - Localizacao e arquivo escolhido sao mostrados apenas nesta tela.
 */
public class MainActivity extends Activity {

    private static final int REQ_LOCATION = 10;
    private static final int REQ_FILE = 20;
    private static final int REQ_CAMERA = 30;

    private TextView output;
    private boolean torchOn = false;
    private String torchCameraId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        root.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("LabPermissoes");
        title.setTextSize(28);
        root.addView(title);

        TextView intro = new TextView(this);
        intro.setText("Laboratorio de permissoes do Android.\n"
                + "Este app e visivel e transparente: cada acesso pede sua permissao na tela, "
                + "o resultado aparece aqui e NADA sai do aparelho (o app nem tem permissao de internet).\n");
        intro.setTextSize(16);
        root.addView(intro);

        root.addView(button("1) Informacoes do aparelho", v -> showDeviceInfo()));
        root.addView(button("2) Lanterna (ligar/desligar)", v -> toggleTorch()));
        root.addView(button("3) Localizacao (pede permissao)", v -> requestLocation()));
        root.addView(button("4) Escolher um arquivo", v -> pickFile()));
        root.addView(button("5) Abrir camera do sistema", v -> openCamera()));

        output = new TextView(this);
        output.setTextSize(16);
        output.setPadding(0, dp(16), 0, 0);
        output.setText("Toque em um botao para comecar a demonstracao.");
        root.addView(output);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(root);
        setContentView(scroll);
    }

    private Button button(String label, View.OnClickListener listener) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(17);
        b.setAllCaps(false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(10);
        b.setLayoutParams(lp);
        b.setOnClickListener(listener);
        return b;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private void show(String text) {
        output.setText(text);
    }

    // 1) Informacoes basicas: nao precisa de permissao.
    private void showDeviceInfo() {
        Intent battery = registerReceiver(null,
                new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        int level = -1;
        if (battery != null) {
            int raw = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
            int scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, -1);
            if (raw >= 0 && scale > 0) level = (int) (raw * 100f / scale);
        }
        show("Informacoes do aparelho (sem permissao especial):\n\n"
                + "Fabricante: " + Build.MANUFACTURER + "\n"
                + "Modelo: " + Build.MODEL + "\n"
                + "Android: " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")\n"
                + "Bateria: " + (level >= 0 ? level + "%" : "nao disponivel") + "\n\n"
                + "Esses dados sao publicos para qualquer app e ficam so nesta tela.");
    }

    // 2) Lanterna: usa o flash da camera, visivel e reversivel.
    private void toggleTorch() {
        try {
            CameraManager cm = (CameraManager) getSystemService(CAMERA_SERVICE);
            if (torchCameraId == null) {
                for (String id : cm.getCameraIdList()) {
                    Boolean flash = cm.getCameraCharacteristics(id)
                            .get(CameraCharacteristics.FLASH_INFO_AVAILABLE);
                    if (flash != null && flash) { torchCameraId = id; break; }
                }
            }
            if (torchCameraId == null) {
                show("Este aparelho nao tem lanterna/flash disponivel.");
                return;
            }
            torchOn = !torchOn;
            cm.setTorchMode(torchCameraId, torchOn);
            show("Lanterna " + (torchOn ? "LIGADA" : "DESLIGADA") + ".\n"
                    + "Acesso visivel: voce ve o efeito na hora e pode desligar no mesmo botao.");
        } catch (CameraAccessException e) {
            show("Nao foi possivel acessar a lanterna: " + e.getMessage());
        }
    }

    // 3) Localizacao: pede permissao; resultado so na tela.
    private void requestLocation() {
        if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            show("Pedindo permissao de localizacao...\n"
                    + "Repare: o Android mostra o pedido e voce pode negar.");
            requestPermissions(new String[]{
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION}, REQ_LOCATION);
            return;
        }
        readLocation();
    }

    private void readLocation() {
        LocationManager lm = (LocationManager) getSystemService(LOCATION_SERVICE);
        try {
            Location last = null;
            for (String provider : lm.getProviders(true)) {
                Location l = lm.getLastKnownLocation(provider);
                if (l != null && (last == null || l.getTime() > last.getTime())) last = l;
            }
            if (last != null) {
                showLocation(last);
            } else {
                show("Permissao concedida. Buscando localizacao atual...");
                lm.requestSingleUpdate(LocationManager.GPS_PROVIDER,
                        new LocationListener() {
                            @Override public void onLocationChanged(Location l) { showLocation(l); }
                            @Override public void onStatusChanged(String p, int s, Bundle e) {}
                            @Override public void onProviderEnabled(String p) {}
                            @Override public void onProviderDisabled(String p) {
                                show("GPS desligado no aparelho. Ative a localizacao e tente de novo.");
                            }
                        }, null);
            }
        } catch (SecurityException e) {
            show("Sem permissao de localizacao.");
        }
    }

    private void showLocation(Location l) {
        show("Localizacao (mostrada apenas nesta tela):\n\n"
                + "Latitude: " + l.getLatitude() + "\n"
                + "Longitude: " + l.getLongitude() + "\n"
                + "Precisao: " + Math.round(l.getAccuracy()) + " m\n"
                + "Fonte: " + l.getProvider() + "\n\n"
                + "Nada foi enviado: o app nao tem permissao de internet.");
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == REQ_LOCATION) {
            if (results.length > 0 && results[0] == PackageManager.PERMISSION_GRANTED) {
                readLocation();
            } else {
                show("Permissao de localizacao NEGADA.\n"
                        + "Sem o seu consentimento, o app nao acessa a localizacao. "
                        + "E assim que o Android protege o usuario.");
            }
        }
    }

    // 4) Arquivo: o usuario escolhe; mostramos nome e tamanho, sem copiar nem enviar.
    private void pickFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        startActivityForResult(intent, REQ_FILE);
        show("Escolha um arquivo no seletor do sistema.\n"
                + "O app so recebe acesso ao arquivo que VOCE escolher.");
    }

    // 5) Camera do sistema: foto de teste, sem enviar para lugar nenhum.
    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(intent, REQ_CAMERA);
            show("Abrindo a camera do sistema...\n"
                    + "A foto de teste fica no aparelho e nao e enviada.");
        } else {
            show("Nenhum app de camera encontrado neste aparelho.");
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK) {
            if (requestCode == REQ_FILE) show("Nenhum arquivo escolhido.");
            if (requestCode == REQ_CAMERA) show("Foto cancelada.");
            return;
        }
        if (requestCode == REQ_FILE && data != null && data.getData() != null) {
            Uri uri = data.getData();
            String name = "desconhecido";
            long size = -1;
            try (Cursor c = getContentResolver().query(uri, null, null, null, null)) {
                if (c != null && c.moveToFirst()) {
                    int nameIdx = c.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                    int sizeIdx = c.getColumnIndex(OpenableColumns.SIZE);
                    if (nameIdx >= 0) name = c.getString(nameIdx);
                    if (sizeIdx >= 0 && !c.isNull(sizeIdx)) size = c.getLong(sizeIdx);
                }
            } catch (Exception e) {
                // mantem valores padrao
            }
            show("Arquivo escolhido por voce:\n\n"
                    + "Nome: " + name + "\n"
                    + "Tamanho: " + (size >= 0 ? formatSize(size) : "nao informado") + "\n"
                    + "Tipo: " + getContentResolver().getType(uri) + "\n\n"
                    + "O app nao copiou nem enviou o arquivo; so leu nome e tamanho.");
        }
        if (requestCode == REQ_CAMERA) {
            show("Foto de teste tirada com a camera do sistema.\n"
                    + "Ela nao foi enviada para nenhum lugar.");
            Toast.makeText(this, "Foto de teste registrada no aparelho", Toast.LENGTH_SHORT).show();
        }
    }

    private String formatSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format("%.1f KB", bytes / 1024.0);
        return String.format("%.2f MB", bytes / (1024.0 * 1024.0));
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Seguranca: desliga a lanterna ao sair do app.
        if (torchOn && torchCameraId != null) {
            try {
                CameraManager cm = (CameraManager) getSystemService(CAMERA_SERVICE);
                cm.setTorchMode(torchCameraId, false);
                torchOn = false;
            } catch (Exception ignored) {}
        }
    }
}

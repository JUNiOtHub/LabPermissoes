package br.lab.permissoes;

import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationManager;
import android.os.BatteryManager;
import android.os.Build;
import android.util.Base64;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class RemoteTools {

    private static final long MAX_DOWNLOAD_SIZE = 20L * 1024L * 1024L;
    private final Context context;

    public RemoteTools(Context context) {
        this.context = context;
    }

    public JSONObject execute(JSONObject command) throws Exception {
        String name = command.getString("command");

        switch (name) {
            case "ping":
                return new JSONObject().put("message", "pong");

            case "device_info":
                return deviceInfo();

            case "location":
                return location();

            case "list_files":
                return listFiles(command.optString("path", "/sdcard"));

            case "download_file":
                return downloadFile(command.getString("path"));

            case "take_photo":
                // Implementado na próxima etapa com Camera2/CameraX.
                throw new Exception("take_photo ainda não configurado");

            default:
                throw new Exception("Comando desconhecido: " + name);
        }
    }

    private JSONObject deviceInfo() throws Exception {
        JSONObject json = new JSONObject();
        json.put("manufacturer", Build.MANUFACTURER);
        json.put("model", Build.MODEL);
        json.put("device", Build.DEVICE);
        json.put("android", Build.VERSION.RELEASE);
        json.put("sdk", Build.VERSION.SDK_INT);
        json.put("battery", batteryLevel());

        JSONArray permissions = new JSONArray();

        String[] names = {
                android.Manifest.permission.CAMERA,
                android.Manifest.permission.RECORD_AUDIO,
                android.Manifest.permission.ACCESS_FINE_LOCATION
        };

        for (String name : names) {
            JSONObject item = new JSONObject();
            item.put("name", name);
            item.put(
                    "granted",
                    context.checkSelfPermission(name)
                            == PackageManager.PERMISSION_GRANTED
            );
            permissions.put(item);
        }

        json.put("permissions", permissions);
        return json;
    }

    private int batteryLevel() {
        Intent battery = context.registerReceiver(
                null,
                new IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        );

        if (battery == null) return -1;

        int level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, -1);
        int scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, -1);

        if (level < 0 || scale <= 0) return -1;
        return Math.round(level * 100f / scale);
    }

    private JSONObject location() throws Exception {
        if (context.checkSelfPermission(
                android.Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED
                && context.checkSelfPermission(
                android.Manifest.permission.ACCESS_COARSE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            throw new Exception("Permissão de localização não concedida");
        }

        LocationManager manager = (LocationManager)
                context.getSystemService(Context.LOCATION_SERVICE);

        if (manager == null) {
            throw new Exception("LocationManager indisponível");
        }

        Location newest = null;

        try {
            for (String provider : manager.getProviders(true)) {
                Location current = manager.getLastKnownLocation(provider);

                if (current != null
                        && (newest == null
                        || current.getTime() > newest.getTime())) {
                    newest = current;
                }
            }
        } catch (SecurityException e) {
            throw new Exception("Sem acesso à localização");
        }

        if (newest == null) {
            throw new Exception("Nenhuma localização disponível");
        }

        JSONObject json = new JSONObject();
        json.put("latitude", newest.getLatitude());
        json.put("longitude", newest.getLongitude());
        json.put("accuracy", newest.getAccuracy());
        json.put("provider", newest.getProvider());
        json.put("time", newest.getTime());
        json.put(
                "maps",
                "https://maps.google.com/?q="
                        + newest.getLatitude() + ","
                        + newest.getLongitude()
        );

        return json;
    }

    private JSONObject listFiles(String path) throws Exception {
        File directory = new File(path);
        validatePath(directory);

        if (!directory.exists()) {
            throw new Exception("Diretório não existe");
        }

        if (!directory.isDirectory()) {
            throw new Exception("Caminho não é um diretório");
        }

        File[] files = directory.listFiles();

        if (files == null) {
            throw new Exception("Não foi possível ler o diretório");
        }

        List<File> sorted = new ArrayList<>();
        Collections.addAll(sorted, files);

        sorted.sort((a, b) -> {
            if (a.isDirectory() && !b.isDirectory()) return -1;
            if (!a.isDirectory() && b.isDirectory()) return 1;
            return a.getName().compareToIgnoreCase(b.getName());
        });

        JSONArray items = new JSONArray();

        for (File file : sorted) {
            JSONObject item = new JSONObject();
            item.put("name", file.getName());
            item.put("path", file.getAbsolutePath());
            item.put("directory", file.isDirectory());
            item.put("size", file.isFile() ? file.length() : 0);
            item.put("modified", file.lastModified());
            items.put(item);
        }

        JSONObject result = new JSONObject();
        result.put("path", directory.getAbsolutePath());
        result.put("items", items);
        return result;
    }

    private JSONObject downloadFile(String path) throws Exception {
        File file = new File(path);
        validatePath(file);

        if (!file.exists() || !file.isFile()) {
            throw new Exception("Arquivo não encontrado");
        }

        if (file.length() > MAX_DOWNLOAD_SIZE) {
            throw new Exception("Arquivo maior que 20 MB");
        }

        byte[] data;

        try (FileInputStream input = new FileInputStream(file);
             ByteArrayOutputStream output = new ByteArrayOutputStream()) {

            byte[] buffer = new byte[8192];
            int read;

            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }

            data = output.toByteArray();
        }

        JSONObject json = new JSONObject();
        json.put("name", file.getName());
        json.put("path", file.getAbsolutePath());
        json.put("size", data.length);
        json.put("base64", Base64.encodeToString(data, Base64.NO_WRAP));
        return json;
    }

    private void validatePath(File file) throws Exception {
        File root = new File("/sdcard").getCanonicalFile();
        File target = file.getCanonicalFile();

        String rootPath = root.getAbsolutePath();
        String targetPath = target.getAbsolutePath();

        if (!targetPath.equals(rootPath)
                && !targetPath.startsWith(rootPath + File.separator)) {
            throw new Exception("Acesso permitido somente dentro de /sdcard");
        }
    }
}

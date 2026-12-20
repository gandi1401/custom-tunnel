
package com.customtunnel.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import com.jcraft.jsch.*;

import java.util.Properties;

public class MainActivity extends Activity {

    private LinearLayout root, content;
    private EditText sshConfig, proxyHost, proxyPort, proxyUser, proxyPass, payload;
    private Spinner methodSpinner;
    private TextView statusText, logText;
    private Button connectButton, disconnectButton;

    private Session session;
    private String selectedMethod = "SSH Direct";

    private final String PREFS = "custom_tunnel_settings";

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        buildApp();
        loadConfig();
    }

    private void buildApp() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(9, 12, 22));

        TextView header = new TextView(this);
        header.setText("CUSTOM TUNNEL");
        header.setTextColor(Color.WHITE);
        header.setTextSize(22);
        header.setTypeface(null, Typeface.BOLD);
        header.setGravity(Gravity.CENTER);
        header.setPadding(10, 22, 10, 5);
        root.addView(header);

        TextView subtitle = new TextView(this);
        subtitle.setText("YOUR CONNECTION. YOUR CONTROL.");
        subtitle.setTextColor(Color.rgb(0, 210, 220));
        subtitle.setTextSize(10);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(5, 0, 5, 18);
        root.addView(subtitle);

        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(16, 10, 16, 10);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(content);
        root.addView(scroll, new LinearLayout.LayoutParams(
                -1, 0, 1
        ));

        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setBackgroundColor(Color.rgb(20, 25, 40));

        addNavButton(nav, "Beranda", 0);
        addNavButton(nav, "Metode", 1);
        addNavButton(nav, "Proxy", 2);
        addNavButton(nav, "Payload", 3);

        root.addView(nav);
        setContentView(root);

        showPage(0);
    }

    private void addNavButton(LinearLayout nav, String title, int page) {
        Button button = new Button(this);
        button.setText(title);
        button.setTextSize(11);
        button.setTextColor(Color.WHITE);
        button.setBackgroundColor(Color.TRANSPARENT);
        button.setOnClickListener(v -> showPage(page));

        nav.addView(button, new LinearLayout.LayoutParams(
                0, dp(52), 1
        ));
    }

    private void showPage(int page) {
        content.removeAllViews();

        if (page == 0) showHome();
        if (page == 1) showMethods();
        if (page == 2) showProxy();
        if (page == 3) showPayload();
    }

    private void showHome() {
        addTitle("STATUS KONEKSI");

        statusText = addText("● DISCONNECTED", 16,
                Color.rgb(255, 90, 90));

        addSpace(15);
        addTitle("SSH CONFIGURATION");

        sshConfig = addInput(
                "host:port@username:password",
                false
        );

        addText(
                "Format: server:port@akun:password",
                11, Color.LTGRAY
        );

        addSpace(15);

        connectButton = addButton("CONNECT", Color.rgb(0, 150, 130));
        connectButton.setOnClickListener(v -> connectSSH());

        disconnectButton = addButton("DISCONNECT", Color.rgb(170, 55, 65));
        disconnectButton.setOnClickListener(v -> disconnectSSH());

        addSpace(20);
        addTitle("CONNECTION LOG");

        logText = addText("Menunggu koneksi...", 12, Color.LTGRAY);
    }

    private void showMethods() {
        addTitle("PILIH METODE KONEKSI");

        methodSpinner = new Spinner(this);

        String[] methods = {
                "SSH Direct",
                "SSH + HTTP Proxy",
                "SSH + Custom Payload",
                "SSH + Proxy + Payload"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                methods
        );

        methodSpinner.setAdapter(adapter);
        content.addView(methodSpinner);

        methodSpinner.setSelection(
                selectedMethod.equals("SSH + HTTP Proxy") ? 1 :
                selectedMethod.equals("SSH + Custom Payload") ? 2 :
                selectedMethod.equals("SSH + Proxy + Payload") ? 3 : 0
        );

        methodSpinner.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {
                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {
                        selectedMethod = methods[position];
                    }

                    @Override
                    public void onNothingSelected(AdapterView<?> parent) {
                    }
                }
        );

        addSpace(15);
        addText(
                "SSH Direct dan SSH + HTTP Proxy tersedia untuk koneksi SSH. " +
                "Mode Payload belum diaktifkan pada versi ini.",
                13, Color.LTGRAY
        );
    }

    private void showProxy() {
        addTitle("HTTP PROXY");

        proxyHost = addInput("Proxy Host", false);
        proxyPort = addInput("Proxy Port", false);
        proxyUser = addInput("Proxy Username (opsional)", false);
        proxyPass = addInput("Proxy Password (opsional)", true);

        addSpace(10);
        addButton("SIMPAN PROXY", Color.rgb(0, 130, 170))
                .setOnClickListener(v -> {
                    saveConfig();
                    toast("Pengaturan proxy disimpan");
                });
    }

    private void showPayload() {
        addTitle("CUSTOM PAYLOAD");

        payload = new EditText(this);
        payload.setHint("Masukkan payload...");
        payload.setTextColor(Color.WHITE);
        payload.setHintTextColor(Color.GRAY);
        payload.setGravity(Gravity.TOP | Gravity.LEFT);
        payload.setMinLines(8);
        payload.setTextSize(13);
        payload.setPadding(12, 12, 12, 12);
        payload.setBackgroundColor(Color.rgb(25, 32, 48));

        content.addView(payload, new LinearLayout.LayoutParams(
                -1, dp(190)
        ));

        addSpace(10);

        addButton("SIMPAN PAYLOAD", Color.rgb(0, 130, 170))
                .setOnClickListener(v -> {
                    saveConfig();
                    toast("Payload disimpan");
                });

        addButton("RESET PAYLOAD", Color.rgb(100, 65, 75))
                .setOnClickListener(v -> payload.setText(""));

        addSpace(10);
        addText(
                "Catatan: Payload hanya disimpan sebagai teks. " +
                "Eksekusi payload belum tersedia. Aplikasi ini belum " +
                "mengarahkan seluruh lalu lintas perangkat melalui VPN.",
                12, Color.LTGRAY
        );
    }

    private EditText addInput(String hint, boolean password) {
        EditText edit = new EditText(this);
        edit.setHint(hint);
        edit.setTextColor(Color.WHITE);
        edit.setHintTextColor(Color.GRAY);
        edit.setSingleLine(!hint.equals("host:port@username:password"));
        edit.setTextSize(14);
        edit.setPadding(12, 8, 12, 8);
        edit.setBackgroundColor(Color.rgb(25, 32, 48));

        if (password) {
            edit.setInputType(
                    android.text.InputType.TYPE_CLASS_TEXT |
                    android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD
            );
        }

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, dp(52));
        params.bottomMargin = dp(10);
        content.addView(edit, params);
        return edit;
    }

    private TextView addText(String text, int size, int color) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setPadding(3, 5, 3, 5);
        content.addView(view);
        return view;
    }

    private void addTitle(String text) {
        TextView view = addText(text, 14, Color.rgb(0, 210, 220));
        view.setTypeface(null, Typeface.BOLD);
        addSpace(8);
    }

    private Button addButton(String text, int color) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(Color.WHITE);
        button.setBackgroundColor(color);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, dp(50));
        params.bottomMargin = dp(9);
        content.addView(button, params);
        return button;
    }

    private void addSpace(int height) {
        View space = new View(this);
        content.addView(space, new LinearLayout.LayoutParams(
                1, dp(height)
        ));
    }

    private int dp(int value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }

    private void connectSSH() {
        if (sshConfig == null) {
            toast("Buka halaman Beranda terlebih dahulu");
            return;
        }

        String config = sshConfig.getText().toString().trim();

        if (config.isEmpty()) {
            toast("Masukkan konfigurasi SSH");
            return;
        }

        SSHData data = parseSSH(config);

        if (data == null) {
            toast("Format SSH tidak valid");
            updateLog("Format yang benar: host:port@username:password");
            return;
        }

        if (selectedMethod.contains("Payload")) {
            toast("Mode Payload belum tersedia");
            updateLog("Mode Payload belum diaktifkan.");
            return;
        }

        if (selectedMethod.equals("SSH + HTTP Proxy")) {
            if (proxyHost == null || proxyPort == null ||
                    proxyHost.getText().toString().trim().isEmpty() ||
                    proxyPort.getText().toString().trim().isEmpty()) {
                toast("Isi Proxy Host dan Proxy Port");
                return;
            }
        }

        updateLog("Menghubungkan ke server SSH...");
        statusText.setText("● CONNECTING");
        statusText.setTextColor(Color.YELLOW);

        new Thread(() -> {
            try {
                JSch jsch = new JSch();

                Session newSession = jsch.getSession(
                        data.username,
                        data.host,
                        data.port
                );

                newSession.setPassword(data.password);

                Properties properties = new Properties();
                properties.put("StrictHostKeyChecking", "no");
                newSession.setConfig(properties);

                if (selectedMethod.equals("SSH + HTTP Proxy")) {
                    String host = proxyHost.getText().toString().trim();
                    int port = Integer.parseInt(
                            proxyPort.getText().toString().trim()
                    );

                    ProxyHTTP proxy = new ProxyHTTP(host, port);

                    String user = proxyUser.getText().toString().trim();
                    String pass = proxyPass.getText().toString();

                    if (!user.isEmpty()) {
                        proxy.setUserPasswd(user, pass);
                    }

                    newSession.setProxy(proxy);
                }

                newSession.connect(15000);
                session = newSession;

                runOnUiThread(() -> {
                    statusText.setText("● SSH CONNECTED");
                    statusText.setTextColor(
                            Color.rgb(0, 220, 140)
                    );
                    updateLog("SSH berhasil terhubung.");
                    toast("SSH CONNECTED");
                });

            } catch (Exception e) {
                runOnUiThread(() -> {
                    statusText.setText("● CONNECTION FAILED");
                    statusText.setTextColor(Color.RED);
                    updateLog("Gagal: " + e.getMessage());
                    toast("Koneksi gagal");
                });
            }
        }).start();
    }

    private SSHData parseSSH(String config) {
        try {
            int at = config.indexOf('@');
            if (at <= 0 || at == config.length() - 1) return null;

            String endpoint = config.substring(0, at).trim();
            String credentials = config.substring(at + 1);

            int separator;

            if (endpoint.startsWith("[")) {
                int bracket = endpoint.indexOf(']');
                if (bracket < 0 || bracket + 1 >= endpoint.length()
                        || endpoint.charAt(bracket + 1) != ':') {
                    return null;
                }
                separator = bracket + 1;
            } else {
                separator = endpoint.lastIndexOf(':');
            }

            if (separator <= 0) return null;

            String host = endpoint.substring(0, separator).trim();
            int port = Integer.parseInt(
                    endpoint.substring(separator + 1).trim()
            );

            int colon = credentials.indexOf(':');
            if (colon <= 0) return null;

            String username = credentials.substring(0, colon).trim();
            String password = credentials.substring(colon + 1);

            // Mengizinkan satu spasi setelah tanda pemisah password.
            if (password.startsWith(" ")) {
                password = password.substring(1);
            }

            if (host.isEmpty() || username.isEmpty()
                    || password.isEmpty() || port < 1 || port > 65535) {
                return null;
            }

            if (host.startsWith("[") && host.endsWith("]")) {
                host = host.substring(1, host.length() - 1);
            }

            return new SSHData(host, port, username, password);

        } catch (Exception e) {
            return null;
        }
    }

    private void disconnectSSH() {
        new Thread(() -> {
            try {
                if (session != null && session.isConnected()) {
                    session.disconnect();
                }

                session = null;

                runOnUiThread(() -> {
                    statusText.setText("● DISCONNECTED");
                    statusText.setTextColor(Color.RED);
                    updateLog("Koneksi SSH diputus.");
                    toast("Disconnected");
                });

            } catch (Exception e) {
                runOnUiThread(() -> updateLog(
                        "Disconnect: " + e.getMessage()
                ));
            }
        }).start();
    }

    private void updateLog(String message) {
        if (logText != null) {
            logText.setText(message);
        }
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    private void saveConfig() {
        android.content.SharedPreferences.Editor editor =
                getSharedPreferences(PREFS, MODE_PRIVATE).edit();

        if (sshConfig != null) {
            SSHData data = parseSSH(
                    sshConfig.getText().toString().trim()
            );

            if (data != null) {
                editor.putString("ssh_host", data.host);
                editor.putInt("ssh_port", data.port);
                editor.putString("ssh_user", data.username);
            }
        }

        if (proxyHost != null)
            editor.putString("proxy_host", proxyHost.getText().toString());

        if (proxyPort != null)
            editor.putString("proxy_port", proxyPort.getText().toString());

        if (proxyUser != null)
            editor.putString("proxy_user", proxyUser.getText().toString());

        if (payload != null)
            editor.putString("payload", payload.getText().toString());

        editor.putString("method", selectedMethod);
        editor.apply();
    }

    private void loadConfig() {
        android.content.SharedPreferences prefs =
                getSharedPreferences(PREFS, MODE_PRIVATE);

        String host = prefs.getString("ssh_host", "");
        int port = prefs.getInt("ssh_port", 22);
        String user = prefs.getString("ssh_user", "");

        if (sshConfig != null && !host.isEmpty()) {
            sshConfig.setText(host + ":" + port + "@" + user + ":");
        }

        if (proxyHost != null)
            proxyHost.setText(prefs.getString("proxy_host", ""));

        if (proxyPort != null)
            proxyPort.setText(prefs.getString("proxy_port", ""));

        if (proxyUser != null)
            proxyUser.setText(prefs.getString("proxy_user", ""));

        if (payload != null)
            payload.setText(prefs.getString("payload", ""));

        selectedMethod = prefs.getString("method", "SSH Direct");
    }

    private static class SSHData {
        String host;
        int port;
        String username;
        String password;

        SSHData(String host, int port, String username, String password) {
            this.host = host;
            this.port = port;
            this.username = username;
            this.password = password;
        }
    }

    @Override
    protected void onDestroy() {
        if (session != null && session.isConnected()) {
            session.disconnect();
        }
        super.onDestroy();
    }
}

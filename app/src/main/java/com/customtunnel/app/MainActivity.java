
package com.customtunnel.app;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.content.*;
import android.view.*;
import android.widget.*;

import com.jcraft.jsch.*;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class MainActivity extends Activity {

    private final int BG = 0xff080d19;
    private final int PANEL = 0xff131d30;
    private final int CYAN = 0xff22d3ee;

    EditText host, port, username, password, sni, payload;
    Spinner mode;
    TextView status, logs;
    Button connect, disconnect;

    Session session;
    ExecutorService executor =
        Executors.newSingleThreadExecutor();

    SharedPreferences prefs;
    boolean connecting = false;

    int dp(int value) {
        return (int)(value *
            getResources().getDisplayMetrics().density);
    }

    @Override
    public void onCreate(Bundle saved) {
        super.onCreate(saved);

        prefs = getSharedPreferences(
            "custom_tunnel", MODE_PRIVATE
        );

        buildUI();
        loadConfig();
    }

    TextView label(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    void space(LinearLayout box, int height) {
        View v = new View(this);
        box.addView(v,
            new LinearLayout.LayoutParams(1, dp(height)));
    }

    EditText field(String hint, int type) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setHint(hint);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(0xff8290a8);
        e.setTextSize(14);
        e.setInputType(type);
        e.setPadding(dp(12), dp(8), dp(12), dp(8));
        e.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(CYAN)
        );
        return e;
    }

    void addField(
        LinearLayout box, String title, EditText input
    ) {
        box.addView(label(title, 12, 0xffaab8cc));
        space(box, 4);
        box.addView(input,
            new LinearLayout.LayoutParams(-1, dp(48)));
        space(box, 10);
    }

    LinearLayout card() {
        LinearLayout c = column();
        c.setPadding(dp(16), dp(16), dp(16), dp(16));
        c.setBackgroundColor(PANEL);
        return c;
    }

    Button makeButton(String title) {
        Button b = new Button(this);
        b.setText(title);
        b.setTextColor(BG);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setTypeface(null, Typeface.BOLD);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(CYAN)
        );
        return b;
    }

    void buildUI() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);

        LinearLayout page = column();
        page.setPadding(dp(18), dp(26), dp(18), dp(30));
        scroll.addView(page);
        setContentView(scroll);

        page.addView(label("CUSTOM TUNNEL", 26, CYAN));
        page.addView(label(
            "YOUR CONNECTION. YOUR CONTROL.",
            10, 0xff9aaac0
        ));

        space(page, 20);

        LinearLayout statusCard = card();
        statusCard.addView(label(
            "CONNECTION STATUS", 11, 0xff9aaac0
        ));

        space(statusCard, 8);

        status = label(
            "DISCONNECTED", 19, 0xffffc857
        );
        statusCard.addView(status);

        space(statusCard, 5);

        statusCard.addView(label(
            "SSH DIRECT • SOCKS5", 10, 0xff9aaac0
        ));

        page.addView(statusCard);
        space(page, 15);

        LinearLayout config = card();

        config.addView(label(
            "SERVER CONFIGURATION", 16, Color.WHITE
        ));

        space(config, 12);

        mode = new Spinner(this);

        String[] choices = {
            "SSH Direct",
            "SSH SSL/TLS (belum aktif)",
            "SSH WebSocket (belum aktif)",
            "SSH HTTP Payload (belum aktif)"
        };

        mode.setAdapter(new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            choices
        ));

        config.addView(mode);
        space(config, 12);

        host = field("SSH Host / IP", 1);
        port = field("SSH Port", 2);
        username = field("SSH Username", 1);

        password = field(
            "SSH Password",
            129
        );

        sni = field("SNI (belum aktif)", 1);
        payload = field("HTTP Payload (belum aktif)", 1);

        addField(config, "SSH HOST", host);
        addField(config, "SSH PORT", port);
        addField(config, "USERNAME", username);
        addField(config, "PASSWORD", password);
        addField(config, "SNI", sni);
        addField(config, "PAYLOAD", payload);

        page.addView(config);
        space(page, 12);

        Button save = makeButton("SAVE CONFIGURATION");
        page.addView(save,
            new LinearLayout.LayoutParams(-1, dp(50)));

        save.setOnClickListener(v -> saveConfig());

        space(page, 9);

        connect = makeButton("CONNECT SSH");
        page.addView(connect,
            new LinearLayout.LayoutParams(-1, dp(53)));

        connect.setOnClickListener(v -> connectSSH());

        space(page, 9);

        disconnect = makeButton("DISCONNECT");
        page.addView(disconnect,
            new LinearLayout.LayoutParams(-1, dp(50)));

        disconnect.setOnClickListener(v -> disconnectSSH());

        space(page, 18);

        page.addView(label("CONNECTION LOG", 14, CYAN));

        space(page, 8);

        logs = new TextView(this);
        logs.setTextColor(0xffb7c6d9);
        logs.setTextSize(12);
        logs.setPadding(dp(12), dp(12), dp(12), dp(12));
        logs.setBackgroundColor(PANEL);
        logs.setText("CUSTOM TUNNEL READY");
        page.addView(logs);

        space(page, 15);

        page.addView(label(
            "SOCKS5 LOCAL PROXY: 127.0.0.1:1080",
            11, 0xff9aaac0
        ));
    }

    void addLog(String message) {
        runOnUiThread(() -> {
            logs.append("\n" + message);
        });
    }

    void setStatus(String message, int color) {
        runOnUiThread(() -> {
            status.setText(message);
            status.setTextColor(color);
        });
    }

    void saveConfig() {
        prefs.edit()
            .putString("host", host.getText().toString())
            .putString("port", port.getText().toString())
            .putString("username", username.getText().toString())
            .putString("sni", sni.getText().toString())
            .putString("payload", payload.getText().toString())
            .apply();

        Toast.makeText(
            this,
            "Konfigurasi disimpan",
            Toast.LENGTH_SHORT
        ).show();
    }

    void loadConfig() {
        host.setText(prefs.getString("host", ""));
        port.setText(prefs.getString("port", "22"));
        username.setText(prefs.getString("username", ""));
        sni.setText(prefs.getString("sni", ""));
        payload.setText(prefs.getString("payload", ""));
    }

    void connectSSH() {
        if (connecting ||
            (session != null && session.isConnected())) {
            return;
        }

        String server = host.getText().toString().trim();
        String user = username.getText().toString().trim();
        String pass = password.getText().toString();
        String portText = port.getText().toString().trim();

        if (server.isEmpty()) {
            host.setError("Masukkan SSH Host");
            return;
        }

        if (user.isEmpty()) {
            username.setError("Masukkan username");
            return;
        }

        if (pass.isEmpty()) {
            password.setError("Masukkan password");
            return;
        }

        int serverPort;

        try {
            serverPort = Integer.parseInt(portText);
            if (serverPort < 1 || serverPort > 65535) {
                throw new NumberFormatException();
            }
        } catch (Exception e) {
            port.setError("Port harus 1-65535");
            return;
        }

        if (mode.getSelectedItemPosition() != 0) {
            addLog("Mode ini belum tersedia.");
            return;
        }

        connecting = true;
        connect.setEnabled(false);
        setStatus("CONNECTING SSH...", 0xffffc857);
        addLog("Memulai koneksi SSH...");

        executor.execute(() -> {
            Session newSession = null;

            try {
                JSch jsch = new JSch();

                newSession = jsch.getSession(
                    user, server, serverPort
                );

                newSession.setPassword(pass);

                newSession.setConfig(
                    "StrictHostKeyChecking", "ask"
                );

                newSession.setConfig(
                    "PreferredAuthentications",
                    "password,keyboard-interactive"
                );

                newSession.setServerAliveInterval(15000);
                newSession.setServerAliveCountMax(3);

                newSession.setUserInfo(
                    new FingerprintApproval()
                );

                addLog("Menghubungi " + server + ":" + serverPort);

                newSession.connect(20000);

                addLog("Autentikasi SSH berhasil.");

                newSession.setPortForwardingD(1080);

                session = newSession;

                addLog("SOCKS5 aktif pada 127.0.0.1:1080");
                setStatus("SSH CONNECTED", 0xff22d3ee);

            } catch (Exception e) {
                if (newSession != null) {
                    try {
                        newSession.disconnect();
                    } catch (Exception ignored) {}
                }

                session = null;

                addLog("ERROR: " + e.getMessage());
                setStatus("CONNECTION FAILED", 0xffff6b6b);

            } finally {
                connecting = false;
                runOnUiThread(() -> connect.setEnabled(true));
            }
        });
    }

    void disconnectSSH() {
        executor.execute(() -> {
            try {
                if (session != null) {
                    session.disconnect();
                    session = null;
                }

                addLog("SSH disconnected.");
                setStatus("DISCONNECTED", 0xffffc857);

            } catch (Exception e) {
                addLog("Disconnect error: " + e.getMessage());
            }
        });
    }

    class FingerprintApproval implements UserInfo {

        @Override
        public String getPassword() {
            return password.getText().toString();
        }

        @Override
        public boolean promptPassword(String message) {
            return false;
        }

        @Override
        public boolean promptPassphrase(String message) {
            return false;
        }

        @Override
        public String getPassphrase() {
            return null;
        }

        @Override
        public boolean promptYesNo(String message) {
            CountDownLatch latch = new CountDownLatch(1);
            AtomicBoolean accepted = new AtomicBoolean(false);

            runOnUiThread(() -> {
                new AlertDialog.Builder(MainActivity.this)
                    .setTitle("Verifikasi SSH Host")
                    .setMessage(
                        message +
                        "\n\nPastikan fingerprint ini berasal " +
                        "dari penyedia server SSH kamu."
                    )
                    .setPositiveButton("TRUST HOST",
                        (dialog, which) -> {
                            accepted.set(true);
                            latch.countDown();
                        })
                    .setNegativeButton("CANCEL",
                        (dialog, which) -> {
                            accepted.set(false);
                            latch.countDown();
                        })
                    .setOnCancelListener(dialog -> {
                        accepted.set(false);
                        latch.countDown();
                    })
                    .show();
            });

            try {
                if (!latch.await(60, TimeUnit.SECONDS)) {
                    return false;
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return false;
            }

            return accepted.get();
        }

        @Override
        public void showMessage(String message) {
            addLog(message);
        }

        @Override
        public boolean promptKeyboardInteractive(
            String destination,
            String name,
            String instruction,
            String[] prompt,
            boolean[] echo
        ) {
            return false;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (session != null) {
            session.disconnect();
            session = null;
        }

        executor.shutdownNow();
    }
}

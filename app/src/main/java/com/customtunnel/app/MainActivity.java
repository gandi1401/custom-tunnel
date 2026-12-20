
package com.customtunnel.app;

import android.app.*;
import android.os.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.content.*;
import android.content.res.ColorStateList;
import android.view.*;
import android.widget.*;

import com.jcraft.jsch.*;
import java.util.concurrent.*;

public class MainActivity extends Activity {

    final int BG = 0xff080d19;
    final int PANEL = 0xff131d30;
    final int CYAN = 0xff22d3ee;
    final int MUTED = 0xff9aaac0;

    EditText host, port, username, password;
    EditText proxyHost, proxyPort, proxyUser, proxyPass;
    EditText payload;

    Spinner mode;
    TextView status, logs;

    Session session;
    ExecutorService executor =
        Executors.newSingleThreadExecutor();

    SharedPreferences prefs;
    volatile boolean connecting = false;

    int dp(int v) {
        return (int)(v *
            getResources().getDisplayMetrics().density);
    }

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        prefs = getSharedPreferences(
            "custom_tunnel", MODE_PRIVATE);

        buildUI();
        loadConfig();
    }

    LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(1);
        return l;
    }

    TextView label(String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    void space(LinearLayout l, int h) {
        View v = new View(this);
        l.addView(v,
            new LinearLayout.LayoutParams(1, dp(h)));
    }

    EditText input(String hint, int type) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setHint(hint);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(MUTED);
        e.setTextSize(14);
        e.setInputType(type);
        return e;
    }

    EditText multiInput(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(MUTED);
        e.setTextSize(12);
        e.setGravity(Gravity.TOP | Gravity.START);
        e.setMinLines(5);
        e.setInputType(
            android.text.InputType.TYPE_CLASS_TEXT |
            android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE
        );
        e.setPadding(dp(10), dp(10), dp(10), dp(10));
        return e;
    }

    void addField(
        LinearLayout l, String title, EditText e) {

        l.addView(label(title, 12, MUTED));
        l.addView(e,
            new LinearLayout.LayoutParams(-1, dp(48)));
        space(l, 8);
    }

    LinearLayout card() {
        LinearLayout c = column();
        c.setPadding(dp(16), dp(16), dp(16), dp(16));
        c.setBackgroundColor(PANEL);
        return c;
    }

    Button button(String s) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextColor(BG);
        b.setBackgroundTintList(
            ColorStateList.valueOf(CYAN));
        return b;
    }

    void buildUI() {

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);

        LinearLayout page = column();
        page.setPadding(
            dp(18), dp(25), dp(18), dp(30));

        scroll.addView(page);
        setContentView(scroll);

        page.addView(label(
            "CUSTOM TUNNEL", 26, CYAN));

        page.addView(label(
            "YOUR CONNECTION. YOUR CONTROL.",
            10, MUTED));

        space(page, 20);

        LinearLayout statusCard = card();

        statusCard.addView(label(
            "CONNECTION STATUS", 12, MUTED));

        space(statusCard, 8);

        status = label(
            "DISCONNECTED", 20, 0xffffc857);

        statusCard.addView(status);
        page.addView(statusCard);

        space(page, 15);

        // CONNECTION MODE

        LinearLayout config = card();

        config.addView(label(
            "CONNECTION MODE", 16, Color.WHITE));

        space(config, 8);

        mode = new Spinner(this);

        String[] modes = {
            "SSH Direct",
            "SSH + HTTP Proxy"
        };

        mode.setAdapter(new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            modes
        ));

        config.addView(mode);

        space(config, 15);

        // SSH CONFIGURATION

        config.addView(label(
            "SSH CONFIGURATION", 16, CYAN));

        space(config, 10);

        host = input("SSH Host", 1);
        port = input("SSH Port", 2);
        username = input("SSH Username", 1);
        password = input("SSH Password", 129);

        addField(config, "SSH HOST", host);
        addField(config, "SSH PORT", port);
        addField(config, "SSH USERNAME", username);
        addField(config, "SSH PASSWORD", password);

        page.addView(config);

        space(page, 12);

        // PROXY CONFIGURATION

        LinearLayout proxyCard = card();

        proxyCard.addView(label(
            "HTTP PROXY CONFIGURATION",
            16, CYAN));

        space(proxyCard, 10);

        proxyHost = input("Proxy Host", 1);
        proxyPort = input("Proxy Port", 2);
        proxyUser = input("Proxy Username (optional)", 1);
        proxyPass = input("Proxy Password (optional)", 129);

        addField(proxyCard, "PROXY HOST", proxyHost);
        addField(proxyCard, "PROXY PORT", proxyPort);
        addField(proxyCard, "PROXY USERNAME", proxyUser);
        addField(proxyCard, "PROXY PASSWORD", proxyPass);

        page.addView(proxyCard);

        space(page, 12);

        // PAYLOAD EDITOR

        LinearLayout payloadCard = card();

        payloadCard.addView(label(
            "CUSTOM PAYLOAD EDITOR",
            16, CYAN));

        space(payloadCard, 8);

        TextView info = new TextView(this);
        info.setText(
            "Payload dapat diedit dan disimpan. " +
            "Versi ini menggunakan HTTP CONNECT standar; " +
            "payload khusus WebSocket belum dijalankan."
        );
        info.setTextColor(MUTED);
        info.setTextSize(11);

        payloadCard.addView(info);

        space(payloadCard, 10);

        payload = multiInput("Masukkan Custom Payload...");
        payloadCard.addView(payload,
            new LinearLayout.LayoutParams(
                -1, dp(150)));

        space(payloadCard, 8);

        Button resetPayload = button("RESET PAYLOAD");
        payloadCard.addView(resetPayload);

        resetPayload.setOnClickListener(v -> {
            payload.setText("");
            addLog("Payload editor dikosongkan.");
        });

        page.addView(payloadCard);

        space(page, 12);

        // BUTTONS

        Button save = button("SAVE CONFIGURATION");
        page.addView(save);

        save.setOnClickListener(v -> saveConfig());

        space(page, 8);

        Button connect = button("CONNECT");
        page.addView(connect);

        connect.setOnClickListener(v -> connectSSH());

        space(page, 8);

        Button disconnect = button("DISCONNECT");
        page.addView(disconnect);

        disconnect.setOnClickListener(v -> disconnectSSH());

        space(page, 15);

        page.addView(label(
            "CONNECTION LOG", 14, CYAN));

        logs = new TextView(this);
        logs.setTextColor(Color.WHITE);
        logs.setTextSize(12);
        logs.setText("CUSTOM TUNNEL 2.0 READY");
        logs.setPadding(
            dp(12), dp(12), dp(12), dp(12));
        logs.setBackgroundColor(PANEL);

        page.addView(logs);
    }

    void addLog(String s) {
        runOnUiThread(() -> {
            if (logs != null) {
                logs.append("\n" + s);
            }
        });
    }

    void setStatus(String s, int color) {
        runOnUiThread(() -> {
            if (status != null) {
                status.setText(s);
                status.setTextColor(color);
            }
        });
    }

    void saveConfig() {

        prefs.edit()
            .putString("host", host.getText().toString())
            .putString("port", port.getText().toString())
            .putString("username", username.getText().toString())
            .putString("proxyHost", proxyHost.getText().toString())
            .putString("proxyPort", proxyPort.getText().toString())
            .putString("proxyUser", proxyUser.getText().toString())
            .putString("payload", payload.getText().toString())
            .putInt("mode", mode.getSelectedItemPosition())
            .apply();

        Toast.makeText(this,
            "Configuration saved",
            Toast.LENGTH_SHORT).show();

        addLog("Configuration saved.");
    }

    void loadConfig() {

        host.setText(prefs.getString("host", ""));
        port.setText(prefs.getString("port", "22"));
        username.setText(prefs.getString("username", ""));

        proxyHost.setText(
            prefs.getString("proxyHost", ""));

        proxyPort.setText(
            prefs.getString("proxyPort", "80"));

        proxyUser.setText(
            prefs.getString("proxyUser", ""));

        payload.setText(
            prefs.getString("payload", ""));

        mode.setSelection(
            prefs.getInt("mode", 0));
    }

    int readPort(EditText field, String name) {

        try {
            int value = Integer.parseInt(
                field.getText().toString().trim());

            if (value < 1 || value > 65535) {
                throw new Exception();
            }

            return value;

        } catch (Exception e) {
            field.setError(name + " tidak valid");
            return -1;
        }
    }

    void connectSSH() {

        if (connecting) {
            addLog("Connection sedang diproses.");
            return;
        }

        final String h =
            host.getText().toString().trim();

        final String u =
            username.getText().toString().trim();

        final String p =
            password.getText().toString();

        final int sshPort = readPort(port, "SSH Port");

        if (h.isEmpty() || u.isEmpty() || p.isEmpty()) {
            Toast.makeText(this,
                "Lengkapi SSH Host, Username dan Password",
                Toast.LENGTH_SHORT).show();
            return;
        }

        if (sshPort == -1) return;

        final boolean useProxy =
            mode.getSelectedItemPosition() == 1;

        final String ph =
            proxyHost.getText().toString().trim();

        final String pu =
            proxyUser.getText().toString().trim();

        final String pp =
            proxyPass.getText().toString();

        final int proxyPort;

        if (useProxy) {

            if (ph.isEmpty()) {
                proxyHost.setError("Proxy Host wajib diisi");
                return;
            }

            proxyPort = readPort(proxyPortField(), "Proxy Port");

            if (proxyPort == -1) return;

        } else {
            proxyPort = 0;
        }

        connecting = true;

        addLog("Preparing SSH connection...");
        setStatus("CONNECTING", 0xffffc857);

        executor.execute(() -> {

            Session newSession = null;

            try {

                JSch jsch = new JSch();

                newSession = jsch.getSession(
                    u, h, sshPort);

                newSession.setPassword(p);

                // Temporary host-key setting for initial testing.
                // Replace with known-host verification before production.
                newSession.setConfig(
                    "StrictHostKeyChecking", "no");

                newSession.setServerAliveInterval(15000);
                newSession.setServerAliveCountMax(3);

                if (useProxy) {

                    ProxyHTTP proxy =
                        new ProxyHTTP(ph, proxyPort);

                    if (!pu.isEmpty()) {
                        if (pp.isEmpty()) {
                            throw new Exception(
                                "Proxy password belum diisi.");
                        }

                        proxy.setUserPasswd(pu, pp);
                    }

                    newSession.setProxy(proxy);

                    addLog("HTTP Proxy configured.");
                }

                addLog("Connecting to SSH server...");

                newSession.connect(20000);

                session = newSession;

                addLog("SSH authentication successful.");
                addLog("SSH session connected.");

                if (useProxy) {
                    addLog("HTTP Proxy connection successful.");
                }

                addLog(
                    "Payload editor is saved separately; " +
                    "custom WebSocket payload is not active."
                );

                addLog(
                    "SSH session only. Full-device VPN is not active."
                );

                setStatus("SSH CONNECTED", CYAN);

            } catch (Exception e) {

                if (newSession != null) {
                    newSession.disconnect();
                }

                session = null;

                addLog("ERROR: " + e.getMessage());

                setStatus(
                    "CONNECTION FAILED",
                    0xffff6666
                );

            } finally {
                connecting = false;
            }
        });
    }

    EditText proxyPortField() {
        return proxyPort;
    }

    void disconnectSSH() {

        executor.execute(() -> {

            if (session != null) {
                session.disconnect();
                session = null;
            }

            connecting = false;

            addLog("SSH disconnected.");
            setStatus("DISCONNECTED", 0xffffc857);
        });
    }

    @Override
    protected void onDestroy() {

        if (session != null) {
            session.disconnect();
            session = null;
        }

        executor.shutdownNow();

        super.onDestroy();
    }
}

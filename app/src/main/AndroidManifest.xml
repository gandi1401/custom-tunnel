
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

public class MainActivity extends Activity {

    int BG = 0xff080d19;
    int PANEL = 0xff131d30;
    int CYAN = 0xff22d3ee;

    EditText host, port, username, password;
    Spinner mode;
    TextView status, logs;

    Session session;
    ExecutorService executor =
        Executors.newSingleThreadExecutor();

    SharedPreferences prefs;

    int dp(int v) {
        return (int)(v *
            getResources().getDisplayMetrics().density);
    }

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);

        prefs = getSharedPreferences(
            "custom_tunnel", MODE_PRIVATE
        );

        buildUI();
        loadConfig();
    }

    LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(1);
        return l;
    }

    TextView label(String s,int size,int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(null,Typeface.BOLD);
        return t;
    }

    void space(LinearLayout l,int h) {
        View v = new View(this);
        l.addView(v,
            new LinearLayout.LayoutParams(1,dp(h)));
    }

    EditText input(String hint,int type) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setHint(hint);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(0xff8290a8);
        e.setTextSize(14);
        e.setInputType(type);
        return e;
    }

    void addField(LinearLayout l,String title,EditText e) {
        l.addView(label(title,12,0xffaab8cc));
        l.addView(e,new LinearLayout.LayoutParams(-1,dp(48)));
        space(l,10);
    }

    LinearLayout card() {
        LinearLayout c = column();
        c.setPadding(dp(16),dp(16),dp(16),dp(16));
        c.setBackgroundColor(PANEL);
        return c;
    }

    Button button(String s) {
        Button b = new Button(this);
        b.setText(s);
        b.setAllCaps(false);
        b.setTextColor(BG);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(CYAN));
        return b;
    }

    void buildUI() {
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);

        LinearLayout page = column();
        page.setPadding(dp(18),dp(25),dp(18),dp(30));
        scroll.addView(page);
        setContentView(scroll);

        page.addView(label("CUSTOM TUNNEL",26,CYAN));
        page.addView(label(
            "YOUR CONNECTION. YOUR CONTROL.",
            10,0xff9aaac0));

        space(page,20);

        LinearLayout c = card();
        c.addView(label("CONNECTION STATUS",12,0xff9aaac0));
        space(c,8);

        status = label("DISCONNECTED",20,0xffffc857);
        c.addView(status);

        page.addView(c);
        space(page,15);

        LinearLayout config = card();

        config.addView(label(
            "SSH CONFIGURATION",16,Color.WHITE));

        mode = new Spinner(this);

        String[] types = {
            "SSH Direct",
            "SSH SSL/TLS (belum aktif)",
            "SSH WebSocket (belum aktif)",
            "SSH Payload (belum aktif)"
        };

        mode.setAdapter(new ArrayAdapter<>(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            types
        ));

        config.addView(mode);
        space(config,12);

        host = input("SSH Host",1);
        port = input("SSH Port",2);
        username = input("SSH Username",1);
        password = input("SSH Password",129);

        addField(config,"HOST",host);
        addField(config,"PORT",port);
        addField(config,"USERNAME",username);
        addField(config,"PASSWORD",password);

        page.addView(config);
        space(page,12);

        Button save = button("SAVE CONFIGURATION");
        page.addView(save);
        save.setOnClickListener(v -> saveConfig());

        space(page,8);

        Button connect = button("CONNECT SSH");
        page.addView(connect);

        connect.setOnClickListener(v -> connectSSH());

        space(page,8);

        Button disconnect = button("DISCONNECT");
        page.addView(disconnect);

        disconnect.setOnClickListener(v -> disconnectSSH());

        space(page,15);

        page.addView(label("CONNECTION LOG",14,CYAN));

        logs = new TextView(this);
        logs.setTextColor(Color.WHITE);
        logs.setTextSize(12);
        logs.setText("CUSTOM TUNNEL READY");
        logs.setPadding(dp(12),dp(12),dp(12),dp(12));
        logs.setBackgroundColor(PANEL);

        page.addView(logs);
    }

    void addLog(String s) {
        runOnUiThread(() -> logs.append("\n" + s));
    }

    void setStatus(String s,int color) {
        runOnUiThread(() -> {
            status.setText(s);
            status.setTextColor(color);
        });
    }

    void saveConfig() {
        prefs.edit()
            .putString("host",host.getText().toString())
            .putString("port",port.getText().toString())
            .putString("username",username.getText().toString())
            .apply();

        Toast.makeText(this,
            "Configuration saved",
            Toast.LENGTH_SHORT).show();
    }

    void loadConfig() {
        host.setText(prefs.getString("host",""));
        port.setText(prefs.getString("port","22"));
        username.setText(prefs.getString("username",""));
    }

    void connectSSH() {
        String h = host.getText().toString().trim();
        String u = username.getText().toString().trim();
        String p = password.getText().toString();

        int po;

        try {
            po = Integer.parseInt(
                port.getText().toString().trim());

            if(po < 1 || po > 65535)
                throw new Exception();

        } catch(Exception e) {
            port.setError("Port tidak valid");
            return;
        }

        if(h.isEmpty() || u.isEmpty() || p.isEmpty()) {
            Toast.makeText(this,
                "Lengkapi Host, Username dan Password",
                Toast.LENGTH_SHORT).show();
            return;
        }

        if(mode.getSelectedItemPosition() != 0) {
            addLog("Mode belum tersedia.");
            return;
        }

        addLog("Connecting SSH...");
        setStatus("CONNECTING",0xffffc857);

        String hostValue = h;
        String userValue = u;
        String passValue = p;
        int portValue = po;

        executor.execute(() -> {
            Session newSession = null;

            try {
                JSch jsch = new JSch();

                newSession = jsch.getSession(
                    userValue,hostValue,portValue);

                newSession.setPassword(passValue);

                newSession.setConfig(
                    "StrictHostKeyChecking","no");

                newSession.connect(20000);

                session = newSession;

                addLog("SSH authentication successful.");
                addLog("SSH session connected.");
                addLog("VPN routing is not active yet.");

                setStatus("SSH CONNECTED",CYAN);

            } catch(Exception e) {
                if(newSession != null)
                    newSession.disconnect();

                session = null;

                addLog("ERROR: " + e.getMessage());
                setStatus("CONNECTION FAILED",0xffff6666);
            }
        });
    }

    void disconnectSSH() {
        executor.execute(() -> {
            if(session != null) {
                session.disconnect();
                session = null;
            }

            addLog("SSH disconnected.");
            setStatus("DISCONNECTED",0xffffc857);
        });
    }

    @Override
    protected void onDestroy() {
        if(session != null)
            session.disconnect();

        executor.shutdownNow();
        super.onDestroy();
    }
}

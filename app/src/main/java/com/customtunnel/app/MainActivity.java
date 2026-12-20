
package com.customtunnel.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;

package com.customtunnel.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.*;
import android.text.InputType;

public class MainActivity extends Activity {

    int BG = Color.rgb(8,13,25);
    int PANEL = Color.rgb(19,29,48);
    int CYAN = Color.rgb(34,211,238);

    EditText host,port,username,password,sni,payload;
    Spinner mode;
    TextView status;
    SharedPreferences prefs;

    int dp(float v) {
        return (int)(v * getResources()
        .getDisplayMetrics().density);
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

    TextView label(String value,int size,int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        return t;
    }

    void space(LinearLayout l,int h) {
        View v = new View(this);
        l.addView(v,new LinearLayout.LayoutParams(1,dp(h)));
    }

    LinearLayout card() {
        LinearLayout c = column();
        c.setPadding(dp(16),dp(16),dp(16),dp(16));
        c.setBackgroundColor(PANEL);
        return c;
    }

    EditText input(String hint,int type) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setHint(hint);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(0xff8290a8);
        e.setTextSize(14);
        e.setInputType(type);
        e.setPadding(dp(12),dp(8),dp(12),dp(8));
        e.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(CYAN)
        );
        return e;
    }

    void addField(
        LinearLayout box,String title,EditText field
    ) {
        box.addView(label(title,12,0xffaab8cc));
        space(box,4);
        box.addView(field,
            new LinearLayout.LayoutParams(-1,dp(48)));
        space(box,12);
    }

    Button button(String title) {
        Button b = new Button(this);
        b.setText(title);
        b.setTextColor(BG);
        b.setTextSize(14);
        b.setTypeface(null,Typeface.BOLD);
        b.setAllCaps(false);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(CYAN)
        );
        return b;
    }

    void buildUI() {

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);

        LinearLayout page = column();
        page.setPadding(dp(18),dp(28),dp(18),dp(30));

        scroll.addView(page);
        setContentView(scroll);

        page.addView(label(
            "CUSTOM TUNNEL",26,CYAN
        ));

        page.addView(label(
            "YOUR CONNECTION. YOUR CONTROL.",
            10,0xff9aaac0
        ));

        space(page,22);

        LinearLayout statusCard = card();

        statusCard.addView(label(
            "CONNECTION STATUS",12,0xff9aaac0
        ));

        space(statusCard,10);

        status = label(
            "DISCONNECTED",20,0xffffc857
        );

        statusCard.addView(status);
        space(statusCard,6);

        statusCard.addView(label(
            "CUSTOM TUNNEL VERSION 1.0",
            10,0xff9aaac0
        ));

        page.addView(statusCard);
        space(page,16);

        LinearLayout config = card();

        config.addView(label(
            "SERVER CONFIGURATION",17,Color.WHITE
        ));

        space(config,12);

        mode = new Spinner(this);

        String[] modes = {
            "SSH Direct",
            "SSH SSL/TLS",
            "SSH WebSocket",
            "SSH HTTP Payload"
        };

        ArrayAdapter<String> adapter =
            new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                modes
            );

        mode.setAdapter(adapter);

        config.addView(label(
            "CONNECTION TYPE",12,0xffaab8cc
        ));

        config.addView(mode,
            new LinearLayout.LayoutParams(-1,dp(48)));

        space(config,12);

        host = input("SSH Host / IP",InputType.TYPE_CLASS_TEXT);
        port = input("SSH Port",InputType.TYPE_CLASS_NUMBER);
        username = input("SSH Username",InputType.TYPE_CLASS_TEXT);

        password = input(
            "SSH Password",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        sni = input("SNI (Optional)",InputType.TYPE_CLASS_TEXT);

        payload = input(
            "Custom HTTP Payload",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_FLAG_MULTI_LINE
        );

        addField(config,"SSH HOST",host);
        addField(config,"SSH PORT",port);
        addField(config,"USERNAME",username);
        addField(config,"PASSWORD",password);
        addField(config,"SNI",sni);
        addField(config,"CUSTOM PAYLOAD",payload);

        page.addView(config);
        space(page,14);

        Button save = button("SAVE CONFIGURATION");

        page.addView(save,
            new LinearLayout.LayoutParams(-1,dp(52)));

        save.setOnClickListener(v -> saveConfig());

        space(page,10);

        Button connect = button("CONNECT");

        page.addView(connect,
            new LinearLayout.LayoutParams(-1,dp(55)));

        connect.setOnClickListener(v -> connectVPN());

        space(page,10);

        Button disconnect = button("DISCONNECT");

        page.addView(disconnect,
            new LinearLayout.LayoutParams(-1,dp(52)));

        disconnect.setOnClickListener(v -> {
            status.setText("DISCONNECTED");
            status.setTextColor(0xffffc857);
            Toast.makeText(
                this,"Belum ada sesi VPN aktif",
                Toast.LENGTH_SHORT
            ).show();
        });

        space(page,20);

        page.addView(label(
            "CUSTOM TUNNEL",
            12,CYAN
        ));

        page.addView(label(
            "SSH • SSL • WEBSOCKET • VPN",
            10,0xff8290a8
        ));
    }

    void saveConfig() {

        prefs.edit()
            .putString("host",host.getText().toString())
            .putString("port",port.getText().toString())
            .putString("username",username.getText().toString())
            .putString("sni",sni.getText().toString())
            .putString("payload",payload.getText().toString())
            .putString("mode",mode.getSelectedItem().toString())
            .apply();

        Toast.makeText(
            this,
            "Konfigurasi berhasil disimpan",
            Toast.LENGTH_SHORT
        ).show();
    }

    void loadConfig() {

        host.setText(prefs.getString("host",""));
        port.setText(prefs.getString("port","22"));
        username.setText(prefs.getString("username",""));
        sni.setText(prefs.getString("sni",""));
        payload.setText(prefs.getString("payload",""));

        String saved = prefs.getString(
            "mode","SSH Direct"
        );

        for(int i=0;i<mode.getCount();i++) {
            if(mode.getItemAtPosition(i).toString().equals(saved)) {
                mode.setSelection(i);
                break;
            }
        }
    }

    void connectVPN() {

        if(host.getText().toString().trim().isEmpty()) {
            host.setError("Masukkan SSH Host");
            return;
        }

        if(port.getText().toString().trim().isEmpty()) {
            port.setError("Masukkan SSH Port");
            return;
        }

        if(username.getText().toString().trim().isEmpty()) {
            username.setError("Masukkan Username");
            return;
        }

        new AlertDialog.Builder(this)
            .setTitle("CUSTOM TUNNEL")
            .setMessage(
                "Konfigurasi sudah diisi. " +
                "Mesin SSH dan VPN Service belum dipasang. " +
                "Koneksi internet belum dimulai."
            )
            .setPositiveButton("OK",null)
            .show();
    }
}
import android.graphics.Typeface;
import android.content.SharedPreferences;
import android.view.View;
import android.widget.*;
import android.text.InputType;

public class MainActivity extends Activity {

    int BG = Color.rgb(8,13,25);
    int PANEL = Color.rgb(19,29,48);
    int CYAN = Color.rgb(34,211,238);

    EditText host,port,username,password,sni,payload;
    Spinner mode;
    TextView status;
    SharedPreferences prefs;

    int dp(float v) {
        return (int)(v * getResources()
        .getDisplayMetrics().density);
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

    TextView label(String value,int size,int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        return t;
    }

    void space(LinearLayout l,int h) {
        View v = new View(this);
        l.addView(v,new LinearLayout.LayoutParams(1,dp(h)));
    }

    LinearLayout card() {
        LinearLayout c = column();
        c.setPadding(dp(16),dp(16),dp(16),dp(16));
        c.setBackgroundColor(PANEL);
        return c;
    }

    EditText input(String hint,int type) {
        EditText e = new EditText(this);
        e.setSingleLine(true);
        e.setHint(hint);
        e.setTextColor(Color.WHITE);
        e.setHintTextColor(0xff8290a8);
        e.setTextSize(14);
        e.setInputType(type);
        e.setPadding(dp(12),dp(8),dp(12),dp(8));
        e.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(CYAN)
        );
        return e;
    }

    void addField(
        LinearLayout box,String title,EditText field
    ) {
        box.addView(label(title,12,0xffaab8cc));
        space(box,4);
        box.addView(field,
            new LinearLayout.LayoutParams(-1,dp(48)));
        space(box,12);
    }

    Button button(String title) {
        Button b = new Button(this);
        b.setText(title);
        b.setTextColor(BG);
        b.setTextSize(14);
        b.setTypeface(null,Typeface.BOLD);
        b.setAllCaps(false);
        b.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(CYAN)
        );
        return b;
    }

    void buildUI() {

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);

        LinearLayout page = column();
        page.setPadding(dp(18),dp(28),dp(18),dp(30));
   scroll.addView(page);
        setContentView(scroll);

        page.addView(label(
            "CUSTOM TUNNEL",26,CYAN
        ));

        page.addView(label(
            "YOUR CONNECTION. YOUR CONTROL.",
            10,0xff9aaac0
        ));

        space(page,22);

        LinearLayout statusCard = card();

        statusCard.addView(label(
            "CONNECTION STATUS",12,0xff9aaac0
        ));

        space(statusCard,10);

        status = label(
            "DISCONNECTED",20,0xffffc857
        );

        statusCard.addView(status);
        space(statusCard,6);

        statusCard.addView(label(
            "CUSTOM TUNNEL VERSION 1.0",
            10,0xff9aaac0
        ));

        page.addView(statusCard);
        space(page,16);

        LinearLayout config = card();

        config.addView(label(
            "SERVER CONFIGURATION",17,Color.WHITE
        ));

        space(config,12);

        mode = new Spinner(this);

        String[] modes = {
            "SSH Direct",
            "SSH SSL/TLS",
            "SSH WebSocket",
            "SSH HTTP Payload"
        };

        ArrayAdapter<String> adapter =
            new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                modes
            );

        mode.setAdapter(adapter);

        config.addView(label(
            "CONNECTION TYPE",12,0xffaab8cc
        ));

        config.addView(mode,
            new LinearLayout.LayoutParams(-1,dp(48)));

        space(config,12);

        host = input("SSH Host / IP",InputType.TYPE_CLASS_TEXT);
        port = input("SSH Port",InputType.TYPE_CLASS_NUMBER);
        username = input("SSH Username",InputType.TYPE_CLASS_TEXT);

        password = input(
            "SSH Password",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_VARIATION_PASSWORD
        );

        sni = input("SNI (Optional)",InputType.TYPE_CLASS_TEXT);

        payload = input(
            "Custom HTTP Payload",
            InputType.TYPE_CLASS_TEXT |
            InputType.TYPE_TEXT_FLAG_MULTI_LINE
        );

        addField(config,"SSH HOST",host);
        addField(config,"SSH PORT",port);
        addField(config,"USERNAME",username);
        addField(config,"PASSWORD",password);
        addField(config,"SNI",sni);
        addField(config,"CUSTOM PAYLOAD",payload);

        page.addView(config);
        space(page,14);

        Button save = button("SAVE CONFIGURATION");

        page.addView(save,
            new LinearLayout.LayoutParams(-1,dp(52)));


package com.julianzaref.mobile;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {
    EditText host, port, token;
    TextView status, gamesText;
    Spinner presetSpinner;
    String[] presetIds = {"ps1","ps2","ps3","ps4","ps5"};
    String[] presetNames = {"PS1 — Super Low","PS2 — Low","PS3 — Normal","PS4 — High","PS5 — Extra High"};

    int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    TextView label(String text, int size) {
        TextView t = new TextView(this); t.setText(text); t.setTextSize(size);
        t.setTextColor(Color.WHITE); return t;
    }
    void styleButton(Button b) {
        b.setTextColor(Color.WHITE);
        b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(35,105,190)));
        b.setAllCaps(false);
    }
    LinearLayout column() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL);
        l.setPadding(dp(20),dp(14),dp(20),dp(20)); l.setBackgroundColor(Color.rgb(20,23,31));
        return l;
    }
    LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w < 0 ? w : dp(w), h < 0 ? h : dp(h));
    }
    void addSpace(LinearLayout root, int h) { View v = new View(this); root.addView(v, lp(1,h)); }
    EditText field(String hint, String value) {
        EditText e = new EditText(this); e.setSingleLine(true); e.setHint(hint); e.setText(value);
        e.setTextColor(Color.WHITE); e.setHintTextColor(Color.LTGRAY);
        e.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.rgb(90,130,180)));
        return e;
    }
    Button button(String text, LinearLayout parent, Runnable action) {
        Button b = new Button(this); b.setText(text); styleButton(b);
        parent.addView(b, lp(-1,48)); b.setOnClickListener(v -> action.run()); return b;
    }
    String baseUrl() {
        String h = host.getText().toString().trim();
        if (h.isEmpty()) h = "192.168.1.2";
        return "http://" + h + ":" + port.getText().toString().trim();
    }
    JSONObject request(String path, JSONObject body) throws Exception {
        URL url = new URL(baseUrl() + path);
        HttpURLConnection c = (HttpURLConnection)url.openConnection();
        c.setConnectTimeout(4000); c.setReadTimeout(7000);
        c.setRequestProperty("X-Julianzaref-Token", token.getText().toString());
        if (body != null) {
            c.setRequestMethod("POST"); c.setDoOutput(true);
            c.setRequestProperty("Content-Type","application/json");
            try (OutputStream os = c.getOutputStream()) { os.write(body.toString().getBytes(StandardCharsets.UTF_8)); }
        }
        int code = c.getResponseCode();
        InputStream is = code >= 200 && code < 300 ? c.getInputStream() : c.getErrorStream();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[2048]; int n;
        while ((n = is.read(buf)) > 0) out.write(buf,0,n);
        is.close(); c.disconnect();
        JSONObject result = new JSONObject(out.toString("UTF-8"));
        if (code < 200 || code >= 300) throw new Exception(result.optString("error","HTTP " + code));
        return result;
    }
    void async(String path, JSONObject body, java.util.function.Consumer<JSONObject> success) {
        status.setText("Connecting...");
        new Thread(() -> {
            try {
                JSONObject r = request(path, body);
                runOnUiThread(() -> { status.setText("Connected to PC"); if (success != null) success.accept(r); });
            } catch (Exception e) {
                runOnUiThread(() -> status.setText("Connection error: " + e.getMessage()));
            }
        }).start();
    }
    JSONObject json(String key, String value) {
        JSONObject o = new JSONObject();
        try { o.put(key,value); } catch(Exception ignored) {}
        return o;
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = column(); scroll.addView(root);
        TextView title = label("JULIANZAREF",26); title.setTypeface(null,Typeface.BOLD);
        title.setTextColor(Color.rgb(105,175,255)); root.addView(title);
        TextView subtitle = label("MOBILE  /  PC COMPANION",12); subtitle.setTextColor(Color.LTGRAY); root.addView(subtitle);
        addSpace(root,20);

        TextView conn = label("PC CONNECTION",15); conn.setTypeface(null,Typeface.BOLD); root.addView(conn);
        host = field("PC IPv4 address", "192.168.1.2"); root.addView(host,lp(-1,50));
        port = field("Port", "8765"); root.addView(port,lp(-1,50));
        token = field("Shared token", "change-this-token"); root.addView(token,lp(-1,50));
        button("CONNECT / TEST",root,() -> async("/api/status",null,r -> status.setText("Connected • " + r.optString("app","PS-Tools bridge"))));
        addSpace(root,18);

        TextView graphics = label("GRAPHICS PROFILE",15); graphics.setTypeface(null,Typeface.BOLD); root.addView(graphics);
        presetSpinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,presetNames);
        presetSpinner.setAdapter(adapter); presetSpinner.setSelection(2);
        root.addView(presetSpinner,lp(-1,50));
        button("SAVE PROFILE ON PC",root,() -> {
            JSONObject body = json("preset",presetIds[presetSpinner.getSelectedItemPosition()]);
            async("/api/preset",body,r -> status.setText("Saved profile: " + r.optString("preset")));
        });
        addSpace(root,18);

        TextView library = label("PC GAME LIBRARY",15); library.setTypeface(null,Typeface.BOLD); root.addView(library);
        gamesText = label("Connect to your PC and refresh the game list.",13);
        gamesText.setTextColor(Color.LTGRAY); root.addView(gamesText);
        button("REFRESH GAMES",root,() -> async("/api/games",null,r -> {
            JSONArray a = r.optJSONArray("games");
            StringBuilder sb = new StringBuilder();
            if (a != null) for(int i=0;i<a.length();i++) {
                JSONObject g = a.optJSONObject(i);
                sb.append(g.optString("name")).append("\n");
            }
            gamesText.setText(sb.length()==0 ? "No files found. Add game folders/files to the PC games folder." : sb.toString());
        }));
        addSpace(root,10);
        TextView launchHint = label("To launch, enter the exact filename or relative path shown in the game list.",12);
        launchHint.setTextColor(Color.LTGRAY); root.addView(launchHint);
        EditText game = field("Game filename / relative path", ""); root.addView(game,lp(-1,50));
        button("LAUNCH ON PC (RPCS3)",root,() -> async("/api/launch",json("game",game.getText().toString().trim()),r ->
                status.setText("Launch request sent to PC.")));
        addSpace(root,18);

        TextView foot = label("RPCS3 runs on the Windows PC, not on this phone. PS1–PS5 are profile labels, not emulation modes.",11);
        foot.setTextColor(Color.GRAY); root.addView(foot);
        status = label("Not connected",12); status.setTextColor(Color.rgb(130,210,155)); root.addView(status);
        setContentView(scroll);
    }
}

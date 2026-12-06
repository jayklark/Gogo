package com.joel.radar;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.*;
import java.net.*;

public class MainActivity extends Activity {
    private static final int[] PORTS = {21,22,23,25,53,80,110,139,143,443,445,993,995,3306,3389,5900,8080};
    private EditText host;
    private TextView out;
    private ScrollView scroll;
    private final Handler ui = new Handler();
    private volatile boolean scanning;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.BLACK);
        root.setPadding(12, 12, 12, 12);

        host = new EditText(this);
        host.setHint("host or IP (yours only)");
        host.setSingleLine(true);
        root.addView(host);

        Button go = new Button(this);
        go.setText("Scan");
        root.addView(go);

        scroll = new ScrollView(this);
        out = new TextView(this);
        out.setTextColor(Color.rgb(0, 255, 70));
        out.setTypeface(Typeface.MONOSPACE);
        scroll.addView(out);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, -1));
        setContentView(root);

        go.setOnClickListener(new View.OnClickListener() {
            public void onClick(View v) { startScan(); }
        });
    }

    private void log(final String s) {
        ui.post(new Runnable() { public void run() {
            out.append(s + "\n");
            scroll.fullScroll(View.FOCUS_DOWN);
        }});
    }

    private void startScan() {
        if (scanning) return;
        final String h = host.getText().toString().trim();
        if (h.length() == 0) return;
        scanning = true;
        out.setText("");
        new Thread(new Runnable() { public void run() {
            try {
                InetAddress a = InetAddress.getByName(h);
                log("Target: " + a.getHostAddress());
                int open = 0;
                for (int i = 0; i < PORTS.length; i++) {
                    Socket s = new Socket();
                    try {
                        s.connect(new InetSocketAddress(a, PORTS[i]), 800);
                        log(PORTS[i] + "  OPEN");
                        open++;
                    } catch (Exception e) {
                        // closed or filtered
                    } finally {
                        try { s.close(); } catch (Exception e) {}
                    }
                }
                log("Done. " + open + " open of " + PORTS.length);
            } catch (Exception e) {
                log("Error: " + e.getMessage());
            }
            scanning = false;
        }}).start();
    }
}

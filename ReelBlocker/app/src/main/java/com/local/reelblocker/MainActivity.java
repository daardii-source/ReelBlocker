package com.local.reelblocker;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;

/** Simple settings screen: on/off switches and a button to turn the blocker on. */
public class MainActivity extends Activity {

    static final String PREFS = "settings";
    static final String KEY_FB = "fb";
    static final String KEY_FB_VIDEO = "fb_video";
    static final String KEY_YT = "yt";
    static final String KEY_IG = "ig";

    private TextView status;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);

        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(pad, pad, pad, pad);

        TextView title = new TextView(this);
        title.setText("Reel Blocker");
        title.setTextSize(26);
        layout.addView(title);

        TextView info = new TextView(this);
        info.setText("\nThis app has no internet permission and no third-party code. "
                + "It only watches Facebook, YouTube and Instagram, and presses Back "
                + "when Reels or Shorts open.\n");
        layout.addView(info);

        status = new TextView(this);
        status.setTextSize(18);
        layout.addView(status);

        Button open = new Button(this);
        open.setText("Turn blocker on / off");
        open.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        layout.addView(open);

        addSwitch(layout, prefs, KEY_FB, "Block Facebook Reels");
        addSwitch(layout, prefs, KEY_FB_VIDEO, "Also block Facebook Video tab");
        addSwitch(layout, prefs, KEY_YT, "Block YouTube Shorts");
        addSwitch(layout, prefs, KEY_IG, "Block Instagram Reels");

        ScrollView scroll = new ScrollView(this);
        scroll.addView(layout);
        setContentView(scroll);
    }

    private void addSwitch(LinearLayout layout, SharedPreferences prefs, String key, String label) {
        Switch s = new Switch(this);
        s.setText(label);
        s.setTextSize(17);
        s.setPadding(0, 30, 0, 30);
        s.setChecked(prefs.getBoolean(key, true));
        s.setOnCheckedChangeListener((b, on) -> prefs.edit().putBoolean(key, on).apply());
        layout.addView(s);
    }

    @Override
    protected void onResume() {
        super.onResume();
        String enabled = Settings.Secure.getString(getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        boolean on = enabled != null && enabled.contains(getPackageName());
        status.setText(on ? "Status: ON" : "Status: OFF - tap the button below and turn on Reel Blocker");
    }
}

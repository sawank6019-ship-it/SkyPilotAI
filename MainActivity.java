package com.skypilot.ai;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.speech.RecognizerIntent;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.*;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends Activity {
    private TextView status, transcript;
    private EditText command;
    private static final int SPEECH = 41;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(28, 48, 28, 28);
        root.setBackgroundColor(0xFF101827);
        TextView title = new TextView(this); title.setText("SkyPilot AI"); title.setTextSize(30); title.setTextColor(0xFFFFFFFF);
        TextView sub = new TextView(this); sub.setText("Hindi • English • Bhojpuri"); sub.setTextColor(0xFF9DB7D8); sub.setTextSize(15);
        status = new TextView(this); status.setText("Ready • आपका सहायक तैयार है"); status.setTextColor(0xFF70E1C1); status.setPadding(0,24,0,18);
        transcript = new TextView(this); transcript.setText("Try: “Open YouTube”, “Go home”, “Go back”"); transcript.setTextColor(0xFFFFFFFF); transcript.setPadding(0,12,0,18);
        command = new EditText(this); command.setSingleLine(true); command.setHint("अपना command लिखें…"); command.setTextColor(0xFFFFFFFF); command.setHintTextColor(0xFF9DB7D8);
        Button speak = new Button(this); speak.setText("🎙 Speak / बोलें");
        speak.setOnClickListener(v -> listen());
        Button run = new Button(this); run.setText("Run command");
        run.setOnClickListener(v -> runCommand(command.getText().toString()));
        Button enable = new Button(this); enable.setText("Enable phone navigation");
        enable.setOnClickListener(v -> startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        root.addView(title); root.addView(sub); root.addView(status); root.addView(transcript);
        root.addView(command); root.addView(speak); root.addView(run); root.addView(enable);
        setContentView(root);
    }
    private void listen() {
        Intent i = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN");
        i.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN");
        i.putExtra(RecognizerIntent.EXTRA_PROMPT, "Hindi, English ya Bhojpuri mein boliye");
        try { startActivityForResult(i, SPEECH); }
        catch (Exception e) { status.setText("Speech recognition available nahi hai."); }
    }
    @Override protected void onActivityResult(int r, int c, Intent d) {
        super.onActivityResult(r,c,d);
        if (r == SPEECH && c == RESULT_OK && d != null) {
            ArrayList<String> a = d.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (a != null && !a.isEmpty()) { command.setText(a.get(0)); runCommand(a.get(0)); }
        }
    }
    private void runCommand(String raw) {
        String s = raw.toLowerCase(Locale.ROOT).trim();
        transcript.setText("You: " + raw);
        PhoneControlService svc = PhoneControlService.getInstance();
        if (s.contains("home") || s.contains("होम") || s.contains("ghar") || s.contains("घर")) {
            if (svc != null) { svc.goHome(); status.setText("Home command sent"); } else needEnable();
        } else if (s.contains("back") || s.contains("वापस") || s.contains("पीछे")) {
            if (svc != null) { svc.goBack(); status.setText("Back command sent"); } else needEnable();
        } else if (s.contains("recent") || s.contains("recents") || s.contains("हाल")) {
            if (svc != null) { svc.openRecents(); status.setText("Recents command sent"); } else needEnable();
        } else if (s.contains("youtube")) openApp("com.google.android.youtube");
        else if (s.contains("chrome")) openApp("com.android.chrome");
        else if (s.contains("settings") || s.contains("सेटिंग")) startActivity(new Intent(Settings.ACTION_SETTINGS));
        else status.setText("Abhi ye command supported nahi hai. फिलहाल Home, Back, Recents, YouTube, Chrome, Settings try karein.");
    }
    private void needEnable() { status.setText("Pehle 'Enable phone navigation' se SkyPilot service ON karein."); }
    private void openApp(String pkg) {
        Intent launch = getPackageManager().getLaunchIntentForPackage(pkg);
        if (launch != null) { startActivity(launch); status.setText("App opening…"); }
        else status.setText("App nahi mila. Shayad installed nahi hai.");
    }
}

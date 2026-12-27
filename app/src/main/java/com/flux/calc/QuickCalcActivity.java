package com.flux.calc;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/** Compact floating mini-calculator launched from the Quick Settings tile over any app. */
public class QuickCalcActivity extends Activity {
  private String ex = "";
  private boolean deg = true;
  private boolean justEq = false;
  private int bg, card, hi, pri, onPri, tx, mut;
  private TextView exprView, resView;

  private int d(float dp) {
    return Math.round(dp * getResources().getDisplayMetrics().density);
  }

  private GradientDrawable round(int color, float r) {
    GradientDrawable g = new GradientDrawable();
    g.setColor(color);
    g.setCornerRadius(r * getResources().getDisplayMetrics().density);
    return g;
  }

  private int systemColor(String name, int fallback) {
    try {
      int id = getResources().getIdentifier(name, "color", "android");
      return id != 0 ? getColor(id) : fallback;
    } catch (Throwable ignored) {
      return fallback;
    }
  }

  private void loadPalette(SharedPreferences prefs) {
    String theme = prefs.getString("theme", "auto");
    boolean light =
        theme.equals("light")
            || (theme.equals("auto")
                && (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)
                    != Configuration.UI_MODE_NIGHT_YES);
    boolean oled = theme.equals("amoled");
    bg = Color.parseColor(light ? "#f3f4f7" : oled ? "#000000" : "#1a1c1e");
    card = Color.parseColor(light ? "#e6e8ed" : oled ? "#16181a" : "#2a2d30");
    hi = Color.parseColor(light ? "#d5d9e0" : oled ? "#2a2d30" : "#3a3d41");
    pri = Color.parseColor(light ? "#3b4a63" : "#c0c8d2");
    onPri = Color.parseColor(light ? "#ffffff" : "#1b2128");
    tx = Color.parseColor(light ? "#14181f" : "#f2f3f5");
    mut = Color.parseColor(light ? "#5b6471" : "#a9afb7");
    if (prefs.getBoolean("dynamic", true) && Build.VERSION.SDK_INT >= 31) {
      pri = systemColor(light ? "system_accent1_600" : "system_accent1_200", pri);
      onPri = systemColor(light ? "system_accent1_0" : "system_accent1_900", onPri);
      tx = systemColor(light ? "system_neutral1_900" : "system_neutral1_50", tx);
      mut = systemColor(light ? "system_neutral2_700" : "system_neutral2_200", mut);
      if (!oled) {
        bg = systemColor(light ? "system_neutral1_50" : "system_neutral1_900", bg);
        card = systemColor(light ? "system_neutral2_100" : "system_neutral2_800", card);
        hi = systemColor(light ? "system_neutral2_200" : "system_neutral2_700", hi);
      }
    }
    int customAccent = prefs.getInt("customAccent", 0);
    if (customAccent != 0) {
      pri = customAccent;
      double lum =
          0.299 * Color.red(pri) + 0.587 * Color.green(pri) + 0.114 * Color.blue(pri);
      onPri = lum > 140 ? Color.BLACK : Color.WHITE;
    }
  }

  @Override
  protected void onCreate(Bundle savedInstanceState) {
    super.onCreate(savedInstanceState);
    requestWindowFeature(Window.FEATURE_NO_TITLE);
    SharedPreferences prefs = getSharedPreferences("flux", MODE_PRIVATE);
    deg = prefs.getBoolean("deg", true);
    loadPalette(prefs);

    Window w = getWindow();
    if (w != null) {
      w.setLayout(
          WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT);
    }

    FrameLayout backdrop = new FrameLayout(this);
    backdrop.setOnClickListener(v -> finish());
    backdrop.setPadding(d(20), d(20), d(20), d(20));

    LinearLayout panel = new LinearLayout(this);
    panel.setOrientation(LinearLayout.VERTICAL);
    panel.setBackground(round(bg, 30));
    panel.setElevation(d(12));
    panel.setPadding(d(14), d(12), d(14), d(14));
    panel.setClickable(true);

    // Header row
    LinearLayout topRow = new LinearLayout(this);
    topRow.setOrientation(LinearLayout.HORIZONTAL);
    topRow.setGravity(Gravity.CENTER_VERTICAL);

    TextView title = new TextView(this);
    title.setText("Quick calc");
    title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
    title.setTextColor(tx);
    DeviceFont.apply(title, true);
    topRow.addView(title, new LinearLayout.LayoutParams(0, -2, 1));

    TextView openBtn = chipBtn("Open", hi, tx);
    openBtn.setOnClickListener(
        v -> {
          Intent main = new Intent(this, MainActivity.class);
          main.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
          startActivity(main);
          finish();
        });
    LinearLayout.LayoutParams op = new LinearLayout.LayoutParams(d(62), d(32));
    op.rightMargin = d(6);
    topRow.addView(openBtn, op);

    TextView closeBtn = chipBtn("×", hi, tx);
    closeBtn.setOnClickListener(v -> finish());
    topRow.addView(closeBtn, new LinearLayout.LayoutParams(d(32), d(32)));
    panel.addView(topRow, new LinearLayout.LayoutParams(-1, d(36)));

    // Display card
    LinearLayout disp = new LinearLayout(this);
    disp.setOrientation(LinearLayout.VERTICAL);
    disp.setBackground(round(card, 22));
    disp.setPadding(d(14), d(10), d(14), d(10));
    LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(-1, -2);
    dp.topMargin = d(8);
    dp.bottomMargin = d(10);

    exprView = new TextView(this);
    exprView.setText("");
    exprView.setHint("0");
    exprView.setHintTextColor(mut);
    exprView.setTextColor(mut);
    exprView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
    exprView.setGravity(Gravity.END);
    exprView.setSingleLine(true);
    DeviceFont.apply(exprView, false);
    disp.addView(exprView, new LinearLayout.LayoutParams(-1, -2));

    resView = new TextView(this);
    resView.setText("0");
    resView.setTextColor(tx);
    resView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 34);
    resView.setGravity(Gravity.END);
    resView.setSingleLine(true);
    resView.setAutoSizeTextTypeUniformWithConfiguration(16, 34, 1, TypedValue.COMPLEX_UNIT_SP);
    DeviceFont.apply(resView, true);
    resView.setOnClickListener(
        v -> {
          String s = resView.getText().toString();
          if (!s.isEmpty() && !s.equals("Invalid")) {
            ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            if (cm != null) {
              cm.setPrimaryClip(ClipData.newPlainText("Result", s.replace(",", "")));
              Toast.makeText(this, "Copied " + s, Toast.LENGTH_SHORT).show();
            }
          }
        });
    disp.addView(resView, new LinearLayout.LayoutParams(-1, d(46)));
    panel.addView(disp, dp);

    // Compact 4x5 keypad
    String[][] rows = {
      {"AC", "⌫", "%", "÷"},
      {"7", "8", "9", "×"},
      {"4", "5", "6", "−"},
      {"1", "2", "3", "+"},
      {"±", "0", ".", "="}
    };
    int gap = d(6);
    for (int r = 0; r < rows.length; r++) {
      LinearLayout row = new LinearLayout(this);
      row.setOrientation(LinearLayout.HORIZONTAL);
      LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, d(52));
      if (r > 0) rp.topMargin = gap;
      for (int c = 0; c < 4; c++) {
        final String key = rows[r][c];
        boolean isEq = key.equals("=");
        boolean isOp = "AC⌫%÷×−+±".contains(key);
        int kBg = isEq ? pri : (isOp ? hi : card);
        int kFg = isEq ? onPri : tx;
        TextView btn = new TextView(this);
        btn.setText(key);
        btn.setTextColor(kFg);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        btn.setGravity(Gravity.CENTER);
        btn.setBackground(Ui.pillRipple(kBg, kFg));
        DeviceFont.apply(btn, isEq || isOp);
        btn.setOnClickListener(v -> onKey(key));
        LinearLayout.LayoutParams kp = new LinearLayout.LayoutParams(0, -1, 1);
        if (c > 0) kp.leftMargin = gap;
        row.addView(btn, kp);
      }
      panel.addView(row, rp);
    }

    FrameLayout.LayoutParams pp =
        new FrameLayout.LayoutParams(d(324), -2, Gravity.CENTER);
    backdrop.addView(panel, pp);
    setContentView(backdrop);
  }

  private TextView chipBtn(String label, int bgCol, int fgCol) {
    TextView t = new TextView(this);
    t.setText(label);
    t.setTextColor(fgCol);
    t.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
    t.setGravity(Gravity.CENTER);
    t.setBackground(Ui.pillRipple(bgCol, fgCol));
    DeviceFont.apply(t, true);
    return t;
  }

  private void onKey(String k) {
    if (k.equals("AC")) {
      ex = "";
      justEq = false;
    } else if (k.equals("⌫")) {
      ex = ExpressionOps.backspace(ex, ex.length(), ex.length()).text;
      justEq = false;
    } else if (k.equals("±")) {
      ex = ExpressionOps.negate(ex, ex.length(), ex.length()).text;
      justEq = false;
    } else if (k.equals("=")) {
      try {
        java.math.BigDecimal n = MathEngine.decimal(ex, deg);
        ex = MathEngine.canonical(n);
        justEq = true;
      } catch (Throwable t) {
        resView.setText("Invalid");
        return;
      }
    } else {
      if (justEq && !"+−×÷%".contains(k)) {
        ex = "";
      }
      justEq = false;
      ex = ex + k;
    }
    updateDisplay();
  }

  private void updateDisplay() {
    exprView.setText(NumberGroups.display(ex));
    if (ex.isEmpty()) {
      resView.setText("0");
      resView.setTextColor(tx);
      return;
    }
    try {
      resView.setText(NumberGroups.display(MathEngine.result(ex, deg)));
      resView.setTextColor(tx);
    } catch (Throwable t) {
      resView.setText("");
      resView.setTextColor(mut);
    }
  }
}

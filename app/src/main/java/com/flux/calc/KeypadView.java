package com.flux.calc;

import android.animation.*;
import android.content.*;
import android.graphics.*;
import android.view.*;
import android.view.animation.*;
import java.util.*;

public class KeypadView extends View {
  final MainActivity a;
  android.graphics.drawable.Drawable backspace;
  final Paint p = new Paint(3);
  final ArrayList<Key> keys = new ArrayList<>();
  boolean sci, preview;
  float scienceFactor = 1;
  ValueAnimator reveal;
  int hot = -1;
  float fx, fy, glow;
  ValueAnimator anim, glowAnim;
  float[] now, from, to, rw;
  final Path path = new Path();
  final float[] rad = new float[8];
  final Matrix lightMatrix = new Matrix();
  final RadialGradient light;
  int rows;

  static final String[][] base = {
    {"AC", "⌫", "%", "÷"},
    {"7", "8", "9", "×"},
    {"4", "5", "6", "−"},
    {"1", "2", "3", "+"},
    {"±", "0", ".", "="}
  };
  static final String[][] science = {
    {"sin", "cos", "tan", "ln", "log"},
    {"√", "^", "(", ")", "!"},
    {"π", "e", "Inv", "Deg"},
    {"MC", "MR", "M+", "M−"}
  };

  static class Key {
    String s;
    int r, c, n;
    RectF b = new RectF();

    Key(String s, int r, int c, int n) {
      this.s = s;
      this.r = r;
      this.c = c;
      this.n = n;
    }
  }

  KeypadView(MainActivity a, boolean sci) {
    super(a);
    this.a = a;
    backspace = a.getDrawable(R.drawable.ic_backspace).mutate();
    this.sci = sci;
    scienceFactor = a.scienceExpanded ? 1 : 0;
    setFocusable(true);
    setContentDescription("Calculator keypad");
    int r = 0;
    if (sci) {
      for (String[] line : KeypadConfig.rows(KeypadConfig.order(a.prefs.getString("science_order", "")))) {
        add(line, r++);
      }
    }
    for (String[] line : base) add(line, r++);
    rows = r;
    now = new float[keys.size()];
    from = new float[now.length];
    to = new float[now.length];
    rw = new float[rows];
    int rgb = a.pri & 0xffffff;
    light = new RadialGradient(0,0,d(104),new int[]{rgb,a.pri,rgb},
        new float[]{0,.38f,1},Shader.TileMode.CLAMP);
  }

  void add(String[] line, int r) {
    for (int c = 0; c < line.length; c++) keys.add(new Key(line[c], r, c, line.length));
  }

  void select(int idx) {
    if (hot == idx) return;
    hot = idx;
    if (idx >= 0) a.haptic(this);
    if (anim != null) anim.cancel();
    System.arraycopy(now,0,from,0,now.length);
    Arrays.fill(to,0f);
    if (idx >= 0) to[idx] = 1;
    anim = ValueAnimator.ofFloat(0, 1);
    anim.setDuration(idx<0 ? 285 : 115);
    anim.setInterpolator(idx<0 ? new OvershootInterpolator(1.3f) : new DecelerateInterpolator());
    anim.addUpdateListener(
        v -> {
          float t = (float) v.getAnimatedValue();
          for (int i = 0; i < now.length; i++) now[i] = from[i] + (to[i] - from[i]) * t;
          invalidate();
        });
    anim.start();
  }

  float d(float v) {
    return a.dp(v);
  }

  void expand(boolean v) {
    if (!sci) return;
    if (reveal != null) reveal.cancel();
    reveal = ValueAnimator.ofFloat(scienceFactor, v ? 1f : 0f);
    // Smoother spring-like reveal for the scientific rows
    reveal.setDuration(360);
    reveal.setInterpolator(v ? new OvershootInterpolator(0.55f) : new PathInterpolator(0.2f, 0, 0, 1));
    reveal.addUpdateListener(
        x -> {
          scienceFactor = (float) x.getAnimatedValue();
          invalidate();
        });
    reveal.start();
  }

  /** Staggered per-row reveal progress (top scientific rows enter first). */
  private float rowReveal(int r) {
    if (!sci || r >= 4) return 1f;
    float sf = Math.max(0f, Math.min(1f, scienceFactor));
    float start = r * 0.08f;
    float span = 0.72f;
    float t = (sf - start) / span;
    return Math.max(0f, Math.min(1f, t));
  }

  void layoutKeys() {
    float squish = a.squishAmount / 100f;
    float clampedSf = Math.max(0f, scienceFactor);
    float gap = d(a.keyGap);
    float sp = sci ? d(a.keyGap * 2) * clampedSf : 0;
    float sh = sci ? Math.min(d(38), Math.max(0, (getHeight() - d(5 * 36 + 32)) / 4f)) * clampedSf : 0;
    float basic =
        Math.max(0, (getHeight() - sp - gap * (4 + (sci ? 4 * clampedSf : 0)) - sh * (sci ? 4 : 0)) / 5);

    float sum = 0, scienceSum = 0;
    for (int r = 0; r < rows; r++) {
      rw[r] = 1;
      for (int i = 0; i < keys.size(); i++) {
        int dist = Math.abs(r - keys.get(i).r);
        if (dist == 0) rw[r] += 0.23f * squish * now[i];
        else if (dist == 1) rw[r] -= 0.15f * squish * now[i];
      }
      if (!sci || r >= 4) sum += rw[r];
      else scienceSum += rw[r];
    }
    float y = 0;
    for (int r = 0; r < rows; r++) {
      float h =
          (sci && r < 4)
              ? sh * 4 * rw[r] / Math.max(1, scienceSum)
              : basic * 5 * rw[r] / Math.max(1, sum);
      if (r == 4 && sci) y += sp;
      float total = 0;
      for (int i = 0; i < keys.size(); i++) if (keys.get(i).r == r) total += weight(i, squish);
      float x = 0;
      for (int i = 0; i < keys.size(); i++) {
        Key k = keys.get(i);
        if (k.r != r) continue;
        float w = (getWidth() - gap * (k.n - 1)) * weight(i, squish) / total;
        k.b.set(x, y, x + w, y + h);
        x += w + gap;
      }
      y += h + gap * (sci && r < 4 ? clampedSf : 1);
    }
  }

  float weight(int i, float squish) {
    Key k = keys.get(i);
    float v = 1 + 0.46f * squish * now[i];
    if (i > 0 && keys.get(i - 1).r == k.r) v -= 0.22f * squish * now[i - 1];
    if (i + 1 < now.length && keys.get(i + 1).r == k.r) v -= 0.22f * squish * now[i + 1];
    return Math.max(0.45f, v);
  }

  @Override
  protected void onDraw(Canvas c) {
    super.onDraw(c);
    layoutKeys();
    float glowScale = a.glowIntensity / 100f;
    float morphScale = a.cornerMorph / 100f;

    for (int i = 0; i < keys.size(); i++) {
      Key k = keys.get(i);
      RectF b = k.b;
      if (b.height() < d(3)) continue;

      float rr = rowReveal(k.r);
      int alpha = sci && k.r < 4 ? Math.round(255 * rr) : 255;
      if (alpha <= 4) continue;

      boolean first = k.r == 0 || (sci && k.r == 4);
      boolean last = k.r == rows - 1 || (sci && k.r == 3);
      float r = d(a.keyInner), o = d(a.keyOuter);
      float m = Math.max(0, Math.min(1, now[i]));
      float pill = Math.min(b.width(), b.height()) / 2f;

      boolean isToggleActive = (k.s.equals("Inv") && a.inv) || (k.s.equals("Deg") && a.deg);
      boolean operator = "⌫%÷×−+±".contains(k.s);

      rad[0]=rad[1]=first && k.c==0 ? o:r;
      rad[2]=rad[3]=first && k.c==k.n-1 ? o:r;
      rad[4]=rad[5]=last && k.c==k.n-1 ? o:r;
      rad[6]=rad[7]=last && k.c==0 ? o:r;
      for (int j = 0; j < 8; j++) {
        if (a.keyShape == 1) rad[j] = d(18);
        else if (a.keyShape == 2) rad[j] = pill;
        // Crisp pill-to-circle toggle feedback for active Inv/Deg & tunable corner morph on press
        if (isToggleActive) rad[j] = pill;
        else rad[j] = Math.min(pill, rad[j] + (pill - rad[j]) * m * morphScale);
      }

      path.rewind();
      path.addRoundRect(b, rad, Path.Direction.CW);

      int col;
      if (k.s.equals("=")) col = a.pri;
      else if (k.s.equals("AC")) col = a.acc;
      else if (isToggleActive) col = a.mix(a.acc, a.pri, 0.38f);
      else if (operator) col = a.operatorColor != 0 ? a.operatorColor : a.hi;
      else col = a.card;

      // Adaptive highlight tint when an operator key is pressed
      if (operator && m > 0.01f) {
        col = a.mix(col, a.pri, 0.22f * m);
      }

      p.setStyle(Paint.Style.FILL);
      p.setColor(col);
      p.setAlpha(alpha);
      c.drawPath(path, p);

      if (glow > 0 && glowScale > 0.01f) {
        int ga = Math.round(glow * 48f * glowScale * (alpha / 255f));
        if (ga > 0) {
          lightMatrix.setTranslate(fx,fy);
          light.setLocalMatrix(lightMatrix);
          p.setShader(light);
          p.setStyle(Paint.Style.STROKE);
          p.setStrokeWidth(d(5));
          p.setAlpha(Math.min(255,ga));
          c.drawPath(path, p);
          p.setShader(null);
          p.setStyle(Paint.Style.FILL);
        }
      }

      int fgColor;
      if (k.s.equals("=")) fgColor = a.onPri;
      else if (isToggleActive) fgColor = a.luminance(col) > 0.35 ? Color.BLACK : Color.WHITE;
      else if (operator && a.operatorColor != 0) fgColor = a.luminance(col) > 0.35 ? Color.BLACK : Color.WHITE;
      else fgColor = a.tx;

      p.setColor(fgColor);
      p.setAlpha(alpha);
      if (k.s.equals("⌫")) {
        float u = Math.min(d(17), Math.min(b.width(), b.height()) * 0.35f);
        backspace.setTint(fgColor);
        backspace.setAlpha(alpha);
        backspace.setBounds(
            Math.round(b.centerX() - u),
            Math.round(b.centerY() - u),
            Math.round(b.centerX() + u),
            Math.round(b.centerY() + u));
        backspace.draw(c);
      } else {
        String s = k.s;
        if (s.equals("Deg") && !a.deg) s = "Rad";
        if (a.inv) {
          switch (s) {
            case "sin":
              s = "sin⁻¹";
              break;
            case "cos":
              s = "cos⁻¹";
              break;
            case "tan":
              s = "tan⁻¹";
              break;
            case "ln":
              s = "eˣ";
              break;
            case "log":
              s = "10ˣ";
              break;
          }
        }
        DeviceFont.paint(a, p, isToggleActive);
        p.setTextSize(Math.min(a.sp(sci && k.r < 4 ? 17 : 26), b.height() * 0.55f));
        float tw = p.measureText(s);
        float maxWidth = Math.max(1, b.width() - d(12));
        if (tw > maxWidth) p.setTextSize(p.getTextSize() * maxWidth / tw);
        p.setTextAlign(Paint.Align.CENTER);
        c.drawText(s, b.centerX(), b.centerY() - (p.ascent() + p.descent()) / 2f, p);
      }
    }
    p.setAlpha(255);
  }

  int hit(float x, float y) {
    for (int i = 0; i < keys.size(); i++) {
      if (keys.get(i).b.height() > d(6) && keys.get(i).b.contains(x, y)) return i;
    }
    return -1;
  }

  @Override
  public boolean onTouchEvent(android.view.MotionEvent e) {
    if (preview) return false;
    fx = e.getX();
    fy = e.getY();
    switch (e.getActionMasked()) {
      case MotionEvent.ACTION_DOWN:
        getParent().requestDisallowInterceptTouchEvent(true);
        if (glowAnim != null) glowAnim.cancel();
        glow = 1;
        select(hit(fx, fy));
        break;
      case MotionEvent.ACTION_MOVE:
        select(hit(fx, fy));
        break;
      case MotionEvent.ACTION_UP:
        int i = hit(fx, fy);
        select(-1);
        fade();
        if (i >= 0) a.press(keys.get(i).s);
        performClick();
        break;
      case MotionEvent.ACTION_CANCEL:
        select(-1);
        fade();
        break;
    }
    invalidate();
    return true;
  }

  void fade() {
    if (glowAnim != null) glowAnim.cancel();
    glowAnim = ValueAnimator.ofFloat(glow, 0);
    glowAnim.setDuration(210);
    glowAnim.addUpdateListener(
        q -> {
          glow = (float) q.getAnimatedValue();
          invalidate();
        });
    glowAnim.start();
  }

  @Override
  public boolean performClick() {
    super.performClick();
    return true;
  }
}

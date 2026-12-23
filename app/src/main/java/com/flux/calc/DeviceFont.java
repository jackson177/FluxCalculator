package com.flux.calc;

import android.content.Context;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.util.TypedValue;
import android.widget.TextView;
import java.io.*;

/**
 * Resolves the device's real system UI font (matching what TextView renders on ROMs with
 * custom or variable system fonts) so Canvas-drawn views (NavView, SegmentView, KeypadView)
 * use the exact same font family as headers and displays.
 */
final class DeviceFont {
  static final int REQUEST = 26;
  private static Typeface imported;
  private static Typeface sysRegular;
  private static Typeface sysBold;
  private static boolean loaded;

  private static File file(Context c) {
    return new File(c.getFilesDir(), "user-font.ttf");
  }

  static boolean custom(Context c) {
    return file(c).isFile();
  }

  private static synchronized void ensureLoaded(Context c) {
    if (loaded) return;
    File f = file(c);
    if (f.isFile()) {
      try {
        imported = Typeface.createFromFile(f);
      } catch (RuntimeException e) {
        imported = null;
      }
    }
    try {
      // Sample the actual Typeface assigned by the Android theme to a standard TextView.
      TextView probe = new TextView(c);
      Typeface tvFace = probe.getTypeface();
      if (tvFace != null) {
        sysRegular = tvFace;
      } else {
        sysRegular = Typeface.create("sans-serif", Typeface.NORMAL);
      }
      if (Build.VERSION.SDK_INT >= 28) {
        sysBold = Typeface.create(sysRegular, 700, false);
      } else {
        sysBold = Typeface.create(sysRegular, Typeface.BOLD);
      }
    } catch (Throwable ignored) {
      sysRegular = Typeface.DEFAULT;
      sysBold = Typeface.DEFAULT_BOLD;
    }
    loaded = true;
  }

  static synchronized Typeface face(Context c) {
    ensureLoaded(c);
    return imported != null ? imported : (sysRegular != null ? sysRegular : Typeface.DEFAULT);
  }

  static synchronized Typeface boldFace(Context c) {
    ensureLoaded(c);
    if (imported != null) return imported;
    return sysBold != null ? sysBold : Typeface.DEFAULT_BOLD;
  }

  static void apply(TextView text, boolean emphasized) {
    Context c = text.getContext();
    ensureLoaded(c);
    if (imported != null) {
      text.setTypeface(imported);
      text.getPaint().setFakeBoldText(emphasized);
    } else {
      text.setTypeface(emphasized ? boldFace(c) : face(c));
      text.getPaint().setFakeBoldText(false);
    }
  }

  static void paint(Context c, Paint p, boolean emphasized) {
    ensureLoaded(c);
    if (imported != null) {
      p.setTypeface(imported);
      p.setFakeBoldText(emphasized);
    } else {
      p.setTypeface(emphasized ? boldFace(c) : face(c));
      p.setFakeBoldText(false);
    }
  }

  static float sp(Context c, float size) {
    return TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_SP, size, c.getResources().getDisplayMetrics());
  }

  static synchronized void reset(Context c) {
    file(c).delete();
    imported = null;
    loaded = false;
  }

  static synchronized void install(Context c, Uri uri) throws IOException {
    File staging = new File(c.getFilesDir(), "user-font.tmp");
    try {
      try (InputStream in = c.getContentResolver().openInputStream(uri);
          OutputStream out = new FileOutputStream(staging)) {
        if (in == null) throw new IOException("Unable to open font");
        byte[] buf = new byte[16384];
        int n, total = 0;
        while ((n = in.read(buf)) != -1) {
          total += n;
          if (total > 24 * 1024 * 1024) throw new IOException("Font must be smaller than 24 MB");
          out.write(buf, 0, n);
        }
      }
      try (DataInputStream in = new DataInputStream(new FileInputStream(staging))) {
        int magic = in.readInt();
        if (magic != 0x00010000 && magic != 0x4f54544f && magic != 0x74746366 && magic != 0x74727565) {
          throw new IOException("Choose a TTF, OTF or TTC font.");
        }
      }
      try {
        Typeface.createFromFile(staging);
      } catch (RuntimeException e) {
        throw new IOException("Android could not load this font", e);
      }
      if (!staging.renameTo(file(c))) throw new IOException("Could not save font");
      imported = null;
      loaded = false;
    } finally {
      staging.delete();
    }
  }
}

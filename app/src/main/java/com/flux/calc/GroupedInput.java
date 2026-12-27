package com.flux.calc;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.text.Editable;
import android.text.NoCopySpan;
import android.text.Spanned;
import android.text.TextWatcher;
import android.text.style.ReplacementSpan;
import android.widget.EditText;

/** Attach the comma to a digit so a caret never lands inside a separator. */
final class GroupedInput extends ReplacementSpan implements NoCopySpan {
    private final String label;
    private GroupedInput(char digit) { label = digit + ","; }

    @Override public int getSize(Paint p, CharSequence s, int start, int end, Paint.FontMetricsInt fm) {
        if (fm != null) p.getFontMetricsInt(fm);
        return (int)Math.ceil(p.measureText(label));
    }

    @Override public void draw(Canvas canvas, CharSequence s, int start, int end,
                               float x, int top, int y, int bottom, Paint paint) {
        canvas.drawText(label, x, y, paint);
    }

    static void attach(EditText field) {
        field.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s,int start,int count,int after) {}
            public void onTextChanged(CharSequence s,int start,int before,int count) {}
            public void afterTextChanged(Editable s) { refresh(s); }
        });
        refresh(field.getText());
    }

    private static void refresh(Editable s) {
        for (GroupedInput span : s.getSpans(0, s.length(), GroupedInput.class)) s.removeSpan(span);
        boolean[] marks = NumberGroups.positions(s);
        for (int i = 0; i < marks.length; i++)
            if (marks[i]) s.setSpan(new GroupedInput(s.charAt(i)), i, i+1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
    }
}

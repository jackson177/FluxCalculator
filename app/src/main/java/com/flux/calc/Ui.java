package com.flux.calc;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Rect;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.view.*;
import android.widget.*;
/** Shared shape and icon geometry independent of the device's font. */
final class Ui {
 static int dp(Context c,float v){return Math.round(v*c.getResources().getDisplayMetrics().density);}
 static GradientDrawable pill(int color){return new GradientDrawable(){ {setColor(color);} @Override protected void onBoundsChange(Rect b){setCornerRadius(Math.max(0,Math.min(b.width(),b.height())/2f));super.onBoundsChange(b);}};}
 static RippleDrawable pillRipple(int color,int foreground){return new RippleDrawable(ColorStateList.valueOf((foreground&0xffffff)|0x20000000),pill(color),pill(Color.WHITE));}
 static ImageView icon(Context c,int res,int color){ImageView i=new ImageView(c);i.setImageResource(res);i.setColorFilter(color);i.setScaleType(ImageView.ScaleType.FIT_CENTER);i.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);return i;}
 static ImageView iconButton(Context c,int res,int bg,int fg,int padding,String desc,Runnable action){ImageView i=icon(c,res,fg);i.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_YES);int p=dp(c,padding);i.setPadding(p,p,p,p);i.setBackground(pillRipple(bg,fg));i.setContentDescription(desc);i.setFocusable(true);i.setOnClickListener(v->action.run());return i;}
 static void trailing(MainActivity a,LinearLayout row,int res,int color){ImageView i=icon(a,res,color);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(a.d(24),a.d(24));p.leftMargin=a.d(10);row.addView(i,p);}
 static final class Chip extends LinearLayout {
  final MainActivity a; final ImageView icon; final TextView label; boolean active;
  Chip(MainActivity a,int res,String text,int color,int fg,Runnable action){super(a);this.a=a;setOrientation(HORIZONTAL);setGravity(Gravity.CENTER);setPadding(a.d(10),0,a.d(10),0);setFocusable(true);setContentDescription(text);
   icon=Ui.icon(a,res,fg);addView(icon,new LayoutParams(a.d(20),a.d(20)));label=a.text(text,13,fg,true);label.setSingleLine(true);label.setEllipsize(android.text.TextUtils.TruncateAt.END);label.setGravity(Gravity.CENTER_VERTICAL);label.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);LayoutParams lp=new LayoutParams(-2,-1);lp.leftMargin=a.d(6);addView(label,lp);style(color,fg);setOnClickListener(v->action.run());}
  void style(int color,int fg){setBackground(pillRipple(color,fg));label.setTextColor(fg);icon.setColorFilter(fg);}
  void checked(boolean on){active=on;setSelected(on);style(on?a.pri:a.hi,on?a.onPri:a.tx);}
  @Override public CharSequence getAccessibilityClassName(){return "android.widget.Button";}
 }
}

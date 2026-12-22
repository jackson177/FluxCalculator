package com.flux.calc;
import android.view.*;import android.graphics.*;import android.animation.*;
/** Small expressive switch with morphing thumb and animated color. */
final class ExpressiveSwitch extends View {
 final MainActivity a;boolean checked;float progress;ValueAnimator animator;final Paint p=new Paint(3);Runnable changed;
 ExpressiveSwitch(MainActivity a,boolean value,Runnable callback){super(a);this.a=a;checked=value;progress=value?1:0;changed=callback;setClickable(true);setFocusable(true);setOnClickListener(v->toggle());setSelected(value);}
 void toggle(){checked=!checked;setSelected(checked);if(animator!=null)animator.cancel();animator=ValueAnimator.ofFloat(progress,checked?1:0);animator.setDuration(220);animator.setInterpolator(new android.view.animation.PathInterpolator(.2f,0,0,1));animator.addUpdateListener(v->{progress=(float)v.getAnimatedValue();invalidate();});animator.start();a.haptic(this);changed.run();}
 @Override protected void onDraw(Canvas c){float h=a.dp(32),w=a.dp(52),x=(getWidth()-w)/2,y=(getHeight()-h)/2;float t=progress;p.setColor(a.mix(a.hi,a.pri,t));c.drawRoundRect(x,y,x+w,y+h,h/2,h/2,p);float r=a.dp(8+4*t),cx=x+a.dp(16)+a.dp(20)*t,cy=y+h/2;p.setColor(a.mix(a.mut,a.onPri,t));c.drawCircle(cx,cy,r,p);if(t>.8f){p.setColor(a.pri);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(a.dp(2));p.setStrokeCap(Paint.Cap.ROUND);c.drawLine(cx-a.dp(4),cy,cx-a.dp(1),cy+a.dp(3),p);c.drawLine(cx-a.dp(1),cy+a.dp(3),cx+a.dp(5),cy-a.dp(3),p);p.setStyle(Paint.Style.FILL);}}
 @Override public CharSequence getAccessibilityClassName(){return "android.widget.Switch";}
 @Override public void onInitializeAccessibilityNodeInfo(android.view.accessibility.AccessibilityNodeInfo info){super.onInitializeAccessibilityNodeInfo(info);info.setCheckable(true);info.setChecked(checked);}
}

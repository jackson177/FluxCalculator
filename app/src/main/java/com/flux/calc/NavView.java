package com.flux.calc;
import android.graphics.*;import android.graphics.drawable.Drawable;import android.view.*;import android.widget.LinearLayout;import android.animation.*;import android.view.animation.*;
/** Each destination is a real accessible touch target. The icon and indicator share one progress. */
public class NavView extends LinearLayout {
 final MainActivity a;float position; final Paint pill=new Paint(Paint.ANTI_ALIAS_FLAG);final Tab[] buttons=new Tab[4];ValueAnimator animation;
 final String[] labels={"Calculator","History","Ask math","Menu"};
 NavView(MainActivity a){super(a);this.a=a;setOrientation(HORIZONTAL);setGravity(Gravity.TOP);setBackgroundColor(a.card);position=a.tab;pill.setColor(a.hi);
  int[] outline={R.drawable.nav_calc_outline,R.drawable.nav_history_outline,R.drawable.nav_ask_outline,R.drawable.nav_menu_outline};
  int[] filled={R.drawable.nav_calc_filled,R.drawable.nav_history_filled,R.drawable.nav_ask_filled,R.drawable.nav_menu_filled};
  for(int i=0;i<4;i++){buttons[i]=new Tab(i,outline[i],filled[i]);addView(buttons[i],new LinearLayout.LayoutParams(0,d(66),1));buttons[i].setSelected(i==a.tab);}
 }
 int d(float n){return Math.round(a.dp(n));}
 void choose(int selected){
  if(animation!=null)animation.cancel();
  for(int i=0;i<4;i++) buttons[i].setSelected(i==selected);
  animation=ValueAnimator.ofFloat(position,selected);
  animation.setDuration(225+Math.round(Math.abs(position-selected)*35));
  animation.setInterpolator(new OvershootInterpolator(.72f));
  animation.addUpdateListener(v->{
   position=(float)v.getAnimatedValue();
   invalidate();
   for(Tab button:buttons)button.invalidate();
  });
  animation.start();
 }
 @Override protected void dispatchDraw(Canvas c){
  // Interpolate actual child centers so RTL and inset navigation work too.
  float x=buttons[0].getX()+buttons[0].getWidth()*.5f+
    position*(buttons[3].getX()-buttons[0].getX())/3f;
  float w=Math.min(d(30),buttons[0].getWidth()*.44f);
  c.drawRoundRect(x-w,d(8),x+w,d(40),d(16),d(16),pill);
  super.dispatchDraw(c);
 }
 @Override protected void onDetachedFromWindow(){
  if(animation!=null)animation.cancel();
  super.onDetachedFromWindow();
 }
 class Tab extends View{
  final int index;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);final Drawable outline,filled;
  Tab(int index,int o,int z){super(a);this.index=index;outline=a.getDrawable(o).mutate();filled=a.getDrawable(z).mutate();outline.setTint(a.mut);filled.setTint(a.tx);setContentDescription(labels[index]);setFocusable(true);setClickable(true);setOnClickListener(v->{if(a.tab!=index){a.haptic(this);a.setTab(index);}});}
  @Override protected void onDraw(Canvas c){
   float x=getWidth()/2f,y=d(24),half=d(12);
   float distance=Math.abs(position-index)*getWidth();
   float t=Math.max(0,1-distance/Math.max(1,d(28)));
   Drawable glyph=index==a.tab && distance<=Math.min(d(16),getWidth()*.22f)?filled:outline;
   glyph.setBounds(Math.round(x-half),Math.round(y-half),Math.round(x+half),Math.round(y+half));
   glyph.draw(c);
   p.setColor(blend(a.mut,a.tx,t));p.setTextAlign(Paint.Align.CENTER);DeviceFont.paint(a,p,true);p.setTextSize(Math.min(a.sp(13),a.dp(16)));float labelWidth=p.measureText(labels[index]);if(labelWidth>getWidth()-d(8))p.setTextSize(p.getTextSize()*(getWidth()-d(8))/labelWidth);c.drawText(labels[index],x,d(50)-(p.ascent()+p.descent())/2,p);
  }
  int blend(int a,int b,float t){return Color.rgb(Math.round(Color.red(a)+(Color.red(b)-Color.red(a))*t),Math.round(Color.green(a)+(Color.green(b)-Color.green(a))*t),Math.round(Color.blue(a)+(Color.blue(b)-Color.blue(a))*t));}
  @Override public CharSequence getAccessibilityClassName(){return "android.widget.Button";}
 }
}

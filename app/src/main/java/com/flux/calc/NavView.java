package com.flux.calc;
import android.graphics.*;import android.graphics.drawable.Drawable;import android.view.*;import android.widget.LinearLayout;import android.animation.*;import android.view.animation.*;
/** Each destination is a real accessible touch target. The icon and indicator share one progress. */
public class NavView extends LinearLayout {
 final MainActivity a;final float[] progress=new float[4];final Tab[] buttons=new Tab[4];ValueAnimator animation;
 final String[] labels={"Calculator","History","Ask math","Menu"};
 NavView(MainActivity a){super(a);this.a=a;setOrientation(HORIZONTAL);setGravity(Gravity.TOP);setBackgroundColor(a.card);progress[a.tab]=1;
  int[] outline={R.drawable.nav_calc_outline,R.drawable.nav_history_outline,R.drawable.nav_ask_outline,R.drawable.nav_menu_outline};
  int[] filled={R.drawable.nav_calc_filled,R.drawable.nav_history_filled,R.drawable.nav_ask_filled,R.drawable.nav_menu_filled};
  for(int i=0;i<4;i++){buttons[i]=new Tab(i,outline[i],filled[i]);addView(buttons[i],new LinearLayout.LayoutParams(0,d(66),1));buttons[i].setSelected(i==a.tab);}
 }
 int d(float n){return Math.round(a.dp(n));}
 void choose(int selected){
  if(animation!=null)animation.cancel();
  final float[] start=progress.clone();float dist=0;
  for(int i=0;i<4;i++){buttons[i].setSelected(i==selected);dist=Math.max(dist,Math.abs((i==selected?1:0)-start[i]));}
  animation=ValueAnimator.ofFloat(0,1);animation.setDuration(Math.max(130,Math.round(300*dist)));animation.setInterpolator(new PathInterpolator(.2f,0f,0f,1f));
  animation.addUpdateListener(v->{float t=(float)v.getAnimatedValue();for(int i=0;i<4;i++){progress[i]=start[i]+((i==selected?1:0)-start[i])*t;buttons[i].invalidate();}});
  animation.start();
 }
 class Tab extends View{
  final int index;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);final Drawable outline,filled;
  Tab(int index,int o,int z){super(a);this.index=index;outline=a.getDrawable(o).mutate();filled=a.getDrawable(z).mutate();outline.setTint(a.mut);filled.setTint(a.tx);setContentDescription(labels[index]);setFocusable(true);setClickable(true);setOnClickListener(v->{if(a.tab!=index){a.haptic(this);a.setTab(index);}});}
  @Override protected void onDraw(Canvas c){
   float x=getWidth()/2f,y=d(24),t=progress[index],half=d(12),reveal=half*t;
   // Expand symmetrically around the fixed icon center. Fade in the first few frames
   // to avoid the thin, flashing vertical strip seen with a zero-width pill.
   if(t>.001f){float pillHalf=Math.min(d(30),Math.max(0,getWidth()/2f-d(4)))*t;float radius=Math.min(d(16),pillHalf);RectF pill=new RectF(x-pillHalf,y-d(16),x+pillHalf,y+d(16));p.setColor(a.hi);p.setAlpha(Math.min(255,Math.round(t*900)));c.drawRoundRect(pill,radius,radius,p);p.setAlpha(255);}
   int l=Math.round(x-half),top=Math.round(y-half),r=Math.round(x+half),b=Math.round(y+half);
   outline.setBounds(l,top,r,b);filled.setBounds(l,top,r,b);
   // Preserve the full outer glyph until each half is progressively replaced.
   if(t<1){c.save();c.clipRect(l,top,x-reveal,b);outline.draw(c);c.restore();c.save();c.clipRect(x+reveal,top,r,b);outline.draw(c);c.restore();}
   if(t>0){c.save();c.clipRect(x-reveal,top,x+reveal,b);filled.draw(c);c.restore();}
   p.setColor(blend(a.mut,a.tx,t));p.setTextAlign(Paint.Align.CENTER);DeviceFont.paint(a,p,t>.5f);p.setTextSize(Math.min(a.sp(13),a.dp(16)));float labelWidth=p.measureText(labels[index]);if(labelWidth>getWidth()-d(8))p.setTextSize(p.getTextSize()*(getWidth()-d(8))/labelWidth);c.drawText(labels[index],x,d(50)-(p.ascent()+p.descent())/2,p);
  }
  int blend(int a,int b,float t){return Color.rgb(Math.round(Color.red(a)+(Color.red(b)-Color.red(a))*t),Math.round(Color.green(a)+(Color.green(b)-Color.green(a))*t),Math.round(Color.blue(a)+(Color.blue(b)-Color.blue(a))*t));}
  @Override public CharSequence getAccessibilityClassName(){return "android.widget.Button";}
 }
}

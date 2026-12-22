package com.flux.calc;
import android.widget.*;import android.view.*;import android.graphics.*;import android.animation.*;import android.view.animation.*;
/** Expressive connected segment group: spring width redistribution and shape morph.
 * Labels stay stationary within their own buttons and are never clipped by a moving mask. */
final class SegmentView extends LinearLayout {
 final MainActivity a;final float[] progress=new float[4];final Item[] items=new Item[4];ValueAnimator anim;int selected;
 SegmentView(MainActivity a,int current){super(a);this.a=a;selected=current;setOrientation(HORIZONTAL);setPadding(a.d(5),a.d(5),a.d(5),a.d(5));setBackground(a.round(a.card,25));String[] labels={"Basic","Scientific","Convert","Graph"};progress[current]=1;for(int i=0;i<4;i++){items[i]=new Item(i,labels[i]);LayoutParams p=new LayoutParams(0,a.d(42),i==current?1.16f:1f);p.setMargins(a.d(2),0,a.d(2),0);addView(items[i],p);}}
 void choose(int target){
  if(selected==target)return;selected=target;if(anim!=null)anim.cancel();float[] initial=progress.clone();float remaining=0;for(int i=0;i<4;i++){remaining=Math.max(remaining,Math.abs((i==target?1:0)-initial[i]));items[i].setSelected(i==target);}
  anim=ValueAnimator.ofFloat(0,1);anim.setDuration(Math.max(180,Math.round(330*remaining)));anim.setInterpolator(new TimeInterpolator(){public float getInterpolation(float t){if(t>=1f)return 1f;double z=.79,w=9.4,wd=w*Math.sqrt(1-z*z);return (float)(1-Math.exp(-z*w*t)*(Math.cos(wd*t)+(z/Math.sqrt(1-z*z))*Math.sin(wd*t)));}});anim.addUpdateListener(v->{float t=(float)v.getAnimatedValue();for(int i=0;i<4;i++){progress[i]=initial[i]+((i==target?1:0)-initial[i])*t;Item item=items[i];LayoutParams lp=(LayoutParams)item.getLayoutParams();float weight=1+.16f*progress[i];if(Math.abs(lp.weight-weight)>.0001){lp.weight=weight;item.setLayoutParams(lp);}item.invalidate();}});anim.start();
 }
 final class Item extends View{
  final int index;final String label;final Paint p=new Paint(3);Item(int i,String s){super(a);index=i;label=s;setContentDescription(s);setSelected(i==selected);setFocusable(true);setClickable(true);setOnClickListener(v->{if(index!=selected){a.haptic(this);a.chooseMode(index);}});}
  protected void onDraw(Canvas c){float t=Math.max(0,Math.min(1,progress[index])),w=getWidth(),h=getHeight();p.setStyle(Paint.Style.FILL);p.setColor(a.mix(a.card,a.pri,t));float outer=Math.min(h/2,a.dp(15+8*t)),inner=Math.min(h/2,a.dp(8+15*t));float tl=index==0?outer:inner,tr=index==3?outer:inner;Path path=new Path();path.addRoundRect(new RectF(0,0,w,h),new float[]{tl,tl,tr,tr,tr,tr,tl,tl},Path.Direction.CW);c.drawPath(path,p);p.setColor(a.mix(a.tx,a.onPri,t));p.setTextAlign(Paint.Align.CENTER);DeviceFont.paint(a,p,false);p.setTextSize(Math.min(a.sp(14),h*.40f));if(p.measureText(label)>w-a.dp(6))p.setTextSize(p.getTextSize()*(w-a.dp(6))/p.measureText(label));c.drawText(label,w/2,h/2-(p.ascent()+p.descent())/2,p);}
  @Override public CharSequence getAccessibilityClassName(){return "android.widget.Button";}
 }
}

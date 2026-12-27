package com.flux.calc;

import android.view.*;
import android.widget.LinearLayout;

final class HistoryCard extends LinearLayout {
 final MainActivity a;
 final Runnable remove,reuse;
 float startX,startY;
 boolean swiping,removing;

 HistoryCard(MainActivity a,Runnable remove,Runnable reuse){
  super(a);
  this.a=a;
  this.remove=remove;
  this.reuse=reuse;
  setOrientation(VERTICAL);
  setOnClickListener(v->reuse.run());
 }

 @Override public boolean dispatchTouchEvent(MotionEvent e){
  if(removing)return true;
  if(e.getActionMasked()==MotionEvent.ACTION_DOWN){
   animate().cancel();
   startX=e.getRawX()-getTranslationX();
   startY=e.getRawY();
   swiping=false;
  }
  return super.dispatchTouchEvent(e);
 }

 private boolean horizontal(MotionEvent e){
  float dx=Math.abs(e.getRawX()-startX);
  return dx>a.dp(14)&&dx>Math.abs(e.getRawY()-startY);
 }

 @Override public boolean onInterceptTouchEvent(MotionEvent e){
  if(e.getActionMasked()==MotionEvent.ACTION_MOVE && horizontal(e)){
   swiping=true;
   getParent().requestDisallowInterceptTouchEvent(true);
  }
  return swiping;
 }

 @Override public boolean onTouchEvent(MotionEvent e){
  int action=e.getActionMasked();
  if(action==MotionEvent.ACTION_MOVE && !swiping && horizontal(e)){
   swiping=true;
   getParent().requestDisallowInterceptTouchEvent(true);
   MotionEvent cancel=MotionEvent.obtain(e);
   cancel.setAction(MotionEvent.ACTION_CANCEL);
   super.onTouchEvent(cancel);
   cancel.recycle();
  }
  if(!swiping){
   if(action==MotionEvent.ACTION_UP || action==MotionEvent.ACTION_CANCEL)restore();
   return super.onTouchEvent(e);
  }
  float dx=e.getRawX()-startX;
  if(action==MotionEvent.ACTION_MOVE){
   setTranslationX(dx);
   setAlpha(Math.max(.35f,1-Math.abs(dx)/Math.max(1,getWidth())));
  }else if(action==MotionEvent.ACTION_UP || action==MotionEvent.ACTION_CANCEL){
   swiping=false;
   if(action==MotionEvent.ACTION_UP && Math.abs(dx)>getWidth()*.30f){
    removing=true;
    animate().translationX(Math.copySign(getWidth(),dx)).alpha(0)
        .setInterpolator(new android.view.animation.AccelerateInterpolator())
        .setDuration(150).withEndAction(remove).start();
   }else restore();
  }
  return true;
 }

 void restore(){
  if(getTranslationX()==0 && getAlpha()==1)return;
  animate().translationX(0).alpha(1).setDuration(270)
      .setInterpolator(new android.view.animation.OvershootInterpolator(1.2f)).start();
 }
}

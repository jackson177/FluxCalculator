package com.flux.calc;
import android.view.*;import android.widget.*;
final class HistoryCard extends LinearLayout {
 final MainActivity a;final Runnable remove,reuse;float startX,startY,delta;boolean swiping;
 HistoryCard(MainActivity a,Runnable remove,Runnable reuse){super(a);this.a=a;this.remove=remove;this.reuse=reuse;setOrientation(VERTICAL);setClickable(true);}
 @Override public boolean onInterceptTouchEvent(MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN){startX=e.getRawX();startY=e.getRawY();swiping=false;return false;}if(e.getActionMasked()==MotionEvent.ACTION_MOVE){float dx=e.getRawX()-startX,dy=e.getRawY()-startY;if(Math.abs(dx)>a.dp(14)&&Math.abs(dx)>Math.abs(dy)){swiping=true;getParent().requestDisallowInterceptTouchEvent(true);return true;}}return false;}
 @Override public boolean onTouchEvent(MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_MOVE){delta=e.getRawX()-startX;if(Math.abs(delta)>a.dp(14)&&Math.abs(delta)>Math.abs(e.getRawY()-startY)){swiping=true;getParent().requestDisallowInterceptTouchEvent(true);}if(swiping){setTranslationX(delta);setAlpha(Math.max(.35f,1-Math.abs(delta)/Math.max(1,getWidth())));}return true;}if(e.getActionMasked()==MotionEvent.ACTION_UP){if(swiping&&Math.abs(delta)>getWidth()*.30f){animate().translationX(Math.copySign(getWidth(),delta)).alpha(0).setDuration(130).withEndAction(remove).start();}else if(!swiping){performClick();}else restore();swiping=false;return true;}if(e.getActionMasked()==MotionEvent.ACTION_CANCEL){restore();swiping=false;}return true;}
 void restore(){animate().translationX(0).alpha(1).setDuration(140).start();}
 @Override public boolean performClick(){super.performClick();reuse.run();return true;}
}

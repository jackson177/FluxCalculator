package com.flux.calc;
import android.view.*;import android.widget.*;
/** The result area accepts history and delete gestures; expression text keeps native selection. */
final class DisplayCard extends LinearLayout {
 final MainActivity a;float x,y;boolean gesture,editTouch,historyTouch;
 DisplayCard(MainActivity a){super(a);this.a=a;setOrientation(VERTICAL);}
 @Override public boolean onInterceptTouchEvent(MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_DOWN){x=e.getX();y=e.getY();gesture=false;int[] parent=new int[2],child=new int[2];getLocationOnScreen(parent);if(a.editor!=null){a.editor.getLocationOnScreen(child);editTouch=y>=child[1]-parent[1]&&y<=child[1]-parent[1]+a.editor.getHeight();}else editTouch=false;historyTouch=a.historyOpen&&a.inlineHistory!=null&&y<a.inlineHistory.getBottom();return false;}if(e.getActionMasked()==MotionEvent.ACTION_MOVE&&!editTouch&&!historyTouch){float dx=e.getX()-x,dy=e.getY()-y;if((dx<-a.dp(18)&&Math.abs(dx)>Math.abs(dy))||(Math.abs(dy)>a.dp(18)&&Math.abs(dy)>Math.abs(dx))){gesture=true;return true;}}return false;}
 @Override public boolean onTouchEvent(MotionEvent e){if(e.getActionMasked()==MotionEvent.ACTION_UP){float dx=e.getX()-x,dy=e.getY()-y;if(dy>a.dp(36)&&dy>Math.abs(dx))a.toggleInlineHistory(true);else if(dy<-a.dp(36)&&Math.abs(dy)>Math.abs(dx))a.toggleInlineHistory(false);else if(dx<-a.dp(36)&&Math.abs(dx)>Math.abs(dy))a.press("⌫");gesture=false;performClick();return true;}return true;}
 @Override public boolean performClick(){super.performClick();return true;}
}

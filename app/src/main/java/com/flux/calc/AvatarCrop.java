package com.flux.calc;
/** Normalized square cover crop. Preview and export use exactly the same geometry. */
final class AvatarCrop {
 final int width,height;
 float zoom=1,dx,dy;
 AvatarCrop(int width,int height){if(width<=0||height<=0)throw new IllegalArgumentException("Invalid photo");this.width=width;this.height=height;}
 float scale(){return zoom/Math.min(width,height);}
 float drawnWidth(){return width*scale();}
 float drawnHeight(){return height*scale();}
 void clamp(){zoom=Math.max(1,Math.min(2.8f,zoom));float x=Math.max(0,(drawnWidth()-1)/2),y=Math.max(0,(drawnHeight()-1)/2);dx=Math.max(-x,Math.min(x,dx));dy=Math.max(-y,Math.min(y,dy));}
 void setZoom(float z){float old=zoom;zoom=Math.max(1,Math.min(2.8f,z));dx*=zoom/old;dy*=zoom/old;clamp();}
 void setZoomAt(float z,float fx,float fy){float old=zoom;zoom=Math.max(1,Math.min(2.8f,z));float ratio=zoom/old;dx=fx+(dx-fx)*ratio;dy=fy+(dy-fy)*ratio;clamp();}
 void move(float x,float y){dx+=x;dy+=y;clamp();}
 void reset(){zoom=1;dx=dy=0;}
 float left(){return (1-drawnWidth())/2+dx;}
 float top(){return (1-drawnHeight())/2+dy;}
}

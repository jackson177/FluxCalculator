package com.flux.calc;
import java.util.Random;
public class AvatarCropAudit {
 static int count;
 static void check(AvatarCrop c){float x=c.left(),y=c.top();if(x>.0001||y>.0001||x+c.drawnWidth()<.9999||y+c.drawnHeight()<.9999)throw new AssertionError("Blank edge");count++;}
 public static void main(String[] args){
  Random r=new Random(42);int[][] dimensions={{1920,1080},{1080,1920},{100,100},{80,1600},{1600,80},{1,1}};
  for(int[] d:dimensions){AvatarCrop c=new AvatarCrop(d[0],d[1]);check(c);for(int i=0;i<100;i++){c.setZoomAt(.2f+r.nextFloat()*4,r.nextFloat()-.5f,r.nextFloat()-.5f);check(c);c.move((r.nextFloat()-.5f)*20,(r.nextFloat()-.5f)*20);check(c);}c.reset();check(c);}
  System.out.println(count+" avatar crop coverage checks passed");
 }
}

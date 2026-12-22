package com.flux.calc;
import java.util.*;
public final class GraphMath {
 public static double value(String s,double x){return MathEngine.eval(s.replaceFirst("^\\s*y\\s*=",""),false,x);}
 public static double difference(String a,String b,double x){return value(a,x)-value(b,x);}
 public static double root(String a,String b,double lo,double hi){double fl=difference(a,b,lo),fh=difference(a,b,hi);if(!Double.isFinite(fl)||!Double.isFinite(fh))return Double.NaN;if(Math.abs(fl)<1e-10)return lo;if(Math.abs(fh)<1e-10)return hi;if(Math.signum(fl)==Math.signum(fh))return Double.NaN;for(int i=0;i<42;i++){double m=(lo+hi)/2,f=difference(a,b,m);if(!Double.isFinite(f))return Double.NaN;if(Math.abs(f)<1e-9)return m;if(Math.signum(f)==Math.signum(fl)){lo=m;fl=f;}else hi=m;}double m=(lo+hi)/2;return Math.abs(difference(a,b,m))<1e-5?m:Double.NaN;}
 static double tangent(String a,String b,double lo,double hi){for(int k=0;k<36;k++){double x=lo+(hi-lo)/3,y=hi-(hi-lo)/3,fx=Math.abs(difference(a,b,x)),fy=Math.abs(difference(a,b,y));if(!Double.isFinite(fx)||!Double.isFinite(fy))return Double.NaN;if(fx<fy)hi=y;else lo=x;}double r=(lo+hi)/2;return Math.abs(difference(a,b,r))<1e-7?r:Double.NaN;}
 public static List<Double> intersections(String a,String b,double lo,double hi,int samples){
  List<Double> result=new ArrayList<>();double oldX=lo,olderX=lo,oldY=Double.NaN,olderY=Double.NaN,spacing=Math.abs(hi-lo)/1000;
  for(int i=0;i<=samples;i++){double x=lo+(hi-lo)*i/samples;try{double y=difference(a,b,x);if(Double.isFinite(y)&&Double.isFinite(oldY)&&Math.abs(oldY-y)>1e-12&&(Math.signum(y)!=Math.signum(oldY)||Math.abs(y)<1e-10)){double r=root(a,b,oldX,x);if(Double.isFinite(r))result.add(r);}
   else if(Double.isFinite(olderY)&&Double.isFinite(oldY)&&Double.isFinite(y)&&Math.abs(oldY)<Math.abs(olderY)&&Math.abs(oldY)<Math.abs(y)){double r=tangent(a,b,olderX,x);if(Double.isFinite(r))result.add(r);}
   olderY=oldY;oldY=y;
  }catch(Throwable t){olderY=oldY=Double.NaN;}olderX=oldX;oldX=x;if(result.size()>=32)break;}
  Collections.sort(result);List<Double> clean=new ArrayList<>();for(double r:result)if(clean.isEmpty()||r-clean.get(clean.size()-1)>spacing)clean.add(r);return clean;
 }
}

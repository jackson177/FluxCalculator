import com.flux.calc.*;import java.math.*;import java.util.*;
public class AdvancedAudit {
 static int n;static void text(String s,String e){if(!s.equals(e))throw new AssertionError(s+" != "+e);n++;}
 static void frac(String x,String y){text(AdvancedMath.fraction(x).toString(),y);}
 static void approx(double x,double y,double tolerance){if(!Double.isFinite(x)||Math.abs(x-y)>tolerance)throw new AssertionError(x+" != "+y);n++;}
 static BigDecimal b(String v){return new BigDecimal(v);}
 static void d(String s,String expected){text(MathEngine.fmt(AdvancedMath.determinant(AdvancedMath.matrix(s))),expected);}
 public static void main(String[] args){
  frac("1/3+2/5","11/15");frac("1/2+1/2","1");frac("3/4-1/8","5/8");frac("(-4/9)×(3/8)","-1/6");frac("(1/3)÷(2/9)","3/2");frac("(2/3)^-2","9/4");frac("0.1+0.2","3/10");frac("(-2)^2","4");frac("-2^2","-4");
  text(AdvancedMath.quadratic(b("1"),b("-5"),b("6")),"x₁ = 3\nx₂ = 2");text(AdvancedMath.quadratic(b("1"),b("2"),b("1")),"x = -1");text(AdvancedMath.quadratic(b("1"),b("0"),b("1")),"x₁ = 0 + 1i\nx₂ = 0 − 1i");text(AdvancedMath.quadratic(b("0"),b("2"),b("-8")),"x = 4");
  d("1 2;3 4","-2");d("0 1;1 0","-1");d("2 0 0;0 3 0;0 0 4","24");d("1 2 3;4 5 6;7 8 9","0");d("1.5 0;0 2","3");
  text(AdvancedMath.matrixText(AdvancedMath.multiply(AdvancedMath.matrix("1 2;3 4"),AdvancedMath.matrix("5 6;7 8"))),"[ 19   22 ]\n[ 43   50 ]");
  text(AdvancedMath.matrixText(AdvancedMath.add(AdvancedMath.matrix("1 2;3 4"),AdvancedMath.matrix("5 6;7 8"),true)),"[ -4   -4 ]\n[ -4   -4 ]");
  BigDecimal[][] a=AdvancedMath.matrix("1 2;3 4");BigDecimal[][] p=AdvancedMath.multiply(a,AdvancedMath.inverse(a));for(int i=0;i<2;i++)for(int j=0;j<2;j++)approx(p[i][j].doubleValue(),i==j?1:0,1e-12);
  approx(AdvancedMath.derivative("x^2",3,false),6,1e-7);approx(AdvancedMath.derivative("sin(x)",0,false),1,1e-7);approx(AdvancedMath.derivative("sin(x)",0,true),Math.PI/180,1e-7);approx(AdvancedMath.derivative("x^3+2x",2,false),14,1e-7);
  approx(AdvancedMath.integral("x^2",0,1,false),1.0/3,1e-8);approx(AdvancedMath.integral("sin(x)",0,Math.PI,false),2,1e-7);approx(AdvancedMath.integral("x",2,0,false),-2,1e-8);approx(AdvancedMath.integral("1",0,4,false),4,1e-8);
  approx(GraphMath.root("x^2","4",0,3),2,1e-6);List<Double> roots=GraphMath.intersections("x^2","4",-3,3,101);if(roots.size()!=2)throw new AssertionError(roots.toString());approx(roots.get(0),-2,1e-6);approx(roots.get(1),2,1e-6);List<Double> tangents=GraphMath.intersections("(x-0.13)^2","0",-2,2,101);if(tangents.size()!=1)throw new AssertionError(tangents.toString());approx(tangents.get(0),.13,1e-5);
  try{AdvancedMath.inverse(AdvancedMath.matrix("1 2;2 4"));throw new AssertionError("singular inverse");}catch(IllegalArgumentException e){n++;}
  try{AdvancedMath.fraction("1/0");throw new AssertionError("division by zero");}catch(IllegalArgumentException e){n++;}
  try{AdvancedMath.integral("1/x",-1,1,false);throw new AssertionError("singularity accepted");}catch(IllegalArgumentException e){n++;}
  System.out.println(n+" advanced checks passed");
 }
}

package com.flux.calc;
import java.math.*;
import java.util.*;
/** Offline advanced mathematics. Exact rational arithmetic; numerical calculus;
 * real-valued linear algebra and quadratic roots. */
public final class AdvancedMath {
 static final MathContext MC=MathEngine.MC;
 static final BigDecimal Z=BigDecimal.ZERO,O=BigDecimal.ONE,T=BigDecimal.valueOf(2);
 public static final class Fraction {
  public final BigInteger numerator,denominator;
  Fraction(BigInteger n,BigInteger d){if(d.signum()==0)throw new IllegalArgumentException("Division by zero");if(d.signum()<0){n=n.negate();d=d.negate();}BigInteger g=n.gcd(d);numerator=n.divide(g);denominator=d.divide(g);if(numerator.bitLength()>16000||denominator.bitLength()>16000)throw new IllegalArgumentException("Fraction too large");}
  static Fraction from(String s){BigDecimal v=new BigDecimal(s);if(Math.abs((long)v.scale())>1000)throw new IllegalArgumentException("Exponent too large");return v.scale()>=0?new Fraction(v.unscaledValue(),BigInteger.TEN.pow(v.scale())):new Fraction(v.unscaledValue().multiply(BigInteger.TEN.pow(-v.scale())),BigInteger.ONE);}
  Fraction add(Fraction q){return new Fraction(numerator.multiply(q.denominator).add(q.numerator.multiply(denominator)),denominator.multiply(q.denominator));}
  Fraction neg(){return new Fraction(numerator.negate(),denominator);}
  Fraction mul(Fraction q){return new Fraction(numerator.multiply(q.numerator),denominator.multiply(q.denominator));}
  Fraction div(Fraction q){return new Fraction(numerator.multiply(q.denominator),denominator.multiply(q.numerator));}
  Fraction pow(Fraction q){if(!q.denominator.equals(BigInteger.ONE))throw new IllegalArgumentException("Fraction powers must be integers");int x=q.numerator.intValueExact();if(Math.abs((long)x)>500)throw new IllegalArgumentException("Power too large");return x>=0?new Fraction(numerator.pow(x),denominator.pow(x)):new Fraction(denominator.pow(-x),numerator.pow(-x));}
  public String toString(){return denominator.equals(BigInteger.ONE)?numerator.toString():numerator+"/"+denominator;}
  public BigDecimal decimal(){return new BigDecimal(numerator).divide(new BigDecimal(denominator),MC);}
 }
 static class RationalParser{
  final String s;int i,depth;
  RationalParser(String x){s=x.replace("×","*").replace("÷","/").replace("−","-").replaceAll("\\s+","");if(s.length()>1024)throw new IllegalArgumentException("Expression too long");}
  char peek(){return i<s.length()?s.charAt(i):0;}boolean eat(char c){if(i<s.length()&&peek()==c){i++;return true;}return false;}
  Fraction sum(){Fraction v=prod();while(true){if(eat('+'))v=v.add(prod());else if(eat('-'))v=v.add(prod().neg());else return v;}}
  Fraction prod(){Fraction v=unary();while(true){if(eat('*'))v=v.mul(unary());else if(eat('/'))v=v.div(unary());else if(peek()=='(')v=v.mul(unary());else return v;}}
  Fraction unary(){if(++depth>128)throw new IllegalArgumentException("Expression too deep");try{if(eat('+'))return unary();if(eat('-'))return unary().neg();Fraction a=atom();if(eat('^'))return a.pow(unary());return a;}finally{depth--;}}
  Fraction atom(){if(eat('(')){Fraction x=sum();if(!eat(')'))throw new IllegalArgumentException("Missing closing bracket");return x;}int a=i;while(Character.isDigit(peek())||peek()=='.')i++;if(a==i)throw new IllegalArgumentException("Enter a rational expression");return Fraction.from(s.substring(a,i));}
 }
 public static Fraction fraction(String s){RationalParser p=new RationalParser(s);Fraction f=p.sum();if(p.i!=p.s.length())throw new IllegalArgumentException("Invalid fraction expression");return f;}
 public static String quadratic(BigDecimal a,BigDecimal b,BigDecimal c){if(a.signum()==0){if(b.signum()==0)return c.signum()==0?"Infinitely many solutions":"No solution";return "x = "+MathEngine.fmt(c.negate().divide(b,MC));}BigDecimal disc=b.multiply(b,MC).subtract(BigDecimal.valueOf(4).multiply(a,MC).multiply(c,MC),MC),denom=T.multiply(a,MC);
  if(disc.signum()<0){BigDecimal re=b.negate().divide(denom,MC),im=MathEngine.sqrt(disc.negate()).divide(denom.abs(),MC);return "x₁ = "+MathEngine.fmt(re)+" + "+MathEngine.fmt(im)+"i\nx₂ = "+MathEngine.fmt(re)+" − "+MathEngine.fmt(im)+"i";}
  if(disc.signum()==0)return "x = "+MathEngine.fmt(b.negate().divide(denom,MC));
  // Stable quadratic formula to avoid cancellation.
  BigDecimal sqrt=MathEngine.sqrt(disc),q=b.add(b.signum()<0?sqrt.negate():sqrt,MC).divide(T,MC).negate();BigDecimal x1=q.divide(a,MC),x2=c.divide(q,MC);
  return "x₁ = "+MathEngine.fmt(x1)+"\nx₂ = "+MathEngine.fmt(x2);
 }
 static double f(String s,double x,boolean deg){try{double y=MathEngine.eval(s,deg,x);if(!Double.isFinite(y))throw new IllegalArgumentException("Function undefined in interval");return y;}catch(ArithmeticException e){throw new IllegalArgumentException("Function undefined in interval",e);}}
 public static double derivative(String s,double x,boolean deg){double h=Math.max(1,Math.abs(x))*1e-4;double a=(f(s,x-2*h,deg)-8*f(s,x-h,deg)+8*f(s,x+h,deg)-f(s,x+2*h,deg))/(12*h);double h2=h/2,b=(f(s,x-2*h2,deg)-8*f(s,x-h2,deg)+8*f(s,x+h2,deg)-f(s,x+2*h2,deg))/(12*h2);if(!Double.isFinite(b)||Math.abs(a-b)>1e-5*Math.max(1,Math.abs(b)))throw new IllegalArgumentException("Derivative did not converge");double left=(f(s,x,deg)-f(s,x-h2,deg))/h2,right=(f(s,x+h2,deg)-f(s,x,deg))/h2;if(Math.abs(left-right)>1e-2*Math.max(1,Math.abs(b)))throw new IllegalArgumentException("Derivative may be undefined at this point");return b;}
 public static double integral(String s,double a,double b,boolean deg){if(a==b)return 0;if(a>b)return -integral(s,b,a,deg);double fa=f(s,a,deg),fb=f(s,b,deg),m=(a+b)/2,fm=f(s,m,deg),whole=(b-a)*(fa+4*fm+fb)/6;int[] count={0};return simpson(s,a,b,fa,fm,fb,whole,1e-8*Math.max(1,Math.abs(whole)),18,deg,count);}
 static double simpson(String s,double a,double b,double fa,double fm,double fb,double whole,double eps,int depth,boolean deg,int[] count){if(++count[0]>20000)throw new IllegalArgumentException("Integral did not converge");double m=(a+b)/2,l=(a+m)/2,r=(m+b)/2,fl=f(s,l,deg),fr=f(s,r,deg),left=(m-a)*(fa+4*fl+fm)/6,right=(b-m)*(fm+4*fr+fb)/6,delta=left+right-whole;if(!Double.isFinite(delta))throw new IllegalArgumentException("Integral undefined");if(Math.abs(delta)<=15*eps)return left+right+delta/15;if(depth==0)throw new IllegalArgumentException("Integral did not converge");return simpson(s,a,m,fa,fl,fm,left,eps/2,depth-1,deg,count)+simpson(s,m,b,fm,fr,fb,right,eps/2,depth-1,deg,count);}
 public static BigDecimal[][] matrix(String s){String[] rows=s.trim().split("[;\\n]+");if(rows.length<1||rows.length>8)throw new IllegalArgumentException("Use matrices up to 8 × 8");BigDecimal[][] m=null;for(int i=0;i<rows.length;i++){String[] t=rows[i].trim().split("[,\\s]+");if(t.length<1||t.length>8)throw new IllegalArgumentException("Use matrices up to 8 × 8");if(m==null)m=new BigDecimal[rows.length][t.length];if(t.length!=m[0].length)throw new IllegalArgumentException("Rows must have equal length");for(int j=0;j<t.length;j++)m[i][j]=new BigDecimal(t[j]);}return m;}
 public static BigDecimal[][] add(BigDecimal[][] a,BigDecimal[][] b,boolean subtract){if(a.length!=b.length||a[0].length!=b[0].length)throw new IllegalArgumentException("Matrix dimensions must match");BigDecimal[][] out=new BigDecimal[a.length][a[0].length];for(int i=0;i<a.length;i++)for(int j=0;j<a[0].length;j++)out[i][j]=subtract?a[i][j].subtract(b[i][j],MC):a[i][j].add(b[i][j],MC);return out;}
 public static BigDecimal[][] multiply(BigDecimal[][] a,BigDecimal[][] b){if(a[0].length!=b.length)throw new IllegalArgumentException("Columns of A must equal rows of B");BigDecimal[][] o=new BigDecimal[a.length][b[0].length];for(int i=0;i<a.length;i++)for(int j=0;j<b[0].length;j++){BigDecimal sum=Z;for(int k=0;k<b.length;k++)sum=sum.add(a[i][k].multiply(b[k][j],MC),MC);o[i][j]=sum;}return o;}
 public static BigDecimal determinant(BigDecimal[][] a){if(a.length!=a[0].length)throw new IllegalArgumentException("Square matrix required");int n=a.length;BigDecimal[][] m=new BigDecimal[n][n];for(int i=0;i<n;i++)m[i]=a[i].clone();BigDecimal prev=O;int sign=1;for(int k=0;k<n-1;k++){int p=k;while(p<n&&m[p][k].signum()==0)p++;if(p==n)return Z;if(p!=k){BigDecimal[] t=m[p];m[p]=m[k];m[k]=t;sign=-sign;}BigDecimal pivot=m[k][k];for(int i=k+1;i<n;i++){for(int j=k+1;j<n;j++)m[i][j]=m[i][j].multiply(pivot).subtract(m[i][k].multiply(m[k][j])).divide(prev,MC);m[i][k]=Z;}prev=pivot;}return sign>0?m[n-1][n-1]:m[n-1][n-1].negate();}
 public static BigDecimal[][] inverse(BigDecimal[][] a){if(a.length!=a[0].length)throw new IllegalArgumentException("Square matrix required");int n=a.length;BigDecimal[][] m=new BigDecimal[n][2*n];for(int i=0;i<n;i++)for(int j=0;j<2*n;j++)m[i][j]=j<n?a[i][j]:j-n==i?O:Z;for(int k=0;k<n;k++){int p=k;for(int i=k+1;i<n;i++)if(m[i][k].abs().compareTo(m[p][k].abs())>0)p=i;if(m[p][k].signum()==0)throw new IllegalArgumentException("Singular matrix");BigDecimal[] t=m[p];m[p]=m[k];m[k]=t;BigDecimal pivot=m[k][k];for(int j=0;j<2*n;j++)m[k][j]=m[k][j].divide(pivot,MC);for(int i=0;i<n;i++)if(i!=k){BigDecimal factor=m[i][k];for(int j=0;j<2*n;j++)m[i][j]=m[i][j].subtract(factor.multiply(m[k][j],MC),MC);}}BigDecimal[][] out=new BigDecimal[n][n];for(int i=0;i<n;i++)System.arraycopy(m[i],n,out[i],0,n);return out;}
 public static String matrixText(BigDecimal[][] m){StringBuilder s=new StringBuilder();for(BigDecimal[] r:m){if(s.length()>0)s.append('\n');s.append("[ ");for(int j=0;j<r.length;j++){if(j>0)s.append("   ");s.append(MathEngine.fmt(r[j]));}s.append(" ]");}return s.toString();}
}

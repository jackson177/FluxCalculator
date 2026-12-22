package com.flux.calc;
import java.math.*;
import java.util.*;
/** Safe decimal arithmetic, with floating-point transcendentals only where necessary. */
public final class MathEngine {
 public static final MathContext MC=new MathContext(40,RoundingMode.HALF_EVEN);
 static final BigDecimal ZERO=BigDecimal.ZERO, ONE=BigDecimal.ONE, HUNDRED=BigDecimal.valueOf(100);
 static final BigDecimal PI=new BigDecimal("3.141592653589793238462643383279502884197"),E=new BigDecimal("2.718281828459045235360287471352662497757");
 static BigDecimal bd(double d){if(!Double.isFinite(d))throw new IllegalArgumentException("Undefined result");return BigDecimal.valueOf(d);}
 static BigDecimal approx(double d){return bd(d).round(new MathContext(15,RoundingMode.HALF_EVEN));}
 public static BigDecimal decimal(String s,boolean deg){try{return new Parser(s,deg,null).parse().v;}catch(ArithmeticException e){throw new IllegalArgumentException("Undefined result",e);}}
 public static double eval(String s,boolean deg){return decimal(s,deg).doubleValue();}
 public static double eval(String s,boolean deg,double x){return new Parser(s,deg,bd(x)).parse().v.doubleValue();}
 public static String result(String s,boolean deg){return fmt(decimal(s,deg));}
 public static String canonical(BigDecimal v){v=v.stripTrailingZeros();return v.precision()-v.scale()<24&&v.scale()<24?v.toPlainString():v.toString();}
 public static String fmt(double d){if(!Double.isFinite(d))return "Invalid expression";return fmt(bd(d).round(new MathContext(12)));}
 public static String fmt(BigDecimal n){if(n.signum()==0)return "0";BigDecimal v=n.stripTrailingZeros();int exp=v.precision()-v.scale()-1;if(exp>=-12&&exp<21){if(v.scale()>0)v=v.round(new MathContext(16)).stripTrailingZeros();return v.toPlainString();}return v.round(new MathContext(16)).stripTrailingZeros().toString();}
 static class V{BigDecimal v;boolean percent;V(BigDecimal v){this(v,false);}V(BigDecimal v,boolean p){this.v=v;percent=p;}}
 static final class Parser{
  String s;int i,depth;boolean deg;BigDecimal x;
  Parser(String s,boolean d,BigDecimal x){this.s=s.replace("×","*").replace("÷","/").replace("−","-").replace("²","^2").replace("³","^3").replaceAll("\\s+","");if(this.s.length()>4096)throw new IllegalArgumentException("Expression too long");deg=d;this.x=x;}
  V parse(){V v=sum();if(i!=s.length())throw new IllegalArgumentException("Invalid expression");return v;}
  boolean eat(char c){if(peek()==c&&i<s.length()){i++;return true;}return false;}
  char peek(){return i<s.length()?s.charAt(i):'\0';}
  V sum(){V a=product();while(true){boolean minus=false;if(!eat('+')){if(!eat('-'))return a;minus=true;}V b=product();BigDecimal q=b.percent?a.v.multiply(b.v,MC):b.v;a=new V(minus?a.v.subtract(q,MC):a.v.add(q,MC));}}
  V product(){V a=unary();while(true){if(eat('*'))a=new V(a.v.multiply(unary().v,MC));else if(eat('/'))a=new V(a.v.divide(unary().v,MC));else if(peek()=='('||peek()=='π'||peek()=='√'||Character.isLetter(peek())||(i>0&&(s.charAt(i-1)==')'||s.charAt(i-1)=='!')&&Character.isDigit(peek())))a=new V(a.v.multiply(unary().v,MC));else return a;}}
  V unary(){if(++depth>256)throw new IllegalArgumentException("Expression too deep");try{if(eat('+'))return unary();if(eat('-')){V v=unary();return new V(v.v.negate(),v.percent);}return power();}finally{depth--;}}
  V power(){V a=post();if(!eat('^'))return a;BigDecimal b=unary().v;return new V(pow(a.v,b));}
  V post(){V a=atom();while(true){if(eat('%'))a=new V(a.v.divide(HUNDRED,MC),true);else if(eat('!')){int n=a.v.intValueExact();if(n<0||n>500)throw new IllegalArgumentException("Factorial supports integers 0 to 500");BigInteger f=BigInteger.ONE;for(int j=2;j<=n;j++)f=f.multiply(BigInteger.valueOf(j));a=new V(new BigDecimal(f));}else return a;}}
  V atom(){if(eat('(')){V v=sum();if(!eat(')'))throw new IllegalArgumentException("Missing closing bracket");return v;}if(eat('π'))return new V(PI);if(eat('√'))return new V(sqrt(atom().v));
   if(Character.isDigit(peek())||peek()=='.'){int a=i;while(Character.isDigit(peek())||peek()=='.')i++;if(peek()=='E'){i++;if(peek()=='+'||peek()=='-')i++;while(Character.isDigit(peek()))i++;}BigDecimal v=new BigDecimal(s.substring(a,i));if(Math.abs((long)v.scale())>10000)throw new IllegalArgumentException("Exponent out of range");return new V(v);}
   if(eat('x')){if(x==null)throw new IllegalArgumentException("x is a graph variable");return new V(x);}
   if(peek()=='e'&&!s.startsWith("exp(",i)){i++;return new V(E);}
   int a=i;while(Character.isLetter(peek()))i++;String f=s.substring(a,i);if(!eat('('))throw new IllegalArgumentException("Unknown expression");V v=sum();if(!eat(')'))throw new IllegalArgumentException("Missing closing bracket");return new V(function(f,v.v,deg));
  }
 }
 static BigDecimal sqrt(BigDecimal v){if(v.signum()<0)throw new IllegalArgumentException("Square root of negative number");if(v.signum()==0)return ZERO; // Newton iteration, Java 8/Android compatible
  int exp=v.precision()-v.scale()-1;BigDecimal g=BigDecimal.ONE.scaleByPowerOfTen(Math.floorDiv(exp,2));for(int i=0;i<64;i++){BigDecimal n=g.add(v.divide(g,MC),MC).divide(BigDecimal.valueOf(2),MC);if(n.compareTo(g)==0)return n;g=n;}return g;}
 static BigDecimal pow(BigDecimal a,BigDecimal b){if(a.signum()==0&&b.signum()<=0)throw new IllegalArgumentException("Undefined power");try{int n=b.intValueExact();if(Math.abs((long)n)>1000)throw new IllegalArgumentException("Exponent too large");if(n>=0)return a.pow(n,MC);return ONE.divide(a.pow(-n,MC),MC);}catch(ArithmeticException ignored){}return approx(Math.pow(a.doubleValue(),b.doubleValue()));}
 static BigDecimal function(String f,BigDecimal n,boolean deg){double v=n.doubleValue(),r;switch(f){
  case"sin":case"cos":case"tan":{
   if(deg){BigDecimal reduced=n.remainder(BigDecimal.valueOf(360));double angle=reduced.doubleValue();if(f.equals("sin")&&reduced.remainder(BigDecimal.valueOf(180)).signum()==0)return ZERO;if(f.equals("cos")&&reduced.abs().remainder(BigDecimal.valueOf(180)).compareTo(BigDecimal.valueOf(90))==0)return ZERO;if(f.equals("tan")&&reduced.abs().remainder(BigDecimal.valueOf(180)).compareTo(BigDecimal.valueOf(90))==0)throw new IllegalArgumentException("Tangent undefined");v=Math.toRadians(angle);}else if(f.equals("tan")&&Math.abs(Math.cos(v))<1e-15)throw new IllegalArgumentException("Tangent undefined");
   r=f.equals("sin")?Math.sin(v):f.equals("cos")?Math.cos(v):Math.tan(v);if(Math.abs(r)<1e-15&&n.abs().compareTo(new BigDecimal("0.000001"))>0)r=0;return approx(r);}
  case"asin":r=Math.asin(v);break;case"acos":r=Math.acos(v);break;case"atan":r=Math.atan(v);break;
  case"ln":return approx(Math.log(v));case"log":return approx(Math.log10(v));case"exp":return approx(Math.exp(v));case"sqrt":return sqrt(n);default:throw new IllegalArgumentException("Unknown function");}
  return approx(deg?Math.toDegrees(r):r);
 }
}

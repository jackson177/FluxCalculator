import com.flux.calc.*;import java.math.*;import java.util.*;
public class CalculationAudit {
 static int n;
 static void text(String got,String expected){if(!got.equals(expected))throw new AssertionError(got+" != "+expected);n++;}
 static void eq(String s,String expected){text(MathEngine.result(s,true),expected);}
 static void rad(String s,String expected){text(MathEngine.result(s,false),expected);}
 static void invalid(String s){try{MathEngine.decimal(s,true);throw new AssertionError("Accepted "+s);}catch(IllegalArgumentException e){n++;}}
 static void cv(String cat,String amt,String f,String t,String expected){text(MathEngine.fmt(Converter.convert(amt,cat,f,t,Converter.units().get(cat))),expected);}
 static void linear(String a,String b,String expected){text(MathEngine.fmt(LinearEquation.solve(a,b)),expected);}
 public static void main(String[] args){
  eq("12×20","240");eq("0.1+0.2","0.3");eq("0.3-0.2","0.1");eq("9999999999999999+1","10000000000000000");eq("3×(2+5)","21");eq("3(2+5)","21");eq("(1+2)3","9");eq("2^3^2","512");eq("-2^2","-4");eq("(-2)^2","4");eq("2^-3","0.125");eq("(-2)^3","-8");eq("0!","1");eq("10!","3628800");eq("√(144)","12");eq("√(0.0004)","0.02");eq("(-3.5)×2","-7");eq("1/8","0.125");eq("50%","0.5");eq("200+10%","220");eq("200-10%","180");eq("200×10%","20");eq("200÷10%","2000");eq("sin(30)","0.5");eq("cos(60)","0.5");eq("tan(45)","1");eq("sin(180)","0");eq("cos(90)","0");eq("sin(270)","-1");eq("cos(360)","1");eq("asin(0.5)","30");eq("acos(0.5)","60");eq("atan(1)","45");eq("ln(e)","1");eq("log(1000)","3");eq("10^(-2)","0.01");eq("exp(0)","1");rad("sin(π/2)","1");rad("cos(π)","-1");rad("tan(π/4)","1");eq("1E+3+2","1002");
  for(String s:new String[]{"1/0","√(-1)","ln(0)","log(-1)","asin(2)","acos(-2)","tan(90)","tan(270)","(-1)!","1.5!","1+","sin(","0^-1","0^0","foo(1)","12.3.4","1E+","x+2"})invalid(s);
  cv("Length","1","mi","m","1609.344");cv("Length","1","ft","in","12");cv("Length","1","km","m","1000");cv("Weight","1","lb","kg","0.45359237");cv("Weight","1","lb","oz","16");cv("Weight","1000","g","kg","1");cv("Data","1","GB","MB","1000");cv("Data","1","GiB","MiB","1024");cv("Data","8","bit","B","1");cv("Data","1","KiB","B","1024");cv("Temp","0","°C","°F","32");cv("Temp","100","°C","°F","212");cv("Temp","32","°F","°C","0");cv("Temp","-40","°F","°C","-40");cv("Temp","0","K","°C","-273.15");cv("Temp","0","K","°F","-459.67");cv("Temp","273.15","K","°C","0");cv("Currency","20","USD","IQD","26200");cv("Currency","26200","IQD","USD","20");cv("Currency","1","USD","AED","3.6725");
  try{Converter.convert("-1","Temp","K","°C",Converter.units().get("Temp"));throw new AssertionError("Accepted below absolute zero");}catch(IllegalArgumentException e){n++;}
  linear("2x+3","11","4");linear("3x-4","5x+6","-5");linear("2(x+3)","14","4");linear("x/4","2","8");linear("-2x+3","7","-2");linear("0.1x","0.3","3");
  for(String expr:new String[]{"x*x","x^2","x/(x+1)","2^x"}){try{LinearEquation.solve(expr,"1");throw new AssertionError("Nonlinear accepted "+expr);}catch(IllegalArgumentException e){n++;}}
  for(Map.Entry<String,LinkedHashMap<String,Double>> category:Converter.units().entrySet()){for(String a:category.getValue().keySet())for(String b:category.getValue().keySet()){
   BigDecimal x=new BigDecimal("72.125"),forward=Converter.convert(x.toPlainString(),category.getKey(),a,b,category.getValue()),back=Converter.convert(forward.toPlainString(),category.getKey(),b,a,category.getValue());
   if(back.subtract(x).abs().compareTo(new BigDecimal("0.000000000000000000000000000001"))>0)throw new AssertionError(category.getKey()+" "+a+" "+b+" "+back); n++;
  }}
  Random r=new Random(13);for(int i=0;i<300;i++){int a=r.nextInt(100000)-50000,b=r.nextInt(100000)-50000,c=r.nextInt(1000);BigDecimal expected=new BigDecimal(a).add(new BigDecimal(b).multiply(new BigDecimal(c)));if(MathEngine.decimal(a+"+("+b+")×"+c,true).compareTo(expected)!=0)throw new AssertionError("Random arithmetic");n++;}
  System.out.println(n+" calculation audit checks passed");
 }
}

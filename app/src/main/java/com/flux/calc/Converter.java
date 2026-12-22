package com.flux.calc;
import java.math.*;import java.util.*;
public final class Converter{
 static BigDecimal b(String s){return new BigDecimal(s);}
 static LinkedHashMap<String,Double> map(Object... p){LinkedHashMap<String,Double> m=new LinkedHashMap<>();for(int i=0;i<p.length;i+=2)m.put((String)p[i],((Number)p[i+1]).doubleValue());return m;}
 public static LinkedHashMap<String,LinkedHashMap<String,Double>> units(){
  LinkedHashMap<String,LinkedHashMap<String,Double>> m=new LinkedHashMap<>();
  m.put("Length",map("mm",.001,"cm",.01,"m",1,"km",1000,"in",.0254,"ft",.3048,"yd",.9144,"mi",1609.344));
  m.put("Weight",map("mg",.000001,"g",.001,"kg",1,"t",1000,"lb",.45359237,"oz",.028349523125));
  m.put("Data",map("bit",.125,"B",1,"KB",1000,"MB",1000000,"GB",1000000000,"TB",1000000000000d,"KiB",1024,"MiB",1048576,"GiB",1073741824,"TiB",1099511627776d));
  m.put("Temp",map("°C",0,"°F",0,"K",0));
  m.put("Currency",map("USD",1,"EUR",.92,"GBP",.78,"IQD",1310,"TRY",42,"AED",3.6725,"SAR",3.75,"EGP",48,"JPY",150,"CNY",7.2,"KWD",.307,"CAD",1.38));
  return m;
 }
 public static BigDecimal convert(String value,String category,String from,String to,Map<String,Double> factors){
  BigDecimal v=b(value.trim()),res;MathContext mc=MathEngine.MC;
  if(category.equals("Temp")){
   BigDecimal c=from.equals("°C")?v:from.equals("°F")?v.subtract(b("32")).multiply(b("5")).divide(b("9"),mc):v.subtract(b("273.15"));
   if(c.compareTo(b("-273.15"))<0)throw new IllegalArgumentException("Below absolute zero");
   res=to.equals("°C")?c:to.equals("°F")?c.multiply(b("9")).divide(b("5"),mc).add(b("32")):c.add(b("273.15"));
  }else{
   if(factors==null||!factors.containsKey(from)||!factors.containsKey(to))throw new IllegalArgumentException("Unit unavailable");
   BigDecimal a=BigDecimal.valueOf(factors.get(from)),z=BigDecimal.valueOf(factors.get(to));
   if(category.equals("Currency"))res=v.multiply(z,mc).divide(a,mc);
   else res=v.multiply(a,mc).divide(z,mc);
  }
  return res;
 }
}

package com.flux.calc;
import java.util.regex.*;
/** Selection-aware editor operations, independent of Android UI. */
public final class ExpressionOps {
 public static final class Edit{public final String text;public final int cursor;Edit(String t,int c){text=t;cursor=c;}}
 static int clamp(int p,int n){return Math.max(0,Math.min(n,p));}
 public static Edit replace(String text,int start,int end,String token){int a=clamp(Math.min(start,end),text.length()),b=clamp(Math.max(start,end),text.length());String s=text.substring(0,a)+token+text.substring(b);if(s.length()>4096)return new Edit(text,a);return new Edit(s,a+token.length());}
 public static Edit backspace(String text,int start,int end){int a=clamp(Math.min(start,end),text.length()),b=clamp(Math.max(start,end),text.length());if(a!=b)return replace(text,a,b,"");if(a==0)return new Edit(text,0);String prefix=text.substring(0,a);Matcher m=Pattern.compile("(?:asin\\(|acos\\(|atan\\(|exp\\(|sin\\(|cos\\(|tan\\(|ln\\(|log\\(|√\\()$").matcher(prefix);int from=m.find()?m.start():prefix.offsetByCodePoints(prefix.length(),-1);return replace(text,from,a,"");}
 public static Edit negate(String text,int start,int end){int a=clamp(Math.min(start,end),text.length()),b=clamp(Math.max(start,end),text.length());if(a!=b){String s=text.substring(a,b);return replace(text,a,b,"−("+s+")");}if(text.isEmpty())return new Edit("−",1);if(text.startsWith("−")||text.startsWith("-"))return new Edit(text.substring(1),Math.max(0,a-1));return new Edit("−"+text,a+1);}
}

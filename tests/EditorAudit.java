package com.flux.calc;
import java.util.Arrays;
public class EditorAudit {
 static int n;
 static void check(boolean yes){if(!yes)throw new AssertionError("Check "+(n+1));n++;}
 static void edit(ExpressionOps.Edit got,String expected,int cursor){check(got.text.equals(expected)&&got.cursor==cursor);}
 public static void main(String[] args){
  edit(ExpressionOps.replace("12×20",1,1,"3"),"132×20",2);
  edit(ExpressionOps.replace("12×20",3,5,"5"),"12×5",4);
  edit(ExpressionOps.replace("12×20",5,3,"5"),"12×5",4);
  edit(ExpressionOps.backspace("12×20",3,3),"1220",2);
  edit(ExpressionOps.backspace("12×20",3,5),"12×",3);
  edit(ExpressionOps.backspace("12×asin(",8,8),"12×",3);
  edit(ExpressionOps.backspace("√(",2,2),"",0);
  edit(ExpressionOps.backspace("π",1,1),"",0);
  edit(ExpressionOps.backspace("a😀",3,3),"a",1);
  edit(ExpressionOps.backspace("",0,0),"",0);
  edit(ExpressionOps.negate("12+5",3,4),"12+−(5)",7);
  edit(ExpressionOps.negate("12",2,2),"−12",3);
  edit(ExpressionOps.negate("−12",3,3),"12",2);
  edit(ExpressionOps.replace("1",99,99,"+2"),"1+2",3);
  String[] defaults=KeypadConfig.order("");
  check(defaults.length==18);
  KeypadConfig.swap(defaults,0,17);
  check(defaults[0].equals("M−")&&defaults[17].equals("sin"));
  check(Arrays.equals(defaults,KeypadConfig.order(String.join("|",defaults))));
  check(Arrays.equals(KeypadConfig.DEFAULT,KeypadConfig.order("sin|cos")));
  check(Arrays.equals(KeypadConfig.DEFAULT,KeypadConfig.order(String.join("|",new String[18]))));
  String[][] rows=KeypadConfig.rows(defaults);
  check(rows.length==4&&rows[0].length==5&&rows[1].length==5&&rows[2].length==4&&rows[3].length==4);
  check(rows[0][0].equals("M−")&&rows[3][3].equals("sin"));
  System.out.println(n+" editor and keypad configuration checks passed");
 }
}

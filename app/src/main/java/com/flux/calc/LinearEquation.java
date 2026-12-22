package com.flux.calc;
import java.math.*;
public final class LinearEquation {
 static final MathContext MC=MathEngine.MC; static final BigDecimal Z=BigDecimal.ZERO,O=BigDecimal.ONE;
 public static final class Term{public final BigDecimal a,b;Term(BigDecimal a,BigDecimal b){this.a=a;this.b=b;}Term add(Term o){return new Term(a.add(o.a,MC),b.add(o.b,MC));}Term neg(){return new Term(a.negate(),b.negate());}Term mul(Term o){if(a.signum()!=0&&o.a.signum()!=0)throw new IllegalArgumentException("Not a linear equation");return new Term(a.multiply(o.b,MC).add(o.a.multiply(b,MC),MC),b.multiply(o.b,MC));}Term div(Term o){if(o.a.signum()!=0||o.b.signum()==0)throw new IllegalArgumentException("Not a linear equation");return new Term(a.divide(o.b,MC),b.divide(o.b,MC));}}
 public static Term terms(String expression){Parser p=new Parser(expression);Term t=p.sum();if(p.i!=p.s.length())throw new IllegalArgumentException("Only linear equations are supported offline");return t;}
 public static Term difference(String left,String right){return terms(left).add(terms(right).neg());}
 public static BigDecimal solve(String left,String right){Term t=difference(left,right);if(t.a.signum()==0)throw new IllegalArgumentException(t.b.signum()==0?"Infinitely many solutions.":"No solution.");return t.b.negate().divide(t.a,MC);}
 static final class Parser{
  final String s;int i,depth;
  Parser(String s){this.s=s.replace("×","*").replace("÷","/").replace("−","-").replaceAll("\\s+","");if(s.length()>2048)throw new IllegalArgumentException("Equation too long");}
  char peek(){return i<s.length()?s.charAt(i):0;}boolean eat(char c){if(peek()==c){i++;return true;}return false;}
  Term sum(){Term a=product();while(true){if(eat('+'))a=a.add(product());else if(eat('-'))a=a.add(product().neg());else return a;}}
  Term product(){Term a=unary();while(true){if(eat('*'))a=a.mul(unary());else if(eat('/'))a=a.div(unary());else if(peek()=='('||peek()=='x'||peek()=='π'||peek()=='e')a=a.mul(unary());else return a;}}
  Term unary(){if(++depth>128)throw new IllegalArgumentException("Equation too complex");try{if(eat('+'))return unary();if(eat('-'))return unary().neg();Term t=atom();if(eat('^')){Term n=unary();if(n.a.signum()!=0)throw new IllegalArgumentException("Not a linear equation");if(n.b.compareTo(O)==0)return t;if(n.b.signum()==0)return new Term(Z,O);if(t.a.signum()!=0)throw new IllegalArgumentException("Not a linear equation");return new Term(Z,MathEngine.pow(t.b,n.b));}return t;}finally{depth--;}}
  Term atom(){if(eat('(')){Term t=sum();if(!eat(')'))throw new IllegalArgumentException("Missing bracket");return t;}if(eat('x'))return new Term(O,Z);if(eat('π'))return new Term(Z,MathEngine.PI);if(eat('e'))return new Term(Z,MathEngine.E);int a=i;while(Character.isDigit(peek())||peek()=='.')i++;if(a==i)throw new IllegalArgumentException("Only linear equations are supported offline");if(peek()=='E'){i++;if(peek()=='+'||peek()=='-')i++;while(Character.isDigit(peek()))i++;}return new Term(Z,new BigDecimal(s.substring(a,i)));}
 }
}

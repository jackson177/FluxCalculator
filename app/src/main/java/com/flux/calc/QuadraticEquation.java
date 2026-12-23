package com.flux.calc;

import java.math.BigDecimal;
import java.math.MathContext;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Local offline step-by-step solver for quadratic equations (ax² + bx + c = 0).
 * Supports x^2, x², implicit multiplication, parentheses, and Unicode minus (−).
 */
public final class QuadraticEquation {
  private static final MathContext MC = MathEngine.MC;

  private QuadraticEquation() {}

  public static final class Poly {
    public final double a, b, c;

    Poly(double a, double b, double c) {
      this.a = a;
      this.b = b;
      this.c = c;
    }

    Poly add(Poly o) {
      return new Poly(a + o.a, b + o.b, c + o.c);
    }

    Poly neg() {
      return new Poly(-a, -b, -c);
    }

    Poly mul(Poly o) {
      if ((Math.abs(a) > 1e-12 && (Math.abs(o.a) > 1e-12 || Math.abs(o.b) > 1e-12))
          || (Math.abs(o.a) > 1e-12 && (Math.abs(a) > 1e-12 || Math.abs(b) > 1e-12))) {
        throw new IllegalArgumentException("Degree higher than 2 is not supported offline.");
      }
      return new Poly(a * o.c + o.a * c + b * o.b, b * o.c + o.b * c, c * o.c);
    }

    Poly div(Poly o) {
      if (Math.abs(o.a) > 1e-12 || Math.abs(o.b) > 1e-12 || Math.abs(o.c) < 1e-15) {
        throw new IllegalArgumentException("Cannot divide by variable expression offline.");
      }
      return new Poly(a / o.c, b / o.c, c / o.c);
    }
  }

  public static boolean looksQuadratic(String q) {
    if (q == null || !q.contains("=")) return false;
    String n = q.replace("²", "^2").replaceAll("\\s+", "");
    return n.contains("x^2") || n.contains("x*x") || n.contains("x×x");
  }

  public static JSONObject solve(String eq) throws Exception {
    String[] parts = eq.split("=", -1);
    if (parts.length != 2) throw new IllegalArgumentException("Enter a single equation.");
    Poly p = parse(parts[0]).add(parse(parts[1]).neg());
    if (Math.abs(p.a) < 1e-12) {
      // Degenerated to linear equation
      throw new IllegalArgumentException("LINEAR_FALLBACK");
    }

    String aS = fmt(p.a), bS = fmt(p.b), cS = fmt(p.c);
    double disc = p.b * p.b - 4.0 * p.a * p.c;
    String dS = fmt(disc);

    JSONArray steps = new JSONArray();
    steps.put("Move all terms to one side: " + parts[0].trim() + " − (" + parts[1].trim() + ") = 0");
    steps.put("Standard form: " + aS + "x² + " + bS + "x + " + cS + " = 0");
    steps.put("Discriminant: Δ = b² − 4ac = (" + bS + ")² − 4(" + aS + ")(" + cS + ") = " + dS);

    String ans;
    if (disc > 1e-12) {
      double sd = Math.sqrt(disc);
      double x1 = (-p.b + sd) / (2.0 * p.a);
      double x2 = (-p.b - sd) / (2.0 * p.a);
      steps.put("Quadratic formula: x = (−b ± √Δ) / 2a = (" + fmt(-p.b) + " ± " + fmt(sd) + ") / " + fmt(2.0 * p.a));
      ans = "x = " + fmt(x1) + "  or  x = " + fmt(x2);
    } else if (Math.abs(disc) <= 1e-12) {
      double x = -p.b / (2.0 * p.a);
      steps.put("Repeated real root (Δ = 0): x = −b / 2a = " + fmt(-p.b) + " / " + fmt(2.0 * p.a));
      ans = "x = " + fmt(x);
    } else {
      double real = -p.b / (2.0 * p.a);
      double imag = Math.abs(Math.sqrt(-disc) / (2.0 * p.a));
      steps.put("Complex conjugate roots (Δ < 0): x = (−b ± i√|Δ|) / 2a");
      ans = "x = " + fmt(real) + " ± " + fmt(imag) + "i";
    }

    JSONObject out = new JSONObject();
    out.put("steps", steps);
    out.put("ans", ans);
    return out;
  }

  private static String fmt(double v) {
    if (Math.abs(v) < 1e-12) return "0";
    return MathEngine.fmt(BigDecimal.valueOf(v).round(new MathContext(8)));
  }

  private static Poly parse(String expr) {
    Parser p = new Parser(expr);
    Poly res = p.sum();
    if (p.i != p.s.length()) {
      throw new IllegalArgumentException("Could not parse quadratic equation offline.");
    }
    return res;
  }

  private static final class Parser {
    final String s;
    int i, depth;

    Parser(String raw) {
      this.s =
          raw.replace("²", "^2")
              .replace("×", "*")
              .replace("÷", "/")
              .replace("−", "-")
              .replaceAll("\\s+", "");
      if (s.length() > 512) throw new IllegalArgumentException("Equation too long");
    }

    char peek() {
      return i < s.length() ? s.charAt(i) : 0;
    }

    boolean eat(char c) {
      if (peek() == c) {
        i++;
        return true;
      }
      return false;
    }

    Poly sum() {
      Poly a = product();
      while (true) {
        if (eat('+')) a = a.add(product());
        else if (eat('-')) a = a.add(product().neg());
        else return a;
      }
    }

    Poly product() {
      Poly a = unary();
      while (true) {
        if (eat('*')) a = a.mul(unary());
        else if (eat('/')) a = a.div(unary());
        else if (peek() == '(' || peek() == 'x' || peek() == 'π' || peek() == 'e') a = a.mul(unary());
        else return a;
      }
    }

    Poly unary() {
      if (++depth > 64) throw new IllegalArgumentException("Equation too complex");
      try {
        if (eat('+')) return unary();
        if (eat('-')) return unary().neg();
        Poly base = atom();
        if (eat('^')) {
          Poly exp = unary();
          if (Math.abs(exp.a) > 1e-12 || Math.abs(exp.b) > 1e-12) {
            throw new IllegalArgumentException("Variable exponent not supported offline.");
          }
          if (Math.abs(exp.c) < 1e-12) return new Poly(0, 0, 1);
          if (Math.abs(exp.c - 1.0) < 1e-12) return base;
          if (Math.abs(exp.c - 2.0) < 1e-12) return base.mul(base);
          if (Math.abs(base.a) > 1e-12 || Math.abs(base.b) > 1e-12) {
            throw new IllegalArgumentException("Degree higher than 2 not supported offline.");
          }
          return new Poly(0, 0, Math.pow(base.c, exp.c));
        }
        return base;
      } finally {
        depth--;
      }
    }

    Poly atom() {
      if (eat('(')) {
        Poly t = sum();
        if (!eat(')')) throw new IllegalArgumentException("Missing closing bracket");
        return t;
      }
      if (eat('x')) return new Poly(0, 1, 0);
      if (eat('π')) return new Poly(0, 0, Math.PI);
      if (eat('e')) return new Poly(0, 0, Math.E);
      int start = i;
      while (Character.isDigit(peek()) || peek() == '.') i++;
      if (start == i) throw new IllegalArgumentException("Unexpected character in equation");
      return new Poly(0, 0, Double.parseDouble(s.substring(start, i)));
    }
  }
}

package com.flux.calc;
import java.util.*;
final class KeypadConfig {
 static final String[] DEFAULT={"sin","cos","tan","ln","log","√","^","(",")","!","π","e","Inv","Deg","MC","MR","M+","M−"};
 static String[] order(String encoded){if(encoded==null||encoded.isEmpty())return DEFAULT.clone();String[] v=encoded.split("\\|",-1);if(v.length!=DEFAULT.length||!new HashSet<>(Arrays.asList(v)).equals(new HashSet<>(Arrays.asList(DEFAULT))))return DEFAULT.clone();return v;}
 static String[][] rows(String[] order){return new String[][]{Arrays.copyOfRange(order,0,5),Arrays.copyOfRange(order,5,10),Arrays.copyOfRange(order,10,14),Arrays.copyOfRange(order,14,18)};}
 static void swap(String[] a,int i,int j){if(i>=0&&j>=0&&i<a.length&&j<a.length){String t=a[i];a[i]=a[j];a[j]=t;}}
}

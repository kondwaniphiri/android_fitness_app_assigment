package com.example.fitness;
public final class WorkoutValues {
 private WorkoutValues() {}
 public static double parse(String value) {
  double n=Double.parseDouble(value.trim());
  if(Double.isNaN(n)||Double.isInfinite(n)||n<0||n>99999999.99) throw new NumberFormatException("Enter a finite non-negative number");
  return n;
 }
 public static boolean goalReached(double calories,double goal) { return goal>0 && calories>=goal; }
}
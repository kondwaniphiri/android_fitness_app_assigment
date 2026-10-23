package com.example.fitness;
/** Gross calorie estimate. MET values: https://pacompendium.com/adult-compendium/ */
public final class CalorieCalculator {
 private CalorieCalculator() {}
 public static double met(String activity) {
  if(activity==null) throw new IllegalArgumentException("Select a workout");
  switch(activity) {
   case "Walking":return 3.8; // Level walking, moderate pace
   case "Running":return 8.0; // General running
   case "Cycling":return 7.0; // Self-selected moderate pace
   case "Swimming":return 5.8; // Slow recreational freestyle
   case "Rowing":return 5.0; // Stationary ergometer, <100 W, moderate
   case "Weight Lifting":return 3.5; // Multiple exercises, 8-15 reps
   default:throw new IllegalArgumentException("Unknown workout");
  }
 }
 public static double estimate(String activity,double kg,double minutes) {
  if(Double.isNaN(kg)||Double.isInfinite(kg)||kg<=0||kg>500||
   Double.isNaN(minutes)||Double.isInfinite(minutes)||minutes<=0||minutes>1440)
   throw new IllegalArgumentException("Enter valid body weight and duration");
  return met(activity)*3.5*kg/200.0*minutes;
 }
}
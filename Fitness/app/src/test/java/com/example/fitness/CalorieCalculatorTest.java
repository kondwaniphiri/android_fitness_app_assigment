package com.example.fitness;
import org.junit.Test;
import static org.junit.Assert.*;
public class CalorieCalculatorTest {
 @Test public void estimatesFromWeightAndMinutes() {
  assertEquals(139.65,CalorieCalculator.estimate("Walking",70,30),0.01);
  assertEquals(294,CalorieCalculator.estimate("Running",70,30),0.01);
  assertEquals(257.25,CalorieCalculator.estimate("Cycling",70,30),0.01);
  assertEquals(213.15,CalorieCalculator.estimate("Swimming",70,30),0.01);
  assertEquals(183.75,CalorieCalculator.estimate("Rowing",70,30),0.01);
  assertEquals(128.625,CalorieCalculator.estimate("Weight Lifting",70,30),0.01);
 }
 @Test public void scalesWithDurationAndWeight() {
  assertEquals(2*CalorieCalculator.estimate("Walking",70,30),CalorieCalculator.estimate("Walking",140,30),0.001);
  assertEquals(2*CalorieCalculator.estimate("Walking",70,30),CalorieCalculator.estimate("Walking",70,60),0.001);
 }
 @Test public void rejectsInvalidInput() {
  for(double n:new double[]{0,-1,Double.NaN,Double.POSITIVE_INFINITY,501}) {
   try { CalorieCalculator.estimate("Walking",n,30); fail("Accepted invalid weight"); }
   catch(IllegalArgumentException expected) {}
  }
  try { CalorieCalculator.estimate("Unknown",70,30); fail(); } catch(IllegalArgumentException expected) {}
  try { CalorieCalculator.estimate("Walking",70,1441); fail(); } catch(IllegalArgumentException expected) {}
 }
 @Test public void validatesMetricsAndGoalBoundaries() {
  for(String s:new String[]{"-1","NaN","Infinity","100000000","abc",""}) {
   try { WorkoutValues.parse(s); fail("Accepted "+s); } catch(NumberFormatException expected) {}
  }
  assertTrue(WorkoutValues.goalReached(100,100));
  assertFalse(WorkoutValues.goalReached(0,0));
 }
}
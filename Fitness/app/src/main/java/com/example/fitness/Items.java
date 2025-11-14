package com.example.fitness;

public class Items {
    String workoutName, metric1, metric2, metric3;

    public Items(String workoutName, String metric1, String metric2, String metric3) {
        this.workoutName = workoutName;
        this.metric1 = metric1;
        this.metric2 = metric2;
        this.metric3 = metric3;
    }

    public String getWorkoutName() {
        return workoutName;
    }

    public String getMetric1() {
        return metric1;
    }

    public String getMetric2() {
        return metric2;
    }

    public String getMetric3() {
        return metric3;
    }
}

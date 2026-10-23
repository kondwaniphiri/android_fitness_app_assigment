package com.example.fitness;

import android.view.View;
import android.widget.TextView;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class MyViewHolder extends RecyclerView.ViewHolder {
    TextView workoutName, metric1, metric2, metric3;
    ImageView workoutIcon;

    public MyViewHolder(@NonNull View itemView) {
        super(itemView);
        workoutName = itemView.findViewById(R.id.workoutName);
        metric1 = itemView.findViewById(R.id.metric1);
        metric2 = itemView.findViewById(R.id.metric2);
        metric3 = itemView.findViewById(R.id.metric3);
        workoutIcon = itemView.findViewById(R.id.workoutIcon);
    }
}

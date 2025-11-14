package com.example.fitness;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MyAdapter extends RecyclerView.Adapter<MyViewHolder> {


    Context context;
    List<Items> items;

    public MyAdapter(Context context, List<Items> items) {
        this.context = context;
        this.items = items;
    }


    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new MyViewHolder(LayoutInflater.from(context).inflate(R.layout.item_view,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        holder.workoutName.setText(items.get(position).getWorkoutName());
        holder.metric1.setText(items.get(position).getMetric1());
        holder.metric2.setText(items.get(position).getMetric2());
        holder.metric3.setText(items.get(position).getMetric3());
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}

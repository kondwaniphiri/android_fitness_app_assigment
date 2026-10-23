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
        return new MyViewHolder(LayoutInflater.from(parent.getContext()).inflate(R.layout.item_workout_card,parent,false));
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
    Items item = items.get(position);
        holder.workoutName.setText(item.getWorkoutName());
        holder.metric1.setText(item.getMetric1());
        holder.metric2.setText(item.getMetric2());
        holder.metric3.setText(item.getMetric3());

        // bind icon based on workout name
        String name = item.getWorkoutName();
        int iconRes = R.drawable.ic_workout_default;
        if(name != null){
            switch(name.toLowerCase()){
                case "cycling": iconRes = R.drawable.ic_cycling; break;
                case "running": iconRes = R.drawable.ic_running; break;
                case "swimming": iconRes = R.drawable.ic_swimming; break;
                case "walking": iconRes = R.drawable.ic_walking; break;
                case "rowing": iconRes = R.drawable.ic_rowing; break;
                case "weight lifting": iconRes = R.drawable.ic_weightlifting; break;
                default: iconRes = R.drawable.ic_workout_default; break;
            }
        }
        holder.workoutIcon.setImageResource(iconRes);
        // apply accent color per workout
        int accentColor;
        try{
            accentColor = context.getResources().getColor(R.color.accent);
        }catch(Exception e){
            accentColor = 0xFF00FF00; // fallback green
        }
        if(name != null){
            switch(name.toLowerCase()){
                case "cycling": accentColor = context.getResources().getColor(R.color.accent_cycling); break;
                case "running": accentColor = context.getResources().getColor(R.color.accent_running); break;
                case "swimming": accentColor = context.getResources().getColor(R.color.accent_swimming); break;
                case "walking": accentColor = context.getResources().getColor(R.color.accent_walking); break;
                case "rowing": accentColor = context.getResources().getColor(R.color.accent_rowing); break;
                case "weight lifting": accentColor = context.getResources().getColor(R.color.accent_weightlifting); break;
            }
        }
    holder.workoutIcon.setColorFilter(accentColor);
        // attempt to set card stroke color if available
        try{
            com.google.android.material.card.MaterialCardView card = holder.itemView.findViewById(R.id.workoutCard);
            card.setStrokeColor(accentColor);
            card.setStrokeWidth((int)(2 * context.getResources().getDisplayMetrics().density));
        }catch(Exception ignored){}
    }

    @Override
    public int getItemCount() {
        return items == null ? 0 : items.size();
    }
}

package com.example.fitness;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class Monitor extends AppCompatActivity implements View.OnClickListener{

    private MaterialButton mButton_logout;
    private String userId;
    private TextView value1, value2, value3, valueCalories, valueGoalReached;
    private Setup setup;
    private Workouts workouts;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        try {
            EdgeToEdge.enable(this);
            setContentView(R.layout.activity_monitor);
            ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });

            mButton_logout = findViewById(R.id.button_logout);
            findViewById(R.id.button_history).setOnClickListener(v -> showHistory());
            View view  = findViewById(R.id.header);
            View workoutContainerView = findViewById(R.id.workoutSpinnerContainer);

            TextView m1 = findViewById(R.id.textView_metric1);
            TextView m2 = findViewById(R.id.textView_metric2);
            TextView m3 = findViewById(R.id.textView_metric3);
            TextView unit1 = findViewById(R.id.textView_unit1);
            TextView unit2 = findViewById(R.id.textView_unit2);
            TextView unit3 = findViewById(R.id.textView_unit3);
            value1 = findViewById(R.id.textView_value1);
            value2 = findViewById(R.id.textView_value2);
            value3 = findViewById(R.id.textView_value3);
            valueCalories = findViewById(R.id.textView_valueCalories);
            valueGoalReached = findViewById(R.id.textView_valueGoalReached);

            if(mButton_logout != null) mButton_logout.setOnClickListener(this); else Log.w("Monitor","button_logout not found");

            Intent intent = getIntent();
            String username = intent != null ? intent.getStringExtra("username") : null;
            userId = intent != null ? intent.getStringExtra("userId") : null;

            try{
                if(view != null) setup = new Setup(view, this, userId, username, "Monitor Progress");
                else Log.w("Monitor","header view not found; Setup skipped");
            }catch(Exception e){
                Log.e("Monitor","Error initializing Setup", e);
            }

            try{
                if(workoutContainerView == null){
                    Log.w("Monitor","workout container not found; Workouts not initialized");
                } else {
                    workouts = new Workouts(workoutContainerView, this, userId, m1, m2, m3, unit1, unit2, unit3, this);
                    Log.d("Monitor","Workouts initialized: " + (workouts.getWorkoutList() == null ? "no list yet" : "list size="+workouts.getWorkoutList().length()));
                }
            }catch(Exception e){
                Log.e("Monitor","Error initializing Workouts", e);
            }

            // apply saved high-contrast preference
            boolean highContrast = getSharedPreferences("app_prefs", MODE_PRIVATE).getBoolean("high_contrast", false);
            UIUtils.applyHighContrast(this, highContrast);

        } catch (Exception ex){
            Log.e("Monitor","Unhandled error during onCreate", ex);
            try{ Toast.makeText(this, "An error occurred: "+ex.getMessage(), Toast.LENGTH_LONG).show(); }catch(Exception t){}
            finish();
            return;
        }

    }

    public void getProgress(){
        Map<String,String> params = new HashMap<>();
        params.put("action","retrieveProgress");
        params.put("id",userId != null ? userId : "");
        String selected = null;
        try{ selected = (workouts != null ? workouts.getSelectedWorkout() : null); }catch(Exception e){ Log.w("Monitor","Error getting selected workout", e); }
        if(selected == null) return;
        params.put("workout", selected);
        final String requestedWorkout = selected;

        NetworkHelper.post(Monitor.this, params, response -> {
            try{
                JSONObject jsonObject = new JSONObject(response);
                if (!requestedWorkout.equals(workouts.getSelectedWorkout())) return;
                value1.setText(jsonObject.getString("metric1"));
                value2.setText(jsonObject.getString("metric2"));
                value3.setText(jsonObject.getString("metric3"));
                valueCalories.setText(jsonObject.getString("calories"));
                String goalReached = WorkoutValues.goalReached(jsonObject.getDouble("calories"),jsonObject.optDouble("goal",0)) ? "Goal Reached" : "Goal not Reached";
                valueGoalReached.setText(goalReached);
            }catch(JSONException e){
                e.printStackTrace();
            }
        }, error -> Toast.makeText(Monitor.this, error.getMessage(), Toast.LENGTH_LONG).show());
    }

    public String goalReached(String caloriesBurnt){
        try{
            double caloriesB = caloriesBurnt != null ? Double.parseDouble(caloriesBurnt) : 0.0;
            double goal = 0.0;
            try{
                String g = setup != null ? setup.getGoal() : null;
                if(g != null) goal = Double.parseDouble(g);
            }catch(Exception e){
                Log.w("Monitor","Unable to parse saved goal", e);
            }

            Log.d("Monitor","goalReached: calories="+caloriesB+" goal="+goal);
            return WorkoutValues.goalReached(caloriesB,goal) ? "Goal Reached" : "Goal not Reached";
        }catch(Exception e){
            Log.e("Monitor","Error in goalReached", e);
            return "Goal not Available";
        }

    }


    private void showHistory() {
        if (workouts==null || workouts.getSelectedWorkout()==null) return;
        final String workout=workouts.getSelectedWorkout();
        Map<String,String> params=new HashMap<>();
        params.put("action","retrieveHistory");
        params.put("id",userId);
        params.put("workout",workout);
        NetworkHelper.post(this,params,response -> {
            try {
                JSONObject result=new JSONObject(response);
                if(result.optBoolean("error")) {
                    Toast.makeText(this,result.optString("message"),Toast.LENGTH_LONG).show(); return;
                }
                org.json.JSONArray rows=result.getJSONArray("data");
                StringBuilder text=new StringBuilder();
                java.text.SimpleDateFormat utc=new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss",java.util.Locale.US);
                utc.setTimeZone(java.util.TimeZone.getTimeZone("UTC"));
                java.text.DateFormat local=java.text.DateFormat.getDateTimeInstance(java.text.DateFormat.MEDIUM,java.text.DateFormat.SHORT);
                String[] labels=new String[3];
                org.json.JSONArray definitions=workouts.getWorkoutList();
                for(int j=0;definitions!=null && j<definitions.length();j++) {
                    JSONObject definition=definitions.getJSONObject(j);
                    if(workout.equals(definition.getString("name")))
                        for(int k=0;k<3;k++) labels[k]=definition.getString("metric"+(k+1))+" ("+definition.getString("unit"+(k+1))+")";
                }
                for(int i=0;i<rows.length();i++) {
                    JSONObject row=rows.getJSONObject(i);
                    String date="Legacy record (date unavailable)";
                    if(!row.isNull("recorded_at")) {
                        try { date=local.format(utc.parse(row.getString("recorded_at"))); }
                        catch(java.text.ParseException ignored) { date=row.getString("recorded_at")+" UTC"; }
                    }
                    text.append(date).append("\n");
                    for(int k=0;k<3;k++) text.append(labels[k]==null ? "Metric "+(k+1) : labels[k])
                        .append(": ").append(row.getString("metric"+(k+1))).append("\n");
                    text.append(row.getString("calories")).append(" kcal");
                    if(!row.isNull("duration_minutes")) text.append(" · ").append(row.getString("duration_minutes")).append(" min");
                    text.append("\n\n");
                }
                android.widget.TextView content=new android.widget.TextView(this);
                content.setText(rows.length()==0 ? "No workouts recorded yet" : text.toString());
                int pad=(int)(24*getResources().getDisplayMetrics().density);
                content.setPadding(pad,pad,pad,pad);
                android.widget.ScrollView scroll=new android.widget.ScrollView(this);
                scroll.addView(content);
                new androidx.appcompat.app.AlertDialog.Builder(this).setTitle(workout+" history")
                    .setView(scroll).setPositiveButton("Close",null).show();
            } catch(JSONException e) { Toast.makeText(this,"Could not read workout history",Toast.LENGTH_LONG).show(); }
        },error -> Toast.makeText(this,error.getMessage(),Toast.LENGTH_LONG).show());
    }
    @Override
    public void onClick(View view){
        if(view == mButton_logout){
            finish();
        }
    }
}

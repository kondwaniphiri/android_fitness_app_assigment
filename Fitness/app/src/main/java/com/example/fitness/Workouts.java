package com.example.fitness;

import android.content.Context;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.HashMap;
import java.util.Map;

public class Workouts {

    private String selectedWorkout;
    private String[] workoutNames = new String[0];
    private Spinner spinnerWorkouts;
    private  Context context;
    private  TextView title;
    private JSONArray workoutList;

    public Workouts(Context context){
        this.context = context;
        retrieveWorkouts2();

    }
    public Workouts(View view, Context context, String id,TextView metric1, TextView metric2, TextView metric3, EditText unit1, EditText unit2, EditText unit3 ){
        this.context = context;
        if(view == null){
            Toast.makeText(context, "Workouts view not found (layout missing).", Toast.LENGTH_LONG).show();
            return;
        }

        spinnerWorkouts = view.findViewById(R.id.spinner_workouts);
        title = view.findViewById(R.id.textView_workoutName);

        if(spinnerWorkouts == null || title == null){
            Toast.makeText(context, "Workouts layout incomplete. Spinner or title missing.", Toast.LENGTH_LONG).show();
            return;
        }

        retrieveWorkouts();

        // set up selection listener after adapter is populated in retrieveWorkouts
        spinnerWorkouts.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view1, int position, long id1) {
                if(workoutNames != null && position >= 0 && position < workoutNames.length) {
                    selectedWorkout = workoutNames[position];
                    if(title != null) title.setText(selectedWorkout);
                    populate(metric1, metric2, metric3, unit1, unit2, unit3);
                }
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {

            }
        });


    }

    public Workouts(View view, Context context, String id, TextView m1, TextView m2, TextView m3, TextView unit1, TextView unit2, TextView unit3, Monitor monitor){
        this.context = context;
        spinnerWorkouts = view.findViewById(R.id.spinner_workouts);
        title = view.findViewById(R.id.textView_workoutName);

        if(spinnerWorkouts == null || title == null){
            Toast.makeText(context, "Workouts layout incomplete. Spinner or title missing.", Toast.LENGTH_LONG).show();
            return;
        }

        retrieveWorkouts();

        spinnerWorkouts.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(android.widget.AdapterView<?> parent, View view1, int position, long id1) {
                if(workoutNames != null && position >= 0 && position < workoutNames.length) {
                    selectedWorkout = workoutNames[position];
                    title.setText(selectedWorkout);
                    populate(m1, m2, m3, unit1, unit2, unit3);
                }
                monitor.getProgress();
            }

            @Override
            public void onNothingSelected(android.widget.AdapterView<?> parent) {}
        });

    }

    public void populate(TextView metric1, TextView metric2, TextView metric3, EditText unit1, EditText unit2, EditText unit3){
        if(workoutList == null) return;
        for (int i = 0; i < workoutList.length(); i++) {
            try {
                if(selectedWorkout != null && selectedWorkout.equals(workoutList.getJSONObject(i).getString("name"))){
                    metric1.setText(workoutList.getJSONObject(i).getString("metric1"));
                    metric2.setText(workoutList.getJSONObject(i).getString("metric2"));
                    metric3.setText(workoutList.getJSONObject(i).getString("metric3"));
                    unit1.setHint(workoutList.getJSONObject(i).getString("unit1"));
                    unit2.setHint(workoutList.getJSONObject(i).getString("unit2"));
                    unit3.setHint(workoutList.getJSONObject(i).getString("unit3"));
                }
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }
    }
    public void populate(TextView m1, TextView m2, TextView m3, TextView unit1, TextView unit2, TextView unit3){
        if(workoutList == null) return;
        for (int i = 0; i < workoutList.length(); i++) {
            try {
                if(selectedWorkout != null && selectedWorkout.equals(workoutList.getJSONObject(i).getString("name"))){
                    m1.setText(workoutList.getJSONObject(i).getString("metric1"));
                    m2.setText(workoutList.getJSONObject(i).getString("metric2"));
                    m3.setText(workoutList.getJSONObject(i).getString("metric3"));
                    unit1.setText(workoutList.getJSONObject(i).getString("unit1"));
                    unit2.setText(workoutList.getJSONObject(i).getString("unit2"));
                    unit3.setText(workoutList.getJSONObject(i).getString("unit3"));
                }
            } catch (JSONException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void retrieveWorkouts(){
        Map<String,String> params = new HashMap<>();
        params.put("action","retrieveWorkouts");
        NetworkHelper.post(context, params, response -> {
            try{
                JSONArray jsonArray = new JSONArray(response);
                workoutList = jsonArray;
                int len = jsonArray.length();
                workoutNames = new String[len];
                for(int i=0;i<len;i++){
                    workoutNames[i] = jsonArray.getJSONObject(i).getString("name");
                }
                // populate spinner adapter using custom item layouts for better color control
                Log.d("Workouts", "Populating spinner with " + len + " items");
                ArrayAdapter<String> adapter = new ArrayAdapter<>(context, R.layout.spinner_item_selected, workoutNames);
                adapter.setDropDownViewResource(R.layout.spinner_item_dropdown);
                if(spinnerWorkouts != null){
                    spinnerWorkouts.setAdapter(adapter);
                } else {
                    Log.w("Workouts", "spinnerWorkouts is null; cannot set adapter");
                }
            }catch(JSONException e){
                e.printStackTrace();
            }
        }, error -> Toast.makeText(context, error.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void retrieveWorkouts2(){
        Map<String,String> params = new HashMap<>();
        params.put("action","retrieveWorkouts");
        NetworkHelper.post(context, params, response -> {
            try{
                JSONArray jsonArray = new JSONArray(response);
                workoutList = jsonArray;
                int len = jsonArray.length();
                workoutNames = new String[len];
                for(int i=0;i<len;i++){
                    workoutNames[i] = jsonArray.getJSONObject(i).getString("name");
                }
                if(spinnerWorkouts != null){
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(context, R.layout.spinner_item_selected, workoutNames);
                    adapter.setDropDownViewResource(R.layout.spinner_item_dropdown);
                    spinnerWorkouts.setAdapter(adapter);
                } else {
                    Log.w("Workouts", "spinnerWorkouts is null in retrieveWorkouts2; cannot set adapter");
                }
            }catch(JSONException e){
                e.printStackTrace();
            }
        }, error -> Toast.makeText(context, error.getMessage(), Toast.LENGTH_LONG).show());
    }
    public String getSelectedWorkout() {
        return selectedWorkout;
    }
    public JSONArray getWorkoutList() {
        return workoutList;
    }
}

package com.example.fitness;

import android.content.Context;
import android.view.View;
import android.widget.EditText;
import android.widget.RadioButton;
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

    private String selectedWorkout, workout1, workout2, workout3, workout4, workout5, workout6;
    private  RadioButton rButton_workout1;
    private  RadioButton rButton_workout2;
    private  RadioButton rButton_workout3;
    private  RadioButton rButton_workout4;
    private  RadioButton rButton_workout5;
    private  RadioButton rButton_workout6;
    private  Context context;
    private  TextView title;
    private JSONArray workoutList;

    public Workouts(Context context){
        this.context = context;
        retrieveWorkouts2();

    }
    public Workouts(View view, Context context, String id,TextView metric1, TextView metric2, TextView metric3, EditText unit1, EditText unit2, EditText unit3 ){
        this.context = context;
        rButton_workout1 = view.findViewById(R.id.radioButton_workout1);
        rButton_workout2 = view.findViewById(R.id.radioButton_workout2);
        rButton_workout3 = view.findViewById(R.id.radioButton_workout3);
        rButton_workout4 = view.findViewById(R.id.radioButton_workout4);
        rButton_workout5 = view.findViewById(R.id.radioButton_workout5);
        rButton_workout6 = view.findViewById(R.id.radioButton_workout6);
        title = view.findViewById(R.id.textView_workoutName);

        retrieveWorkouts();

        RadioButton[] allRadioButtons = {rButton_workout1,rButton_workout2,rButton_workout3,rButton_workout4,rButton_workout5,rButton_workout6};
        for (RadioButton rb : allRadioButtons) {
            rb.setOnClickListener(v -> {
                for (RadioButton otherRb : allRadioButtons) {
                    if (otherRb != rb) {
                        otherRb.setChecked(false); // Uncheck all others
                    }
                }
                if (rb.isChecked()) {
                    selectedWorkout = rb.getText().toString();
                    title.setText(selectedWorkout);
                    populate(metric1,metric2,metric3,unit1,unit2,unit3);
                }
            });
        }


    }

    public Workouts(View view, Context context, String id, TextView m1, TextView m2, TextView m3, TextView unit1, TextView unit2, TextView unit3, Monitor monitor){
        this.context = context;
        rButton_workout1 = view.findViewById(R.id.radioButton_workout1);
        rButton_workout2 = view.findViewById(R.id.radioButton_workout2);
        rButton_workout3 = view.findViewById(R.id.radioButton_workout3);
        rButton_workout4 = view.findViewById(R.id.radioButton_workout4);
        rButton_workout5 = view.findViewById(R.id.radioButton_workout5);
        rButton_workout6 = view.findViewById(R.id.radioButton_workout6);
        title = view.findViewById(R.id.textView_workoutName);

        retrieveWorkouts();

        RadioButton[] allRadioButtons = {rButton_workout1,rButton_workout2,rButton_workout3,rButton_workout4,rButton_workout5,rButton_workout6};
        for (RadioButton rb : allRadioButtons) {
            rb.setOnClickListener(v -> {
                for (RadioButton otherRb : allRadioButtons) {
                    if (otherRb != rb) {
                        otherRb.setChecked(false); // Uncheck all others
                    }
                }
                if (rb.isChecked()) {
                    selectedWorkout = rb.getText().toString();
                    title.setText(selectedWorkout);
                    populate(m1, m2, m3, unit1, unit2, unit3);
                }
                monitor.getProgress();

            });
        }

    }

    public void populate(TextView metric1, TextView metric2, TextView metric3, EditText unit1, EditText unit2, EditText unit3){
        for (int i = 0; i < workoutList.length(); i++) {
            try {
                if(selectedWorkout.equals(workoutList.getJSONObject(i).getString("name"))){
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
        for (int i = 0; i < workoutList.length(); i++) {
            try {
                if(selectedWorkout.equals(workoutList.getJSONObject(i).getString("name"))){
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
        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constants.ROOT_URL,
                response -> {
                    try{
                        JSONArray jsonArray = new JSONArray(response);
                        workoutList = jsonArray;
                        workout1 = jsonArray.getJSONObject(0).getString("name");
                        workout2 = jsonArray.getJSONObject(1).getString("name");
                        workout3 = jsonArray.getJSONObject(2).getString("name");
                        workout4 = jsonArray.getJSONObject(3).getString("name");
                        workout5 = jsonArray.getJSONObject(4).getString("name");
                        workout6 = jsonArray.getJSONObject(5).getString("name");
                        rButton_workout1.setText(workout1);
                        rButton_workout2.setText(workout2);
                        rButton_workout3.setText(workout3);
                        rButton_workout4.setText(workout4);
                        rButton_workout5.setText(workout5);
                        rButton_workout6.setText(workout6);
                    }catch(JSONException e){
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(context, error.getMessage(), Toast.LENGTH_LONG).show()
        ){
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("action","retrieveWorkouts");
                return params;
            }
        };
        RequestQueue requestQueue = Volley.newRequestQueue(context);
        requestQueue.add(stringRequest);
    }

    private void retrieveWorkouts2(){

        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constants.ROOT_URL,
                response -> {
                    Toast.makeText(context, "graft", Toast.LENGTH_LONG).show();

                    try{
                        JSONArray jsonArray = new JSONArray(response);
                        workoutList = jsonArray;
                    }catch(JSONException e){
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(context, error.getMessage(), Toast.LENGTH_LONG).show()
        ){
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("action","retrieveWorkouts");
                return params;
            }
        };
        RequestQueue requestQueue = Volley.newRequestQueue(context);
        requestQueue.add(stringRequest);
    }
    public String getSelectedWorkout() {
        return selectedWorkout;
    }
    public JSONArray getWorkoutList() {
        return workoutList;
    }
}

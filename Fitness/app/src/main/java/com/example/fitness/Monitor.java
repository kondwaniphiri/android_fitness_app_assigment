package com.example.fitness;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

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
    private Workouts workout;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_monitor);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mButton_logout = findViewById(R.id.button_logout);
        View view  = findViewById(R.id.header);
        View view2 = findViewById(R.id.radioGroup);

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

        mButton_logout.setOnClickListener(this);

        Intent intent = getIntent();
        String username = intent.getStringExtra("username");
        userId = intent.getStringExtra("userId");
        setup = new Setup(view, this, userId, username, "Monitor Progress");
        workout = new Workouts(view2, this, userId, m1, m2, m3, unit1, unit2, unit3, this);

    }

    public void getProgress(){
        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constants.ROOT_URL,
                response -> {
                    try{
                        JSONObject jsonObject = new JSONObject(response);
                        value1.setText(jsonObject.getString("metric1"));
                        value2.setText(jsonObject.getString("metric2"));
                        value3.setText(jsonObject.getString("metric3"));
                        valueCalories.setText(jsonObject.getString("calories"));
                        String goalReached = goalReached(jsonObject.getString("calories"));
                        valueGoalReached.setText(goalReached);
                    }catch(JSONException e){
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(Monitor.this, error.getMessage(), Toast.LENGTH_LONG).show()
        ){
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("action","retrieveProgress");
                params.put("id",userId);
                params.put("workout",workout.getSelectedWorkout());
                return params;
            }
        };
        RequestQueue requestQueue = Volley.newRequestQueue(Monitor.this);
        requestQueue.add(stringRequest);
    }

    public String goalReached(String caloriesBurnt){
        double caloriesB = Double.parseDouble(caloriesBurnt);
        double goal = Double.parseDouble(setup.getGoal());

        if(caloriesB > goal){
            return "Goal Reached";
        }else{
            return "Goal not Reached";
        }

    }


    @Override
    public void onClick(View view){
        if(view == mButton_logout){
            finish();
        }
    }
}
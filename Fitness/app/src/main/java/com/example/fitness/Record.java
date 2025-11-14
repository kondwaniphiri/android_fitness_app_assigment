package com.example.fitness;

import android.app.NotificationManager;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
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


/** @noinspection CallToPrintStackTrace*/
public class Record extends AppCompatActivity implements View.OnClickListener{

    private MaterialButton mButton_logout;
    private String userId;
    private String finalcaloriesBurnt;
    private EditText unit1, unit2, unit3;
    private Workouts workouts;
    private Button buttonSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_record);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        mButton_logout = findViewById(R.id.button_logout);
        buttonSubmit = findViewById(R.id.button_submitButton);
        View view  = findViewById(R.id.header);
        View view2 = findViewById(R.id.radioGroup);

        TextView metric1 = findViewById(R.id.textView_metric1);
        TextView metric2 = findViewById(R.id.textView_metric2);
        TextView metric3 = findViewById(R.id.textView_metric3);
        unit1 = findViewById(R.id.editText_metric1);
        unit2 = findViewById(R.id.editText_metric2);
        unit3 = findViewById(R.id.editText_metric3);

        mButton_logout.setOnClickListener(this);
        buttonSubmit.setOnClickListener(this);
        Intent intent = getIntent();
        String username = intent.getStringExtra("username");
        userId = intent.getStringExtra("userId");

        new Setup(view, this, userId, username, "Record Progress");
        workouts = new Workouts(view2, this, userId,metric1, metric2, metric3, unit1, unit2, unit3);

    }

    private void submitData(){
        if(unit1.getText().toString().isEmpty()||unit2.getText().toString().isEmpty()||unit3.getText().toString().isEmpty()){
            Toast.makeText(this, "Please fill in blanks", Toast.LENGTH_SHORT).show();
        }else if(!validateValues()){
            Toast.makeText(this, "Please enter valid values", Toast.LENGTH_SHORT).show();
        }else{
            double metric1 = Double.parseDouble(unit1.getText().toString().trim());
            double metric2 = Double.parseDouble(unit1.getText().toString().trim());
            double metric3 = Double.parseDouble(unit1.getText().toString().trim());
            finalcaloriesBurnt = calculateCalories(metric1, metric2, metric3);

            StringRequest stringRequest = new StringRequest(Request.Method.POST, Constants.ROOT_URL,
                    response -> {
                        try{
                            JSONObject jsonObject = new JSONObject(response);
                            if(jsonObject.getString("error").equals("false")){
                                Toast.makeText(Record.this,jsonObject.getString("message") , Toast.LENGTH_LONG).show();
                                NotificationCompat.Builder mbuilder = (NotificationCompat.Builder)
                                        new NotificationCompat.Builder(getApplicationContext())
                                                .setContentTitle("New Workout Logged")
                                                                .setContentText("Well done, Keep up the consistency!");
                                NotificationManager notificationManager = (NotificationManager)
                                getSystemService(NOTIFICATION_SERVICE);
                                notificationManager.notify(0,mbuilder.build());

                                unit1.setText("");
                                unit2.setText("");
                                unit3.setText("");
                            }
                        }catch(JSONException e){
                            e.printStackTrace();
                        }
                    },
                    error -> Toast.makeText(Record.this, error.getMessage(), Toast.LENGTH_LONG).show()
            ){
                @Override
                protected Map<String, String> getParams() {
                    Map<String, String> params = new HashMap<>();
                    params.put("action","updateSession");
                    params.put("id",userId);
                    params.put("metric1",unit1.getText().toString().trim());
                    params.put("metric2",unit2.getText().toString().trim());
                    params.put("metric3",unit3.getText().toString().trim());
                    params.put("cal",finalcaloriesBurnt);
                    params.put("workout",workouts.getSelectedWorkout());

                    return params;
                }
            };
            RequestQueue requestQueue = Volley.newRequestQueue(Record.this);
            requestQueue.add(stringRequest);
        }
    }

    private boolean validateValues(){
        try {
            Double.parseDouble(unit1.getText().toString().trim());
            Double.parseDouble(unit2.getText().toString().trim());
            Double.parseDouble(unit3.getText().toString().trim());
            return true;
        }catch (NumberFormatException e){
            return false;
        }
    }
    private String calculateCalories(double m1,double m2, double m3){
        String selectedWorkout = workouts.getSelectedWorkout();
        double caloriesBurnt = 0;
        switch (selectedWorkout) // Switch based on the type of exercise
        {
            case "Walking":
                caloriesBurnt = m1*m2*0.57; // Calculation for walking
                break;
            case "Swimming":
                caloriesBurnt = m1 * m2 * ((6.5 * m3)/200); // Calculation for swimming
                break;
            case "Running":
                caloriesBurnt = m1*m2*1.036; // Calculation for running
                break;
            case "Cycling":
                caloriesBurnt = m1*m2*(m3*(1.0 / 60)); // Calculation for cycling
                break;
            case "Weight Lifting":
                caloriesBurnt = m1*(m2*m3/200); // Calculation for weight lifting
                break;
            case "Rowing":
                caloriesBurnt = m1*(m2*m3/200); // Calculation for rowing
                break;
        }
        return String.valueOf(caloriesBurnt);

    }


    @Override
    public void onClick(View view){
        if(view == mButton_logout){
            finish();
        }

        if(view == buttonSubmit){
            submitData();
        }
    }
}
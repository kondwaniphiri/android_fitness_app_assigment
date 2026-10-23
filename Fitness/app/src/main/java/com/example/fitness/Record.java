package com.example.fitness;

import android.app.NotificationManager;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.util.Log;
import com.google.android.material.button.MaterialButton;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import android.app.NotificationChannel;
import android.os.Build;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;


/** @noinspection CallToPrintStackTrace*/
public class Record extends AppCompatActivity implements View.OnClickListener{

    private FloatingActionButton mButton_logout;
    private String userId;
    private String finalcaloriesBurnt;
    private EditText unit1, unit2, unit3, bodyWeight, durationInput;
    private String pendingRequestId, pendingSignature;
    private Workouts workouts;
    private MaterialButton buttonSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        createNotificationChannel();
        EdgeToEdge.enable(this);
        try {
            setContentView(R.layout.activity_record);
            ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });

            mButton_logout = findViewById(R.id.button_logout);
            buttonSubmit = findViewById(R.id.button_submitButton);
            View view  = findViewById(R.id.header);
            // find the spinner container include; layouts were updated to use workoutSpinnerContainer as the id
            View workoutContainerView = findViewById(R.id.workoutSpinnerContainer);

            TextView metric1 = findViewById(R.id.textView_metric1);
            TextView metric2 = findViewById(R.id.textView_metric2);
            TextView metric3 = findViewById(R.id.textView_metric3);
            unit1 = findViewById(R.id.editText_metric1);
            unit2 = findViewById(R.id.editText_metric2);
            unit3 = findViewById(R.id.editText_metric3);
            bodyWeight = findViewById(R.id.editText_body_weight);
            durationInput = findViewById(R.id.editText_duration);
            bodyWeight.setText(getSharedPreferences("app_prefs",MODE_PRIVATE).getString("body_weight",""));

            // Guard listener registration to avoid NPE if a view is missing
            if(mButton_logout != null) mButton_logout.setOnClickListener(this); else Log.w("Record", "button_logout not found");
            if(buttonSubmit != null) buttonSubmit.setOnClickListener(this); else Log.w("Record", "button_submitButton not found");

            Intent intent = getIntent();
            String username = intent != null ? intent.getStringExtra("username") : null;
            userId = intent != null ? intent.getStringExtra("userId") : null;

            try{
                if(view != null) new Setup(view, this, userId, username, "Record Progress");
                else Log.w("Record", "header view not found; Setup skipped");
            }catch (Exception e){
                Log.e("Record", "Error initializing Setup", e);
                Toast.makeText(this, "Error initializing Setup: "+e.getMessage(), Toast.LENGTH_LONG).show();
            }

            try{
                if(workoutContainerView == null){
                    Toast.makeText(this, "Workouts container not found in layout.", Toast.LENGTH_LONG).show();
                } else {
                    workouts = new Workouts(workoutContainerView, this, userId,metric1, metric2, metric3, unit1, unit2, unit3);
                }
            }catch (Exception e){
                Log.e("Record", "Error initializing Workouts", e);
                Toast.makeText(this, "Error initializing Workouts: "+e.getMessage(), Toast.LENGTH_LONG).show();
            }

        } catch (Exception ex) {
            Log.e("Record", "Unhandled error during onCreate", ex);
            try {
                Toast.makeText(this, "An error occurred: " + ex.getMessage(), Toast.LENGTH_LONG).show();
            } catch (Exception t) {
                // ignore toast failure
            }
            // stop activity to avoid showing half-initialized UI
            finish();
            return;
        }
    }

    private void submitData(){
        // Validate inputs
        if(unit1 == null || unit2 == null || unit3 == null){
            Toast.makeText(this, "Input fields missing", Toast.LENGTH_LONG).show();
            return;
        }

        if(workouts == null || workouts.getSelectedWorkout() == null) {
            Toast.makeText(this,"Select a workout first",Toast.LENGTH_LONG).show();
            return;
        }
        if(!validateValues()){
            Toast.makeText(this, "Enter non-negative metrics, weight (0-500 kg), and duration (0-1440 minutes)", Toast.LENGTH_LONG).show();
            return;
        }

        String m1 = unit1.getText().toString().trim();
        String m2 = unit2.getText().toString().trim();
        String m3 = unit3.getText().toString().trim();

        double kg = WorkoutValues.parse(bodyWeight.getText().toString());
        double minutes = WorkoutValues.parse(durationInput.getText().toString());
        final String calories = String.format(java.util.Locale.US,"%.2f",
                CalorieCalculator.estimate(workouts.getSelectedWorkout(),kg,minutes));
        getSharedPreferences("app_prefs",MODE_PRIVATE).edit().putString("body_weight",bodyWeight.getText().toString()).apply();

        String selectedFinal = null;
        try{ if(workouts != null) selectedFinal = workouts.getSelectedWorkout(); }catch(Exception e){ Log.w("Record","Error fetching selected workout", e); }

        Map<String,String> params = new HashMap<>();
        params.put("action","updateSession");
        params.put("id", userId != null ? userId : "");
        params.put("metric1", m1);
        params.put("metric2", m2);
        params.put("metric3", m3);
        params.put("cal", calories);
        if(selectedFinal != null) params.put("workout", selectedFinal);
        params.put("body_weight",String.valueOf(kg));
        params.put("duration_minutes",String.valueOf(minutes));
        String signature = selectedFinal + "|" + m1 + "|" + m2 + "|" + m3 + "|" + kg + "|" + minutes;
        if (!signature.equals(pendingSignature)) {
            pendingSignature = signature;
            pendingRequestId = java.util.UUID.randomUUID().toString();
        }
        params.put("request_id",pendingRequestId);
        buttonSubmit.setEnabled(false);

        NetworkHelper.post(Record.this, params, response -> {
            buttonSubmit.setEnabled(true);
            try{
                JSONObject jsonObject = new JSONObject(response);
                if(jsonObject.optBoolean("error")) {
                    Toast.makeText(this,jsonObject.optString("message","Could not save workout"),Toast.LENGTH_LONG).show();
                    return;
                }
                if(!jsonObject.optBoolean("error")){
                    Toast.makeText(Record.this,jsonObject.getString("message") , Toast.LENGTH_LONG).show();

                    NotificationCompat.Builder mbuilder = new NotificationCompat.Builder(getApplicationContext(), "workout_channel")
                            .setSmallIcon(R.drawable.baseline_logout_24)
                            .setContentTitle("New Workout Logged")
                            .setContentText("Well done, Keep up the consistency!")
                            .setPriority(NotificationCompat.PRIORITY_DEFAULT);
                    NotificationManagerCompat notificationManager = NotificationManagerCompat.from(getApplicationContext());
                    boolean canNotify = true;
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                            canNotify = false;
                        }
                    } else {
                        canNotify = NotificationManagerCompat.from(getApplicationContext()).areNotificationsEnabled();
                    }
                    if (canNotify) {
                        notificationManager.notify(1001, mbuilder.build());
                    }

                    unit1.setText("");
                    unit2.setText("");
                    unit3.setText("");
                    durationInput.setText("");
                    pendingSignature = null;
                    pendingRequestId = null;
                }
            }catch(JSONException e){
                e.printStackTrace();
            }
        }, error -> {
            buttonSubmit.setEnabled(true);
            Toast.makeText(Record.this, error.getMessage(), Toast.LENGTH_LONG).show();
        });
    }

    private void createNotificationChannel() {
        // Create the NotificationChannel, required for Android O+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Workout Channel";
            String description = "Notifications for workout logging";
            int importance = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel("workout_channel", name, importance);
            channel.setDescription(description);
            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if(notificationManager != null) notificationManager.createNotificationChannel(channel);
        }
    }

    private boolean validateValues(){
        try {
            WorkoutValues.parse(unit1.getText().toString());
            WorkoutValues.parse(unit2.getText().toString());
            WorkoutValues.parse(unit3.getText().toString());
            double kg = WorkoutValues.parse(bodyWeight.getText().toString());
            double minutes = WorkoutValues.parse(durationInput.getText().toString());
            return kg > 0 && kg <= 500 && minutes > 0 && minutes <= 1440;
        }catch (NumberFormatException e){
            return false;
        }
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

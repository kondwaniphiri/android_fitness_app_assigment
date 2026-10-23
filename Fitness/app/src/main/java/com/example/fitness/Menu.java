package com.example.fitness;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;
import java.util.concurrent.TimeUnit;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import android.content.SharedPreferences;
import android.widget.TextView;

public class Menu extends AppCompatActivity implements View.OnClickListener{


    private MaterialButton button_recordActivites, button_monitorProgress, button_viewWorkouts;
    private FloatingActionButton mButton_logout;
    private MaterialButton btnSetReminder;
    // high-contrast toggle removed; leaving prefs for other uses
    private String username, userId;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_menu);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        mButton_logout = findViewById(R.id.button_logout);
    btnSetReminder = findViewById(R.id.btn_set_reminder);
        button_monitorProgress = findViewById(R.id.button_monitorProgress);
        button_recordActivites = findViewById(R.id.button_recordActivities);
        button_viewWorkouts = findViewById(R.id.button_viewWorkouts);
    prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        View view  = findViewById(R.id.header);

        button_recordActivites.setOnClickListener(this);
        button_monitorProgress.setOnClickListener(this);
        button_viewWorkouts.setOnClickListener(this);
        mButton_logout.setOnClickListener(this);
    btnSetReminder.setOnClickListener(this);
        findViewById(R.id.button_gps).setOnClickListener(v -> {
            Intent trackingIntent=new Intent(this,TrackingActivity.class);
            trackingIntent.putExtra("userId",userId);
            startActivity(trackingIntent);
        });
        // high-contrast toggle removed from UI

        Intent intent = getIntent();
        username = intent.getStringExtra("username");
        userId = intent.getStringExtra("userId");
        new Setup(view, this, userId, username, "Menu");
        // Debug: allow long-pressing the header title to set an override endpoint for NetworkHelper
        try{
            TextView title = view.findViewById(R.id.textView_menuTitle);
            if(title != null){
                title.setOnLongClickListener(v -> {
                    showOverrideUrlDialog();
                    return true;
                });
            }
        }catch(Throwable t){
            // ignore
        }
        // previously applied high-contrast here; toggle removed

    }

    private void showOverrideUrlDialog(){
        Dialog d = new Dialog(this);
        d.setContentView(R.layout.popup_input);
        d.setTitle("Set override URL (debug)");
        TextView label = d.findViewById(R.id.textView_exit);
        android.widget.EditText input = d.findViewById(R.id.editTextInput);
        MaterialButton submit = d.findViewById(R.id.button_submitButton);
        label.setText("Cancel");
        label.setOnClickListener(v -> d.dismiss());
        String current = prefs.getString("override_root_url", "");
        input.setText(current);
        submit.setOnClickListener(v -> {
            String val = input.getText().toString().trim();
            prefs.edit().putString("override_root_url", val).apply();
            Toast.makeText(this, "Override URL saved", Toast.LENGTH_SHORT).show();
            d.dismiss();
        });
        d.show();
    }

    // applyContrastMode removed along with the high-contrast toggle UI


    @Override
    public void onClick(View view){
        if(view == mButton_logout){
            new AlertDialog.Builder(this)
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to logout?")
                    .setNegativeButton("Yes", (dialog, which) -> {
                        Toast.makeText(this, "Bye "+username, Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setPositiveButton("No", (dialog, which) -> dialog.dismiss())
                    .show();
        }
        if(view == button_monitorProgress){
            Intent intent = new Intent(Menu.this, Monitor.class);
            intent.putExtra("userId", userId);
            intent.putExtra("username", username);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        }
        if(view == button_recordActivites){
            Intent intent = new Intent(Menu.this, Record.class);
            intent.putExtra("userId", userId);
            intent.putExtra("username", username);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        }
        if(view == button_viewWorkouts){
            Intent intent = new Intent(Menu.this, ViewWorkouts.class);
            intent.putExtra("userId", userId);
            intent.putExtra("username", username);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        }
        if(view == btnSetReminder){
            // schedule a daily reminder using WorkManager
            PeriodicWorkRequest workRequest = new PeriodicWorkRequest.Builder(ReminderWorker.class, 24, TimeUnit.HOURS).build();
            WorkManager.getInstance(this).enqueueUniquePeriodicWork("daily_reminder", ExistingPeriodicWorkPolicy.REPLACE, workRequest);
            Toast.makeText(this, "Daily reminder set", Toast.LENGTH_SHORT).show();
        }

    }


}

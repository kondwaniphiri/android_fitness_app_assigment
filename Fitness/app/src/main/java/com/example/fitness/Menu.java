package com.example.fitness;

import android.app.Dialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

public class Menu extends AppCompatActivity implements View.OnClickListener{


    private Button button_recordActivites, button_monitorProgress, button_viewWorkouts;
    private FloatingActionButton mButton_logout;
    private String username, userId;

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
        button_monitorProgress = findViewById(R.id.button_monitorProgress);
        button_recordActivites = findViewById(R.id.button_recordActivities);
        button_viewWorkouts = findViewById(R.id.button_viewWorkouts);
        View view  = findViewById(R.id.header);

        button_recordActivites.setOnClickListener(this);
        button_monitorProgress.setOnClickListener(this);
        button_viewWorkouts.setOnClickListener(this);
        mButton_logout.setOnClickListener(this);

        Intent intent = getIntent();
        username = intent.getStringExtra("username");
        userId = intent.getStringExtra("userId");
        new Setup(view, this, userId, username, "Menu");

    }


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

    }


}
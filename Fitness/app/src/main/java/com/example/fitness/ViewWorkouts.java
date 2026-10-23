package com.example.fitness;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import org.json.JSONArray;
import org.json.JSONException;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ViewWorkouts extends AppCompatActivity implements View.OnClickListener{

    public JSONArray workoutList;
    public String username, userId;
    public List<Items> items;
    public FloatingActionButton goToMonitor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_view_workouts);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        goToMonitor = findViewById(R.id.goToMonitor);
        goToMonitor.setOnClickListener(this);
        Intent intent = getIntent();
        username = intent.getStringExtra("username");
        userId = intent.getStringExtra("userId");

        retrieveWorkouts();

    // apply saved high-contrast preference
    boolean highContrast = getSharedPreferences("app_prefs", MODE_PRIVATE).getBoolean("high_contrast", false);
    UIUtils.applyHighContrast(this, highContrast);

    }

    private void Setup() {
        try{
            RecyclerView recyclerView = findViewById(R.id.recyclerView);
            if(recyclerView == null){
                Toast.makeText(this, "RecyclerView not found in layout", Toast.LENGTH_LONG).show();
                return;
            }

            items = new ArrayList<>();
            recyclerView.setLayoutManager(new LinearLayoutManager(this));
            final MyAdapter adapter = new MyAdapter(this, items);
            recyclerView.setAdapter(adapter);

            if(workoutList == null) {
                // nothing to show
                return;
            }

            for (int i = 0; i < workoutList.length(); i++) {
                org.json.JSONObject obj = workoutList.optJSONObject(i);
                if(obj == null) continue;
                String name = obj.optString("name", "");
                String metric1 = " - " + obj.optString("metric1", "") + " - ";
                String metric2 = " - " + obj.optString("metric2", "") + " - ";
                String metric3 = " - " + obj.optString("metric3", "") + " - ";
                items.add(new Items(name, metric1, metric2, metric3));
            }

            adapter.notifyDataSetChanged();
        }catch(Exception e){
            e.printStackTrace();
            Toast.makeText(this, "Error loading workouts: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void retrieveWorkouts(){
        Map<String,String> params = new HashMap<>();
        params.put("action","retrieveWorkouts");
        NetworkHelper.post(this, params, response -> {
            try{
                workoutList = new JSONArray(response);
                Setup();
            }catch(JSONException e){
                e.printStackTrace();
            }
        }, error -> Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show());
    }

    @Override
    public void onClick(View view){

        if(view == goToMonitor){
            Intent intent = new Intent(ViewWorkouts.this, Monitor.class);
            intent.putExtra("userId", userId);
            intent.putExtra("username", username);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        }


    }

}
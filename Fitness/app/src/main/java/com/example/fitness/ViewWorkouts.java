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

    }

    private void Setup() throws JSONException {
        RecyclerView recyclerView = findViewById(R.id.recyclerView);
        items = new ArrayList<>();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(new MyAdapter(getApplicationContext(),items));

        for (int i = 0; i < workoutList.length(); i++) {
            String name = workoutList.getJSONObject(i).getString("name");
            String metric1 =" - "+ workoutList.getJSONObject(i).getString("metric1")+" - ";
            String metric2 = " - "+workoutList.getJSONObject(i).getString("metric2")+" - ";
            String metric3 = " - "+workoutList.getJSONObject(i).getString("metric3")+" - ";
            items.add(new Items(name, metric1,metric2,metric3));
        }
    }

    private void retrieveWorkouts(){
        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constants.ROOT_URL,
                response -> {

                    try{
                        workoutList = new JSONArray(response);
                        Setup();

                    }catch(JSONException e){
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(this, error.getMessage(), Toast.LENGTH_LONG).show()
        ){
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("action","retrieveWorkouts");
                return params;
            }
        };
        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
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
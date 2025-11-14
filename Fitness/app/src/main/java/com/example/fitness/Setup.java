package com.example.fitness;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.ContextCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;

public class Setup {
    private final TextView textView_goal;
    private final String userId;
    private String goal;
    private final Context context;

    public Setup(View view, Context context, String id, String username, String title){
        this.userId = id;
        this.context = context;

        TextView textView_username = view.findViewById(R.id.textView_menuUsername);
        textView_goal = view.findViewById(R.id.textView_menu_goal);
        TextView textView_calendar = view.findViewById(R.id.textView_menuCalendar);
        MaterialButton mButton_setGoal = view.findViewById(R.id.button_setGoal);
        TextView textViewTitle = view.findViewById(R.id.textView_menuTitle);

        Date date =  new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        String finalDate = sdf.format(date);

        callGoal();
        textView_username.setText(username);
        textView_calendar.setText(finalDate);
        textViewTitle.setText(title);


        mButton_setGoal.setOnClickListener(v -> setGoal());

    }

    private void callGoal(){
        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constants.ROOT_URL,
                response -> {
                    try{
                        JSONObject jsonObject = new JSONObject(response);
                        JSONArray data = jsonObject.getJSONArray("data");
                        JSONObject oneLine = data.getJSONObject(0);
                        String retrievedGoal = oneLine.getString("goal");
                            textView_goal.setText(String.format("Goal: %s Kcal", retrievedGoal));
                            goal = retrievedGoal;
                    }catch(JSONException e){
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(context, error.getMessage(), Toast.LENGTH_LONG).show()
        ){
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("action","retrieveGoal");
                params.put("id",userId);
                return params;
            }
        };
        RequestQueue requestQueue = Volley.newRequestQueue(context);
        requestQueue.add(stringRequest);
    }

    private void setGoal(){
        Activity activity = (Activity) context;
        Dialog dialog;
        dialog = new Dialog(activity);
        dialog.setContentView(R.layout.popup_input);
        Objects.requireNonNull(dialog.getWindow()).setLayout(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialog.getWindow().setBackgroundDrawable(
                ContextCompat.getDrawable(context, R.drawable.dialog_bg)
        );
        dialog.setCancelable(false);
        Button button_submit = dialog.findViewById(R.id.button_submitButton);
        EditText editText_exit = dialog.findViewById(R.id.editTextInput);
        TextView textView_exit = dialog.findViewById(R.id.textView_exit);
        dialog.show();
        textView_exit.setOnClickListener(v -> dialog.dismiss());

        button_submit.setOnClickListener(v -> {
            sendGoal(editText_exit.getText().toString().trim());

            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                Activity activity1 = (Activity) context; // Cast context to Activity
                Intent intent = activity1.getIntent();
                activity1.finish();
                activity1.overridePendingTransition(0, 0);
                activity1.startActivity(intent);
                activity1.overridePendingTransition(0, 0);

                dialog.dismiss();
            }, 2000);
        });

    }

    private void sendGoal(String newGoal){
        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constants.ROOT_URL,
                response -> {
                    try{
                        JSONObject jsonObject = new JSONObject(response);
                        if(jsonObject.getString("error").equals("false")){
                            Toast.makeText(context,jsonObject.getString("message") , Toast.LENGTH_LONG).show();
                        }
                    }catch(JSONException e){
                        e.printStackTrace();
                    }
                },
                error -> Toast.makeText(context, error.getMessage(), Toast.LENGTH_LONG).show()
        ){
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("action","updateGoal");
                params.put("id",userId);
                params.put("goal",newGoal);
                return params;
            }
        };
        RequestQueue requestQueue = Volley.newRequestQueue(context);
        requestQueue.add(stringRequest);
    }

    public String getGoal() {
        return goal;
    }


}

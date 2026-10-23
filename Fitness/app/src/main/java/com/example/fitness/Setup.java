package com.example.fitness;

import android.app.Activity;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.ViewGroup;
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
    MaterialButton mButton_setGoal = view.findViewById(R.id.button_setGoal);
        TextView textViewTitle = view.findViewById(R.id.textView_menuTitle);

        callGoal();
        textView_username.setText(username);
    // removed calendar display per design
        textViewTitle.setText(title);


    if(mButton_setGoal != null) mButton_setGoal.setOnClickListener(v -> setGoal());

    }

    private void callGoal(){
        Map<String, String> params = new HashMap<>();
        params.put("action","retrieveGoal");
        params.put("id",userId);

        NetworkHelper.post(context, params, response -> {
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
        }, error -> Toast.makeText(context, error.getMessage(), Toast.LENGTH_LONG).show());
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
        MaterialButton button_submit = dialog.findViewById(R.id.button_submitButton);
        EditText editText_exit = dialog.findViewById(R.id.editTextInput);
        TextView textView_exit = dialog.findViewById(R.id.textView_exit);
        dialog.show();
        textView_exit.setOnClickListener(v -> dialog.dismiss());

        button_submit.setOnClickListener(v -> {
            try { WorkoutValues.parse(editText_exit.getText().toString()); }
            catch (NumberFormatException e) { editText_exit.setError("Enter a non-negative calorie goal"); return; }
            sendGoal(editText_exit.getText().toString().trim(),dialog);

        });

    }

    private void sendGoal(String newGoal,Dialog dialog){
        Map<String, String> params = new HashMap<>();
        params.put("action","updateGoal");
        params.put("id",userId);
        params.put("goal",newGoal);

        NetworkHelper.post(context, params, response -> {
            try{
                JSONObject jsonObject = new JSONObject(response);
                if(jsonObject.getString("error").equals("false")){
                    Toast.makeText(context,jsonObject.getString("message"),Toast.LENGTH_LONG).show();
                    goal=newGoal;
                    textView_goal.setText("Goal: "+newGoal+" kcal");
                    dialog.dismiss();
                    if(context instanceof Monitor) ((Monitor)context).getProgress();
                }
            }catch(JSONException e){
                e.printStackTrace();
            }
        }, error -> Toast.makeText(context, error.getMessage(), Toast.LENGTH_LONG).show());
    }

    public String getGoal() {
        return goal;
    }


}

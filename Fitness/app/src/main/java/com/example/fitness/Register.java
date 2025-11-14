package com.example.fitness;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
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

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;

public class Register extends AppCompatActivity implements View.OnClickListener{

    private EditText editText_username,editText_password1, editText_password2;
    private Button button_register;
    private TextView link_login;
    private ProgressDialog progressDialog;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        editText_username = findViewById(R.id.editText_username);
        editText_password1 = findViewById(R.id.editText_password1);
        editText_password2 = findViewById(R.id.editText_password2);
        CheckBox checkBox_showPassword = findViewById(R.id.checkBox_showPassword);
        button_register = findViewById(R.id.button_register);
        link_login = findViewById(R.id.link_login);
        progressDialog = new ProgressDialog(this);
//
        checkBox_showPassword.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    if (isChecked) {
                        // Show password
                        editText_password1.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                        editText_password2.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    } else {
                        // Hide password
                        editText_password1.setTransformationMethod(PasswordTransformationMethod.getInstance());
                        editText_password2.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    }
        });

        link_login.setOnClickListener(this);
        button_register.setOnClickListener(this);

    }

public void register(){
    final String username = editText_username.getText().toString().trim();
    final String password = editText_password1.getText().toString().trim();
    progressDialog.setMessage("Registering User");
    progressDialog.show();
    StringRequest stringRequest = new StringRequest(Request.Method.POST, Constants.ROOT_URL,
            response -> {
                progressDialog.dismiss();
                try{
                    JSONObject jsonObject = new JSONObject(response);

                    Toast.makeText(getApplicationContext(), jsonObject.getString("message"), Toast.LENGTH_LONG).show();

                    if(jsonObject.getString("error").equals("false")){
                        editText_password1.setText("");
                        editText_password2.setText("");
                        editText_username.setText("");
                        addProgress(jsonObject.getString("id"));
                        Toast.makeText(getApplicationContext(), jsonObject.getString("message"), Toast.LENGTH_LONG).show();
                        // Code to run after delay
                        new Handler(Looper.getMainLooper()).postDelayed(this::finish, 2000);


                    }else if(jsonObject.getString("error").equals("true")){
                        Toast.makeText(getApplicationContext(), jsonObject.getString("message"), Toast.LENGTH_LONG).show();
                        editText_password1.setText("");
                        editText_password2.setText("");
                        editText_username.setText("");
                    }
                }catch(JSONException e){
                    e.printStackTrace();
                }
            },
            error -> {
                progressDialog.hide();
                Toast.makeText(getApplicationContext(), error.getMessage(), Toast.LENGTH_LONG).show();
            }
    ){
        @Override
        protected Map<String, String> getParams() {
            Map<String, String> params = new HashMap<>();
            params.put("action","register");
            params.put("username",username);
            params.put("password",password);
            return params;
        }
    };
    RequestQueue requestQueue = Volley.newRequestQueue(this);
    requestQueue.add(stringRequest);
}
    private void addProgress(String id){
        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constants.ROOT_URL,
                response -> {
                },
                error -> Toast.makeText(getApplicationContext(), error.getMessage(), Toast.LENGTH_LONG).show()
        ){
            @Override
            protected Map<String, String> getParams() {
                Map<String, String> params = new HashMap<>();
                params.put("action","addSession");
                params.put("id",id);
                return params;
            }
        };
        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }




    @Override
    public void onClick(View view){
        if(view == link_login){
            finish();
        }
        if(view == button_register){
            if(editText_username.getText().toString().isEmpty() || editText_password1.getText().toString().isEmpty() || editText_password2.getText().toString().isEmpty()){
                Toast.makeText(getApplicationContext(), "Please fill in the blanks", Toast.LENGTH_LONG).show();
            }else if(editText_password1.getText().toString().equals(editText_password2.getText().toString())){
                register();
            }else{
                Toast.makeText(getApplicationContext(), "Passwords do not match", Toast.LENGTH_LONG).show();
            }
        }
    }
}
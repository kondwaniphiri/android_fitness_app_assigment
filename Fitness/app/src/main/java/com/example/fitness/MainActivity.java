package com.example.fitness;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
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

public class MainActivity extends AppCompatActivity implements View.OnClickListener{

private EditText edit_username, edit_password;
    private Button button_login;
private TextView link_register;
private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        edit_username = findViewById(R.id.editText_username);
        edit_password = findViewById(R.id.editText_password);
        CheckBox checkBox_showPassword = findViewById(R.id.checkBox_showPassword);
        button_login = findViewById(R.id.button_login);
        link_register = findViewById(R.id.link_register);
        progressDialog = new ProgressDialog(this);


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        checkBox_showPassword.setOnCheckedChangeListener((buttonView, isChecked) -> {
                    if (isChecked) {
                        // Show password
                        edit_password.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                    } else {
                        // Hide password
                        edit_password.setTransformationMethod(PasswordTransformationMethod.getInstance());
                    }
        });

        button_login.setOnClickListener(this);
        link_register.setOnClickListener(this);
    }



    private void login(){
        final String username = edit_username.getText().toString().trim();
        final String password = edit_password.getText().toString().trim();
        progressDialog.setMessage("Logging in");
        progressDialog.show();
        StringRequest stringRequest = new StringRequest(Request.Method.POST, Constants.ROOT_URL,
                response -> {
                    progressDialog.dismiss();
                    try {
                        JSONObject jsonObject = new JSONObject(response);
                        if (jsonObject.getString("login").equals("true")) {
                            edit_password.setText("");
                            edit_username.setText("");
                            Intent intent = new Intent(MainActivity.this, Menu.class);
                            intent.putExtra("userId", jsonObject.getString("id"));
                            intent.putExtra("username", jsonObject.getString("username"));
                            startActivity(intent);
                        }
                        Toast.makeText(getApplicationContext(), jsonObject.getString("message"), Toast.LENGTH_LONG).show();
                    } catch (JSONException e) {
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
                params.put("action","login");
                params.put("username",username);
                params.put("password",password);
                return params;
            }
        };
        RequestQueue requestQueue = Volley.newRequestQueue(this);
        requestQueue.add(stringRequest);
    }

    @Override
    public void onClick(View view){
        if(view == link_register){
            edit_password.setText("");
            edit_username.setText("");
            startActivity(new Intent(this, Register.class));
        }
        if(view == button_login){
            if(edit_username.getText().toString().isEmpty() || edit_password.getText().toString().isEmpty()){
                Toast.makeText(getApplicationContext(), "Please fill in the blanks", Toast.LENGTH_LONG).show();
            }else {
                login();
            }
        }
    }

}
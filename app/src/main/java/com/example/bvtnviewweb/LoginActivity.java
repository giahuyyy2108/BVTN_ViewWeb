package com.example.bvtnviewweb;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class LoginActivity extends AppCompatActivity {


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        EditText username = findViewById(R.id.userName);
        EditText password = findViewById(R.id.password);
        Button btnLogin = findViewById(R.id.btn_login);


        btnLogin.setOnClickListener(v -> {
            String user = username.getText().toString();
            String pass = password.getText().toString();

            if (java.util.Objects.equals(user, "admin") && java.util.Objects.equals(pass, "123123")) {
                Toast.makeText(LoginActivity.this,R.string.login_success,Toast.LENGTH_SHORT).show();
                startActivity(new Intent(LoginActivity.this,MainActivity.class));
                finish();
            } else {
                Toast.makeText(LoginActivity.this,R.string.login_failure,Toast.LENGTH_SHORT).show();
            }
        });
    }
}
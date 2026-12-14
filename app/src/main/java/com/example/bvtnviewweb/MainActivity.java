package com.example.bvtnviewweb;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity {

    public static final String SHARED_PREFS = "sharedPrefs";
    private static final String TEXT = "text";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        //Ánh xạ View
        EditText edtA = findViewById(R.id.url);
        Button btnSave = findViewById(R.id.btn_save);
        edtA.setText(getSharedPreferences(SHARED_PREFS,MODE_PRIVATE).getString(TEXT,""));
        btnSave.setOnClickListener(view -> {
            String data = edtA.getText().toString();

            SharedPreferences sharedPreferences = getSharedPreferences(SHARED_PREFS,MODE_PRIVATE);
            SharedPreferences.Editor editor = sharedPreferences.edit();

            editor.putString(TEXT,data);

            editor.apply();

            Toast.makeText(MainActivity.this,R.string.settings_saved,Toast.LENGTH_SHORT).show();


            Intent intent = new Intent(MainActivity.this, ViewActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TASK | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}
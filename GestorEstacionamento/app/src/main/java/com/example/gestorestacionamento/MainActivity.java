package com.example.gestorestacionamento;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Button bntEntrar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        bntEntrar =findViewById(R.id.btnEntrar);

        bntEntrar.setOnClickListener(view -> {

            Intent intent = new Intent(MainActivity.this, VagasGestorActivity.class);
            startActivity(intent);

        });
    }
}
package com.example.usuarioestacionamento;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    EditText editTelefone;
    Button btnEntrar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTelefone = findViewById(R.id.editTelefone);
        btnEntrar = findViewById(R.id.btnEntrar);

        btnEntrar.setOnClickListener(view -> {
            String telefone = editTelefone.getText().toString().trim();

            if (!telefone.matches("\\d{10,11}")) {
                Toast.makeText(MainActivity.this,
                        "Digite um telefone válido (10 ou 11 dígitos)",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            Intent intent = new Intent(MainActivity.this, VagasActivity.class);
            intent.putExtra("telefone", telefone);
            startActivity(intent);
        });
    }
}
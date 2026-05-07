package com.example.usuarioestacionamento;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class ReservaActivity extends AppCompatActivity {

    FirebaseFirestore db;
    int vaga;
    String telefone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reserva);

        db = FirebaseFirestore.getInstance();

        vaga = getIntent().getIntExtra("vaga", -1);
        telefone = getIntent().getStringExtra("telefone");

        TextView txtVaga = findViewById(R.id.txtVaga);
        EditText editPlaca = findViewById(R.id.editPlaca);
        EditText editHoras = findViewById(R.id.editHoras);
        Button btnConfirmar = findViewById(R.id.btnConfirmar);

        txtVaga.setText("Vaga " + vaga);

        btnConfirmar.setOnClickListener(v -> {

            String placa = editPlaca.getText().toString();
            int horas = Integer.parseInt(editHoras.getText().toString());

            db.collection("config")
                    .document("sistema")
                    .get()
                    .addOnSuccessListener(doc -> {

                        int valorHora = doc.getLong("valor_hora").intValue();
                        int valor = horas * valorHora;

                        Map<String, Object> reserva = new HashMap<>();
                        reserva.put("vaga_id", vaga);
                        reserva.put("telefone_usuario", telefone);
                        reserva.put("placa", placa);
                        reserva.put("duracao", horas);
                        reserva.put("valor", valor);
                        reserva.put("esta_ativa", true);

                        db.collection("reservas").add(reserva);

                        db.collection("vagas")
                                .whereEqualTo("numero", vaga)
                                .get()
                                .addOnSuccessListener(query -> {
                                    query.getDocuments().get(0).getReference()
                                            .update("esta_ocupada", true);
                                });

                        Toast.makeText(this, "Reserva feita!", Toast.LENGTH_SHORT).show();
                        finish();
                    });
        });
    }
}

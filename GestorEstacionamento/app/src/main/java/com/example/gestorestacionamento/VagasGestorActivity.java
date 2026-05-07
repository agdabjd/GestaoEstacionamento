package com.example.gestorestacionamento;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Collections;
import java.util.List;

public class VagasGestorActivity extends AppCompatActivity {

    FirebaseFirestore db;
    LinearLayout colunaEsquerda;
    LinearLayout colunaDireita;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vagas_gestor);

        db = FirebaseFirestore.getInstance();

        colunaEsquerda = findViewById(R.id.colunaEsquerda);
        colunaDireita = findViewById(R.id.colunaDireita);

        Button btnFinanceiro = findViewById(R.id.btnFinanceiro);

        btnFinanceiro.setOnClickListener(v -> {
            Intent intent = new Intent(this, FinanceiroActivity.class);
            startActivity(intent);
        });

        carregarVagas();
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarVagas();
    }

    private void carregarVagas() {

        db.collection("vagas")
                .addSnapshotListener((value, error) -> {

                    colunaEsquerda.removeAllViews();
                    colunaDireita.removeAllViews();

                    List<DocumentSnapshot> lista = value.getDocuments();

                    Collections.sort(lista, (a, b) -> {
                        int n1 = a.getLong("numero").intValue();
                        int n2 = b.getLong("numero").intValue();
                        return Integer.compare(n1, n2);
                    });

                    for (DocumentSnapshot doc : lista) {

                        int numero = doc.getLong("numero").intValue();
                        boolean ocupada = doc.getBoolean("esta_ocupada");

                        Button btn = new Button(this);

                        btn.setText("Vaga " + numero);

                        LinearLayout.LayoutParams params =
                                new LinearLayout.LayoutParams(250, 180);

                        params.setMargins(10, 20, 10, 20);

                        btn.setLayoutParams(params);

                        btn.setTextColor(Color.WHITE);
                        btn.setTextSize(16);

                        if (ocupada) {
                            btn.setBackgroundColor(Color.RED);
                        } else {
                            btn.setBackgroundColor(Color.rgb(33, 150, 243));
                        }

                        btn.setOnClickListener(v -> {

                            if (ocupada) {

                                new AlertDialog.Builder(this)
                                        .setTitle("Liberar vaga")
                                        .setMessage("Deseja liberar a vaga " + numero + "?")

                                        .setPositiveButton("Sim", (dialog, which) -> {
                                            liberarVaga(numero);
                                        })

                                        .setNegativeButton("Não", null)

                                        .show();
                            }
                        });

                        if (numero <= 5) {
                            colunaEsquerda.addView(btn);
                        } else {
                            colunaDireita.addView(btn);
                        }
                    }
                });
    }

    private void liberarVaga(int numeroVaga) {

        db.collection("reservas")
                .whereEqualTo("vaga_id", numeroVaga)
                .whereEqualTo("esta_ativa", true)
                .get()

                .addOnSuccessListener(query -> {

                    if (!query.isEmpty()) {

                        DocumentSnapshot reserva =
                                query.getDocuments().get(0);

                        int valor =
                                reserva.getLong("valor").intValue();

                        reserva.getReference()
                                .update("esta_ativa", false);

                        db.collection("vagas")
                                .whereEqualTo("numero", numeroVaga)
                                .get()

                                .addOnSuccessListener(vagas -> {

                                    vagas.getDocuments()
                                            .get(0)
                                            .getReference()
                                            .update("esta_ocupada", false);
                                });

                        db.collection("config")
                                .document("sistema")
                                .get()

                                .addOnSuccessListener(config -> {

                                    int totalAtual =
                                            config.getLong("total_faturado")
                                                    .intValue();

                                    int novoTotal =
                                            totalAtual + valor;

                                    config.getReference()
                                            .update("total_faturado", novoTotal);

                                    Toast.makeText(
                                            this,
                                            "Vaga liberada!",
                                            Toast.LENGTH_SHORT
                                    ).show();
                                });
                    }
                });
    }
}
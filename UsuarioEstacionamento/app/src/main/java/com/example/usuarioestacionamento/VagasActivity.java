package com.example.usuarioestacionamento;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class VagasActivity extends AppCompatActivity {

    FirebaseFirestore db;
    LinearLayout colunaEsquerda, colunaDireita;
    String telefoneUsuario;
    TextView txtValorAtual;
    TextView txtTelefone;
    Set<Integer> vagasDoUsuario = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_vagas);

        db = FirebaseFirestore.getInstance();
        colunaEsquerda = findViewById(R.id.colunaEsquerda);
        colunaDireita = findViewById(R.id.colunaDireita);
        txtTelefone = findViewById(R.id.txtTelefone);
        txtValorAtual = findViewById(R.id.txtValorAtual);

        telefoneUsuario = getIntent().getStringExtra("telefone");
        txtTelefone.setText("Telefone: " + telefoneUsuario);
        carregarValorHora();

        buscarReservaDoUsuario(() -> carregarVagas());
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarValorHora();
        buscarReservaDoUsuario(() -> carregarVagas());
    }

    private void carregarVagas() {

        db.collection("vagas").addSnapshotListener((value, error) -> {

            colunaEsquerda.removeAllViews();
            colunaDireita.removeAllViews();

            List<DocumentSnapshot> lista = value.getDocuments();

            Collections.sort(lista, (a, b) -> {
                int n1 = a.getLong("numero").intValue();
                int n2 = b.getLong("numero").intValue();
                return Integer.compare(n1, n2);
            });

            Button[] botoes = new Button[10];

            for (DocumentSnapshot doc : lista) {
                int numero = doc.getLong("numero").intValue();
                boolean ocupada = doc.getBoolean("esta_ocupada");

                Button btn = new Button(this);
                btn.setText("Vaga " + String.valueOf(numero));

                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                        250, 180
                );
                params.setMargins(10, 20, 10, 20);

                btn.setLayoutParams(params);

                btn.setTextColor(Color.BLACK);
                btn.setTextSize(16);

                if (vagasDoUsuario.contains(numero)) {
                    btn.setBackgroundColor(Color.YELLOW);
                    btn.setEnabled(false);

                } else if (ocupada) {
                    btn.setBackgroundColor(Color.GRAY);
                    btn.setEnabled(false);

                } else {
                    btn.setBackgroundColor(Color.GREEN);
                }

                btn.setOnClickListener(v -> {
                    if (!ocupada) {
                        Intent intent = new Intent(VagasActivity.this, ReservaActivity.class);
                        intent.putExtra("vaga", numero);
                        intent.putExtra("telefone", telefoneUsuario);
                        startActivity(intent);
                    }
                });

                if (numero <= 5) {
                    colunaEsquerda.addView(btn);
                } else {
                    colunaDireita.addView(btn);
                }

                botoes[numero - 1] = btn;
            }


        });
    }

    private void buscarReservaDoUsuario(Runnable callback) {

        db.collection("reservas")
                .whereEqualTo("telefone_usuario", telefoneUsuario)
                .whereEqualTo("esta_ativa", true)
                .get()
                .addOnSuccessListener(query -> {

                    vagasDoUsuario.clear();

                    for (DocumentSnapshot doc : query.getDocuments()) {
                        int vaga = doc.getLong("vaga_id").intValue();
                        vagasDoUsuario.add(vaga);
                    }

                    callback.run();
                });
    }

    private void carregarValorHora() {

        db.collection("config")
                .document("sistema")
                .get()

                .addOnSuccessListener(doc -> {

                    int valorHora =
                            doc.getLong("valor_hora").intValue();

                    txtValorAtual.setText(
                            "Valor da hora: R$ " + valorHora
                    );
                });
    }
}

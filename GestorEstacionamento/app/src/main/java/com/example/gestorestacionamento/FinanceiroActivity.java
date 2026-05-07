package com.example.gestorestacionamento;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;

public class FinanceiroActivity extends AppCompatActivity {

    FirebaseFirestore db;
    TextView txtValorAtual;
    TextView txtFaturamento;
    EditText editNovoValor;
    Button btnSalvar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_financeiro);

        db = FirebaseFirestore.getInstance();

        txtValorAtual = findViewById(R.id.txtValorAtual);
        txtFaturamento = findViewById(R.id.txtFaturamento);
        editNovoValor = findViewById(R.id.editNovoValor);
        btnSalvar = findViewById(R.id.btnSalvar);

        carregarDados();

        btnSalvar.setOnClickListener(v -> {

            String texto = editNovoValor.getText().toString();

            if (texto.isEmpty()) {

                Toast.makeText(
                        this,
                        "Digite um valor",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            int novoValor = Integer.parseInt(texto);

            db.collection("config")
                    .document("sistema")
                    .update("valor_hora", novoValor)

                    .addOnSuccessListener(unused -> {

                        Toast.makeText(
                                this,
                                "Valor atualizado!",
                                Toast.LENGTH_SHORT
                        ).show();

                        carregarDados();
                    });
        });
    }

    private void carregarDados() {

        db.collection("config")
                .document("sistema")
                .get()

                .addOnSuccessListener(doc -> {

                    int valorHora =
                            doc.getLong("valor_hora").intValue();

                    int totalFaturado =
                            doc.getLong("total_faturado").intValue();

                    txtValorAtual.setText(
                            "Valor atual da hora: R$ " + valorHora
                    );

                    txtFaturamento.setText(
                            "Total faturado: R$ " + totalFaturado
                    );
                });
    }
}
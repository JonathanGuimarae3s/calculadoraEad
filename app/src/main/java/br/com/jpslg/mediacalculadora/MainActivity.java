package br.com.jpslg.mediacalculadora;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;

import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private TextInputEditText etA11, etA12, etA2, etA3;

    private MaterialCardView cardResultado;
    private TextView tvNfpValor, badgeStatus, tvDetalhes;

    private MaterialButton btnCalcular, btnGithub;

    private final DecimalFormat df = new DecimalFormat("#0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etA11 = findViewById(R.id.etA11);
        etA12 = findViewById(R.id.etA12);
        etA2  = findViewById(R.id.etA2);
        etA3  = findViewById(R.id.etA3);

        cardResultado = findViewById(R.id.cardResultado);
        tvNfpValor    = findViewById(R.id.tvNfpValor);
        badgeStatus   = findViewById(R.id.badgeStatus);
        tvDetalhes    = findViewById(R.id.tvDetalhes);

        btnCalcular = findViewById(R.id.btnCalcular);
        btnGithub   = findViewById(R.id.btnGithub);

        btnCalcular.setOnClickListener(v -> calcular());
        btnGithub.setOnClickListener(v -> abrirGithub("https://github.com/JonathanGuimarae3s"));

        pintarCardNeutro();
        tvNfpValor.setText("—");
        badgeStatus.setText("—");
        tvDetalhes.setText("");
    }

    private void calcular() {
        Double a11 = parseNota(etA11.getText() != null ? etA11.getText().toString() : null);
        Double a12 = parseNota(etA12.getText() != null ? etA12.getText().toString() : null);

        if (a11 == null || !inRange(a11) || a12 == null || !inRange(a12)) {
            mostrarErro("Informe notas válidas para A1.1 e A1.2 (0 a 10).");
            return;
        }

        double a1 = (a11 + a12) / 2.0;

        Double a2 = parseNota(etA2.getText() != null ? etA2.getText().toString() : null);
        Double a3 = parseNota(etA3.getText() != null ? etA3.getText().toString() : null);

        if (a2 == null && a3 == null) {
            mostrarErro("Informe pelo menos A2 ou A3.");
            return;
        }
        if (a2 != null && !inRange(a2)) {
            mostrarErro("Informe uma nota válida para A2 (0 a 10).");
            return;
        }
        if (a3 != null && !inRange(a3)) {
            mostrarErro("Informe uma nota válida para A3 (0 a 10).");
            return;
        }

        double usadoA2ouA3;
        String origem = "A2";
        if (a3 != null && (a2 == null || a3 > a2)) {
            usadoA2ouA3 = a3;
            origem = "A3 (substitutiva)";
        } else {
            usadoA2ouA3 = (a2 != null) ? a2 : a3;
        }

        if (a1 == 0.0) {
            double nfpTeorica = (a1 * 0.4) + (usadoA2ouA3 * 0.6);
            atualizarUIResultado(nfpTeorica, false,
                    "A1 = média(A1.1, A1.2) = " + df.format(a1) + "\n" +
                            "Situação: REPROVADO (A1 = 0,0)\n" +
                            "NFp (informativo) = (" + df.format(a1) + "×0,4) + (" + df.format(usadoA2ouA3) + "×0,6)");
            return;
        }

        double nfp = (a1 * 0.4) + (usadoA2ouA3 * 0.6);
        boolean aprovado = nfp >= 6.0;

        String detalhes =
                "A1 = média(A1.1, A1.2) = " + df.format(a1) + "\n" +
                        "Usando " + origem + ". Fórmula: NFp = (A1×0,4) + (" + origem + "×0,6)\n" +
                        "NFp = (" + df.format(a1) + "×0,4) + (" + df.format(usadoA2ouA3) + "×0,6)";

        atualizarUIResultado(nfp, aprovado, detalhes);
    }

    private void atualizarUIResultado(double nfp, boolean aprovado, String detalhes) {
        tvNfpValor.setText(df.format(nfp));
        tvDetalhes.setText(detalhes);

        if (aprovado) {
            badgeStatus.setText("APROVADO");
            badgeStatus.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_badge_success));
            badgeStatus.setTextColor(ContextCompat.getColor(this, R.color.successOnContainer));
            cardResultado.setStrokeColor(ContextCompat.getColor(this, R.color.successContainer));
        } else {
            badgeStatus.setText("REPROVADO");
            badgeStatus.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_badge_error));
            badgeStatus.setTextColor(ContextCompat.getColor(this, R.color.errorOnContainer));
            cardResultado.setStrokeColor(ContextCompat.getColor(this, R.color.errorContainer));
        }
    }

    private void mostrarErro(String msg) {
        tvNfpValor.setText("—");
        tvDetalhes.setText(msg);
        badgeStatus.setText("ERRO");
        badgeStatus.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_badge_neutral));
        badgeStatus.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        cardResultado.setStrokeColor(ContextCompat.getColor(this, R.color.neutralStroke));
    }

    private void pintarCardNeutro() {
        badgeStatus.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_badge_neutral));
        badgeStatus.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        cardResultado.setStrokeColor(ContextCompat.getColor(this, R.color.neutralStroke));
    }


    private boolean inRange(double n) {
        return n >= 0.0 && n <= 10.0;
    }

    private Double parseNota(String raw) {
        if (TextUtils.isEmpty(raw)) return null;
        raw = raw.trim().replace(",", ".");
        try {
            return Double.parseDouble(raw);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void abrirGithub(String url) {
        Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
        startActivity(i);
    }
}

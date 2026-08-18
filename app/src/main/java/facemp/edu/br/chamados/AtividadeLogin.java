package facemp.edu.br.chamados;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.concurrent.Executor;

public class AtividadeLogin extends AppCompatActivity {

    private EditText editUsuario, editSenha;
    private MaterialButton btnLogin, btnDigital;
    private MaterialCardView cardLogin;
    private Executor executor;
    private BiometricPrompt biometricPrompt;
    private BiometricPrompt.PromptInfo promptInfo;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        editUsuario = findViewById(R.id.edit_usuario);
        editSenha = findViewById(R.id.edit_senha);
        btnLogin = findViewById(R.id.btn_login);
        btnDigital = findViewById(R.id.btn_digital);
        cardLogin = findViewById(R.id.card_login);

        // 🔥 Animação ao abrir
        Animation anim = AnimationUtils.loadAnimation(this, R.anim.card_anim);
        cardLogin.startAnimation(anim);

        // Configurar Biometria
        configurarBiometria();


        btnLogin.setOnClickListener(v -> {

            String usuario = editUsuario.getText().toString().trim();
            String senha = editSenha.getText().toString().trim();

            if (usuario.isEmpty()) {
                editUsuario.setError("Informe o usuário");
                editUsuario.requestFocus();
                return;
            }

            if (senha.isEmpty()) {
                editSenha.setError("Informe a senha");
                editSenha.requestFocus();
                return;
            }

            btnLogin.setText("Entrando...");
            btnLogin.setEnabled(false);

            new Handler().postDelayed(() -> {

                if (usuario.equals("admin") && senha.equals("123")) {

                    startActivity(new Intent(this, MainActivity.class));
                    overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                    finish();

                } else {
                    Toast.makeText(this,
                            "Usuário ou senha incorretos",
                            Toast.LENGTH_SHORT).show();
                }

                btnLogin.setText("Entrar");
                btnLogin.setEnabled(true);

            }, 1000);
        });

        // Botão de login com digital
        btnDigital.setOnClickListener(v -> {
            autenticarComDigital();
        });
    }

    private void configurarBiometria() {
        executor = ContextCompat.getMainExecutor(this);
        biometricPrompt = new BiometricPrompt(AtividadeLogin.this,
                executor, new BiometricPrompt.AuthenticationCallback() {
            @Override
            public void onAuthenticationError(int errorCode,
                                              @NonNull CharSequence errString) {
                super.onAuthenticationError(errorCode, errString);
                Toast.makeText(getApplicationContext(),
                        "Erro na autenticação: " + errString, Toast.LENGTH_SHORT)
                        .show();
            }

            @Override
            public void onAuthenticationSucceeded(
                    @NonNull BiometricPrompt.AuthenticationResult result) {
                super.onAuthenticationSucceeded(result);
                Toast.makeText(getApplicationContext(),
                        "Autenticação realizada com sucesso!", Toast.LENGTH_SHORT).show();
                
                // Entrar no app após autenticação bem-sucedida
                startActivity(new Intent(AtividadeLogin.this, MainActivity.class));
                overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
                finish();
            }

            @Override
            public void onAuthenticationFailed() {
                super.onAuthenticationFailed();
                Toast.makeText(getApplicationContext(), "Autenticação falhou",
                        Toast.LENGTH_SHORT)
                        .show();
            }
        });

        promptInfo = new BiometricPrompt.PromptInfo.Builder()
                .setTitle("Login com Digital")
                .setSubtitle("Use sua impressão digital para entrar")
                .setNegativeButtonText("Cancelar")
                .build();
    }

    private void autenticarComDigital() {
        biometricPrompt.authenticate(promptInfo);
    }
}

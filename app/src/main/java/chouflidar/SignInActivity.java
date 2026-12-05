package chouflidar;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SignInActivity extends AppCompatActivity {

    private EditText emailField;
    private EditText passwordField;

    private DatabaseHelper db;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_in);

        db = new DatabaseHelper(this);

        emailField = findViewById(R.id.signInEmail);
        passwordField = findViewById(R.id.signInPassword);
    }

    private boolean valider() {
        boolean valid = true;
        String email = emailField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailField.setError(getString(R.string.invalid_email_format));
            valid = false;
        }
        if (password.isEmpty()) {
            passwordField.setError(getString(R.string.please_fill_all_fields));
            valid = false;
        }
        return valid;
    }

    public void signInUser(View view) {
        if (!valider()) {
            return;
        }

        String email = emailField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();

        io.execute(() -> {
            try {
                boolean ok = db.authentifierUtilisateur(email, password);
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        if (ok) {
                            Toast.makeText(this, getString(R.string.welcome_toast), Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(SignInActivity.this, AcceuilActivity.class);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(this, "Identifiants incorrects", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            } catch (RuntimeException e) {
                Log.e("SQLiteTP", "Erreur authentification", e);
            }
        });
    }

    public void goToSignUp(View view) {
        Intent intent = new Intent(this, SignUpActivity.class);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) {
            io.execute(() -> db.close());
            io.shutdown();
        }
    }
}

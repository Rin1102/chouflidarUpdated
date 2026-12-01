package chouflidar;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class SignInActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_in);
    }

    // Handle user sign-in logic
    public void signInUser(View view) {
        EditText emailField = findViewById(R.id.signInEmail);
        EditText passwordField = findViewById(R.id.signInPassword);

        String email = emailField.getText().toString().trim();
        String password = passwordField.getText().toString().trim();

        // Check for empty fields
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, getString(R.string.please_fill_all_fields), Toast.LENGTH_SHORT).show();
            return;
        }

        // Show a welcome toast and navigate to AcceuilActivity
        Toast.makeText(this, getString(R.string.welcome_toast), Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(SignInActivity.this, AcceuilActivity.class);
        startActivity(intent);
        finish(); // Close the SignInActivity so the user cannot go back
    }

    // Navigate to the Sign-Up page
    public void goToSignUp(View view) {
        Intent intent = new Intent(this, SignUpActivity.class);
        startActivity(intent);
    }
}

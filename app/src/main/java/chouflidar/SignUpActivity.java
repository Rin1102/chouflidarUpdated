package chouflidar;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.util.Patterns;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SignUpActivity extends AppCompatActivity {

    private EditText fullNameField;
    private EditText cinField;
    private EditText emailField;
    private EditText passwordField;
    private EditText birthdayField;
    private RadioGroup genderGroup;

    private DatabaseHelper db;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        db = new DatabaseHelper(this);

        fullNameField = findViewById(R.id.fullName);
        cinField = findViewById(R.id.cin);
        emailField = findViewById(R.id.email);
        passwordField = findViewById(R.id.password);
        birthdayField = findViewById(R.id.birthday);
        genderGroup = findViewById(R.id.genderGroup);
    }

    public void showDatePicker(View view) {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (DatePicker datePicker, int selectedYear, int selectedMonth, int dayOfMonth) -> {
                    String date = String.format("%02d/%02d/%04d", dayOfMonth, selectedMonth + 1, selectedYear);
                    birthdayField.setText(date);
                },
                year, month, day
        );
        datePickerDialog.show();
    }

    private boolean valider() {
        boolean valid = true;
        String name = fullNameField.getText().toString().trim();
        String cinValue = cinField.getText().toString().trim();
        String emailValue = emailField.getText().toString().trim();
        String passwordValue = passwordField.getText().toString().trim();
        String birthdayValue = birthdayField.getText().toString().trim();

        if (name.isEmpty()) {
            fullNameField.setError(getString(R.string.please_fill_all_fields));
            valid = false;
        }
        if (cinValue.isEmpty() || cinValue.length() != 8) {
            cinField.setError(getString(R.string.cin_must_be_8_digits));
            valid = false;
        }
        if (emailValue.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(emailValue).matches()) {
            emailField.setError(getString(R.string.invalid_email_format));
            valid = false;
        }
        if (passwordValue.isEmpty()) {
            passwordField.setError(getString(R.string.please_fill_all_fields));
            valid = false;
        }
        if (birthdayValue.isEmpty()) {
            birthdayField.setError(getString(R.string.please_fill_all_fields));
            valid = false;
        }

        return valid;
    }

    public void registerUser(View view) {
        if (!valider()) {
            return;
        }

        String name = fullNameField.getText().toString().trim();
        String cinValue = cinField.getText().toString().trim();
        String emailValue = emailField.getText().toString().trim();
        String passwordValue = passwordField.getText().toString().trim();
        String birthdayValue = birthdayField.getText().toString().trim();

        int selectedGenderId = genderGroup.getCheckedRadioButtonId();
        RadioButton selectedRadio = findViewById(selectedGenderId);
        String genderValue = (selectedRadio != null) ? selectedRadio.getText().toString() : "Male";

        io.execute(() -> {
            try {
                long newId = db.ajouterUtilisateur(name, cinValue, emailValue, passwordValue, birthdayValue, genderValue);
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        if (newId != -1) {
                            Toast.makeText(this, getString(R.string.registration_successful), Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(SignUpActivity.this, SignInActivity.class);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(this, getString(R.string.db_error), Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            } catch (RuntimeException e) {
                Log.e("SQLiteTP", "Erreur insertion utilisateur", e);
            }
        });
    }

    public void goToSignIn(View view) {
        Intent intent = new Intent(this, SignInActivity.class);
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

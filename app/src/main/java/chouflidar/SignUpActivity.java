package chouflidar;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Calendar;

public class SignUpActivity extends AppCompatActivity {

    private EditText birthdayField;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sign_up);

        birthdayField = findViewById(R.id.birthday);
    }

    // Show a date picker dialog when the birthday field is clicked
    public void showDatePicker(View view) {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int dayOfMonth) {
                        String date = String.format("%02d/%02d/%04d", dayOfMonth, month + 1, year);
                        birthdayField.setText(date);
                    }
                },
                year, month, day
        );
        datePickerDialog.show();
    }

    // Handle registration logic
    public void registerUser(View view) {
        // Collect user input from EditText fields
        EditText fullName = findViewById(R.id.fullName);
        EditText cin = findViewById(R.id.cin);
        EditText email = findViewById(R.id.email);
        EditText password = findViewById(R.id.password);

        String name = fullName.getText().toString().trim();
        String cinValue = cin.getText().toString().trim();
        String emailValue = email.getText().toString().trim();
        String passwordValue = password.getText().toString().trim();

        // Validate that fields are not empty
        if (name.isEmpty() || cinValue.isEmpty() || emailValue.isEmpty() || passwordValue.isEmpty()) {
            Toast.makeText(this, getString(R.string.please_fill_all_fields), Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate CIN length (e.g. 8 digits)
        if (cinValue.length() != 8) {
            Toast.makeText(this, getString(R.string.cin_must_be_8_digits), Toast.LENGTH_SHORT).show();
            return;
        }

        // Show success message
        Toast.makeText(this, getString(R.string.registration_successful), Toast.LENGTH_SHORT).show();

        // Redirect to SignInActivity
        Intent intent = new Intent(SignUpActivity.this, SignInActivity.class);
        startActivity(intent);
        finish();
    }

    // Navigate to the Sign-In page
    public void goToSignIn(View view) {
        Intent intent = new Intent(this, SignInActivity.class);
        startActivity(intent);
    }
}

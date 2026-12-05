package chouflidar;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.Calendar;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HomesteadActivity extends AppCompatActivity {

    private EditText editTextCIN;
    private EditText editTextPrice;
    private EditText editTextSurface;
    private EditText editTextDescription;
    private EditText editTextPostulationDate;
    private EditText editTextPhoneNumber;
    private EditText editTextCity;
    private RadioGroup radioGroupRooms;
    private ImageView imageViewPhoto;

    private String photoUriString = "";
    private long editId = -1;

    private DatabaseHelper db;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    private final ActivityResultLauncher<Intent> imagePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                    Uri selectedImageUri = result.getData().getData();
                    try {
                        getContentResolver().takePersistableUriPermission(selectedImageUri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (Exception ignored) {}

                    photoUriString = copyImageToInternalStorage(selectedImageUri);
                    if (imageViewPhoto != null) {
                        imageViewPhoto.setImageURI(Uri.parse(photoUriString));
                        imageViewPhoto.setVisibility(View.VISIBLE);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_homestead);

        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        db = new DatabaseHelper(this);

        editTextCIN = findViewById(R.id.editTextCIN);
        editTextPrice = findViewById(R.id.editTextPrice);
        editTextSurface = findViewById(R.id.editTextSurface);
        editTextDescription = findViewById(R.id.editTextDescription);
        editTextPostulationDate = findViewById(R.id.editTextPostulationDate);
        editTextPhoneNumber = findViewById(R.id.editTextPhoneNumber);
        editTextCity = findViewById(R.id.editTextCity);
        radioGroupRooms = findViewById(R.id.radioGroupRooms);
        imageViewPhoto = findViewById(R.id.imageViewPhoto);

        Button buttonPickPhoto = findViewById(R.id.buttonPickPhoto);
        Button buttonSubmit = findViewById(R.id.buttonSubmit);
        Button buttonList = findViewById(R.id.buttonList);

        editTextPostulationDate.setOnClickListener(v -> showDatePicker());

        buttonPickPhoto.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            imagePickerLauncher.launch(intent);
        });

        // Check if opened in Edit Mode
        if (getIntent() != null && getIntent().hasExtra("EXTRA_EDIT_ID")) {
            editId = getIntent().getLongExtra("EXTRA_EDIT_ID", -1);
            if (editId > 0) {
                TextView titleView = findViewById(R.id.registrationFormTitle);
                if (titleView != null) {
                    titleView.setText(R.string.edit_form);
                }
                editTextCIN.setText(getIntent().getStringExtra("EXTRA_CIN"));
                editTextPrice.setText(getIntent().getStringExtra("EXTRA_PRICE"));
                editTextSurface.setText(getIntent().getStringExtra("EXTRA_SURFACE"));
                editTextDescription.setText(getIntent().getStringExtra("EXTRA_DESCRIPTION"));
                editTextPostulationDate.setText(getIntent().getStringExtra("EXTRA_POSTULATION_DATE"));
                editTextPhoneNumber.setText(getIntent().getStringExtra("EXTRA_PHONE_NUMBER"));
                editTextCity.setText(getIntent().getStringExtra("EXTRA_CITY"));

                String rooms = getIntent().getStringExtra("EXTRA_ROOMS");
                if ("1".equals(rooms)) ((RadioButton) findViewById(R.id.radioRoom1)).setChecked(true);
                else if ("2".equals(rooms)) ((RadioButton) findViewById(R.id.radioRoom2)).setChecked(true);
                else if ("3".equals(rooms)) ((RadioButton) findViewById(R.id.radioRoom3)).setChecked(true);
                else ((RadioButton) findViewById(R.id.radioRoom4)).setChecked(true);

                photoUriString = getIntent().getStringExtra("EXTRA_PHOTO_URI");
                if (photoUriString != null && !photoUriString.isEmpty()) {
                    try {
                        imageViewPhoto.setImageURI(Uri.parse(photoUriString));
                        imageViewPhoto.setVisibility(View.VISIBLE);
                    } catch (Exception e) {
                        // ignore URI parse error
                    }
                }
                buttonSubmit.setText(R.string.update);
            }
        }

        buttonSubmit.setOnClickListener(v -> {
            if (editId > 0) {
                modifier();
            } else {
                ajouter();
            }
        });

        buttonList.setOnClickListener(v -> {
            Intent intent = new Intent(HomesteadActivity.this, MainActivity.class);
            startActivity(intent);
        });
    }

    private String copyImageToInternalStorage(Uri uri) {
        try (InputStream inputStream = getContentResolver().openInputStream(uri)) {
            File file = new File(getFilesDir(), "house_photo_" + System.currentTimeMillis() + ".jpg");
            try (FileOutputStream outputStream = new FileOutputStream(file)) {
                byte[] buffer = new byte[4096];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
            }
            return Uri.fromFile(file).toString();
        } catch (Exception e) {
            Log.e("HomesteadActivity", "Erreur copie photo", e);
            return uri.toString();
        }
    }

    private void showDatePicker() {
        final Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (DatePicker view, int selectedYear, int selectedMonth, int dayOfMonth) -> {
                    String date = String.format("%02d/%02d/%04d", dayOfMonth, selectedMonth + 1, selectedYear);
                    editTextPostulationDate.setText(date);
                },
                year, month, day
        );
        datePickerDialog.show();
    }

    private boolean valider() {
        boolean valid = true;
        if (editTextCIN.getText().toString().trim().isEmpty()) {
            editTextCIN.setError(getString(R.string.please_fill_all_fields));
            valid = false;
        }
        if (editTextPrice.getText().toString().trim().isEmpty()) {
            editTextPrice.setError(getString(R.string.please_fill_all_fields));
            valid = false;
        }
        if (editTextSurface.getText().toString().trim().isEmpty()) {
            editTextSurface.setError(getString(R.string.please_fill_all_fields));
            valid = false;
        }
        if (editTextDescription.getText().toString().trim().isEmpty()) {
            editTextDescription.setError(getString(R.string.please_fill_all_fields));
            valid = false;
        }
        if (editTextPostulationDate.getText().toString().trim().isEmpty()) {
            editTextPostulationDate.setError(getString(R.string.please_fill_all_fields));
            valid = false;
        }
        if (editTextPhoneNumber.getText().toString().trim().isEmpty()) {
            editTextPhoneNumber.setError(getString(R.string.please_fill_all_fields));
            valid = false;
        }
        if (editTextCity.getText().toString().trim().isEmpty()) {
            editTextCity.setError(getString(R.string.please_fill_all_fields));
            valid = false;
        }
        if (photoUriString.isEmpty()) {
            Toast.makeText(this, "Veuillez obligationment choisir une photo !", Toast.LENGTH_SHORT).show();
            valid = false;
        }
        return valid;
    }

    private String getRoomsSelection() {
        int selectedRoomId = radioGroupRooms.getCheckedRadioButtonId();
        if (selectedRoomId == R.id.radioRoom1) return "1";
        if (selectedRoomId == R.id.radioRoom2) return "2";
        if (selectedRoomId == R.id.radioRoom3) return "3";
        return "4";
    }

    private void ajouter() {
        if (!valider()) {
            return;
        }
        String cin = editTextCIN.getText().toString().trim();
        String price = editTextPrice.getText().toString().trim();
        String surface = editTextSurface.getText().toString().trim();
        String description = editTextDescription.getText().toString().trim();
        String postulationDate = editTextPostulationDate.getText().toString().trim();
        String phoneNumber = editTextPhoneNumber.getText().toString().trim();
        String city = editTextCity.getText().toString().trim();
        String rooms = getRoomsSelection();

        io.execute(() -> {
            try {
                long res = db.ajouterLogement(cin, price, surface, description, postulationDate, phoneNumber, city, rooms, photoUriString);
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        if (res != -1) {
                            Toast.makeText(this, getString(R.string.inserted_success), Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(HomesteadActivity.this, MainActivity.class);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(this, getString(R.string.db_error), Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            } catch (RuntimeException e) {
                Log.e("SQLiteTP", "Erreur ajout logement", e);
            }
        });
    }

    private void modifier() {
        if (!valider()) {
            return;
        }
        String cin = editTextCIN.getText().toString().trim();
        String price = editTextPrice.getText().toString().trim();
        String surface = editTextSurface.getText().toString().trim();
        String description = editTextDescription.getText().toString().trim();
        String postulationDate = editTextPostulationDate.getText().toString().trim();
        String phoneNumber = editTextPhoneNumber.getText().toString().trim();
        String city = editTextCity.getText().toString().trim();
        String rooms = getRoomsSelection();

        io.execute(() -> {
            try {
                int count = db.modifierLogementAvecCin(editId, cin, price, surface, description, postulationDate, phoneNumber, city, rooms, photoUriString);
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        if (count > 0) {
                            Toast.makeText(this, getString(R.string.updated_success), Toast.LENGTH_SHORT).show();
                            Intent intent = new Intent(HomesteadActivity.this, MainActivity.class);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(this, getString(R.string.unauthorized_edit), Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            } catch (RuntimeException e) {
                Log.e("SQLiteTP", "Erreur modification logement", e);
            }
        });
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

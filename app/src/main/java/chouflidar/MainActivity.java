package chouflidar;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends AppCompatActivity {

    private LinearLayout gridLayout;
    private DatabaseHelper db;
    private final ExecutorService io = Executors.newSingleThreadExecutor();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        db = new DatabaseHelper(this);
        gridLayout = findViewById(R.id.grid_layout);

        FloatingActionButton addHouseButton = findViewById(R.id.add_house_button);
        addHouseButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ProprietaireActivity.class);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerLogements();
    }

    private void chargerLogements() {
        io.execute(() -> {
            try {
                List<DatabaseHelper.Logement> logements = db.listerLogementObjets();
                runOnUiThread(() -> {
                    if (!isFinishing() && !isDestroyed()) {
                        if (gridLayout == null) return;
                        gridLayout.removeAllViews();

                        if (logements.isEmpty()) {
                            TextView emptyText = new TextView(this);
                            emptyText.setText(getString(R.string.no_houses_msg));
                            emptyText.setTextColor(getResources().getColor(R.color.black, getTheme()));
                            emptyText.setTextSize(16);
                            emptyText.setPadding(20, 40, 20, 40);
                            gridLayout.addView(emptyText);
                            return;
                        }

                        LayoutInflater inflater = LayoutInflater.from(this);
                        LinearLayout currentRow = null;

                        for (int i = 0; i < logements.size(); i++) {
                            DatabaseHelper.Logement item = logements.get(i);

                            if (i % 2 == 0) {
                                currentRow = new LinearLayout(this);
                                currentRow.setOrientation(LinearLayout.HORIZONTAL);
                                currentRow.setLayoutParams(new LinearLayout.LayoutParams(
                                        LinearLayout.LayoutParams.MATCH_PARENT,
                                        LinearLayout.LayoutParams.WRAP_CONTENT
                                ));
                                gridLayout.addView(currentRow);
                            }

                            View cardView = inflater.inflate(R.layout.item_house_card, currentRow, false);

                            ImageView imageView = cardView.findViewById(R.id.cardImageView);
                            TextView locationText = cardView.findViewById(R.id.cardLocation);
                            TextView priceText = cardView.findViewById(R.id.cardPrice);
                            TextView descText = cardView.findViewById(R.id.cardDescription);
                            Button rentBtn = cardView.findViewById(R.id.cardRentButton);
                            Button editBtn = cardView.findViewById(R.id.cardEditButton);
                            Button deleteBtn = cardView.findViewById(R.id.cardDeleteButton);

                            locationText.setText(getString(R.string.location) + ": " + item.city);
                            priceText.setText(getString(R.string.price) + ": " + item.price + " DT");
                            descText.setText(getString(R.string.description) + ": " + item.description);

                            if (item.photoUri != null && !item.photoUri.isEmpty()) {
                                try {
                                    imageView.setImageURI(Uri.parse(item.photoUri));
                                } catch (Exception e) {
                                    imageView.setImageResource(R.drawable.rent);
                                }
                            } else {
                                imageView.setImageResource(R.drawable.rent);
                            }

                            rentBtn.setOnClickListener(v -> dialPhoneNumber(item.phoneNumber));


                            editBtn.setOnClickListener(v -> {
                                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                                builder.setTitle(getString(R.string.owner_verification));
                                builder.setMessage(getString(R.string.enter_cin_to_edit));

                                final EditText cinInput = new EditText(this);
                                cinInput.setHint(getString(R.string.enter_your_cin));
                                cinInput.setInputType(InputType.TYPE_CLASS_NUMBER);
                                cinInput.setBackgroundResource(R.drawable.bg_champ);
                                cinInput.setPadding(20, 20, 20, 20);

                                builder.setView(cinInput);
                                builder.setPositiveButton(getString(R.string.edit), (dialog, which) -> {
                                    String enteredCin = cinInput.getText().toString().trim();
                                    if (enteredCin.equals(item.cin)) {
                                        Intent intent = new Intent(MainActivity.this, ProprietaireActivity.class);
                                        intent.putExtra("EXTRA_EDIT_ID", item.id);
                                        intent.putExtra("EXTRA_CIN", item.cin);
                                        intent.putExtra("EXTRA_PRICE", item.price);
                                        intent.putExtra("EXTRA_SURFACE", item.surface);
                                        intent.putExtra("EXTRA_DESCRIPTION", item.description);
                                        intent.putExtra("EXTRA_POSTULATION_DATE", item.postulationDate);
                                        intent.putExtra("EXTRA_PHONE_NUMBER", item.phoneNumber);
                                        intent.putExtra("EXTRA_CITY", item.city);
                                        intent.putExtra("EXTRA_ROOMS", item.rooms);
                                        intent.putExtra("EXTRA_PHOTO_URI", item.photoUri);
                                        startActivity(intent);
                                    } else {
                                        Toast.makeText(this, getString(R.string.unauthorized_edit), Toast.LENGTH_LONG).show();
                                    }
                                });
                                builder.setNegativeButton(getString(R.string.cancel), null);
                                builder.show();
                            });

                            deleteBtn.setOnClickListener(v -> {
                                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                                builder.setTitle(getString(R.string.owner_verification));
                                builder.setMessage(getString(R.string.enter_cin_to_delete));

                                final EditText cinInput = new EditText(this);
                                cinInput.setHint(getString(R.string.enter_your_cin));
                                cinInput.setInputType(InputType.TYPE_CLASS_NUMBER);
                                cinInput.setBackgroundResource(R.drawable.bg_champ);
                                cinInput.setPadding(20, 20, 20, 20);

                                builder.setView(cinInput);
                                builder.setPositiveButton(getString(R.string.delete), (dialog, which) -> {
                                    String enteredCin = cinInput.getText().toString().trim();
                                    if (enteredCin.isEmpty()) {
                                        Toast.makeText(this, getString(R.string.please_fill_all_fields), Toast.LENGTH_SHORT).show();
                                        return;
                                    }

                                    io.execute(() -> {
                                        try {
                                            int count = db.supprimerLogementAvecCin(item.id, enteredCin);
                                            runOnUiThread(() -> {
                                                if (!isFinishing() && !isDestroyed()) {
                                                    if (count > 0) {
                                                        Toast.makeText(this, getString(R.string.deleted_success), Toast.LENGTH_SHORT).show();
                                                        chargerLogements();
                                                    } else {
                                                        Toast.makeText(this, getString(R.string.unauthorized_delete), Toast.LENGTH_LONG).show();
                                                    }
                                                }
                                            });
                                        } catch (RuntimeException e) {
                                            Log.e("SQLiteTP", "Erreur suppression logement par CIN", e);
                                        }
                                    });
                                });
                                builder.setNegativeButton(getString(R.string.cancel), null);
                                builder.show();
                            });

                            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                                    0,
                                    LinearLayout.LayoutParams.WRAP_CONTENT,
                                    1f
                            );
                            cardParams.setMargins(8, 8, 8, 8);
                            cardView.setLayoutParams(cardParams);

                            if (currentRow != null) {
                                currentRow.addView(cardView);
                            }
                        }
                    }
                });
            } catch (RuntimeException e) {
                Log.e("SQLiteTP", "Erreur chargement logements", e);
            }
        });
    }

    public void dialPhoneNumber(String number) {
        String phoneNumber = (number != null && !number.isEmpty()) ? number : getString(R.string.phone_number_default);
        Intent phoneIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phoneNumber));
        startActivity(phoneIntent);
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

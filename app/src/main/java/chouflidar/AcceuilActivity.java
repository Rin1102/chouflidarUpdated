package chouflidar;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AcceuilActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_acceuil);


        ImageView buttonLogout = findViewById(R.id.button_logout);
        if (buttonLogout != null) {
            buttonLogout.setOnClickListener(v -> {
                Toast.makeText(AcceuilActivity.this, getString(R.string.logout_success), Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(AcceuilActivity.this, SignInActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            });
        }


        Button buttonHomestead = findViewById(R.id.buttonHomestead);
        if (buttonHomestead != null) {
            buttonHomestead.setOnClickListener(v -> {
                Intent intent = new Intent(AcceuilActivity.this, ProprietaireActivity.class);
                startActivity(intent);
            });
        }


        Button buttonBinome = findViewById(R.id.buttonBinome);
        if (buttonBinome != null) {
            buttonBinome.setOnClickListener(v -> {
                Intent intent = new Intent(AcceuilActivity.this, Binome.class);
                startActivity(intent);
            });
        }


        Button buttonRent = findViewById(R.id.buttonRent);
        if (buttonRent != null) {
            buttonRent.setOnClickListener(v -> {
                Intent intent = new Intent(AcceuilActivity.this, MainActivity.class);
                startActivity(intent);
            });
        }
    }
}

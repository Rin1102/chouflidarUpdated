package chouflidar;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

public class Binome extends AppCompatActivity {
    private DrawerLayout drawerLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.binome);

        Toolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.navigation_view);
        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem menuItem) {
                int id = menuItem.getItemId();

                if (id == R.id.navrent) {
                    Toast.makeText(Binome.this, getString(R.string.rent_selected), Toast.LENGTH_SHORT).show();
                } else if (id == R.id.navbinome) {
                    Toast.makeText(Binome.this, getString(R.string.binome_selected), Toast.LENGTH_SHORT).show();
                } else if (id == R.id.navhomesteads) {
                    // Navigate to HomesteadActivity from the menu
                    Intent intent = new Intent(Binome.this, HomesteadActivity.class);
                    startActivity(intent);
                } else {
                    Toast.makeText(Binome.this, getString(R.string.unknown_selection), Toast.LENGTH_SHORT).show();
                }

                // Close the drawer after handling the click
                drawerLayout.closeDrawers();
                return true;
            }
        });
    }

    public void dialPhoneNumber(View view) {
        String phoneNumber = getString(R.string.phone_number_default);
        Intent phoneIntent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phoneNumber));
        startActivity(phoneIntent);
    }
}

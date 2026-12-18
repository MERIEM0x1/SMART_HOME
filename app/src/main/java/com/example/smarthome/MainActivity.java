package com.example.smarthome;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

public class MainActivity extends AppCompatActivity {

    final String ADMIN_EMAIL = "admin@example.com";
    Button btnLight, btnDoor, btnClim, btnTV, btnHome, addUserBtn, btnLogout, btnPrint, btnAlarme, btnTemp;
    TextView userEmailText;
    String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check login state
        SharedPreferences prefs = getSharedPreferences("MyPrefs", MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean("isLoggedIn", false);
        email = prefs.getString("email", null);

        if (!isLoggedIn || email == null) {
            // Redirect to login if not logged in
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            return; // Prevent executing rest of onCreate
        }

        setContentView(R.layout.activity_main);

        // UI components
        btnHome = findViewById(R.id.btnHome);
        btnLight = findViewById(R.id.btnLight);
        btnDoor = findViewById(R.id.btnDoor);
        btnClim = findViewById(R.id.btnAC);
        btnTV = findViewById(R.id.btnTV);
        addUserBtn = findViewById(R.id.addUserBtn);
        btnLogout = findViewById(R.id.btnLogout);
        btnPrint = findViewById(R.id.btnPrint);
        btnAlarme = findViewById(R.id.btnAlarme);
        btnTemp = findViewById(R.id.btnTemp);
        userEmailText = findViewById(R.id.userEmailText);
        userEmailText.setText(email);

        // Default fragment
        loadFragment(new HomeFragment());

        // Navigation
        btnHome.setOnClickListener(v -> loadFragment(new HomeFragment()));
        btnLight.setOnClickListener(v -> loadFragment(new LightFragment()));
        btnDoor.setOnClickListener(v -> loadFragment(new DoorFragment()));
        btnClim.setOnClickListener(v -> loadFragment(new ClimFragment()));
        btnTV.setOnClickListener(v -> loadFragment(new TvFragment()));
        btnPrint.setOnClickListener(v -> loadFragment(new PrinterFragment()));
        btnTemp.setOnClickListener(v -> loadFragment(new TempFragment()));
        btnAlarme.setOnClickListener(v -> loadFragment(new AlarmeFragment()));

        // Add user only for admin
        if (email.equals(ADMIN_EMAIL)) {
            addUserBtn.setVisibility(View.VISIBLE);
            addUserBtn.setOnClickListener(v -> loadFragment(new AjoutUtilisateurFragment()));
        } else {
            addUserBtn.setVisibility(View.GONE);
        }

        // Logout logic
        btnLogout.setOnClickListener(v -> {
            // Clear saved login state
            SharedPreferences.Editor editor = prefs.edit();
            editor.clear();
            editor.apply();

            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        // Drawer toggle
        DrawerLayout drawerLayout = findViewById(R.id.drawerLayout);
        ImageButton menuButton = findViewById(R.id.menuButton);

        menuButton.setOnClickListener(v -> {
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START);
            } else {
                drawerLayout.openDrawer(GravityCompat.START);
            }
        });
    }

    private void loadFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragmentContainer, fragment);
        transaction.commit();
    }
}

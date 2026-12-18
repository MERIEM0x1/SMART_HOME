package com.example.smarthome;

import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.io.IOException;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class ClimFragment extends Fragment {

    private TextView tvStatus, iconMode, iconFan, iconSwing;
    private Button btnTempUp, btnTempDown, btnPower, btnMode, btnFan, btnSwing, btnDisplay;

    private int currentTemp = 24;
    private boolean isOn = true;
    private boolean swingOn = false;
    private boolean displayVisible = true;
    private int modeIndex = 0;
    private int fanIndex = 0;

    private final String[] modes = {"Auto", "Cool", "Dry", "Fan", "Heat"};
    private final String[] fanSpeeds = {"Auto", "Low", "Medium", "High"};

    private static final String BLYNK_TOKEN = "3QWutHcT5nyUIYPAkKUXX8LCmnOmds7h";
    private static final String BASE_URL = "https://blynk.cloud/external/api/update?token=" + BLYNK_TOKEN + "&";
    private static final OkHttpClient client = new OkHttpClient();

    private static final String VPIN_TEMP = "V10";
    private static final String VPIN_POWER = "V1";
    private static final String VPIN_MODE = "V6";
    private static final String VPIN_FAN = "V7";
    private static final String VPIN_SWING = "V4";
    private static final String VPIN_DISPLAY = "V5";

    private final Handler handler = new Handler();
    private final Runnable modeUpdater = new Runnable() {
        @Override
        public void run() {
            getModeFromBlynk();
            handler.postDelayed(this, 10000);
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_clim, container, false); // Reuse your layout
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvStatus = view.findViewById(R.id.tvTemp);
        iconMode = view.findViewById(R.id.iconMode);
        iconFan = view.findViewById(R.id.iconFan);
        iconSwing = view.findViewById(R.id.iconSwing);

        btnTempUp = view.findViewById(R.id.btnTempUp);
        btnTempDown = view.findViewById(R.id.btnTempDown);
        btnPower = view.findViewById(R.id.btnPower);
        btnMode = view.findViewById(R.id.btnMode);
        btnFan = view.findViewById(R.id.btnFan);
        btnSwing = view.findViewById(R.id.btnSwing);
        btnDisplay = view.findViewById(R.id.btnDisplay);

        updateTempDisplay();

        btnTempUp.setOnClickListener(v -> {
            if (isOn && currentTemp < 30) {
                currentTemp++;
                updateTempDisplay();
                sendToBlynk(VPIN_TEMP, String.valueOf(currentTemp));
            }
        });

        btnTempDown.setOnClickListener(v -> {
            if (isOn && currentTemp > 16) {
                currentTemp--;
                updateTempDisplay();
                sendToBlynk(VPIN_TEMP, String.valueOf(currentTemp));
            }
        });

        btnPower.setOnClickListener(v -> {
            isOn = !isOn;
            sendToBlynk(VPIN_POWER, isOn ? "1" : "0");

            if (isOn) {
                updateTempDisplay();
                sendToBlynk(VPIN_TEMP, String.valueOf(currentTemp));
                updateModeIcon();
                updateFanIcon();
                iconSwing.setText(swingOn ? "🌪️" : "");
            } else {
                tvStatus.setText("");
                iconMode.setText("");
                iconFan.setText("");
                iconSwing.setText("");
                sendToBlynk(VPIN_TEMP, " ");
            }
        });

        btnMode.setOnClickListener(v -> {
            modeIndex = (modeIndex + 1) % modes.length;
            String mode = modes[modeIndex];
            btnMode.setText("الوضع: " + mode);
            sendToBlynk(VPIN_MODE, mode);
            updateModeIcon();
        });

        btnFan.setOnClickListener(v -> {
            fanIndex = (fanIndex + 1) % fanSpeeds.length;
            String fan = fanSpeeds[fanIndex];
            btnFan.setText("سرعة المروحة: " + fan);
            sendToBlynk(VPIN_FAN, fan);
            updateFanIcon();
        });

        btnSwing.setOnClickListener(v -> {
            swingOn = !swingOn;
            iconSwing.setText(swingOn ? "🌪️" : "");
            sendToBlynk(VPIN_SWING, swingOn ? "1" : "0");
        });

        btnDisplay.setOnClickListener(v -> {
            displayVisible = !displayVisible;
            tvStatus.setVisibility(displayVisible ? View.VISIBLE : View.INVISIBLE);
            sendToBlynk(VPIN_DISPLAY, displayVisible ? "1" : "0");
        });

        getModeFromBlynk();
    }

    @Override
    public void onResume() {
        super.onResume();
        handler.post(modeUpdater);
    }

    @Override
    public void onPause() {
        super.onPause();
        handler.removeCallbacks(modeUpdater);
    }

    private void updateTempDisplay() {
        tvStatus.setText(currentTemp + "°C");
    }

    private void updateModeIcon() {
        switch (modes[modeIndex]) {
            case "Cool": iconMode.setText("❄️"); break;
            case "Heat": iconMode.setText("☀️"); break;
            case "Dry": iconMode.setText("💧"); break;
            case "Fan": iconMode.setText("🌀"); break;
            default: iconMode.setText("⚙️"); break;
        }
    }

    private void updateFanIcon() {
        switch (fanSpeeds[fanIndex]) {
            case "Low": iconFan.setText("🍃"); break;
            case "Medium": iconFan.setText("🌬️"); break;
            case "High": iconFan.setText("💨"); break;
            default: iconFan.setText("🌀"); break;
        }
    }

    private void sendToBlynk(String pin, String value) {
        String url = BASE_URL + pin + "=" + value;
        Request request = new Request.Builder().url(url).build();
        client.newCall(request).enqueue(new Callback() {
            @Override public void onFailure(Call call, IOException e) { e.printStackTrace(); }
            @Override public void onResponse(Call call, Response response) { response.close(); }
        });
    }

    private void getModeFromBlynk() {
        String url = "https://blynk.cloud/external/api/get?token=" + BLYNK_TOKEN + "&" + VPIN_MODE;
        Request request = new Request.Builder().url(url).build();
        client.newCall(request).enqueue(new Callback() {
            @Override public void onFailure(Call call, IOException e) { e.printStackTrace(); }

            @Override public void onResponse(Call call, Response response) throws IOException {
                if (response.isSuccessful()) {
                    String modeValue = response.body().string().trim();
                    requireActivity().runOnUiThread(() -> {
                        for (int i = 0; i < modes.length; i++) {
                            if (modes[i].equalsIgnoreCase(modeValue)) {
                                modeIndex = i;
                                btnMode.setText("Etat: " + modes[modeIndex]);
                                updateModeIcon();
                                break;
                            }
                        }
                    });
                }
                response.close();
            }
        });
    }
}

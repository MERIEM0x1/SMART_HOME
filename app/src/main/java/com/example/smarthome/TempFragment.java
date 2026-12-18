package com.example.smarthome;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.android.volley.Cache;

import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.*;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;

public class TempFragment extends Fragment {

    private TextView tempText, alertText;
    private Button updateButton;
    private LineChart chart;
    private ArrayList<Entry> entries = new ArrayList<>();
    private int timeCounter = 0;

    private final String token = "Me-R6YrXxv6c6FIZioIJiRuQYUBCjp25"; // استبدل بالتوكن الخاص بك
    private final String vpin = "v1"; // Virtual Pin في Blynk

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_temp, container, false);

        tempText = view.findViewById(R.id.tempText);
        alertText = view.findViewById(R.id.alertText);
        updateButton = view.findViewById(R.id.updateButton);
        chart = view.findViewById(R.id.chart);

        setupChart();

        updateButton.setOnClickListener(v -> fetchTemperature());

        return view;
    }

    private void fetchTemperature() {
        String urlString = "https://blynk.cloud/external/api/get?token=" + token + "&" + vpin;

        new Thread(() -> {
            try {
                URL url = new URL(urlString);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");

                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                String response = reader.readLine();
                reader.close();

                float temp = Float.parseFloat(response);

                requireActivity().runOnUiThread(() -> {
                    tempText.setText("Température: " + String.format("%.1f", temp) + " °C");

                    if (temp > 35) {
                        alertText.setText("Attention : la température est élevée !");
                    } else {
                        alertText.setText("");
                    }

                    entries.add(new Entry(timeCounter++, temp));
                    LineDataSet dataSet = new LineDataSet(entries, "changement");
                    chart.setData(new LineData(dataSet));
                    chart.invalidate();
                });

            } catch (Exception e) {
                e.printStackTrace();
                requireActivity().runOnUiThread(() ->
                        alertText.setText("Erreur de connexion à Blynk"));
            }
        }).start();
    }

    private void setupChart() {
        chart.getDescription().setEnabled(false);
        chart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
    }
}

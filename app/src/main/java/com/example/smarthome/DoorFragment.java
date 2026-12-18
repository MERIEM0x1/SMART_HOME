package com.example.smarthome;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.material.button.MaterialButton;

import org.json.JSONException;
import org.json.JSONObject;

public class DoorFragment extends Fragment {

    private final String authToken = "ND5LW3Zug6HJaHts9-zsl1D5YAo18QaB";
    private RequestQueue queue;
    private boolean[] doorStates = {false, false, false, false};

    private MaterialButton[] openButtons = new MaterialButton[4];
    private MaterialButton[] closeButtons = new MaterialButton[4];
    private MaterialButton btnRefresh;

    public DoorFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_door, container, false);

        queue = Volley.newRequestQueue(requireContext());

        openButtons[0] = view.findViewById(R.id.op1);
        openButtons[1] = view.findViewById(R.id.op2);
        openButtons[2] = view.findViewById(R.id.op3);
        openButtons[3] = view.findViewById(R.id.op4);

        closeButtons[0] = view.findViewById(R.id.close1);
        closeButtons[1] = view.findViewById(R.id.close2);
        closeButtons[2] = view.findViewById(R.id.close3);
        closeButtons[3] = view.findViewById(R.id.close4);

        btnRefresh = view.findViewById(R.id.btnRefresh);

        for (int i = 0; i < 4; i++) {
            final int doorIndex = i;
            final int vPin = i + 1;

            openButtons[i].setOnClickListener(v -> {
                doorStates[doorIndex] = true;
                sendToBlynk(vPin, 1);
                updateButtonStyles();
            });

            closeButtons[i].setOnClickListener(v -> {
                doorStates[doorIndex] = false;
                sendToBlynk(vPin, 0);
                updateButtonStyles();
            });
        }

        btnRefresh.setOnClickListener(v -> fetchFromBlynk());

        fetchFromBlynk();
        return view;
    }

    private void updateButtonStyles() {
        for (int i = 0; i < 4; i++) {
            updateButtonPairStyle(openButtons[i], closeButtons[i], doorStates[i]);
        }
    }

    private void updateButtonPairStyle(MaterialButton openBtn, MaterialButton closeBtn, boolean isOpen) {
        if (isOpen) {
            // OPEN state active
            setActiveStyle(openBtn);
            setInactiveStyle(closeBtn);
        } else {
            // CLOSE state active
            setActiveStyle(closeBtn);
            setInactiveStyle(openBtn);
        }
    }

    private void setActiveStyle(MaterialButton button) {
        button.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFB710")));
        button.setTextColor(Color.parseColor("#023047"));
        button.setStrokeWidth(0);
    }

    private void setInactiveStyle(MaterialButton button) {
        button.setBackgroundTintList(ColorStateList.valueOf(Color.WHITE));
        button.setTextColor(Color.parseColor("#FFB710"));
        button.setStrokeColor(ColorStateList.valueOf(Color.parseColor("#FFB710")));
        button.setStrokeWidth(dpToPx(1));
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round(dp * density);
    }

    private void sendToBlynk(int vPin, int value) {
        String url = "https://blynk.cloud/external/api/update?token=" + authToken + "&v" + vPin + "=" + value;
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> Toast.makeText(requireContext(), "Door state updated", Toast.LENGTH_SHORT).show(),
                error -> {
                    error.printStackTrace();
                    Toast.makeText(requireContext(), "Error updating door state", Toast.LENGTH_SHORT).show();
                });
        queue.add(stringRequest);
    }

    private void fetchFromBlynk() {
        String url = "https://blynk.cloud/external/api/get?token=" + authToken + "&v1&v2&v3&v4";

        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        try {
                            JSONObject jsonResponse = new JSONObject(response);
                            doorStates[0] = jsonResponse.getInt("v1") == 1;
                            doorStates[1] = jsonResponse.getInt("v2") == 1;
                            doorStates[2] = jsonResponse.getInt("v3") == 1;
                            doorStates[3] = jsonResponse.getInt("v4") == 1;
                        } catch (JSONException e) {
                            String[] parts = response.split("\\s+");
                            for (String part : parts) {
                                if (part.startsWith("v1=")) doorStates[0] = part.contains("1");
                                if (part.startsWith("v2=")) doorStates[1] = part.contains("1");
                                if (part.startsWith("v3=")) doorStates[2] = part.contains("1");
                                if (part.startsWith("v4=")) doorStates[3] = part.contains("1");
                            }
                        }

                        requireActivity().runOnUiThread(() -> {
                            updateButtonStyles();
                            Toast.makeText(requireContext(), "Door states updated", Toast.LENGTH_SHORT).show();
                        });

                    } catch (Exception e) {
                        e.printStackTrace();
                        requireActivity().runOnUiThread(() ->
                                Toast.makeText(requireContext(), "Error parsing door states", Toast.LENGTH_SHORT).show());
                    }
                },
                error -> {
                    error.printStackTrace();
                    requireActivity().runOnUiThread(() ->
                            Toast.makeText(requireContext(), "Error fetching door states", Toast.LENGTH_SHORT).show());
                });

        queue.add(stringRequest);
    }
}

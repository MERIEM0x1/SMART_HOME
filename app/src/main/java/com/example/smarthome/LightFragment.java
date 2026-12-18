package com.example.smarthome;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

import java.util.List;

public class LightFragment extends Fragment {
    private final String authToken = "l5qgJVb7C0SlaCBkYQ9k_UypAbC3UA2M";
    private RequestQueue queue;
    private LinearLayout ledControlsContainer;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_light, container, false);
        queue = Volley.newRequestQueue(requireContext());
        dbHelper = new DatabaseHelper(requireContext());
        ledControlsContainer = view.findViewById(R.id.ledControlsContainer);

        Button addLedButton = view.findViewById(R.id.addLedButton);
        addLedButton.setOnClickListener(v -> showAddLedDialog());

        loadSavedLedControls();
        return view;
    }

    private void loadSavedLedControls() {
        List<DatabaseHelper.LedControl> ledControls = dbHelper.getAllLedControls();
        for (DatabaseHelper.LedControl control : ledControls) {
            addLedControlView(control.id, control.label, control.vPin);
        }
    }

    private void showAddLedDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Ajouter un nouveau LED");

        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_led_control, null);
        final EditText labelInput = dialogView.findViewById(R.id.labelInput);
        final EditText vPinInput = dialogView.findViewById(R.id.vPinInput);

        builder.setView(dialogView);
        builder.setPositiveButton("Ajouter", (dialog, which) -> {
            String label = labelInput.getText().toString().trim();
            String vPinStr = vPinInput.getText().toString().trim();

            if (!label.isEmpty() && !vPinStr.isEmpty()) {
                try {
                    int vPin = Integer.parseInt(vPinStr);
                    long id = dbHelper.addLedControl(label, vPin);
                    addLedControlView((int) id, label, vPin);
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }
        });
        builder.setNegativeButton("Annuler", null);
        builder.show();
    }

    private void addLedControlView(int id, String label, int vPin) {
        View ledControlView = LayoutInflater.from(requireContext())
                .inflate(R.layout.led_control_item, ledControlsContainer, false);

        TextView labelView = ledControlView.findViewById(R.id.ledLabel);
        SeekBar seekBar = ledControlView.findViewById(R.id.ledSeekBar);
        Button onButton = ledControlView.findViewById(R.id.onButton);
        Button offButton = ledControlView.findViewById(R.id.offButton);
        Button editButton = ledControlView.findViewById(R.id.editButton);
        Button deleteButton = ledControlView.findViewById(R.id.deleteButton);

        labelView.setText(label + " (V" + vPin + ")");

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                sendToBlynk(vPin, progress);
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        onButton.setOnClickListener(v -> seekBar.setProgress(100));
        offButton.setOnClickListener(v -> seekBar.setProgress(0));

        editButton.setOnClickListener(v -> showEditLedDialog(id, label, vPin, ledControlView));
        deleteButton.setOnClickListener(v -> deleteLedControl(id, ledControlView));

        ledControlsContainer.addView(ledControlView);
    }

    private void showEditLedDialog(int id, String currentLabel, int currentVPin, View ledControlView) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Edit LED Control");

        View dialogView = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_led_control, null);
        final EditText labelInput = dialogView.findViewById(R.id.labelInput);
        final EditText vPinInput = dialogView.findViewById(R.id.vPinInput);

        labelInput.setText(currentLabel);
        vPinInput.setText(String.valueOf(currentVPin));

        builder.setView(dialogView);
        builder.setPositiveButton("Save", (dialog, which) -> {
            String newLabel = labelInput.getText().toString().trim();
            String newVPinStr = vPinInput.getText().toString().trim();

            if (!newLabel.isEmpty() && !newVPinStr.isEmpty()) {
                try {
                    int newVPin = Integer.parseInt(newVPinStr);
                    dbHelper.updateLedControl(id, newLabel, newVPin);

                    TextView labelView = ledControlView.findViewById(R.id.ledLabel);
                    labelView.setText(newLabel + " (V" + newVPin + ")");

                    SeekBar seekBar = ledControlView.findViewById(R.id.ledSeekBar);
                    seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                        @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                            sendToBlynk(newVPin, progress);
                        }
                        @Override public void onStartTrackingTouch(SeekBar seekBar) {}
                        @Override public void onStopTrackingTouch(SeekBar seekBar) {}
                    });
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    private void deleteLedControl(int id, View ledControlView) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete LED Control")
                .setMessage("Are you sure you want to delete this LED control?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteLedControl(id);
                    ledControlsContainer.removeView(ledControlView);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void sendToBlynk(int vPin, int value) {
        String url = "https://blynk.cloud/external/api/update?token=" + authToken + "&v" + vPin + "=" + value;
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {}, error -> error.printStackTrace());
        queue.add(stringRequest);
    }
}

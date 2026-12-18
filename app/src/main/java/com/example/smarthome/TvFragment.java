package com.example.smarthome;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;
import org.json.JSONException;
import org.json.JSONObject;

public class TvFragment extends Fragment {

    private final String authToken = "4F0urP0JxierxS-s0sW4X5Aj-ma3hnvn";
    private final String blynkApiUrl = "https://blynk.cloud/external/api/";
    private RequestQueue queue;
    private boolean isPowerOn = false;
    private int currentChannel = 1;
    private int currentVolume = 0;

    private Button btnPower, voloff, btnSetChannel, btnRefresh;
    private SeekBar seekBarVolume, seekBarChannel;
    private TextView tvCurrentChannel, tvCurrentVolume;
    private EditText addChannel;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tv, container, false);

        queue = Volley.newRequestQueue(requireContext());

        btnPower = view.findViewById(R.id.btnPower);
        voloff = view.findViewById(R.id.btnMute);
        btnSetChannel = view.findViewById(R.id.btnSetChannel);
        btnRefresh = view.findViewById(R.id.btnRefresh);
        seekBarVolume = view.findViewById(R.id.seekBarVolume);
        seekBarChannel = view.findViewById(R.id.seekBarChannel);
        tvCurrentChannel = view.findViewById(R.id.tvCurrentChannel);
        tvCurrentVolume = view.findViewById(R.id.tvCurrentVolume);
        addChannel = view.findViewById(R.id.editChannel);

        fetchFromBlynk();

        btnPower.setOnClickListener(v -> {
            isPowerOn = !isPowerOn;
            btnPower.setText(isPowerOn ? "Allumer" : "Éteindre");
            sendToBlynk(0, isPowerOn ? 1 : 0);
            updateUIState();
        });

        voloff.setOnClickListener(v -> {
            if (isPowerOn) {
                currentVolume = 0;
                seekBarVolume.setProgress(0);
                tvCurrentVolume.setText("Volume: " + currentVolume);
                sendToBlynk(1, currentVolume);
            }
        });

        btnSetChannel.setOnClickListener(v -> {
            if (!isPowerOn) return;

            String channelStr = addChannel.getText().toString();
            if (!TextUtils.isEmpty(channelStr)) {
                try {
                    int channel = Integer.parseInt(channelStr);
                    if (channel >= 1 && channel <= 1000) {
                        currentChannel = channel;
                        seekBarChannel.setProgress(channel - 1);
                        tvCurrentChannel.setText("Chaine: " + currentChannel);
                        sendToBlynk(4, currentChannel);
                        addChannel.setText("");
                    }
                } catch (NumberFormatException e) {
                    e.printStackTrace();
                }
            }
        });

        btnRefresh.setOnClickListener(v -> fetchFromBlynk());

        seekBarVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (isPowerOn && fromUser) {
                    currentVolume = progress;
                    tvCurrentVolume.setText("Volume: " + currentVolume);
                    sendToBlynk(1, currentVolume);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        seekBarChannel.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (isPowerOn && fromUser) {
                    currentChannel = progress + 1;
                    tvCurrentChannel.setText("Chaine: " + currentChannel);
                    sendToBlynk(4, currentChannel);
                }
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        updateUIState();
        return view;
    }

    private void updateUIState() {
        boolean enabled = isPowerOn;
        seekBarVolume.setEnabled(enabled);
        seekBarChannel.setEnabled(enabled);
        voloff.setEnabled(enabled);
        btnSetChannel.setEnabled(enabled);
        addChannel.setEnabled(enabled);

        tvCurrentChannel.setText(isPowerOn ? "Chaine: " + currentChannel : "Chaine: --");
        tvCurrentVolume.setText(isPowerOn ? "Volume: " + currentVolume : "Volume: --");
    }

    private void sendToBlynk(int vPin, int value) {
        String url = blynkApiUrl + "update?token=" + authToken + "&v" + vPin + "=" + value;
        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {}, error -> error.printStackTrace());
        queue.add(stringRequest);
    }

    private void fetchFromBlynk() {
        String url = blynkApiUrl + "get?token=" + authToken + "&v0&v1&v4";

        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> {
                    try {
                        JSONObject jsonResponse = new JSONObject(response);

                        int powerState = jsonResponse.optInt("v0", 0);
                        isPowerOn = (powerState == 1);
                        btnPower.setText(isPowerOn ? "Allumer" : "Éteindre");

                        currentVolume = jsonResponse.optInt("v1", 0);
                        seekBarVolume.setProgress(currentVolume);
                        tvCurrentVolume.setText(isPowerOn ? "Volume: " + currentVolume : "Volume: --");

                        currentChannel = jsonResponse.optInt("v4", 1);
                        seekBarChannel.setProgress(currentChannel - 1);
                        tvCurrentChannel.setText(isPowerOn ? "Chaine: " + currentChannel : "Channel: --");

                        updateUIState();

                    } catch (JSONException e) {
                        e.printStackTrace();
                    }
                },
                error -> error.printStackTrace());

        queue.add(stringRequest);
    }
}
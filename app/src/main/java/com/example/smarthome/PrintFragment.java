package com.example.smarthome;

import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.android.volley.toolbox.Volley;

public class PrintFragment extends Fragment {

    private ImageView imageView;
    private Uri imageUri;
    private RequestQueue requestQueue;

    // ✅ Use secure HTTPS
    private final String BLYNK_TOKEN = "874eygbRWkpV8G0LyIiMsh3fM9QR5-yy";
    private final String VIRTUAL_PIN = "V1";  // example: using V1 for printing

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_print, container, false);

        imageView = view.findViewById(R.id.imageView);
        Button printBtn = view.findViewById(R.id.printBtn);

        requestQueue = Volley.newRequestQueue(requireContext());

        // Get the image URI from arguments
        if (getArguments() != null) {
            String uriString = getArguments().getString("imageUri");
            if (uriString != null) {
                imageUri = Uri.parse(uriString);
                imageView.setImageURI(imageUri);
            }
        }

        printBtn.setOnClickListener(v -> sendPrintCommandToBlynk());

        return view;
    }

    private void sendPrintCommandToBlynk() {
        String message = "OK✅";
        String url = "https://blynk.cloud/external/api/update?token=" + BLYNK_TOKEN + "&" + VIRTUAL_PIN + "=" + message;

        StringRequest stringRequest = new StringRequest(Request.Method.GET, url,
                response -> Toast.makeText(requireContext(), "imprimé ✅", Toast.LENGTH_SHORT).show(),
                error -> {
                    error.printStackTrace();
                    Toast.makeText(requireContext(), "échec ❌", Toast.LENGTH_SHORT).show();
                });

        requestQueue.add(stringRequest);
    }
}

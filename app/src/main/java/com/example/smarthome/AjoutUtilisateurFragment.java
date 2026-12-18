package com.example.smarthome;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;

public class AjoutUtilisateurFragment extends Fragment {



    private EditText emailInput, passwordInput;
    private Button ajouterBtn;
    private ListView usersListView;
    private DatabaseHelper db;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> userList;

    public AjoutUtilisateurFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_ajout_utilisateur, container, false);

        emailInput = view.findViewById(R.id.userEmail);
        passwordInput = view.findViewById(R.id.userPassword);
        ajouterBtn = view.findViewById(R.id.btnAjouter);
        usersListView = view.findViewById(R.id.usersListView);

        db = new DatabaseHelper(requireContext());

        // Initialiser la liste et l'adapter
        userList = new ArrayList<>();
        adapter = new ArrayAdapter<>(requireContext(),
                android.R.layout.simple_list_item_1,
                userList);
        usersListView.setAdapter(adapter);

        // Charger les utilisateurs existants
        loadUsers();

        ajouterBtn.setOnClickListener(v -> {
            String email = emailInput.getText().toString().trim();
            String password = passwordInput.getText().toString().trim();

            if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
                Toast.makeText(getContext(), "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            if (db.addUser(email, password)) {
                Toast.makeText(getContext(), "Utilisateur ajouté", Toast.LENGTH_SHORT).show();
                emailInput.setText("");
                passwordInput.setText("");
                // Mettre à jour la liste après ajout
                loadUsers();
            } else {
                Toast.makeText(getContext(), "Erreur: Cet email existe déjà", Toast.LENGTH_SHORT).show();
            }
        });

        return view;
    }

    private void loadUsers() {
        userList.clear();
        userList.addAll(db.getAllUsersEmails());
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onDestroyView() {
        db.close();
        super.onDestroyView();
    }
}

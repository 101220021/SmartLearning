package com.example.smartlearning;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_register, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        TextInputLayout tilUser = v.findViewById(R.id.tilRegUser);
        TextInputLayout tilPass = v.findViewById(R.id.tilRegPass);
        TextInputEditText etUser = v.findViewById(R.id.etRegUser);
        TextInputEditText etPass = v.findViewById(R.id.etRegPass);
        Button btnCreate = v.findViewById(R.id.btnCreate);

        btnCreate.setOnClickListener(click -> {
            String u = etUser.getText() == null ? "" : etUser.getText().toString().trim();
            String p = etPass.getText() == null ? "" : etPass.getText().toString();

            tilUser.setError(null);
            tilPass.setError(null);

            if (TextUtils.isEmpty(u)) { tilUser.setError("Unesite korisničko ime"); return; }
            if (TextUtils.isEmpty(p)) { tilPass.setError("Unesite lozinku"); return; }

            if (FileStore.userExists(requireContext(), u)) {
                tilUser.setError("Korisničko ime je zauzeto");
                return;
            }

            boolean ok = FileStore.addUser(requireContext(), u, p);
            if (ok) {
                Toast.makeText(getContext(), "Nalog kreiran. Prijavite se.", Toast.LENGTH_SHORT).show();
                NavHostFragment.findNavController(this).navigateUp();
            } else {
                Toast.makeText(getContext(), "Greška pri kreiranju naloga", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

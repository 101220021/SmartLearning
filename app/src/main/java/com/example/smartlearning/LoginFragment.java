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

public class LoginFragment extends Fragment {

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_login, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {
        TextInputLayout tilUser = v.findViewById(R.id.tilUser);
        TextInputLayout tilPass = v.findViewById(R.id.tilPass);
        TextInputEditText etUser = v.findViewById(R.id.etUser);
        TextInputEditText etPass = v.findViewById(R.id.etPass);
        Button btnLogin = v.findViewById(R.id.btnLogin);
        View tvCreate = v.findViewById(R.id.tvCreate);

        btnLogin.setOnClickListener(click -> {
            String u = etUser.getText() == null ? "" : etUser.getText().toString().trim();
            String p = etPass.getText() == null ? "" : etPass.getText().toString();

            tilUser.setError(null);
            tilPass.setError(null);

            if (TextUtils.isEmpty(u)) { tilUser.setError("Unesite korisničko ime"); return; }
            if (TextUtils.isEmpty(p)) { tilPass.setError("Unesite lozinku"); return; }

            if (FileStore.validateUser(requireContext(), u, p)) {

                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_loginFragment_to_subjectsFragment);
            } else {
                Toast.makeText(getContext(), "Pogrešan username ili lozinka", Toast.LENGTH_SHORT).show();
            }
        });

        tvCreate.setOnClickListener(click ->
                NavHostFragment.findNavController(this)
                        .navigate(R.id.action_loginFragment_to_registerFragment));
    }
}

package com.example.smartlearning;

import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class QaFragment extends Fragment {

    public static final String ARG_SUBJECT = "subject";
    private String subject = "izabrani predmet";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_qa, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View v, @Nullable Bundle savedInstanceState) {

        Bundle args = getArguments();
        if (args != null && args.containsKey(ARG_SUBJECT)) {
            subject = args.getString(ARG_SUBJECT, subject);
        }

        MaterialToolbar toolbar = v.findViewById(R.id.topBar);
        if (toolbar != null) {
            toolbar.setTitle("Q&A");
            toolbar.setSubtitle(subject);
            toolbar.setNavigationOnClickListener(view ->
                    NavHostFragment.findNavController(this).navigateUp());


            if (toolbar.getMenu() == null || toolbar.getMenu().size() == 0) {
                toolbar.inflateMenu(R.menu.menu_qa);
            }
            toolbar.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == R.id.action_history) {
                    Bundle b = new Bundle();
                    b.putString(ARG_SUBJECT, subject);
                    NavHostFragment.findNavController(this)
                            .navigate(R.id.action_qaFragment_to_historyFragment, b);
                    return true;
                } else if (id == R.id.action_save) {

                    doSave(v);
                    return true;
                }
                return false;
            });
        }


        Chip chipSubject = v.findViewById(R.id.chipSubject);
        if (chipSubject != null) chipSubject.setText("Predmet: " + subject);

        EditText etQuestion = v.findViewById(R.id.etQuestion);
        TextView tvAnswer = v.findViewById(R.id.tvAnswer);
        FloatingActionButton fabSend = v.findViewById(R.id.fabSend);


        Runnable sendAction = () -> {
            String q = etQuestion.getText().toString().trim();
            if (TextUtils.isEmpty(q)) {
                Toast.makeText(getContext(), "Unesi pitanje.", Toast.LENGTH_SHORT).show();
                return;
            }
            String a = generateAnswer(subject, q);
            tvAnswer.setText(a);
            hideKeyboard(etQuestion);
        };

        if (fabSend != null) {
            fabSend.setOnClickListener(view -> sendAction.run());
        }

        etQuestion.setOnEditorActionListener((tv, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEND ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                            && event.getAction() == KeyEvent.ACTION_DOWN)) {
                sendAction.run();
                return true;
            }
            return false;
        });
    }

    private void doSave(@NonNull View root) {
        EditText etQuestion = root.findViewById(R.id.etQuestion);
        TextView tvAnswer = root.findViewById(R.id.tvAnswer);

        String q = etQuestion.getText().toString().trim();
        String a = tvAnswer.getText().toString();
        if (TextUtils.isEmpty(q) || TextUtils.isEmpty(a) || a.startsWith("ovde se ispisuje")) {
            Toast.makeText(getContext(), "Nema šta da sačuvam.", Toast.LENGTH_SHORT).show();
            return;
        }
        saveQAtoTxt(requireContext(), subject, q, a);
        Toast.makeText(
                getContext(),
                "Sačuvano u: " + FileStore.absolutePath(requireContext(), FileStore.QA_FILE),
                Toast.LENGTH_LONG
        ).show();
    }

    private String generateAnswer(String subject, String question) {
        String s = subject.trim().toLowerCase();
        if (s.contains("matem")) {
            String math = trySimpleMath(question);
            if (math != null) return "Odgovor: " + math;
            return "Za matematičko pitanje \"" + question + "\" pokušaj oblik: 12+7, 9-3, 6*7, 10/4…";
        } else if (s.contains("srps") || s.contains("jezik")) {
            return "Kratak odgovor (demo) za srpski: \"" + question + "\".";
        } else if (s.contains("istor")) {
            return "Istorija (demo): \"" + question + "\".";
        } else if (s.contains("geogr")) {
            return "Geografija (demo): \"" + question + "\".";
        } else {
            return "Predmet: " + subject + "\nPitanje: \"" + question + "\"\nOdgovor (demo).";
        }
    }

    private String trySimpleMath(String q) {
        Pattern p = Pattern.compile("\\b(\\d+)\\s*([+\\-*/])\\s*(\\d+)\\b");
        Matcher m = p.matcher(q.replace(',', '.'));
        if (m.find()) {
            long a = Long.parseLong(m.group(1));
            long b = Long.parseLong(m.group(3));
            switch (m.group(2)) {
                case "+": return String.valueOf(a + b);
                case "-": return String.valueOf(a - b);
                case "*": return String.valueOf(a * b);
                case "/":
                    if (b == 0) return "deljenje nulom nije dozvoljeno";
                    double res = (a * 1.0) / b;
                    if (res == Math.rint(res)) return String.valueOf((long) res);
                    return String.format(Locale.getDefault(), "%.2f", res);
            }
        }
        return null;
    }


    private void saveQAtoTxt(Context ctx, String subject, String q, String a) {
        String safeSubj = subject.replace("|", "¦");
        String safeQ = q.replace("|", "¦");
        String safeA = a.replace("|", "¦");
        String line = System.currentTimeMillis() + "|" + safeSubj + "|" + safeQ + "|" + safeA;
        FileStore.appendLine(ctx, FileStore.QA_FILE, line);
    }

    private void hideKeyboard(View v) {
        InputMethodManager imm =
                (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
    }
}

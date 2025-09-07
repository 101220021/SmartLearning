package com.example.smartlearning;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.card.MaterialCardView;

public class SubjectAdapter extends RecyclerView.Adapter<SubjectAdapter.VH> {

    interface OnSubjectClick { void onClick(String subject); }

    private final String[] data;
    private final OnSubjectClick listener;

    public SubjectAdapter(String[] data, OnSubjectClick l) {
        this.data = data; this.listener = l;
    }

    static class VH extends RecyclerView.ViewHolder {
        MaterialCardView card; TextView title;
        VH(View v) {
            super(v);
            card = v.findViewById(R.id.card);
            title = v.findViewById(R.id.tvTitle);
        }
    }

    @NonNull
    @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int viewType) {
        View v = LayoutInflater.from(p.getContext()).inflate(R.layout.item_subject, p, false);
        return new VH(v);
    }

    @Override public void onBindViewHolder(@NonNull VH h, int pos) {
        String s = data[pos];
        h.title.setText(s);
        h.card.setOnClickListener(v -> listener.onClick(s));
    }

    @Override public int getItemCount() { return data.length; }
}

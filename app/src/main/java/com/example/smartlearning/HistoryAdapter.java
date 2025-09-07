package com.example.smartlearning;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.DateFormat;
import java.util.List;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.VH> {


    public static class Item {
        public final long time;
        public final String question;
        public final String answer;

        public Item(long time, String question, String answer) {
            this.time = time;
            this.question = question;
            this.answer = answer;
        }
    }

    private final List<Item> data;

    public HistoryAdapter(List<Item> data) {
        this.data = data;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Item it = data.get(position);
        DateFormat df = DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT);
        h.tvTime.setText(df.format(it.time));
        h.tvQ.setText("P: " + it.question);
        h.tvA.setText("O: " + it.answer);
    }

    @Override
    public int getItemCount() {
        return data == null ? 0 : data.size();
    }


    static class VH extends RecyclerView.ViewHolder {
        final TextView tvTime, tvQ, tvA;
        VH(@NonNull View itemView) {
            super(itemView);
            tvTime = itemView.findViewById(R.id.tvTime);
            tvQ    = itemView.findViewById(R.id.tvQ);
            tvA    = itemView.findViewById(R.id.tvA);
        }
    }
}

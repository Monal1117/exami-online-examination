package com.example.exami.Adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.exami.AnswerSheetActivity;
import com.example.exami.Model.QuizHistory;
import com.example.exami.R;

import java.util.List;

public class QuizHistoryAdapter extends RecyclerView.Adapter<QuizHistoryAdapter.ViewHolder> {

    private Context context;
    private List<QuizHistory> historyList;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(QuizHistory history);
    }

    public QuizHistoryAdapter(Context context, List<QuizHistory> historyList, OnItemClickListener listener) {
        this.context = context;
        this.historyList = historyList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.quiz_history_item, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        QuizHistory history = historyList.get(position);
        holder.textViewCategory.setText("Category: " + history.getCategory());
        holder.textViewScore.setText("Score: " + history.getScore() + "/" + history.getTotal());
        holder.textViewTimestamp.setText(history.getTimestamp());

        holder.itemView.setOnClickListener(v -> listener.onItemClick(history));
    }

    @Override
    public int getItemCount() {
        return historyList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        TextView textViewCategory, textViewScore, textViewTimestamp;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewCategory = itemView.findViewById(R.id.textViewCategory);
            textViewScore = itemView.findViewById(R.id.textViewScore);
            textViewTimestamp = itemView.findViewById(R.id.textViewTimestamp);
        }
    }
}

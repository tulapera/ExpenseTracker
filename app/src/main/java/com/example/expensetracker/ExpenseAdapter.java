package com.example.expensetracker;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ExpenseAdapter extends RecyclerView.Adapter<ExpenseAdapter.ViewHolder> {

    private List<Expense> expenseList;
    private OnItemClickListener clickListener;
    private OnItemLongClickListener longClickListener;

    public interface OnItemClickListener {
        void onItemClick(Expense expense);
    }

    public interface OnItemLongClickListener {
        void onItemLongClick(Expense expense);
    }

    public ExpenseAdapter(List<Expense> expenseList, OnItemClickListener clickListener, OnItemLongClickListener longClickListener) {
        this.expenseList = expenseList;
        this.clickListener = clickListener;
        this.longClickListener = longClickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_expense, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Expense expense = expenseList.get(position);
        holder.textTitle.setText(expense.getTitle());
        holder.textCategory.setText(expense.getCategory());
        holder.textDate.setText(expense.getDate());
        holder.textAmount.setText(String.format("%.2f ₴", expense.getAmount()));

        holder.itemView.setOnClickListener(v -> clickListener.onItemClick(expense));
        holder.itemView.setOnLongClickListener(v -> {
            longClickListener.onItemLongClick(expense);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return expenseList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView textTitle, textAmount, textCategory, textDate;

        public ViewHolder(View itemView) {
            super(itemView);
            textTitle = itemView.findViewById(R.id.textTitle);
            textCategory = itemView.findViewById(R.id.textCategory);
            textAmount = itemView.findViewById(R.id.textAmount);
            textDate = itemView.findViewById(R.id.textDate);
        }
    }
}
package com.example.expensetracker;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private DatabaseHelper databaseHelper;
    private RecyclerView recyclerView;
    private ExpenseAdapter adapter;
    private FloatingActionButton fabAdd;
    private TextView textTotalAmount;
    private final String[] categories = {"Їжа", "Транспорт", "Дім", "Розваги", "Інше"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);
        recyclerView = findViewById(R.id.recyclerView);
        fabAdd = findViewById(R.id.fabAdd);
        textTotalAmount = findViewById(R.id.textTotalAmount);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        loadExpenses();

        fabAdd.setOnClickListener(v -> showAddExpenseDialog());
    }

    private void loadExpenses() {
        List<Expense> list = databaseHelper.getAllExpenses();
        adapter = new ExpenseAdapter(list, this::showEditExpenseDialog, this::showDeleteDialog);
        recyclerView.setAdapter(adapter);
        calculateTotal(list);
    }

    private void calculateTotal(List<Expense> list) {
        double total = 0;
        for (Expense expense : list) {
            total += expense.getAmount();
        }
        textTotalAmount.setText(String.format("Всього: %.2f ₴", total));
    }

    private String getCurrentDate() {
        return new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(new Date());
    }

    private int getCategoryIndex(String category) {
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equals(category)) return i;
        }
        return 0;
    }

    private void showDeleteDialog(Expense expense) {
        new AlertDialog.Builder(this)
                .setTitle("Видалити запис?")
                .setMessage("Видалити: " + expense.getTitle() + "?")
                .setPositiveButton("Так", (dialog, which) -> {
                    databaseHelper.deleteExpense(expense.getId());
                    loadExpenses();
                })
                .setNegativeButton("Ні", null)
                .show();
    }

    private void showAddExpenseDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_expense, null);
        builder.setView(dialogView);

        EditText editTitle = dialogView.findViewById(R.id.editTitle);
        EditText editAmount = dialogView.findViewById(R.id.editAmount);
        Spinner spinnerCategory = dialogView.findViewById(R.id.spinnerCategory);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(adapter);

        builder.setTitle("Нова витрата")
                .setPositiveButton("Додати", (dialog, id) -> {
                    String title = editTitle.getText().toString();
                    String amountStr = editAmount.getText().toString();
                    String category = spinnerCategory.getSelectedItem().toString();

                    if (!title.isEmpty() && !amountStr.isEmpty()) {
                        double amount = Double.parseDouble(amountStr);
                        databaseHelper.addExpense(title, amount, category, getCurrentDate());
                        loadExpenses();
                    }
                })
                .setNegativeButton("Скасувати", (dialog, id) -> dialog.cancel());

        builder.create().show();
    }

    private void showEditExpenseDialog(Expense expense) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = this.getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_add_expense, null);
        builder.setView(dialogView);

        EditText editTitle = dialogView.findViewById(R.id.editTitle);
        EditText editAmount = dialogView.findViewById(R.id.editAmount);
        Spinner spinnerCategory = dialogView.findViewById(R.id.spinnerCategory);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, categories);
        spinnerCategory.setAdapter(adapter);

        editTitle.setText(expense.getTitle());
        editAmount.setText(String.valueOf(expense.getAmount()));
        spinnerCategory.setSelection(getCategoryIndex(expense.getCategory()));

        builder.setTitle("Редагувати")
                .setPositiveButton("Зберегти", (dialog, id) -> {
                    String title = editTitle.getText().toString();
                    String amountStr = editAmount.getText().toString();
                    String category = spinnerCategory.getSelectedItem().toString();

                    if (!title.isEmpty() && !amountStr.isEmpty()) {
                        double amount = Double.parseDouble(amountStr);
                        databaseHelper.updateExpense(expense.getId(), title, amount, category);
                        loadExpenses();
                    }
                })
                .setNegativeButton("Скасувати", null);

        builder.create().show();
    }
}
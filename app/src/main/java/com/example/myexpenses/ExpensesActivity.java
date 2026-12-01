package com.example.myexpenses;

import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class ExpensesActivity extends AppCompatActivity {

    private ExpenseDatabase db;
    private int categoryId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_expenses);

        categoryId = getIntent().getIntExtra("CATEGORY_ID", -1);
        String categoryName = getIntent().getStringExtra("CATEGORY_NAME");

        if (getSupportActionBar() != null && categoryName != null) {
            getSupportActionBar().setTitle(categoryName);
        }

        db = ExpenseDatabase.getDatabase(this);

        EditText etTitle = findViewById(R.id.etExpenseTitle);
        EditText etAmount = findViewById(R.id.etExpenseAmount);
        Button btnAdd = findViewById(R.id.btnAddExpense);
        RecyclerView rv = findViewById(R.id.rvExpenses);

        rv.setLayoutManager(new LinearLayoutManager(this));
        ExpenseAdapter adapter = new ExpenseAdapter(expense -> {
            new AlertDialog.Builder(this)
                    .setTitle("حذف المصروف")
                    .setMessage("هل تريد حذف (" + expense.title + ")؟")
                    .setPositiveButton("حذف", (dialog, which) -> {
                        ExpenseDatabase.databaseWriteExecutor.execute(() -> db.expenseDao().delete(expense));
                    })
                    .setNegativeButton("إلغاء", null)
                    .show();
        });
        rv.setAdapter(adapter);

        // عرض مصاريف هذا التصنيف فقط وتحديثها تلقائياً
        db.expenseDao().getByCategory(categoryId).observe(this, adapter::setExpenses);

        // زر إضافة مصروف جديد
        btnAdd.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String amountStr = etAmount.getText().toString().trim();
            if (!title.isEmpty() && !amountStr.isEmpty() && categoryId != -1) {
                double amount = Double.parseDouble(amountStr);
                Expense expense = new Expense(categoryId, title, amount, System.currentTimeMillis());
                ExpenseDatabase.databaseWriteExecutor.execute(() -> db.expenseDao().insert(expense));
                etTitle.setText("");
                etAmount.setText("");
            }
        });
    }
}
package com.example.myexpenses;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

public class MainActivity extends AppCompatActivity {

    private ExpenseDatabase db;
    private CategoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = ExpenseDatabase.getDatabase(this);

        EditText etName = findViewById(R.id.etCategoryName);
        EditText etBudget = findViewById(R.id.etCategoryBudget);
        Button btnAdd = findViewById(R.id.btnAddCategory);
        RecyclerView rv = findViewById(R.id.rvCategories);

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new CategoryAdapter(
                // الضغط العادي: فتح شاشة المصاريف وتمرير رقم التصنيف واسمه
                item -> {
                    Intent intent = new Intent(MainActivity.this, ExpensesActivity.class);
                    intent.putExtra("CATEGORY_ID", item.id);
                    intent.putExtra("CATEGORY_NAME", item.name);
                    startActivity(intent);
                },
                // الضغط المطول: رسالة تأكيد الحذف مع تنبيه حذف المصاريف
                item -> new AlertDialog.Builder(this)
                        .setTitle("حذف التصنيف")
                        .setMessage("هل أنت متأكد؟ سيتم حذف جميع مصاريف (" + item.name + ") تلقائياً.")
                        .setPositiveButton("حذف", (dialog, which) -> {
                            Category cat = new Category(item.name, item.budget);
                            cat.id = item.id;
                            ExpenseDatabase.databaseWriteExecutor.execute(() -> db.categoryDao().delete(cat));
                        })
                        .setNegativeButton("إلغاء", null)
                        .show()
        );
        rv.setAdapter(adapter);

        // مراقبة البيانات وتحديث القائمة + حساب المجموع الكلي في شريط العنوان (+1 إضافي)
        db.categoryDao().getCategoriesWithTotal().observe(this, list -> {
            adapter.setCategories(list);
            double grandTotal = 0;
            for (CategoryTotal item : list) {
                grandTotal += item.total;
            }
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Total: " + grandTotal);
            }
        });

        // زر إضافة تصنيف جديد
        btnAdd.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String budgetStr = etBudget.getText().toString().trim();
            if (!name.isEmpty() && !budgetStr.isEmpty()) {
                double budget = Double.parseDouble(budgetStr);
                ExpenseDatabase.databaseWriteExecutor.execute(() -> {
                    db.categoryDao().insert(new Category(name, budget));
                });
                etName.setText("");
                etBudget.setText("");
            }
        });
    }
}
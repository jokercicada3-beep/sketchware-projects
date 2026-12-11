package sketchware.expensetracker;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    SharedPreferences db;
    EditText txtAmount;
    Button btnAdd, btnClear;
    ListView lstExpenses;
    TextView lblTotal;
    ArrayList<String> expenses = new ArrayList<>();
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main);
        db = getSharedPreferences("sketchware_db", Context.MODE_PRIVATE);

        txtAmount = findViewById(R.id.txtAmount);
        btnAdd = findViewById(R.id.btnAdd);
        btnClear = findViewById(R.id.btnClear);
        lstExpenses = findViewById(R.id.lstExpenses);
        lblTotal = findViewById(R.id.lblTotal);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, expenses);
        lstExpenses.setAdapter(adapter);

        load();

        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String amt = txtAmount.getText().toString().trim();
                if (!amt.isEmpty()) {
                    expenses.add(amt);
                    save();
                    adapter.notifyDataSetChanged();
                    updateTotal();
                    txtAmount.setText("");
                }
            }
        });

        btnClear.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                expenses.clear();
                save();
                adapter.notifyDataSetChanged();
                updateTotal();
            }
        });
    }

    void load() {
        String raw = db.getString("expenses", "");
        expenses.clear();
        if (!raw.isEmpty()) {
            for (String s : raw.split("\n")) {
                if (!s.isEmpty()) expenses.add(s);
            }
        }
        adapter.notifyDataSetChanged();
        updateTotal();
    }

    void save() {
        StringBuilder sb = new StringBuilder();
        for (String s : expenses) sb.append(s).append("\n");
        db.edit().putString("expenses", sb.toString()).apply();
    }

    void updateTotal() {
        double total = 0;
        for (String s : expenses) {
            try { total += Double.parseDouble(s); } catch (Exception ignored) {}
        }
        lblTotal.setText("المجموع: " + total);
    }
}
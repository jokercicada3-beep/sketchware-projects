package sketchware.adminuserkeys;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Random;

public class Screen3Activity extends AppCompatActivity {
    SharedPreferences db;
    ListView lstUsers;
    Button btnGenKey, btnDelUser, btnToggleStatus;
    TextView lblKeyOut;
    ArrayList<String> users = new ArrayList<>();
    ArrayAdapter<String> adapter;
    int selectedPos = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen3);
        db = getSharedPreferences("sketchware_db", Context.MODE_PRIVATE);

        String session = db.getString("session", "");
        if (session.isEmpty() || !session.split("\\|")[2].equals("Admin")) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        lstUsers = findViewById(R.id.lstUsers);
        btnGenKey = findViewById(R.id.btnGenKey);
        btnDelUser = findViewById(R.id.btnDelUser);
        btnToggleStatus = findViewById(R.id.btnToggleStatus);
        lblKeyOut = findViewById(R.id.lblKeyOut);

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_single_choice, users);
        lstUsers.setAdapter(adapter);
        lstUsers.setChoiceMode(ListView.CHOICE_MODE_SINGLE);
        lstUsers.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                selectedPos = position;
            }
        });

        loadUsers();

        btnGenKey.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String key = generateKey();
                String raw = db.getString("keys", "");
                ArrayList<String> keys = new ArrayList<>();
                if (!raw.isEmpty()) for (String s : raw.split("\n")) if (!s.isEmpty()) keys.add(s);
                keys.add(key);
                StringBuilder sb = new StringBuilder();
                for (String s : keys) sb.append(s).append("\n");
                db.edit().putString("keys", sb.toString()).apply();
                lblKeyOut.setText("المفتاح المولّد: " + key);
            }
        });

        btnDelUser.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectedPos < 0) {
                    Toast.makeText(Screen3Activity.this, "اختر مستخدم", Toast.LENGTH_SHORT).show();
                    return;
                }
                users.remove(selectedPos);
                saveUsers();
                adapter.notifyDataSetChanged();
                selectedPos = -1;
            }
        });

        btnToggleStatus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (selectedPos < 0) {
                    Toast.makeText(Screen3Activity.this, "اختر مستخدم", Toast.LENGTH_SHORT).show();
                    return;
                }
                String s = users.get(selectedPos);
                String[] parts = s.split("\\|");
                if (parts.length >= 5) {
                    parts[4] = parts[4].equals("active") ? "suspended" : "active";
                    StringBuilder ns = new StringBuilder();
                    for (int i = 0; i < parts.length; i++) {
                        if (i > 0) ns.append("|");
                        ns.append(parts[i]);
                    }
                    users.set(selectedPos, ns.toString());
                    saveUsers();
                    adapter.notifyDataSetChanged();
                }
            }
        });
    }

    void loadUsers() {
        users.clear();
        String raw = db.getString("users", "");
        if (!raw.isEmpty()) for (String s : raw.split("\n")) if (!s.isEmpty()) users.add(s);
        adapter.notifyDataSetChanged();
    }

    void saveUsers() {
        StringBuilder sb = new StringBuilder();
        for (String s : users) sb.append(s).append("\n");
        db.edit().putString("users", sb.toString()).apply();
    }

    String generateKey() {
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789";
        Random r = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 8; i++) sb.append(chars.charAt(r.nextInt(chars.length())));
        return sb.toString();
    }
}
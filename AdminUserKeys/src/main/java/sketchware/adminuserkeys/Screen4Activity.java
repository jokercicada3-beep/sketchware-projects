package sketchware.adminuserkeys;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class Screen4Activity extends AppCompatActivity {
    SharedPreferences db;
    EditText txtEnterKey;
    Button btnActivate;
    TextView lblStatus, lblMyKey;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen4);
        db = getSharedPreferences("sketchware_db", Context.MODE_PRIVATE);

        String session = db.getString("session", "");
        if (session.isEmpty() || session.split("\\|")[2].equals("Admin")) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        txtEnterKey = findViewById(R.id.txtEnterKey);
        btnActivate = findViewById(R.id.btnActivate);
        lblStatus = findViewById(R.id.lblStatus);
        lblMyKey = findViewById(R.id.lblMyKey);

        String[] parts = session.split("\\|");
        String myKey = parts.length > 3 ? parts[3] : "";
        String status = parts.length > 4 ? parts[4] : "pending";
        lblMyKey.setText("مفتاحك: " + myKey);
        lblStatus.setText("الحالة: " + status);

        btnActivate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String key = txtEnterKey.getText().toString().trim();
                if (key.isEmpty()) {
                    Toast.makeText(Screen4Activity.this, "أدخل المفتاح", Toast.LENGTH_SHORT).show();
                    return;
                }
                String rawKeys = db.getString("keys", "");
                ArrayList<String> keys = new ArrayList<>();
                if (!rawKeys.isEmpty()) for (String s : rawKeys.split("\n")) if (!s.isEmpty()) keys.add(s);

                if (keys.contains(key)) {
                    keys.remove(key);
                    StringBuilder sb = new StringBuilder();
                    for (String s : keys) sb.append(s).append("\n");
                    db.edit().putString("keys", sb.toString()).apply();

                    ArrayList<String> users = getUsers();
                    for (int i = 0; i < users.size(); i++) {
                        String[] p = users.get(i).split("\\|");
                        if (p.length > 0 && p[0].equals(parts[0])) {
                            p[3] = key;
                            p[4] = "active";
                            StringBuilder ns = new StringBuilder();
                            for (int j = 0; j < p.length; j++) {
                                if (j > 0) ns.append("|");
                                ns.append(p[j]);
                            }
                            users.set(i, ns.toString());
                            break;
                        }
                    }
                    saveUsers(users);

                    db.edit().putString("session", parts[0] + "|" + parts[1] + "|" + parts[2] + "|" + key + "|active").apply();
                    lblMyKey.setText("مفتاحك: " + key);
                    lblStatus.setText("الحالة: active");
                    Toast.makeText(Screen4Activity.this, "تم التفعيل", Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(Screen4Activity.this, "مفتاح غير صحيح أو مستهلك", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    ArrayList<String> getUsers() {
        String raw = db.getString("users", "");
        ArrayList<String> list = new ArrayList<>();
        if (!raw.isEmpty()) for (String s : raw.split("\n")) if (!s.isEmpty()) list.add(s);
        return list;
    }

    void saveUsers(ArrayList<String> list) {
        StringBuilder sb = new StringBuilder();
        for (String s : list) sb.append(s).append("\n");
        db.edit().putString("users", sb.toString()).apply();
    }
}
package sketchware.adminuserkeys;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    SharedPreferences db;
    EditText txtUser, txtPass;
    Button btnLogin, btnGoReg;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.main);
        db = getSharedPreferences("sketchware_db", Context.MODE_PRIVATE);

        txtUser = findViewById(R.id.txtUser);
        txtPass = findViewById(R.id.txtPass);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoReg = findViewById(R.id.btnGoReg);

        String session = db.getString("session", "");
        if (!session.isEmpty()) {
            String[] parts = session.split("\\|");
            if (parts.length > 2 && parts[2].equals("Admin")) {
                startActivity(new Intent(this, Screen3Activity.class));
            } else {
                startActivity(new Intent(this, Screen4Activity.class));
            }
            finish();
        }

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String u = txtUser.getText().toString().trim();
                String p = txtPass.getText().toString().trim();
                ArrayList<String> users = getUsers();
                boolean found = false;
                String role = "";
                for (String s : users) {
                    String[] parts = s.split("\\|");
                    if (parts.length >= 3 && parts[0].equals(u) && parts[1].equals(p)) {
                        found = true;
                        role = parts[2];
                        db.edit().putString("session", s).apply();
                        break;
                    }
                }
                if (found) {
                    if (role.equals("Admin")) startActivity(new Intent(MainActivity.this, Screen3Activity.class));
                    else startActivity(new Intent(MainActivity.this, Screen4Activity.class));
                    finish();
                } else {
                    Toast.makeText(MainActivity.this, "بيانات خاطئة", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnGoReg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(MainActivity.this, Screen2Activity.class));
            }
        });
    }

    ArrayList<String> getUsers() {
        String raw = db.getString("users", "");
        ArrayList<String> list = new ArrayList<>();
        if (!raw.isEmpty()) {
            for (String s : raw.split("\n")) if (!s.isEmpty()) list.add(s);
        }
        return list;
    }
}
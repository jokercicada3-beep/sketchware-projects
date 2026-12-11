package sketchware.adminuserkeys;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class Screen2Activity extends AppCompatActivity {
    SharedPreferences db;
    EditText txtNewUser, txtNewPass;
    Spinner spRole;
    Button btnCreate, btnBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.screen2);
        db = getSharedPreferences("sketchware_db", Context.MODE_PRIVATE);

        txtNewUser = findViewById(R.id.txtNewUser);
        txtNewPass = findViewById(R.id.txtNewPass);
        spRole = findViewById(R.id.spRole);
        btnCreate = findViewById(R.id.btnCreate);
        btnBack = findViewById(R.id.btnBack);

        ArrayAdapter<CharSequence> roleAdapter = ArrayAdapter.createFromResource(this, R.array.roles, android.R.layout.simple_spinner_item);
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spRole.setAdapter(roleAdapter);

        btnCreate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String nu = txtNewUser.getText().toString().trim();
                String np = txtNewPass.getText().toString().trim();
                String role = spRole.getSelectedItem().toString();
                if (nu.isEmpty() || np.isEmpty()) {
                    Toast.makeText(Screen2Activity.this, "أكمل البيانات", Toast.LENGTH_SHORT).show();
                    return;
                }
                ArrayList<String> users = getUsers();
                for (String s : users) {
                    if (s.startsWith(nu + "|")) {
                        Toast.makeText(Screen2Activity.this, "المستخدم موجود", Toast.LENGTH_SHORT).show();
                        return;
                    }
                }
                users.add(nu + "|" + np + "|" + role + "| |pending");
                saveUsers(users);
                finish();
            }
        });

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) { finish(); }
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
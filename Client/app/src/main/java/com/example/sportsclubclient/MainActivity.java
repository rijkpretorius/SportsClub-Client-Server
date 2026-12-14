package com.example.sportsclubclient;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    private EditText edtIP;
    private EditText edtMemberName;
    private Button btnConnect;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        edtIP = findViewById(R.id.edt_server_ip);
        edtMemberName = findViewById(R.id.edt_member_name);
        btnConnect = findViewById(R.id.btn_connect);


        SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
        String savedIP = prefs.getString("server_ip","192.168.1.100");
        String savedName = prefs.getString("member_name","");
        edtIP.setText(savedIP);
        edtMemberName.setText(savedName);


        btnConnect.setOnClickListener(v -> {
            String ip = edtIP.getText().toString().trim();
            String name = edtMemberName.getText().toString();
            prefs.edit().putString("server_ip",ip).apply();
            prefs.edit().putString("member_name",name).apply();

            Intent intent = new Intent(MainActivity.this, TeamActivity.class);
            intent.putExtra("member_name",name);
            intent.putExtra("server_ip",ip);
            startActivity(intent);
        });
    }
}
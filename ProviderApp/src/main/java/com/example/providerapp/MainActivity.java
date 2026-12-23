package com.example.providerapp;

import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText etName, etRollNo, etDept;
    private Button btnInsert, btnLoad, btnClear;
    private TextView tvDisplay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etName = findViewById(R.id.etName);
        etRollNo = findViewById(R.id.etRollNo);
        etDept = findViewById(R.id.etDept);
        btnInsert = findViewById(R.id.btnInsert);
        btnLoad = findViewById(R.id.btnLoad);
        btnClear = findViewById(R.id.btnClear);
        tvDisplay = findViewById(R.id.tvDisplay);

        btnInsert.setOnClickListener(v -> insertStudent());
        btnLoad.setOnClickListener(v -> loadStudents());
        btnClear.setOnClickListener(v -> clearInputs());

        // Automatically load existing records on launch
        loadStudents();
    }

    private void insertStudent() {
        String name = etName.getText().toString().trim();
        String rollNo = etRollNo.getText().toString().trim();
        String dept = etDept.getText().toString().trim();

        if (name.isEmpty() || rollNo.isEmpty() || dept.isEmpty()) {
            Toast.makeText(this, "Please fill in all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_NAME, name);
        values.put(DatabaseHelper.COL_ROLL_NO, rollNo);
        values.put(DatabaseHelper.COL_DEPARTMENT, dept);

        try {
            Uri newUri = getContentResolver().insert(StudentProvider.CONTENT_URI, values);
            if (newUri != null) {
                Toast.makeText(this, "Student Added: " + newUri.getLastPathSegment(), Toast.LENGTH_SHORT).show();
                clearInputs();
                loadStudents();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error inserting student: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void loadStudents() {
        Cursor cursor = getContentResolver().query(StudentProvider.CONTENT_URI, null, null, null, DatabaseHelper.COL_ID + " ASC");

        if (cursor == null) {
            tvDisplay.setText("No cursor returned.");
            return;
        }

        StringBuilder builder = new StringBuilder();
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID));
                String name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_NAME));
                String rollNo = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ROLL_NO));
                String dept = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DEPARTMENT));

                builder.append(String.format("ID: %d | Roll: %s\nName: %s\nDept: %s\n------------------------\n",
                        id, rollNo, name, dept));
            } while (cursor.moveToNext());
            cursor.close();
            tvDisplay.setText(builder.toString());
        } else {
            tvDisplay.setText("Database is empty. Insert records to share.");
            cursor.close();
        }
    }

    private void clearInputs() {
        etName.setText("");
        etRollNo.setText("");
        etDept.setText("");
        etName.requestFocus();
    }
}

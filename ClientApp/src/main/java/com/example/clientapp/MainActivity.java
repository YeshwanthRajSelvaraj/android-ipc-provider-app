package com.example.clientapp;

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

    // Must match the Provider's authority and path exactly
    public static final String AUTHORITY = "com.example.providerapp.studentprovider";
    public static final String PATH_STUDENTS = "students";
    public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY + "/" + PATH_STUDENTS);

    // Columns corresponding to provider's schema
    public static final String COL_ID = "_id";
    public static final String COL_NAME = "name";
    public static final String COL_ROLL_NO = "roll_no";
    public static final String COL_DEPARTMENT = "department";

    private EditText etClientName, etClientRollNo, etClientDept;
    private Button btnClientInsert, btnClientFetch, btnClientUpdate, btnClientDelete;
    private TextView tvClientDisplay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etClientName = findViewById(R.id.etClientName);
        etClientRollNo = findViewById(R.id.etClientRollNo);
        etClientDept = findViewById(R.id.etClientDept);

        btnClientInsert = findViewById(R.id.btnClientInsert);
        btnClientFetch = findViewById(R.id.btnClientFetch);
        btnClientUpdate = findViewById(R.id.btnClientUpdate);
        btnClientDelete = findViewById(R.id.btnClientDelete);
        tvClientDisplay = findViewById(R.id.tvClientDisplay);

        btnClientInsert.setOnClickListener(v -> insertStudentFromClient());
        btnClientFetch.setOnClickListener(v -> fetchStudentsFromProvider());
        btnClientUpdate.setOnClickListener(v -> updateStudentFromClient());
        btnClientDelete.setOnClickListener(v -> deleteStudentFromClient());

        // Fetch on startup
        fetchStudentsFromProvider();
    }

    private void insertStudentFromClient() {
        String name = etClientName.getText().toString().trim();
        String rollNo = etClientRollNo.getText().toString().trim();
        String dept = etClientDept.getText().toString().trim();

        if (name.isEmpty() || rollNo.isEmpty() || dept.isEmpty()) {
            Toast.makeText(this, "Please provide Name, Roll No, and Dept", Toast.LENGTH_SHORT).show();
            return;
        }

        ContentValues values = new ContentValues();
        values.put(COL_NAME, name);
        values.put(COL_ROLL_NO, rollNo);
        values.put(COL_DEPARTMENT, dept);

        try {
            Uri insertedUri = getContentResolver().insert(CONTENT_URI, values);
            if (insertedUri != null) {
                Toast.makeText(this, "Inserted into Provider App: " + insertedUri, Toast.LENGTH_SHORT).show();
                clearInputs();
                fetchStudentsFromProvider();
            }
        } catch (SecurityException se) {
            Toast.makeText(this, "Security Exception: Provider not accessible or not exported", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void fetchStudentsFromProvider() {
        try {
            Cursor cursor = getContentResolver().query(CONTENT_URI, null, null, null, COL_ID + " ASC");

            if (cursor == null) {
                tvClientDisplay.setText("Could not access Content Provider.\nCheck if Provider App is installed and exported.");
                return;
            }

            StringBuilder sb = new StringBuilder();
            if (cursor.moveToFirst()) {
                int count = 0;
                do {
                    count++;
                    int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID));
                    String name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME));
                    String rollNo = cursor.getString(cursor.getColumnIndexOrThrow(COL_ROLL_NO));
                    String dept = cursor.getString(cursor.getColumnIndexOrThrow(COL_DEPARTMENT));

                    sb.append(String.format("[%d] ID: %d | Roll No: %s\n     Name: %s\n     Department: %s\n\n",
                            count, id, rollNo, name, dept));
                } while (cursor.moveToNext());
                cursor.close();
                tvClientDisplay.setText(sb.toString());
            } else {
                cursor.close();
                tvClientDisplay.setText("Connected to Provider App, but database has 0 records.");
            }
        } catch (SecurityException se) {
            tvClientDisplay.setText("Permission/Security Error: Cannot read Provider.\n" + se.getMessage());
        } catch (Exception e) {
            tvClientDisplay.setText("Failed to query Provider App: " + e.getMessage());
        }
    }

    private void updateStudentFromClient() {
        String rollNo = etClientRollNo.getText().toString().trim();
        String dept = etClientDept.getText().toString().trim();
        String name = etClientName.getText().toString().trim();

        if (rollNo.isEmpty()) {
            Toast.makeText(this, "Enter Roll No of the student to update", Toast.LENGTH_SHORT).show();
            return;
        }

        ContentValues values = new ContentValues();
        if (!name.isEmpty()) values.put(COL_NAME, name);
        if (!dept.isEmpty()) values.put(COL_DEPARTMENT, dept);

        if (values.size() == 0) {
            Toast.makeText(this, "Enter updated Name or Department", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int rows = getContentResolver().update(
                    CONTENT_URI,
                    values,
                    COL_ROLL_NO + " = ?",
                    new String[]{rollNo}
            );

            if (rows > 0) {
                Toast.makeText(this, "Updated " + rows + " record(s) in Provider App", Toast.LENGTH_SHORT).show();
                clearInputs();
                fetchStudentsFromProvider();
            } else {
                Toast.makeText(this, "No record found with Roll No: " + rollNo, Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Update error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void deleteStudentFromClient() {
        String rollNo = etClientRollNo.getText().toString().trim();

        if (rollNo.isEmpty()) {
            Toast.makeText(this, "Enter Roll No of the student to delete", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int rows = getContentResolver().delete(
                    CONTENT_URI,
                    COL_ROLL_NO + " = ?",
                    new String[]{rollNo}
            );

            if (rows > 0) {
                Toast.makeText(this, "Deleted " + rows + " record(s) from Provider App", Toast.LENGTH_SHORT).show();
                clearInputs();
                fetchStudentsFromProvider();
            } else {
                Toast.makeText(this, "No record found with Roll No: " + rollNo, Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Delete error: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private void clearInputs() {
        etClientName.setText("");
        etClientRollNo.setText("");
        etClientDept.setText("");
        etClientName.requestFocus();
    }
}

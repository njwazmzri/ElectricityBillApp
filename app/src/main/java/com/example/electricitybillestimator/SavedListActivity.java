package com.example.electricitybillestimator;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class SavedListActivity extends AppCompatActivity {

    ListView listViewBills;
    DatabaseHelper dbHelper;
    ArrayList<String> displayList;
    ArrayList<Integer> idList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_saved_list);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Saved Bills");
        }

        listViewBills = findViewById(R.id.listViewBills);
        dbHelper = new DatabaseHelper(this);

        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            int selectedBillId = idList.get(position);
            Intent intent = new Intent(SavedListActivity.this, DetailActivity.class);
            intent.putExtra("BILL_ID", selectedBillId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills(); // Refresh list after edit or delete
    }

    private void loadBills() {
        displayList = new ArrayList<>();
        idList = new ArrayList<>();

        Cursor cursor = dbHelper.getAllBills();
        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No saved bills found.", Toast.LENGTH_SHORT).show();
        } else {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID));
                String month = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MONTH));
                double finalCost = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FINAL));

                idList.add(id);
                // Display Month and Final Cost ONLY as required
                displayList.add(String.format(Locale.US, "%s  —  RM %.2f", month, finalCost));
            }
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, displayList);
        listViewBills.setAdapter(adapter);
    }
}
package com.example.electricitybillestimator;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.Arrays;
import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    Spinner spinnerDetailMonth;
    EditText etDetailUnits;
    SeekBar seekBarDetailRebate;
    TextView tvDetailRebateLabel, tvDetailTotal, tvDetailFinal;
    Button btnUpdateBill, btnDeleteBill;

    DatabaseHelper dbHelper;
    int billId;
    String[] months = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Bill Details");
        }

        dbHelper = new DatabaseHelper(this);
        billId = getIntent().getIntExtra("BILL_ID", -1);

        spinnerDetailMonth = findViewById(R.id.spinnerDetailMonth);
        etDetailUnits = findViewById(R.id.etDetailUnits);
        seekBarDetailRebate = findViewById(R.id.seekBarDetailRebate);
        tvDetailRebateLabel = findViewById(R.id.tvDetailRebateLabel);
        tvDetailTotal = findViewById(R.id.tvDetailTotal);
        tvDetailFinal = findViewById(R.id.tvDetailFinal);
        btnUpdateBill = findViewById(R.id.btnUpdateBill);
        btnDeleteBill = findViewById(R.id.btnDeleteBill);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, months);
        spinnerDetailMonth.setAdapter(adapter);

        seekBarDetailRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvDetailRebateLabel.setText("Rebate Percentage: " + progress + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        loadBillDetails();

        btnUpdateBill.setOnClickListener(v -> updateRecord());
        btnDeleteBill.setOnClickListener(v -> confirmDelete());
    }

    private void loadBillDetails() {
        Cursor cursor = dbHelper.getBillById(billId);
        if (cursor.moveToFirst()) {
            String month = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MONTH));
            double units = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_UNITS));
            int rebate = (int) cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REBATE));
            double total = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TOTAL));
            double finalCost = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FINAL));

            int monthIndex = Arrays.asList(months).indexOf(month);
            if (monthIndex >= 0) spinnerDetailMonth.setSelection(monthIndex);

            etDetailUnits.setText(String.valueOf(units));
            seekBarDetailRebate.setProgress(rebate);
            tvDetailRebateLabel.setText("Rebate Percentage: " + rebate + "%");
            tvDetailTotal.setText(String.format(Locale.US, "Total Charges: RM %.2f", total));
            tvDetailFinal.setText(String.format(Locale.US, "Final Cost: RM %.2f", finalCost));
        }
        cursor.close();
    }

    private void updateRecord() {
        String unitStr = etDetailUnits.getText().toString().trim();
        if (unitStr.isEmpty()) {
            etDetailUnits.setError("Please enter units (1 - 1000 kWh)");
            return;
        }

        double units = Double.parseDouble(unitStr);
        if (units < 1 || units > 1000) {
            etDetailUnits.setError("Units must be between 1 and 1000 kWh");
            return;
        }

        String month = spinnerDetailMonth.getSelectedItem().toString();
        double rebate = seekBarDetailRebate.getProgress();
        double totalCharges = MainActivity.calculateBlockCharges(units);
        double finalCost = totalCharges - (totalCharges * (rebate / 100.0));

        boolean updated = dbHelper.updateBill(billId, month, units, rebate, totalCharges, finalCost);
        if (updated) {
            tvDetailTotal.setText(String.format(Locale.US, "Total Charges: RM %.2f", totalCharges));
            tvDetailFinal.setText(String.format(Locale.US, "Final Cost: RM %.2f", finalCost));
            Toast.makeText(this, "Record updated!", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete this record?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (dbHelper.deleteBill(billId)) {
                        Toast.makeText(this, "Record deleted.", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
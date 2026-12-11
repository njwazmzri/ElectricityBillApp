package com.example.electricitybillestimator;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText etUnits;
    SeekBar seekBarRebate;
    TextView tvRebateLabel, tvTotalCharges, tvFinalCost;
    Button btnCalculate, btnViewSaved, btnAbout;
    DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebateLabel = findViewById(R.id.tvRebateLabel);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnViewSaved = findViewById(R.id.btnViewSaved);
        btnAbout = findViewById(R.id.btnAbout);

        String[] months = {"January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, months);
        spinnerMonth.setAdapter(adapter);

        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                tvRebateLabel.setText("3. Rebate Percentage: " + progress + "%");
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnCalculate.setOnClickListener(v -> calculateAndSave());

        btnViewSaved.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SavedListActivity.class);
            startActivity(intent);
        });

        btnAbout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AboutActivity.class);
            startActivity(intent);
        });
    }

    private void calculateAndSave() {
        String unitStr = etUnits.getText().toString().trim();

        if (unitStr.isEmpty()) {
            etUnits.setError("Please enter electricity units (1 - 1000 kWh)");
            etUnits.requestFocus();
            return;
        }

        double units;
        try {
            units = Double.parseDouble(unitStr);
        } catch (NumberFormatException e) {
            etUnits.setError("Invalid number format");
            etUnits.requestFocus();
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000 kWh");
            etUnits.requestFocus();
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        double rebatePercent = seekBarRebate.getProgress();

        double totalCharges = calculateBlockCharges(units);
        double finalCost = totalCharges - (totalCharges * (rebatePercent / 100.0));

        tvTotalCharges.setText(String.format(Locale.US, "Total Charges: RM %.2f", totalCharges));
        tvFinalCost.setText(String.format(Locale.US, "Final Cost After Rebate: RM %.2f", finalCost));

        boolean inserted = dbHelper.insertBill(month, units, rebatePercent, totalCharges, finalCost);
        if (inserted) {
            Toast.makeText(this, "Bill calculated and saved to database!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to save record.", Toast.LENGTH_SHORT).show();
        }
    }

    public static double calculateBlockCharges(double units) {
        double remaining = units;
        double total = 0.0;

        double b1 = Math.min(remaining, 200.0);
        total += b1 * 0.218;
        remaining -= b1;

        if (remaining > 0) {
            double b2 = Math.min(remaining, 100.0);
            total += b2 * 0.334;
            remaining -= b2;
        }

        if (remaining > 0) {
            double b3 = Math.min(remaining, 300.0);
            total += b3 * 0.516;
            remaining -= b3;
        }

        if (remaining > 0) {
            total += remaining * 0.546;
        }

        return total;
    }
}
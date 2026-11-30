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
import android.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.Locale;
public class BillDetailActivity extends AppCompatActivity {
    private DatabaseHelper databaseHelper;
    private int billId;
    private Spinner spinnerDetailMonth;
    private EditText editTextDetailUnits;
    private SeekBar seekBarDetailRebate;
    private TextView textViewDetailRebate;
    private TextView textViewDetailTotal;
    private TextView textViewDetailRebateAmount;
    private TextView textViewDetailFinal;
    private Button buttonSaveChanges;
    private Button buttonDeleteBill;
    private final String[] months = {
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
    };
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bill_detail);
        databaseHelper = new DatabaseHelper(this);
        billId = getIntent().getIntExtra("BILL_ID", -1);
        if (billId == -1) {
            Toast.makeText(this, "Invalid bill record",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        spinnerDetailMonth = findViewById(R.id.spinnerDetailMonth);
        editTextDetailUnits = findViewById(R.id.editTextDetailUnits);
        seekBarDetailRebate = findViewById(R.id.seekBarDetailRebate);
        textViewDetailRebate = findViewById(R.id.textViewDetailRebate);
        textViewDetailTotal = findViewById(R.id.textViewDetailTotal);
        textViewDetailRebateAmount =
                findViewById(R.id.textViewDetailRebateAmount);
        textViewDetailFinal = findViewById(R.id.textViewDetailFinal);
        buttonSaveChanges = findViewById(R.id.buttonSaveChanges);
        buttonDeleteBill = findViewById(R.id.buttonDeleteBill);
        // Populate month dropdown
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );
        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );
        spinnerDetailMonth.setAdapter(adapter);
        // Update rebate label when slider moves
        seekBarDetailRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {
                        textViewDetailRebate.setText(progress + "%");
                    }
                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }
                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );
        loadBillDetails();
        buttonSaveChanges.setOnClickListener(v -> saveChanges());
        buttonDeleteBill.setOnClickListener(v -> confirmDelete());
    }
    private void loadBillDetails() {
        Cursor cursor = databaseHelper.getBillById(billId);
        if (cursor != null) {
            try {
                if (cursor.moveToFirst()) {
                    String month = cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_MONTH
                            )
                    );
                    int units = cursor.getInt(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_UNITS
                            )
                    );
                    int rebate = cursor.getInt(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_REBATE_PERCENT
                            )
                    );
                    spinnerDetailMonth.setSelection(
                            java.util.Arrays.asList(months).indexOf(month)
                    );
                    editTextDetailUnits.setText(String.valueOf(units));
                    seekBarDetailRebate.setProgress(rebate);
                    displayBill(units, rebate);
                } else {
                    Toast.makeText(this, "Bill not found",
                            Toast.LENGTH_SHORT).show();
                    finish();
                }
            } finally {
                cursor.close();
            }
        }
    }
    private void displayBill(int units, int rebatePercentage) {
        double totalCharges =
                BillCalculator.calculateTotalCharges(units);
        double finalCost =
                BillCalculator.calculateFinalCost(
                        totalCharges, rebatePercentage
                );
        double rebateAmount = totalCharges - finalCost;
        textViewDetailTotal.setText(
                String.format(Locale.getDefault(),
                        "Total Charges: RM %.2f", totalCharges)
        );
        textViewDetailRebateAmount.setText(
                String.format(Locale.getDefault(),
                        "Rebate: %d%% (RM %.2f)",
                        rebatePercentage, rebateAmount)
        );
        textViewDetailFinal.setText(
                String.format(Locale.getDefault(),
                        "Final Cost: RM %.2f", finalCost)
        );
    }
    private void saveChanges() {
        String unitsInput =
                editTextDetailUnits.getText().toString().trim();
        if (unitsInput.isEmpty()) {
            editTextDetailUnits.setError("Please enter electricity usage");
            return;
        }
        int units;
        try {
            units = Integer.parseInt(unitsInput);
        } catch (NumberFormatException e) {
            editTextDetailUnits.setError("Please enter a valid number");
            return;
        }
        if (units < 1 || units > 1000) {
            editTextDetailUnits.setError(
                    "Usage must be between 1 and 1000 kWh"
            );
            return;
        }
        String month = spinnerDetailMonth.getSelectedItem().toString();
        int rebatePercentage = seekBarDetailRebate.getProgress();
        double totalCharges =
                BillCalculator.calculateTotalCharges(units);
        double finalCost =
                BillCalculator.calculateFinalCost(
                        totalCharges, rebatePercentage
                );
        double rebateAmount = totalCharges - finalCost;
        int result = databaseHelper.updateBill(
                billId,
                month,
                units,
                totalCharges,
                rebatePercentage,
                rebateAmount,
                finalCost
        );
        if (result > 0) {
            Toast.makeText(this, "Bill updated successfully!",
                    Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to update bill",
                    Toast.LENGTH_SHORT).show();
        }
    }
    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Bill")
                .setMessage("Are you sure you want to delete this bill?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    int result = databaseHelper.deleteBill(billId);
                    if (result > 0) {
                        Toast.makeText(this, "Bill deleted successfully",
                                Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Failed to delete bill",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
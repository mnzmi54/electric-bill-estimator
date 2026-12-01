package com.example.electricitybillestimator;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import java.util.Locale;
import android.content.Intent;
public class MainActivity extends AppCompatActivity {
    private Spinner spinnerMonth;
    private EditText editTextUnits;
    private SeekBar seekBarRebate;
    private TextView textViewRebate;
    private TextView textViewResultStatus;
    private TextView textViewFinalCost;
    private TextView textViewResultMonth;
    private TextView textViewTotalCharges;
    private TextView textViewResultRebate;
    private Button buttonCalculate;
    private Button buttonHistory;
    private Button buttonAbout;
    private DatabaseHelper databaseHelper;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        databaseHelper = new DatabaseHelper(this);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top,
                    systemBars.right, systemBars.bottom);
            return insets;
        });
        // Connect XML components
        spinnerMonth = findViewById(R.id.spinnerMonth);
        editTextUnits = findViewById(R.id.editTextUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        textViewRebate = findViewById(R.id.textViewRebate);
        textViewResultStatus = findViewById(R.id.textViewResultStatus);
        textViewFinalCost = findViewById(R.id.textViewFinalCost);
        textViewResultMonth = findViewById(R.id.textViewResultMonth);
        textViewTotalCharges = findViewById(R.id.textViewTotalCharges);
        textViewResultRebate = findViewById(R.id.textViewResultRebate);
        buttonCalculate = findViewById(R.id.buttonCalculate);
        buttonHistory = findViewById(R.id.buttonHistory);
        buttonHistory.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    HistoryActivity.class
            );
            startActivity(intent);
        });
        buttonAbout = findViewById(R.id.buttonAbout);
        buttonAbout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this,
                    AboutActivity.class);
            startActivity(intent);
        });
        // Populate month dropdown
        String[] months = {
                "January", "February", "March", "April",
                "May", "June", "July", "August",
                "September", "October", "November", "December"
        };
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );
        monthAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );
        spinnerMonth.setAdapter(monthAdapter);
        // Update rebate percentage when slider moves
        seekBarRebate.setMax(5);
        seekBarRebate.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {
                        textViewRebate.setText(progress + "%");
                    }
                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {
                    }

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {
                    }
                }
        );
        // Calculate electricity bill
        buttonCalculate.setOnClickListener(v -> calculateBill());
    }
    private void calculateBill() {
        String unitsInput = editTextUnits.getText().toString().trim();
        // Validate empty input
        if (unitsInput.isEmpty()) {
            editTextUnits.setError("Please enter electricity usage");
            editTextUnits.requestFocus();
            return;
        }
        int units;
        try {
            units = Integer.parseInt(unitsInput);
        } catch (NumberFormatException e) {
            editTextUnits.setError("Please enter a valid number");
            return;
        }
        // Validate electricity usage range
        if (units < 1 || units > 1000) {
            editTextUnits.setError("Usage must be between 1 and 1000 kWh");
            return;
        }
        String selectedMonth = spinnerMonth.getSelectedItem().toString();
        int rebatePercentage = seekBarRebate.getProgress();
        // Calculate charges using BillCalculator
        double totalCharges =
                BillCalculator.calculateTotalCharges(units);
        double finalCost =
                BillCalculator.calculateFinalCost(
                        totalCharges, rebatePercentage
                );
        double rebateAmount = totalCharges - finalCost;
        long result = databaseHelper.insertBill(
                selectedMonth,
                units,
                totalCharges,
                rebatePercentage,
                rebateAmount,
                finalCost
        );
        if (result == -1) {
            Toast.makeText(this,
                    "Failed to save bill!",
                    Toast.LENGTH_SHORT).show();
            return;
        }
        // Display calculation results
        textViewResultStatus.setText("Calculation Successful");
        textViewFinalCost.setText(
                String.format(Locale.getDefault(), "RM %.2f", finalCost)
        );
        textViewResultMonth.setText(selectedMonth + " (" + units + " kWh)");
        textViewTotalCharges.setText(
                String.format(Locale.getDefault(), "RM %.2f", totalCharges)
        );
        textViewResultRebate.setText(
                String.format(
                        Locale.getDefault(),
                        "%d%% (RM %.2f)",
                        rebatePercentage,
                        rebateAmount
                )
        );
        Toast.makeText(
                this,
                "Bill calculated successfully!",
                Toast.LENGTH_SHORT
        ).show();
    }
}
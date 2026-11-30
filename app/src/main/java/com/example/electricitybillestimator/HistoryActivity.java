package com.example.electricitybillestimator;
import android.database.Cursor;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.Locale;
public class HistoryActivity extends AppCompatActivity {
    private DatabaseHelper databaseHelper;
    private ListView listViewBills;
    private TextView textViewEmpty;
    private ArrayList<Integer> billIds;
    private ArrayList<String> billList;
    private ArrayAdapter<String> adapter;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        databaseHelper = new DatabaseHelper(this);
        listViewBills = findViewById(R.id.listViewBills);
        textViewEmpty = findViewById(R.id.textViewEmpty);
        billIds = new ArrayList<>();
        billList = new ArrayList<>();
        adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_list_item_1,
                billList
        );
        listViewBills.setAdapter(adapter);
        // Open bill details when an item is clicked
        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            int selectedBillId = billIds.get(position);
            Intent intent = new Intent(
                    HistoryActivity.this,
                    BillDetailActivity.class
            );
            intent.putExtra("BILL_ID", selectedBillId);
            startActivity(intent);
        });
        loadBills();
    }
    @Override
    protected void onResume() {
        super.onResume();
        if (databaseHelper != null) {
            loadBills();
        }
    }
    private void loadBills() {
        billIds.clear();
        billList.clear();
        Cursor cursor = databaseHelper.getAllBills();
        if (cursor != null) {
            try {
                while (cursor.moveToNext()) {
                    int id = cursor.getInt(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_ID
                            )
                    );
                    String month = cursor.getString(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_MONTH
                            )
                    );
                    double finalCost = cursor.getDouble(
                            cursor.getColumnIndexOrThrow(
                                    DatabaseHelper.COL_FINAL_COST
                            )
                    );
                    billIds.add(id);
                    billList.add(String.format(
                            Locale.getDefault(),
                            "%-12s RM %.2f",
                            month,
                            finalCost
                    ));
                }
            } finally {
                cursor.close();
            }
        }
        adapter.notifyDataSetChanged();
        if (billList.isEmpty()) {
            textViewEmpty.setVisibility(View.VISIBLE);
            listViewBills.setVisibility(View.GONE);
        } else {
            textViewEmpty.setVisibility(View.GONE);
            listViewBills.setVisibility(View.VISIBLE);
        }
    }
}
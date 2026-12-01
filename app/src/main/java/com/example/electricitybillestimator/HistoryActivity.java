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
    private ArrayList<String> billCosts;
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
        billCosts = new ArrayList<>();
        adapter = new ArrayAdapter<String>(
                this,
                R.layout.item_bill,
                R.id.textViewMonth,
                billList
        ) {
            @Override
            public View getView(int position, View convertView,
                                android.view.ViewGroup parent) {
                View view = super.getView(
                        position, convertView, parent
                );
                TextView textViewFinalCost =
                        view.findViewById(R.id.textViewFinalCost);
                textViewFinalCost.setText(billCosts.get(position));
                return view;
            }
        };
        listViewBills.setAdapter(adapter);
        // Open bill details when an item is clicked
        listViewBills.setOnItemClickListener(
                (parent, view, position, id) -> {
                    int selectedBillId = billIds.get(position);
                    Intent intent = new Intent(
                            HistoryActivity.this,
                            BillDetailActivity.class
                    );
                    intent.putExtra("BILL_ID", selectedBillId);
                    startActivity(intent);
                }
        );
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
        billCosts.clear();
        Cursor cursor = databaseHelper.getAllBills();
        if (cursor.moveToFirst()) {
            do {
                int billId = cursor.getInt(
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
                billIds.add(billId);
                billList.add(month);
                billCosts.add(String.format(
                        Locale.US,
                        "RM %.2f",
                        finalCost
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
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
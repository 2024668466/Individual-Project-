package com.example.ebillestimator;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private ListView listView;
    private TextView tvEmpty;
    private DbHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        db = new DbHelper(this);
        listView = findViewById(R.id.listBills);
        tvEmpty = findViewById(R.id.tvEmpty);
        listView.setEmptyView(tvEmpty);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Bill b = (Bill) parent.getItemAtPosition(position);
            Intent i = new Intent(this, DetailActivity.class);
            i.putExtra("id", b.id);
            startActivity(i);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        listView.setAdapter(new BillAdapter(this, db.getAll()));
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /** Shows ONLY month and final cost. */
    private static class BillAdapter extends ArrayAdapter<Bill> {
        BillAdapter(Context c, List<Bill> data) {
            super(c, 0, data);
        }

        @NonNull
        @Override
        public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_bill, parent, false);
            }
            Bill b = getItem(position);
            ((TextView) convertView.findViewById(R.id.tvItemMonth)).setText(b.month);
            ((TextView) convertView.findViewById(R.id.tvItemFinal)).setText(BillCalculator.money(b.finalCost));
            return convertView;
        }
    }
}

package com.example.ebillestimator;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    private Spinner spMonth;
    private TextInputLayout tilUnits;
    private TextInputEditText etUnits;
    private SeekBar sbRebate;
    private TextView tvRebate, tvTotal, tvFinal;
    private DbHelper db;
    private Bill bill;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        db = new DbHelper(this);
        bill = db.get(getIntent().getLongExtra("id", -1));
        if (bill == null) {
            finish();
            return;
        }

        spMonth = findViewById(R.id.spMonth);
        tilUnits = findViewById(R.id.tilUnits);
        etUnits = findViewById(R.id.etUnits);
        sbRebate = findViewById(R.id.sbRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotal = findViewById(R.id.tvTotal);
        tvFinal = findViewById(R.id.tvFinal);

        ArrayAdapter<CharSequence> ad = ArrayAdapter.createFromResource(
                this, R.array.months, android.R.layout.simple_spinner_item);
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spMonth.setAdapter(ad);

        // fill with saved data
        spMonth.setSelection(bill.monthIndex);
        etUnits.setText(String.valueOf(bill.units));
        sbRebate.setProgress((int) Math.round(bill.rebate * 10));
        refreshPreview();

        sbRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) { refreshPreview(); }
            @Override public void onStartTrackingTouch(SeekBar s) { }
            @Override public void onStopTrackingTouch(SeekBar s) { }
        });
        etUnits.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable e) { refreshPreview(); }
        });

        ((MaterialButton) findViewById(R.id.btnUpdate)).setOnClickListener(v -> update());
        ((MaterialButton) findViewById(R.id.btnDelete)).setOnClickListener(v -> confirmDelete());
    }

    private int parseUnits() {
        String s = etUnits.getText() == null ? "" : etUnits.getText().toString().trim();
        try {
            int u = Integer.parseInt(s);
            return (u >= 1 && u <= 1000) ? u : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private void refreshPreview() {
        double rebate = sbRebate.getProgress() / 10.0;
        tvRebate.setText(String.format(Locale.US, "Rebate: %.1f%%", rebate));
        int u = parseUnits();
        if (u < 0) {
            tvTotal.setText("-");
            tvFinal.setText("-");
            return;
        }
        double total = BillCalculator.totalCharges(u);
        tvTotal.setText(BillCalculator.money(total));
        tvFinal.setText(BillCalculator.money(BillCalculator.finalCost(total, rebate)));
    }

    private void update() {
        tilUnits.setError(null);
        int u = parseUnits();
        if (u < 0) {
            tilUnits.setError(getString(R.string.err_units_range));
            return;
        }
        double rebate = sbRebate.getProgress() / 10.0;
        bill.monthIndex = spMonth.getSelectedItemPosition();
        bill.month = spMonth.getSelectedItem().toString();
        bill.units = u;
        bill.total = BillCalculator.totalCharges(u);
        bill.rebate = rebate;
        bill.finalCost = BillCalculator.finalCost(bill.total, rebate);
        db.update(bill);
        Toast.makeText(this, R.string.msg_updated, Toast.LENGTH_SHORT).show();
        finish();
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.dlg_delete_title)
                .setMessage(R.string.dlg_delete_msg)
                .setPositiveButton(R.string.btn_delete, (d, w) -> {
                    db.delete(bill.id);
                    Toast.makeText(this, R.string.msg_deleted, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(R.string.btn_cancel, null)
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

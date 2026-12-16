package com.example.ebillestimator;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Spinner spMonth;
    private TextInputLayout tilUnits;
    private TextInputEditText etUnits;
    private SeekBar sbRebate;
    private TextView tvRebate, tvTotal, tvFinal;
    private MaterialCardView cardResult;
    private DbHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        db = new DbHelper(this);

        spMonth = findViewById(R.id.spMonth);
        tilUnits = findViewById(R.id.tilUnits);
        etUnits = findViewById(R.id.etUnits);
        sbRebate = findViewById(R.id.sbRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotal = findViewById(R.id.tvTotal);
        tvFinal = findViewById(R.id.tvFinal);
        cardResult = findViewById(R.id.cardResult);

        ArrayAdapter<CharSequence> ad = ArrayAdapter.createFromResource(
                this, R.array.months, android.R.layout.simple_spinner_item);
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spMonth.setAdapter(ad);

        sbRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean u) {
                tvRebate.setText(String.format(Locale.US, "Rebate: %.1f%%", p / 10.0));
            }
            @Override public void onStartTrackingTouch(SeekBar s) { }
            @Override public void onStopTrackingTouch(SeekBar s) { }
        });
        tvRebate.setText("Rebate: 0.0%");

        ((MaterialButton) findViewById(R.id.btnCalculate)).setOnClickListener(v -> calculate(false));
        ((MaterialButton) findViewById(R.id.btnSave)).setOnClickListener(v -> calculate(true));
        ((MaterialButton) findViewById(R.id.btnHistory)).setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));
        ((MaterialButton) findViewById(R.id.btnClear)).setOnClickListener(v -> clearForm());
    }

    /** Validates input, shows the result on this page and optionally saves it. */
    private void calculate(boolean save) {
        tilUnits.setError(null);
        String s = etUnits.getText() == null ? "" : etUnits.getText().toString().trim();
        if (s.isEmpty()) {
            tilUnits.setError(getString(R.string.err_units_empty));
            cardResult.setVisibility(View.GONE);
            return;
        }
        int units;
        try {
            units = Integer.parseInt(s);
        } catch (NumberFormatException e) {
            tilUnits.setError(getString(R.string.err_units_range));
            cardResult.setVisibility(View.GONE);
            return;
        }
        if (units < 1 || units > 1000) {
            tilUnits.setError(getString(R.string.err_units_range));
            cardResult.setVisibility(View.GONE);
            return;
        }

        double rebate = sbRebate.getProgress() / 10.0;
        double total = BillCalculator.totalCharges(units);
        double fin = BillCalculator.finalCost(total, rebate);

        tvTotal.setText(BillCalculator.money(total));
        tvFinal.setText(BillCalculator.money(fin));
        cardResult.setVisibility(View.VISIBLE);

        if (save) {
            Bill b = new Bill();
            b.monthIndex = spMonth.getSelectedItemPosition();
            b.month = spMonth.getSelectedItem().toString();
            b.units = units;
            b.total = total;
            b.rebate = rebate;
            b.finalCost = fin;
            db.insert(b);
            Toast.makeText(this, R.string.msg_saved, Toast.LENGTH_SHORT).show();
        }
    }

    private void clearForm() {
        etUnits.setText("");
        tilUnits.setError(null);
        sbRebate.setProgress(0);
        spMonth.setSelection(0);
        cardResult.setVisibility(View.GONE);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}

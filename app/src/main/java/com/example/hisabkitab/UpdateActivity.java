package com.example.hisabkitab;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputLayout;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class UpdateActivity extends AppCompatActivity {
    String name;
    int type;
    TextInputLayout tilAmount;
    EditText etAmount, etReason, etWitness, etReview;
    static final int[] SIGN = {-1, 1, -1, 1};
    static final int[] TITLES = {R.string.up_title0, R.string.up_title1, R.string.up_title2, R.string.up_title3};

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_update);
        name = getIntent().getStringExtra("name");
        type = getIntent().getIntExtra("type", 0);
        ((TextView) findViewById(R.id.tvName)).setText(getString(R.string.friend_label, name));
        ((TextView) findViewById(R.id.tvType)).setText(TITLES[type]);
        tilAmount = findViewById(R.id.tilAmount);
        etAmount = findViewById(R.id.etAmount);
        etReason = findViewById(R.id.etReason);
        etWitness = findViewById(R.id.etWitness);
        etReview = findViewById(R.id.etReview);
        findViewById(R.id.btnSave).setOnClickListener(v -> save());
        findViewById(R.id.tvBack).setOnClickListener(v -> finish());
    }

    void save() {
        tilAmount.setError(null);
        String s = etAmount.getText().toString().trim();
        if (s.isEmpty()) {
            tilAmount.setError(getString(R.string.enter_amount));
            return;
        }
        try {
            long x = Long.parseLong(s);
            if (x <= 0) {
                tilAmount.setError(getString(R.string.wrong_amount));
                return;
            }
            JSONObject o = Store.load(this);
            JSONArray a = o.getJSONArray(name);
            long bal = Store.balance(a);
            if (type == 0 || type == 1) {
                long limit = (type == 0) ? Math.max(0, bal) : Math.max(0, -bal);
                if (x > limit) {
                    tilAmount.setError(getString(R.string.max_rs, limit));
                    return;
                }
            }
            JSONObject e = new JSONObject();
            e.put("amt", SIGN[type] * x);
            e.put("type", type);
            e.put("reason", etReason.getText().toString().trim());
            e.put("witness", etWitness.getText().toString().trim());
            e.put("review", etReview.getText().toString().trim());
            e.put("time", new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date()));
            a.put(e);
            Store.save(this, o);
            finish();
        } catch (Exception ex) {
            tilAmount.setError(getString(R.string.wrong_amount));
        }
    }
}
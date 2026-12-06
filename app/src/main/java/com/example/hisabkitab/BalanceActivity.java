package com.example.hisabkitab;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Iterator;
import java.util.Map;
import java.util.TreeMap;

public class BalanceActivity extends AppCompatActivity {
    int RED, GREEN, GREY;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_balance);
        RED = ContextCompat.getColor(this, R.color.red);
        GREEN = ContextCompat.getColor(this, R.color.green);
        GREY = ContextCompat.getColor(this, R.color.text_secondary);
    }

    @Override
    protected void onResume() {
        super.onResume();
        fill();
    }

    void fill() {
        JSONObject o = Store.load(this);
        TreeMap<String, Long> map = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
        long owe = 0, get = 0;
        Iterator<String> it = o.keys();
        while (it.hasNext()) {
            String n = it.next();
            JSONArray arr = o.optJSONArray(n);
            if (arr == null) continue;
            long x = Store.balance(arr);
            map.put(n, x);
            if (x < 0) owe -= x; else get += x;
        }

        long net = get - owe;
        TextView tvNet = findViewById(R.id.tvNet);
        TextView tvNetLabel = findViewById(R.id.tvNetLabel);
        if (net > 0) {
            tvNetLabel.setText(R.string.bal_overall_get);
            tvNet.setTextColor(GREEN);
        } else if (net < 0) {
            tvNetLabel.setText(R.string.bal_overall_owe);
            tvNet.setTextColor(RED);
        } else {
            tvNetLabel.setText(R.string.bal_overall_even);
            tvNet.setTextColor(GREY);
        }
        tvNet.setText(getString(R.string.rs_fmt, Math.abs(net)));
        ((TextView) findViewById(R.id.tvOwe)).setText(getString(R.string.rs_fmt, owe));
        ((TextView) findViewById(R.id.tvGet)).setText(getString(R.string.rs_fmt, get));

        LinearLayout list = findViewById(R.id.friendList);
        list.removeAllViews();
        if (map.isEmpty()) {
            list.addView(makeText(getString(R.string.bal_no_friend), 15, GREY, false));
            return;
        }
        int cardColor = ContextCompat.getColor(this, R.color.card);
        int nameColor = ContextCompat.getColor(this, R.color.text_primary);
        for (Map.Entry<String, Long> e : map.entrySet()) {
            long t = e.getValue();
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setBackgroundColor(cardColor);
            int p = Store.dp(this, 16);
            row.setPadding(p, p, p, p);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = Store.dp(this, 8);
            row.setLayoutParams(lp);

            TextView name = makeText(e.getKey(), 17, nameColor, true);
            name.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(name);

            String txt;
            int col;
            if (t < 0) { txt = getString(R.string.bal_row_owe, -t); col = RED; }
            else if (t > 0) { txt = getString(R.string.bal_row_get, t); col = GREEN; }
            else { txt = getString(R.string.settled); col = GREY; }
            row.addView(makeText(txt, 15, col, true));
            list.addView(row);
        }
    }

    TextView makeText(String s, int sp, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(s);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        if (bold) tv.setTypeface(null, Typeface.BOLD);
        return tv;
    }
}
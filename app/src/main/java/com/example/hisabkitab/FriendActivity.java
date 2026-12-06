package com.example.hisabkitab;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import org.json.JSONArray;
import org.json.JSONObject;

public class FriendActivity extends AppCompatActivity {
    String name, shown;
    TextView tvBalance, tvEmpty;
    LinearLayout hist;
    static final int[] LABELS = {R.string.lbl0, R.string.lbl1, R.string.lbl2, R.string.lbl3};
    static final int[] OPTS = {R.string.fr_opt0, R.string.fr_opt1, R.string.fr_opt2, R.string.fr_opt3};

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_friend);
        name = getIntent().getStringExtra("name");
        TextView tvName = findViewById(R.id.tvName);
        shown = name;
        tvName.setText(shown);
        tvBalance = findViewById(R.id.tvBalance);
        tvEmpty = findViewById(R.id.tvEmpty);
        hist = findViewById(R.id.hist);

        findViewById(R.id.btnUpdate).setOnClickListener(v -> {
            JSONArray arr = Store.load(this).optJSONArray(name);
            long bal = arr == null ? 0 : Store.balance(arr);
            View dv = getLayoutInflater().inflate(R.layout.dialog_update, null);
            AlertDialog d = new AlertDialog.Builder(this).setView(dv).create();
            d.getWindow().setBackgroundDrawableResource(R.drawable.dialog_bg);
            int[] ids = {R.id.opt0, R.id.opt1, R.id.opt2, R.id.opt3};
            for (int k = 0; k < 4; k++) {
                final int which = k;
                TextView bt = dv.findViewById(ids[k]);
                bt.setText(getString(OPTS[k], shown));

                String block = null;
                if (which == 0 && bal <= 0) {
                    block = bal < 0
                            ? getString(R.string.fr_block0_owe, shown)
                            : getString(R.string.fr_block0_none, shown);
                } else if (which == 1 && bal >= 0) {
                    block = bal > 0
                            ? getString(R.string.fr_block1_get, shown)
                            : getString(R.string.fr_block1_none, shown);
                }
                final String msg = block;

                bt.setOnClickListener(x -> {
                    if (msg != null) {
                        new AlertDialog.Builder(this)
                                .setMessage(msg)
                                .setPositiveButton(R.string.ok, null)
                                .show();
                        return;
                    }
                    d.dismiss();
                    Intent i = new Intent(this, UpdateActivity.class);
                    i.putExtra("name", name);
                    i.putExtra("type", which);
                    startActivity(i);
                });
            }
            d.show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    static String lines(String s) {
        StringBuilder sb = new StringBuilder();
        for (String p : s.split("[,،\\n]+")) {
            p = p.trim();
            if (p.isEmpty()) continue;
            if (sb.length() > 0) sb.append("\n");
            sb.append(p);
        }
        return sb.toString();
    }

    void refresh() {
        hist.removeAllViews();
        JSONObject o = Store.load(this);
        JSONArray a = o.optJSONArray(name);
        if (a == null) return;

        int red = ContextCompat.getColor(this, R.color.red);
        int green = ContextCompat.getColor(this, R.color.green);
        int grey = ContextCompat.getColor(this, R.color.text_secondary);

        long t = Store.balance(a);
        if (t < 0) {
            tvBalance.setText(getString(R.string.owe_amount, -t));
            tvBalance.setTextColor(red);
        } else if (t > 0) {
            tvBalance.setText(getString(R.string.get_amount, t));
            tvBalance.setTextColor(green);
        } else {
            tvBalance.setText(R.string.settled);
            tvBalance.setTextColor(grey);
        }

        tvEmpty.setVisibility(a.length() == 0 ? View.VISIBLE : View.GONE);

        for (int i = a.length() - 1; i >= 0; i--) {
            JSONObject e = a.optJSONObject(i);
            long x = e.optLong("amt");
            String r = e.optString("reason").trim();
            String w = lines(e.optString("witness"));
            String rv = e.optString("review").trim();
            int type = e.optInt("type", -1);
            boolean good = type >= 0 ? (type == 0 || type == 3) : x >= 0;
            int c = good ? green : red;

            View v = getLayoutInflater().inflate(R.layout.item_entry, hist, false);
            v.findViewById(R.id.viewBar).setBackgroundColor(c);
            TextView amt = v.findViewById(R.id.tvAmount);
            if (type >= 0) {
                amt.setText(getString(LABELS[type]) + ": " + getString(R.string.rs_fmt, Math.abs(x)));
            } else {
                amt.setText(getString(x < 0 ? R.string.gave_label : R.string.got_label, Math.abs(x)));
            }
            amt.setTextColor(c);
            ((TextView) v.findViewById(R.id.tvTime)).setText(e.optString("time"));

            View detail = v.findViewById(R.id.detail);
            TextView arrow = v.findViewById(R.id.tvArrow);
            TextView tvR = v.findViewById(R.id.tvReason);
            TextView tvW = v.findViewById(R.id.tvWitness);
            TextView tvV = v.findViewById(R.id.tvReview);

            tvR.setVisibility(r.isEmpty() ? View.GONE : View.VISIBLE);
            tvR.setText(r);
            tvW.setVisibility(w.isEmpty() ? View.GONE : View.VISIBLE);
            tvW.setText(getString(R.string.witness_label) + "\n" + w);
            tvV.setVisibility(rv.isEmpty() ? View.GONE : View.VISIBLE);
            tvV.setText(getString(R.string.review_label) + " " + rv);

            boolean has = !(r.isEmpty() && w.isEmpty() && rv.isEmpty());
            if (has) {
                v.setOnClickListener(x2 -> {
                    boolean open = detail.getVisibility() == View.VISIBLE;
                    detail.setVisibility(open ? View.GONE : View.VISIBLE);
                    arrow.setText(open ? "▾" : "▴");
                });
            } else {
                arrow.setVisibility(View.GONE);
            }
            hist.addView(v);
        }
    }
}
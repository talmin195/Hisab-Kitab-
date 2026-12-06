package com.example.hisabkitab;

import android.app.Activity;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class HelpActivity extends AppCompatActivity {
    static final int[] TITLES = {
            R.string.help_event_t, R.string.help_add_t, R.string.help_update_t,
            R.string.help_history_t, R.string.help_witness_t, R.string.help_balance_t,
            R.string.help_theme_t, R.string.help_delete_t, R.string.help_contact_t
    };
    static final int[] TEXTS = {
            R.string.help_event_m, R.string.help_add_m, R.string.help_update_m,
            R.string.help_history_m, R.string.help_witness_m, R.string.help_balance_m,
            R.string.help_theme_m, R.string.help_delete_m, R.string.help_contact_m
    };

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_help);
        findViewById(R.id.tvBack).setOnClickListener(v -> finish());
        LinearLayout list = findViewById(R.id.helpList);
        int card = ContextCompat.getColor(this, R.color.card);
        int text = ContextCompat.getColor(this, R.color.text_primary);
        int hint = ContextCompat.getColor(this, R.color.text_hint);
        for (int k = 0; k < TITLES.length; k++) {
            final int idx = k;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            int p = Store.dp(this, 16);
            row.setPadding(p, p, p, p);
            GradientDrawable g = new GradientDrawable();
            g.setColor(card);
            g.setCornerRadius(Store.dp(this, 14));
            row.setBackground(g);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = Store.dp(this, 10);
            row.setLayoutParams(lp);

            TextView t = new TextView(this);
            t.setText(TITLES[k]);
            t.setTextSize(17);
            t.setTextColor(text);
            t.setTypeface(null, Typeface.BOLD);
            t.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(t);

            TextView arrow = new TextView(this);
            arrow.setText(R.string.arrow);
            arrow.setTextSize(26);
            arrow.setTextColor(hint);
            row.addView(arrow);

            row.setOnClickListener(v -> showDialog(this, TITLES[idx], TEXTS[idx], R.string.help_close, true, null));
            list.addView(row);
        }
    }

    static void showDialog(Activity a, int titleRes, int msgRes, int btnRes,
                           boolean cancelable, Runnable onClose) {
        View dv = a.getLayoutInflater().inflate(R.layout.dialog_help, null);
        ((TextView) dv.findViewById(R.id.hTitle)).setText(titleRes);
        ((TextView) dv.findViewById(R.id.hMsg)).setText(msgRes);
        TextView btn = dv.findViewById(R.id.hBtn);
        btn.setText(btnRes);
        AlertDialog d = new AlertDialog.Builder(a).setView(dv).create();
        d.setCancelable(cancelable);
        d.getWindow().setBackgroundDrawableResource(R.drawable.dialog_bg);
        btn.setOnClickListener(v -> {
            d.dismiss();
            if (onClose != null) onClose.run();
        });
        d.show();
    }
}
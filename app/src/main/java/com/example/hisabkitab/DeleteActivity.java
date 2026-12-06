package com.example.hisabkitab;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.material.button.MaterialButton;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;

public class DeleteActivity extends AppCompatActivity {
    LinearLayout list;
    EditText searchBox;
    TextView tvNone;
    MaterialButton btnDelete;
    final Set<String> selected = new HashSet<>();
    final List<String> names = new ArrayList<>();

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_delete);
        list = findViewById(R.id.list);
        searchBox = findViewById(R.id.searchBox);
        tvNone = findViewById(R.id.tvNone);
        btnDelete = findViewById(R.id.btnDelete);

        JSONObject o = Store.load(this);
        Iterator<String> it = o.keys();
        while (it.hasNext()) names.add(it.next());
        Collections.sort(names, String.CASE_INSENSITIVE_ORDER);

        findViewById(R.id.tvBack).setOnClickListener(v -> finish());
        searchBox.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable e) { render(); }
        });
        btnDelete.setOnClickListener(v -> confirm());
        render();
        updateButton();
    }

    void render() {
        list.removeAllViews();
        String q = searchBox.getText().toString().trim().toLowerCase();
        int textColor = ContextCompat.getColor(this, R.color.text_primary);
        int cardColor = ContextCompat.getColor(this, R.color.card);
        int shown = 0;
        for (String n : names) {
            if (!n.toLowerCase().contains(q)) continue;
            shown++;
            CheckBox cb = new CheckBox(this);
            cb.setText(n);
            cb.setTextSize(17);
            cb.setTextColor(textColor);
            cb.setBackgroundColor(cardColor);
            int p = Store.dp(this, 14);
            cb.setPadding(p, p, p, p);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.bottomMargin = Store.dp(this, 8);
            cb.setLayoutParams(lp);
            cb.setChecked(selected.contains(n));
            cb.setOnCheckedChangeListener((btn, on) -> {
                if (on) selected.add(n); else selected.remove(n);
                updateButton();
            });
            list.addView(cb);
        }
        tvNone.setVisibility(shown == 0 ? View.VISIBLE : View.GONE);
    }

        void updateButton() {
            int c = selected.size();
            btnDelete.setEnabled(c > 0);
            btnDelete.setText(c > 0 ? getString(R.string.del_btn_n, c) : getString(R.string.delete));
        }

        void confirm() {
            List<String> sel = new ArrayList<>(selected);
            Collections.sort(sel, String.CASE_INSENSITIVE_ORDER);
            String msg = TextUtils_join(sel) + "\n\n" + getString(R.string.del_confirm_msg);
            new AlertDialog.Builder(this)
                    .setTitle(getString(R.string.del_confirm_title, sel.size()))
                    .setMessage(msg)
                    .setPositiveButton(R.string.delete, (x, w) -> {
                        JSONObject o = Store.load(this);
                        for (String n : sel) o.remove(n);
                        Store.save(this, o);
                        finish();
                    })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
        }

    String TextUtils_join(List<String> l) {
        StringBuilder sb = new StringBuilder();
        for (String s : l) sb.append("• ").append(s).append("\n");
        return sb.toString().trim();
    }
}
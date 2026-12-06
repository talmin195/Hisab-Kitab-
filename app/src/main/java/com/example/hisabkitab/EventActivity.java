package com.example.hisabkitab;

import android.os.Bundle;
import android.text.Editable;
import android.text.InputFilter;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import com.google.android.material.button.MaterialButton;
import org.json.JSONArray;
import org.json.JSONObject;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class EventActivity extends AppCompatActivity {
    View step1, step2, step3;
    LinearLayout friendBox, peopleBox, myBox, othersBox;
    EditText etEvent, etNew;
    TextView tvTotal, tvShare;
    MaterialButton btnNext;
    int step = 1;
    String ME;
    final List<String> friends = new ArrayList<>();
    final Set<String> selected = new HashSet<>();
    List<String> people = new ArrayList<>();
    final List<LinearLayout> itemBoxes = new ArrayList<>();
    final List<String> myNames = new ArrayList<>();
    final List<Long> myAmts = new ArrayList<>();
    final List<CheckBox> myChecks = new ArrayList<>();
    int cText, cCard, cHint, cSec, cRed, cGreen, cPrimary;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_event);
        ME = getString(R.string.ev_me);
        cText = ContextCompat.getColor(this, R.color.text_primary);
        cCard = ContextCompat.getColor(this, R.color.card);
        cHint = ContextCompat.getColor(this, R.color.text_hint);
        cSec = ContextCompat.getColor(this, R.color.text_secondary);
        cRed = ContextCompat.getColor(this, R.color.red);
        cGreen = ContextCompat.getColor(this, R.color.green);
        cPrimary = ContextCompat.getColor(this, R.color.primary_text);

        step1 = findViewById(R.id.step1);
        step2 = findViewById(R.id.step2);
        step3 = findViewById(R.id.step3);
        friendBox = findViewById(R.id.friendBox);
        peopleBox = findViewById(R.id.peopleBox);
        myBox = findViewById(R.id.myBox);
        othersBox = findViewById(R.id.othersBox);
        etEvent = findViewById(R.id.etEvent);
        etNew = findViewById(R.id.etNew);
        tvTotal = findViewById(R.id.tvTotal);
        tvShare = findViewById(R.id.tvShare);
        btnNext = findViewById(R.id.btnNext);

        Iterator<String> it = Store.load(this).keys();
        while (it.hasNext()) friends.add(it.next());
        Collections.sort(friends, String.CASE_INSENSITIVE_ORDER);
        renderFriends();

        findViewById(R.id.tvBack).setOnClickListener(v -> back());
        findViewById(R.id.btnAddFriend).setOnClickListener(v -> addNewFriend());
        btnNext.setOnClickListener(v -> next());
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() { back(); }
        });
        show(1);
    }

    void back() {
        if (step > 1) show(step - 1); else finish();
    }

    void show(int s) {
        step = s;
        step1.setVisibility(s == 1 ? View.VISIBLE : View.GONE);
        step2.setVisibility(s == 2 ? View.VISIBLE : View.GONE);
        step3.setVisibility(s == 3 ? View.VISIBLE : View.GONE);
        btnNext.setText(s == 1 ? R.string.ev_next : (s == 2 ? R.string.ev_show_result : R.string.ev_save));
    }

    void next() {
        if (step == 1) toStep2();
        else if (step == 2) toStep3();
        else confirm();
    }

    // ---------- Step 1 ----------
    void renderFriends() {
        friendBox.removeAllViews();
        for (String n : friends) {
            CheckBox cb = new CheckBox(this);
            cb.setText(n);
            cb.setTextSize(17);
            cb.setTextColor(cText);
            cb.setBackgroundColor(cCard);
            int p = Store.dp(this, 14);
            cb.setPadding(p, p, p, p);
            cb.setLayoutParams(lp(-1, -2, 0, 0, 0, 8));
            cb.setChecked(selected.contains(n));
            cb.setOnCheckedChangeListener((btn, on) -> {
                if (on) selected.add(n); else selected.remove(n);
            });
            friendBox.addView(cb);
        }
    }

    void addNewFriend() {
        String n = etNew.getText().toString().trim();
        if (n.isEmpty()) return;
        n = n.substring(0, 1).toUpperCase() + n.substring(1);
        String found = null;
        for (String f : friends) if (f.equalsIgnoreCase(n)) found = f;
        if (found == null) {
            friends.add(n);
            Collections.sort(friends, String.CASE_INSENSITIVE_ORDER);
            found = n;
        }
        selected.add(found);
        etNew.setText("");
        renderFriends();
    }

    void toStep2() {
        if (etEvent.getText().toString().trim().isEmpty()) {
            toast(R.string.ev_need_name);
            return;
        }
        if (selected.isEmpty()) {
            toast(R.string.ev_need_friend);
            return;
        }
        List<String> np = new ArrayList<>();
        np.add(ME);
        for (String f : friends) if (selected.contains(f)) np.add(f);
        if (!np.equals(people)) {
            people = np;
            buildPeople();
        }
        updateTotal();
        show(2);
    }

    // ---------- Step 2 ----------
    void buildPeople() {
        peopleBox.removeAllViews();
        itemBoxes.clear();
        for (String p : people) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackgroundColor(cCard);
            int pad = Store.dp(this, 14);
            card.setPadding(pad, pad, pad, pad);
            card.setLayoutParams(lp(-1, -2, 0, 0, 0, 10));
            card.addView(text(p, 17, cText, true));

            LinearLayout items = new LinearLayout(this);
            items.setOrientation(LinearLayout.VERTICAL);
            card.addView(items);
            itemBoxes.add(items);
            addRow(items);

            TextView add = text(getString(R.string.ev_add_item), 15, cPrimary, true);
            add.setPadding(0, Store.dp(this, 10), 0, 0);
            add.setOnClickListener(v -> addRow(items));
            card.addView(add);
            peopleBox.addView(card);
        }
    }

    void addRow(LinearLayout items) {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setLayoutParams(lp(-1, -2, 0, 6, 0, 0));
        EditText a = field(getString(R.string.ev_amount_hint), true);
        a.setLayoutParams(lpW(1f, 0));
        EditText w = field(getString(R.string.ev_what_hint), false);
        w.setLayoutParams(lpW(2f, 8));
        a.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int x, int y, int z) {}
            public void onTextChanged(CharSequence s, int x, int y, int z) {}
            public void afterTextChanged(Editable e) { updateTotal(); }
        });
        r.addView(a);
        r.addView(w);
        items.addView(r);
    }

    EditText field(String hint, boolean number) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextColor(cText);
        e.setHintTextColor(cHint);
        e.setTextSize(15);
        e.setSingleLine(true);
        if (number) {
            e.setInputType(InputType.TYPE_CLASS_NUMBER);
            e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(7)});
        } else {
            e.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        }
        return e;
    }

    long paid(int i) {
        long t = 0;
        LinearLayout items = itemBoxes.get(i);
        for (int k = 0; k < items.getChildCount(); k++) {
            LinearLayout r = (LinearLayout) items.getChildAt(k);
            try {
                t += Long.parseLong(((EditText) r.getChildAt(0)).getText().toString().trim());
            } catch (Exception ex) { }
        }
        return t;
    }

    void updateTotal() {
        long t = 0;
        for (int i = 0; i < itemBoxes.size(); i++) t += paid(i);
        tvTotal.setText(getString(R.string.ev_total, t));
    }

    // ---------- Step 3 ----------
    static long rnd(double d) {
        long r = Math.round(Math.abs(d));
        return d < 0 ? -r : r;
    }

    void toStep3() {
        int n = people.size();
        long[] paid = new long[n];
        long total = 0;
        for (int i = 0; i < n; i++) {
            paid[i] = paid(i);
            total += paid[i];
        }
        if (total == 0) {
            toast(R.string.ev_need_amount);
            return;
        }
        tvShare.setText(getString(R.string.ev_each_share, Math.round((double) total / n), n));
        myBox.removeAllViews();
        othersBox.removeAllViews();
        myNames.clear();
        myAmts.clear();
        myChecks.clear();

        for (int i = 1; i < n; i++) {
            long amt = rnd((double) (paid[0] - paid[i]) / n);
            if (amt == 0) continue;
            String line = amt > 0
                    ? getString(R.string.ev_friend_owes_me, people.get(i), amt)
                    : getString(R.string.ev_i_owe, people.get(i), -amt);
            CheckBox cb = new CheckBox(this);
            cb.setText(line);
            cb.setTextSize(16);
            cb.setTextColor(amt > 0 ? cGreen : cRed);
            cb.setBackgroundColor(cCard);
            int p = Store.dp(this, 12);
            cb.setPadding(p, p, p, p);
            cb.setLayoutParams(lp(-1, -2, 0, 0, 0, 8));
            cb.setChecked(true);
            myBox.addView(cb);
            myNames.add(people.get(i));
            myAmts.add(amt);
            myChecks.add(cb);
        }
        if (myNames.isEmpty()) myBox.addView(text(getString(R.string.ev_nothing), 15, cSec, false));

        for (int i = 1; i < n; i++) {
            for (int j = i + 1; j < n; j++) {
                long d = rnd((double) (paid[j] - paid[i]) / n);
                String line;
                if (d > 0) line = getString(R.string.ev_pays, people.get(i), people.get(j), d);
                else if (d < 0) line = getString(R.string.ev_pays, people.get(j), people.get(i), -d);
                else continue;
                TextView t = text(line, 15, cText, false);
                t.setPadding(0, Store.dp(this, 4), 0, Store.dp(this, 4));
                othersBox.addView(t);
            }
        }
        if (othersBox.getChildCount() == 0) othersBox.addView(text(getString(R.string.ev_nothing), 15, cSec, false));
        show(3);
    }

    void confirm() {
        StringBuilder sb = new StringBuilder();
        int c = 0;
        for (int k = 0; k < myChecks.size(); k++) {
            if (myChecks.get(k).isChecked()) {
                c++;
                sb.append("• ").append(myChecks.get(k).getText()).append("\n");
            }
        }
        if (c == 0) {
            toast(R.string.ev_none_selected);
            return;
        }
        sb.append("\n").append(getString(R.string.ev_preview_note));
        new AlertDialog.Builder(this)
                .setTitle(R.string.ev_preview_title)
                .setMessage(sb.toString())
                .setPositiveButton(R.string.ev_confirm, (x, w) -> saveAll())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    void saveAll() {
        try {
            JSONObject o = Store.load(this);
            String reason = getString(R.string.ev_reason, etEvent.getText().toString().trim());            String time = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault()).format(new Date());
            for (int i = 1; i < people.size(); i++) {
                if (o.optJSONArray(people.get(i)) == null) o.put(people.get(i), new JSONArray());
            }
            for (int k = 0; k < myNames.size(); k++) {
                if (!myChecks.get(k).isChecked()) continue;
                String fr = myNames.get(k);
                long amt = myAmts.get(k);
                StringBuilder w = new StringBuilder();
                for (int i = 1; i < people.size(); i++) {
                    if (people.get(i).equals(fr)) continue;
                    if (w.length() > 0) w.append(", ");
                    w.append(people.get(i));
                }
                JSONObject e = new JSONObject();
                e.put("amt", amt);
                e.put("type", amt > 0 ? 3 : 2);
                e.put("reason", reason);
                e.put("witness", w.toString());
                e.put("review", "");
                e.put("time", time);
                o.getJSONArray(fr).put(e);
            }
            Store.save(this, o);
            finish();
        } catch (Exception ex) {
            toast(R.string.ev_save_fail);
        }
    }

    // ---------- helpers ----------
    void toast(int res) {
        Toast.makeText(this, res, Toast.LENGTH_SHORT).show();
    }

    TextView text(String s, int sp, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, android.graphics.Typeface.BOLD);
        return t;
    }

    LinearLayout.LayoutParams lp(int w, int h, int l, int t, int r, int bt) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.setMargins(Store.dp(this, l), Store.dp(this, t), Store.dp(this, r), Store.dp(this, bt));
        return p;
    }

    LinearLayout.LayoutParams lpW(float weight, int startDp) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, weight);
        p.setMarginStart(Store.dp(this, startDp));
        return p;
    }
}
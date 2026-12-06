package com.example.hisabkitab;

import android.content.ActivityNotFoundException;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.Iterator;
import androidx.core.os.LocaleListCompat;



public class MainActivity extends AppCompatActivity {
    static final String SUPPORT_EMAIL = "t08961051@gmail.com";
    LinearLayout list;
    TextView tvEmpty;
    EditText searchBox;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);
        list = findViewById(R.id.list);
        tvEmpty = findViewById(R.id.tvEmpty);
        searchBox = findViewById(R.id.searchBox);
        searchBox.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
            public void onTextChanged(CharSequence s, int a, int b, int c) {}
            public void afterTextChanged(Editable e) { refresh(); }
        });
        findViewById(R.id.btnAdd).setOnClickListener(v -> showAdd());
        findViewById(R.id.btnBalance).setOnClickListener(v -> showBalance());
        findViewById(R.id.btnMenu).setOnClickListener(v -> {
            PopupMenu pm = new PopupMenu(this, v);
            pm.getMenuInflater().inflate(R.menu.main_menu, pm.getMenu());
            pm.setOnMenuItemClickListener(i -> handleMenu(i.getItemId()));
            pm.show();
        });
        maybeShowIntro(b);
    }

    void maybeShowIntro(Bundle saved) {
        SharedPreferences sp = getSharedPreferences("hisab", MODE_PRIVATE);
        if (saved != null || sp.getBoolean("intro_done", false)) return;
        View menu = findViewById(R.id.btnMenu);
        SpotlightView sv = findViewById(R.id.spotlight);
        menu.post(() -> {
            sv.setTarget(menu);
            sv.setVisibility(View.VISIBLE);
            HelpActivity.showDialog(this, R.string.help_intro_t, R.string.help_intro_m,
                    R.string.help_got_it, false, () -> {
                        sv.setVisibility(View.GONE);
                        sp.edit().putBoolean("intro_done", true).apply();
                    });
        });
    }

    boolean handleMenu(int id) {
        if (id == R.id.action_delete) {
            startActivity(new Intent(this, DeleteActivity.class));
            return true;
        }
        if (id == R.id.action_event) {
            startActivity(new Intent(this, EventActivity.class));
            return true;
        }
        if (id == R.id.action_theme) {
            showTheme();
            return true;
        }
        if (id == R.id.action_language) {
            showLanguage();
            return true;
        }
        if (id == R.id.action_help) {
            startActivity(new Intent(this, HelpActivity.class));
            return true;
        }
        if (id == R.id.action_contact) {
            showContact();
            return true;
        }
        return false;
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    void showContact() {
        View dv = getLayoutInflater().inflate(R.layout.dialog_contact, null);
        AlertDialog d = new AlertDialog.Builder(this).setView(dv).create();
        d.getWindow().setBackgroundDrawableResource(R.drawable.dialog_bg);
        dv.findViewById(R.id.ctBug).setOnClickListener(v -> {
            d.dismiss();
            sendMail(true);
        });
        dv.findViewById(R.id.ctSug).setOnClickListener(v -> {
            d.dismiss();
            sendMail(false);
        });
        dv.findViewById(R.id.ctCancel).setOnClickListener(v -> d.dismiss());
        d.show();
    }

    void sendMail(boolean bug) {
        String ver = "?";
        try {
            ver = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
        } catch (Exception ex) { }
        String body = getString(R.string.ct_body_hint) + "\n\n\n---\n"
                + getString(R.string.ct_device_info) + "\n"
                + "App: " + ver + "\n"
                + "Android: " + Build.VERSION.RELEASE + "\n"
                + "Phone: " + Build.MANUFACTURER + " " + Build.MODEL;
        Intent i = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"));
        i.putExtra(Intent.EXTRA_EMAIL, new String[]{SUPPORT_EMAIL});
        i.putExtra(Intent.EXTRA_SUBJECT,
                getString(bug ? R.string.ct_subject_bug : R.string.ct_subject_sug));
        i.putExtra(Intent.EXTRA_TEXT, body);
        try {
            startActivity(i);
        } catch (ActivityNotFoundException ex) {
            showNoEmail();
        }
    }

    void showNoEmail() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.ct_no_email_title)
                .setMessage(getString(R.string.ct_no_email_msg, SUPPORT_EMAIL))
                .setPositiveButton(R.string.ct_copy, (d, w) -> {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    cm.setPrimaryClip(ClipData.newPlainText("email", SUPPORT_EMAIL));
                    Toast.makeText(this, R.string.ct_copied, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.ct_close, null)
                .show();
    }

    void showTheme() {
        SharedPreferences sp = getSharedPreferences("hisab", MODE_PRIVATE);
        int cur = sp.getInt("theme", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
            final int[] modes = {
                AppCompatDelegate.MODE_NIGHT_NO,
                AppCompatDelegate.MODE_NIGHT_YES,
                AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        };
        String[] names = {getString(R.string.theme_light), getString(R.string.theme_dark),
                getString(R.string.theme_system)};
        int checked = 0;
        for (int k = 0; k < modes.length; k++) if (modes[k] == cur) checked = k;
        new AlertDialog.Builder(this)
                .setTitle(R.string.theme)
                .setSingleChoiceItems(names, checked, (d, which) -> {
                    sp.edit().putInt("theme", modes[which]).apply();
                    d.dismiss();
                    AppCompatDelegate.setDefaultNightMode(modes[which]);
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    void showLanguage() {
        SharedPreferences sp = getSharedPreferences("hisab", MODE_PRIVATE);
        String[] names = {"Roman Urdu", "English"};
        int checked = "en".equals(sp.getString("lang", "ur")) ? 1 : 0;
        new AlertDialog.Builder(this)
                .setTitle(R.string.lang_title)
                .setSingleChoiceItems(names, checked, (d, which) -> {
                    sp.edit().putString("lang", which == 1 ? "en" : "ur").apply();
                    d.dismiss();
                    AppCompatDelegate.setApplicationLocales(
                            LocaleListCompat.forLanguageTags(which == 0 ? HisabApp.TAG_EN : HisabApp.TAG_UR));
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    void showAdd() {
        EditText e = new EditText(this);
        e.setHint(R.string.hint_friend_name);
        e.setSingleLine(true);
        AlertDialog d = new AlertDialog.Builder(this)
                .setTitle(R.string.add_friend)
                .setPositiveButton(R.string.add, (x, w) -> {
                    String n = e.getText().toString().trim();
                    if (n.isEmpty()) return;
                    n = n.substring(0, 1).toUpperCase() + n.substring(1);
                    try {
                        JSONObject o = Store.load(this);
                        if (o.has(n)) {
                            Toast.makeText(this, R.string.friend_exists, Toast.LENGTH_SHORT).show();
                            return;
                        }
                        o.put(n, new JSONArray());
                        Store.save(this, o);
                    } catch (Exception ex) { }
                    refresh();
                })
                .setNegativeButton(R.string.cancel, null)
                .create();
        d.setView(e, Store.dp(this, 24), Store.dp(this, 8), Store.dp(this, 24), 0);
        d.show();
    }

    void showBalance() {
        startActivity(new Intent(this, BalanceActivity.class));
    }

    @Override
    public boolean onCreateOptionsMenu(Menu m) {
        getMenuInflater().inflate(R.menu.main_menu, m);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem i) {
        if (handleMenu(i.getItemId())) return true;
        return super.onOptionsItemSelected(i);
    }

    void refresh() {
        list.removeAllViews();
        JSONObject o = Store.load(this);
        tvEmpty.setVisibility(o.length() == 0 ? View.VISIBLE : View.GONE);
        String q = searchBox.getText().toString().trim().toLowerCase();
        int red = ContextCompat.getColor(this, R.color.red);
        int green = ContextCompat.getColor(this, R.color.green);
        int grey = ContextCompat.getColor(this, R.color.text_secondary);
        Iterator<String> it = o.keys();
        while (it.hasNext()) {
            String n = it.next();
            if (!n.toLowerCase().contains(q)) continue;
            View v = getLayoutInflater().inflate(R.layout.item_friend, list, false);
            ((TextView) v.findViewById(R.id.tvInitial))
                    .setText(new String(Character.toChars(n.codePointAt(0))).toUpperCase());
            ((TextView) v.findViewById(R.id.tvFriendName)).setText(n);

            long t = Store.balance(o.optJSONArray(n));
            TextView tb = v.findViewById(R.id.tvFriendBal);
            if (t < 0) {
                tb.setText(getString(R.string.owe_amount, -t));
                tb.setTextColor(red);
            } else if (t > 0) {
                tb.setText(getString(R.string.get_amount, t));
                tb.setTextColor(green);
            } else {
                tb.setText(R.string.settled);
                tb.setTextColor(grey);
            }

            v.setOnClickListener(x -> {
                Intent i = new Intent(this, FriendActivity.class);
                i.putExtra("name", n);
                startActivity(i);
            });

            list.addView(v);
        }
    }
}
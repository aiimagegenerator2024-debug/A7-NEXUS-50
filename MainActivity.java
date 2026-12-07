package com.nexus50.launcher;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ApplicationInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.os.Handler;
import android.text.format.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class MainActivity extends Activity {
    private LinearLayout root;
    private int cyan = Color.rgb(84,232,255);
    private int white = Color.rgb(236,245,255);
    private int muted = Color.rgb(139,160,190);
    private final Handler clockHandler = new Handler();

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(7,11,24));
        getWindow().setNavigationBarColor(Color.rgb(7,11,24));
        showHome();
    }

    private GradientDrawable bg(int color, int radius, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(radius);
        if (stroke != 0) d.setStroke(2, stroke);
        return d;
    }

    private TextView label(String text, int size, int color) {
        TextView v = new TextView(this);
        v.setText(text); v.setTextSize(size); v.setTextColor(color);
        v.setTypeface(Typeface.create("sans-serif", Typeface.NORMAL));
        return v;
    }

    private void showHome() {
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(24, 30, 24, 22);
        root.setGravity(Gravity.CENTER_HORIZONTAL);
        root.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(8,15,35), Color.rgb(22,13,48), Color.rgb(5,10,22)}));

        TextView brand = label("A7  /  NEXUS 50", 13, cyan);
        brand.setLetterSpacing(.18f);
        root.addView(brand);

        TextView clock = label(currentTime(), 54, white);
        clock.setTypeface(Typeface.create("sans-serif-light", Typeface.NORMAL));
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-2, -2);
        cp.topMargin = 52;
        root.addView(clock, cp);

        TextView date = label(currentDate(), 10, muted);
        date.setLetterSpacing(.12f);
        root.addView(date);
        clockHandler.removeCallbacksAndMessages(null);
        clockHandler.post(new Runnable() {
            @Override public void run() {
                clock.setText(currentTime());
                date.setText(currentDate());
                clockHandler.postDelayed(this, 1000);
            }
        });

        TextView status = label("Your space. Your system.", 18, white);
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-2, -2);
        sp.topMargin = 54;
        root.addView(status, sp);

        TextView search = label("⌕     Search apps", 16, muted);
        search.setPadding(20, 17, 20, 17);
        search.setBackground(bg(0x332A9BC0, 40, 0x6654E8FF));
        LinearLayout.LayoutParams qp = new LinearLayout.LayoutParams(-1, -2);
        qp.topMargin = 28;
        root.addView(search, qp);
        search.setOnClickListener(v -> showApps());

        LinearLayout dock = new LinearLayout(this);
        dock.setGravity(Gravity.CENTER);
        dock.setOrientation(LinearLayout.HORIZONTAL);
        String[] names = {"PHONE", "MESSAGES", "CAMERA", "APPS"};
        for (String n : names) {
            TextView item = label(n, 10, white);
            item.setGravity(Gravity.CENTER);
            item.setPadding(10, 18, 10, 18);
            item.setBackground(bg(0x332A9BC0, 18, 0x6654E8FF));
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, -2, 1);
            p.setMargins(4, 0, 4, 0);
            dock.addView(item, p);
            item.setOnClickListener(v -> showApps());
        }
        LinearLayout.LayoutParams dp = new LinearLayout.LayoutParams(-1, -2);
        dp.topMargin = 60;
        root.addView(dock, dp);

        TextView hint = label("SWIPE-LESS PROTOTYPE  •  TAP SEARCH OR APPS", 9, muted);
        LinearLayout.LayoutParams hp = new LinearLayout.LayoutParams(-2, -2);
        hp.topMargin = 32;
        root.addView(hint, hp);

        setContentView(root);
    }

    private String currentTime() {
        return new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date());
    }

    private String currentDate() {
        return new SimpleDateFormat("EEEE  •  d MMMM yyyy", Locale.getDefault()).format(new Date()).toUpperCase(Locale.getDefault());
    }

    @Override protected void onDestroy() {
        clockHandler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private void showApps() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        list.setPadding(22, 28, 22, 24);
        list.setBackgroundColor(Color.rgb(7,11,24));
        TextView title = label("APPLICATIONS", 22, cyan);
        title.setTypeface(null, Typeface.BOLD);
        list.addView(title);
        TextView back = label("←  BACK TO HOME", 12, muted);
        back.setPadding(0, 18, 0, 18);
        list.addView(back);
        back.setOnClickListener(v -> showHome());

        EditText filter = new EditText(this);
        filter.setSingleLine(true);
        filter.setHint("Filter installed apps");
        filter.setHintTextColor(muted);
        filter.setTextColor(white);
        filter.setBackground(bg(0x332A9BC0, 28, 0x6654E8FF));
        filter.setPadding(18, 12, 18, 12);
        list.addView(filter);

        LinearLayout appList = new LinearLayout(this);
        appList.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(-1, -2);
        alp.topMargin = 16;
        list.addView(appList, alp);

        List<ApplicationInfo> apps = getPackageManager().getInstalledApplications(PackageManager.GET_META_DATA);
        Collections.sort(apps, (a,b) -> getPackageManager().getApplicationLabel(a).toString()
            .compareToIgnoreCase(getPackageManager().getApplicationLabel(b).toString()));

        Runnable populate = () -> {
            appList.removeAllViews();
            String q = filter.getText().toString().toLowerCase();
            for (ApplicationInfo info : apps) {
                CharSequence label = getPackageManager().getApplicationLabel(info);
                if (!label.toString().toLowerCase().contains(q)) continue;
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(14, 10, 14, 10);
                row.setBackground(bg(0x221E4770, 14, 0x334E9FC0));

                ImageView appIcon = new ImageView(this);
                try {
                    appIcon.setImageDrawable(getPackageManager().getApplicationIcon(info));
                } catch (Exception ignored) { }
                LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(42, 42);
                ip.rightMargin = 14;
                row.addView(appIcon, ip);

                TextView appName = label(label.toString(), 15, white);
                row.addView(appName, new LinearLayout.LayoutParams(0, -2, 1));

                LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, -2);
                rp.setMargins(0, 4, 0, 4);
                appList.addView(row, rp);
                row.setOnClickListener(v -> {
                    Intent launch = getPackageManager().getLaunchIntentForPackage(info.packageName);
                    if (launch != null) startActivity(launch);
                });
            }
        };
        populate.run();
        filter.addTextChangedListener(new android.text.TextWatcher() {
            public void beforeTextChanged(CharSequence s,int st,int c,int a) {}
            public void onTextChanged(CharSequence s,int st,int before,int count) { populate.run(); }
            public void afterTextChanged(android.text.Editable e) {}
        });
        scroll.addView(list);
        setContentView(scroll);
    }
}

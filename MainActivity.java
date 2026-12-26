package com.example.calculator;

import android.app.Activity;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;

import java.math.BigDecimal;
import java.math.MathContext;

public class MainActivity extends Activity {

    // Google ka TEST banner ID. Publish karte waqt apna Ad Unit ID daalein.
    private static final String BANNER_ID = "ca-app-pub-3940256099942544/6300978111";

    private String exp = "";
    private boolean showingResult = false;
    private TextView display;
    private AdView adView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setFitsSystemWindows(true);

        display = new TextView(this);
        display.setTextSize(48);
        display.setGravity(Gravity.END | Gravity.BOTTOM);
        display.setPadding(32, 32, 32, 32);
        display.setText("0");
        root.addView(display, new LinearLayout.LayoutParams(-1, 0, 2));

        String[][] keys = {
                {"C", "⌫", "÷"},
                {"7", "8", "9", "×"},
                {"4", "5", "6", "-"},
                {"1", "2", "3", "+"},
                {"0", ".", "="}
        };
        for (String[] row : keys) {
            LinearLayout line = new LinearLayout(this);
            for (String key : row) {
                Button b = new Button(this);
                b.setText(key);
                b.setTextSize(26);
                b.setOnClickListener(v -> press(key));
                float weight = (key.equals("C") || key.equals("0")) ? 2 : 1;
                line.addView(b, new LinearLayout.LayoutParams(0, -1, weight));
            }
            root.addView(line, new LinearLayout.LayoutParams(-1, 0, 1));
        }

        // AdMob banner (sabse neeche)
        new Thread(() -> MobileAds.initialize(this, status -> {})).start();
        adView = new AdView(this);
        adView.setAdUnitId(BANNER_ID);
        adView.setAdSize(AdSize.BANNER);
        LinearLayout.LayoutParams adParams = new LinearLayout.LayoutParams(-2, -2);
        adParams.gravity = Gravity.CENTER_HORIZONTAL;
        adParams.topMargin = 24;
        root.addView(adView, adParams);
        adView.loadAd(new AdRequest.Builder().build());

        setContentView(root);
    }

    private void press(String key) {
        if (key.equals("C")) {
            exp = "";
        } else if (key.equals("⌫")) {
            exp = showingResult || exp.isEmpty() ? "" : exp.substring(0, exp.length() - 1);
        } else if (key.equals("=")) {
            if (exp.isEmpty()) return;
            try {
                exp = calculate(exp);
                showingResult = true;
                display.setText(exp);
            } catch (RuntimeException e) {
                exp = "";
                display.setText("Error");
            }
            return;
        } else if ("+-×÷".contains(key)) {
            if (exp.isEmpty() && !key.equals("-")) return;
            if (!exp.isEmpty() && "+-×÷".indexOf(exp.charAt(exp.length() - 1)) >= 0) {
                exp = exp.substring(0, exp.length() - 1);
            }
            exp += key;
        } else {
            if (showingResult) exp = "";
            String current = exp.substring(lastOperator(exp) + 1);
            if (key.equals(".") && current.contains(".")) return;
            exp += key;
        }
        showingResult = false;
        display.setText(exp.isEmpty() ? "0" : exp);
    }

    private int lastOperator(String s) {
        for (int i = s.length() - 1; i >= 0; i--) {
            if ("+-×÷".indexOf(s.charAt(i)) >= 0) return i;
        }
        return -1;
    }

    // Pehle × ÷, phir + -
    private String calculate(String s) {
        BigDecimal total = BigDecimal.ZERO, term = null;
        char op = '+';
        int start = 0;
        for (int i = 1; i <= s.length(); i++) {
            if (i < s.length() && ("+-×÷".indexOf(s.charAt(i)) < 0)) continue;
            BigDecimal n = new BigDecimal(s.substring(start, i));
            if (op == '×') term = term.multiply(n, MathContext.DECIMAL64);
            else if (op == '÷') term = term.divide(n, MathContext.DECIMAL64);
            else {
                if (term != null) total = total.add(term, MathContext.DECIMAL64);
                term = op == '-' ? n.negate() : n;
            }
            if (i < s.length()) op = s.charAt(i);
            start = i + 1;
        }
        return total.add(term, MathContext.DECIMAL64).stripTrailingZeros().toPlainString();
    }

    @Override
    protected void onPause() {
        adView.pause();
        super.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        adView.resume();
    }

    @Override
    protected void onDestroy() {
        adView.destroy();
        super.onDestroy();
    }
}

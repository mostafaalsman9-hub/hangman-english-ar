package com.mostafa.hangman;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    final boolean ar = Locale.getDefault().getLanguage().equals("ar");
    final String[][] WORDS = {
        {"ELEPHANT", "حيوان", "فيل"},
        {"GIRAFFE", "حيوان", "زرافة"},
        {"MONKEY", "حيوان", "قرد"},
        {"RABBIT", "حيوان", "أرنب"},
        {"DOLPHIN", "حيوان", "دولفين"},
        {"PENGUIN", "حيوان", "بطريق"},
        {"TIGER", "حيوان", "نمر"},
        {"CAMEL", "حيوان", "جمل"},
        {"BANANA", "فاكهة", "موز"},
        {"ORANGE", "فاكهة", "برتقال"},
        {"STRAWBERRY", "فاكهة", "فراولة"},
        {"WATERMELON", "فاكهة", "بطيخ"},
        {"GRAPES", "فاكهة", "عنب"},
        {"MANGO", "فاكهة", "مانجو"},
        {"DOCTOR", "مهنة", "دكتور"},
        {"TEACHER", "مهنة", "معلم"},
        {"ENGINEER", "مهنة", "مهندس"},
        {"FARMER", "مهنة", "فلاح"},
        {"PILOT", "مهنة", "طيار"},
        {"DRIVER", "مهنة", "سواق"},
        {"COMPUTER", "أشياء", "حاسوب"},
        {"KEYBOARD", "أشياء", "لوحة مفاتيح"},
        {"WINDOW", "أشياء", "شباك"},
        {"UMBRELLA", "أشياء", "شمسية"},
        {"PENCIL", "أشياء", "قلم رصاص"},
        {"BICYCLE", "أشياء", "عجلة"},
        {"MIRROR", "أشياء", "مرايا"},
        {"CLOCK", "أشياء", "ساعة"},
        {"MOUNTAIN", "طبيعة", "جبل"},
        {"RIVER", "طبيعة", "نهر"},
        {"DESERT", "طبيعة", "صحراء"},
        {"FOREST", "طبيعة", "غابة"},
        {"OCEAN", "طبيعة", "محيط"},
        {"ISLAND", "طبيعة", "جزيرة"},
        {"EGYPT", "دولة", "مصر"},
        {"FRANCE", "دولة", "فرنسا"},
        {"GERMANY", "دولة", "ألمانيا"},
        {"BRAZIL", "دولة", "البرازيل"},
        {"JAPAN", "دولة", "اليابان"},
        {"FOOTBALL", "رياضة", "كرة القدم"},
        {"SWIMMING", "رياضة", "سباحة"},
        {"TENNIS", "رياضة", "تنس"},
        {"RUNNING", "رياضة", "جري"}
    };
    final Button[] keys = new Button[26];
    final Random rnd = new Random();
    SharedPreferences sp;
    TextView wordView, status, hint;
    String word, meaning, cat;
    boolean[] shown;
    int lives, wins = 0, losses = 0;
    boolean over = false;

    String t(String en, String a) { return ar ? a : en; }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(t("English Hangman", "لعبة الكلمة المخفية"));
        sp = getSharedPreferences("h", MODE_PRIVATE);
        wins = sp.getInt("wins", 0);
        losses = sp.getInt("losses", 0);
        ScrollView sv = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(12), dp(12), dp(12), dp(12));
        sv.addView(root);

        status = new TextView(this);
        status.setGravity(Gravity.CENTER);
        status.setTextSize(16);
        root.addView(status);
        hint = new TextView(this);
        hint.setGravity(Gravity.CENTER);
        root.addView(hint);
        wordView = new TextView(this);
        wordView.setTextSize(34);
        wordView.setGravity(Gravity.CENTER);
        wordView.setTypeface(android.graphics.Typeface.MONOSPACE);
        wordView.setPadding(0, dp(16), 0, dp(16));
        root.addView(wordView);

        int idx = 0;
        for (int r = 0; r < 4; r++) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER);
            int cols = r < 3 ? 7 : 5;
            for (int c = 0; c < cols; c++) {
                final char ch = (char) ('A' + idx);
                Button k = new Button(this);
                k.setText(String.valueOf(ch));
                k.setPadding(0, 0, 0, 0);
                k.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { guess(ch); } });
                keys[idx++] = k;
                row.addView(k, new LinearLayout.LayoutParams(0, dp(46), 1));
            }
            root.addView(row);
        }
        Button again = new Button(this);
        again.setText(t("New word", "كلمة جديدة"));
        again.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { newWord(); } });
        root.addView(again);
        setContentView(sv);
        newWord();
    }

    void newWord() {
        String[] w = WORDS[rnd.nextInt(WORDS.length)];
        word = w[0];
        cat = w[1];
        meaning = w[2];
        shown = new boolean[word.length()];
        lives = 6;
        over = false;
        for (Button k : keys) { k.setEnabled(true); }
        render();
    }

    void guess(char ch) {
        if (over) return;
        keys[ch - 'A'].setEnabled(false);
        boolean hit = false;
        for (int i = 0; i < word.length(); i++) {
            if (word.charAt(i) == ch) { shown[i] = true; hit = true; }
        }
        if (!hit) lives--;
        boolean all = true;
        for (boolean s : shown) if (!s) all = false;
        if (all) {
            over = true;
            wins++;
            sp.edit().putInt("wins", wins).apply();
            wordView.setText(spaced(true));
            status.setText(t("You won! Meaning: ", "كسبت! المعنى: ") + meaning);
            return;
        }
        if (lives <= 0) {
            over = true;
            losses++;
            sp.edit().putInt("losses", losses).apply();
            wordView.setText(spaced(true));
            status.setText(t("You lost. Meaning: ", "خسرت. المعنى: ") + meaning);
            return;
        }
        render();
    }

    String spaced(boolean reveal) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < word.length(); i++) {
            sb.append(reveal || shown[i] ? word.charAt(i) : '_').append(' ');
        }
        return sb.toString().trim();
    }

    void render() {
        wordView.setText(spaced(false));
        status.setText(t("Lives: ", "المحاولات: ") + lives + "   " + t("Wins: ", "فوز: ") + wins + "   " + t("Losses: ", "خسارة: ") + losses);
        hint.setText(t("Category: ", "الفئة: ") + (ar ? cat : catEn(cat)));
    }

    String catEn(String c) {
        if (c.equals("حيوان")) return "Animal";
        if (c.equals("فاكهة")) return "Fruit";
        if (c.equals("مهنة")) return "Job";
        if (c.equals("أشياء")) return "Thing";
        if (c.equals("طبيعة")) return "Nature";
        if (c.equals("دولة")) return "Country";
        if (c.equals("رياضة")) return "Sport";
        return c;
    }
}

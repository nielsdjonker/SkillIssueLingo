package com.skillissuelingo.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Native lesson player: teach cards (tap to hear) -> multiple choice both
 * directions with a Norwegian "listen" button -> matching pairs -> result.
 * Hearts/XP/progress are saved via ProgressStore (on-device only).
 */
public class LessonActivity extends Activity implements TextToSpeech.OnInitListener {

    private ProgressStore store;
    private boolean dark;
    private Curriculum.Lesson lesson;
    private int flatIndex;

    private TextToSpeech tts;
    private boolean ttsReady;

    private LinearLayout content;
    private ProgressBar bar;
    private TextView heartsView;

    private int step = 0;            // 0 = teach, 1..words = MC, then match, then result
    private int hearts;
    private int xpEarned;
    private int mistakes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        store = new ProgressStore(this);
        dark = store.isDark();
        getWindow().setStatusBarColor(Ui.bg(dark));

        String id = getIntent().getStringExtra("lessonId");
        lesson = Curriculum.lessonById(id);
        if (lesson == null) { finish(); return; }
        flatIndex = Curriculum.flatIndexOf(lesson.id);
        hearts = store.getHearts();
        if (hearts <= 0) { hearts = 5; store.setHearts(5); }

        tts = new TextToSpeech(this, this);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.bg(dark));
        root.setPadding(Ui.dp(this, 16), Ui.statusBarHeight(this) + Ui.dp(this, 12),
                Ui.dp(this, 16), Ui.dp(this, 20));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);

        Button close = new Button(this);
        close.setText("×");
        close.setTextSize(24);
        close.setTextColor(Ui.muted(dark));
        close.setBackground(Ui.rounded(0, 0, Ui.dp(this, 12)));
        close.setOnClickListener(v -> finish());
        top.addView(close);

        bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);
        LinearLayout.LayoutParams barLp = new LinearLayout.LayoutParams(0, Ui.dp(this, 14), 1f);
        barLp.setMargins(Ui.dp(this, 10), 0, Ui.dp(this, 10), 0);
        bar.setLayoutParams(barLp);
        top.addView(bar);

        heartsView = Ui.label(this, dark, hearts + " ♥", 16, Ui.RED, true);
        top.addView(heartsView);
        root.addView(top);

        ScrollView scroll = new ScrollView(this);
        content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);
        LinearLayout.LayoutParams scLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f);
        scLp.setMargins(0, Ui.dp(this, 12), 0, 0);
        scroll.setLayoutParams(scLp);
        root.addView(scroll);

        setContentView(root);
        showTeach();
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            Locale nb = Locale.forLanguageTag("nb-NO");
            int r = tts.setLanguage(nb);
            if (r == TextToSpeech.LANG_MISSING_DATA || r == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.setLanguage(Locale.ENGLISH);
            }
            ttsReady = true;
        }
    }

    private void speak(String text) {
        if (ttsReady && tts != null) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "skillissue");
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) { tts.stop(); tts.shutdown(); }
        super.onDestroy();
    }

    // ---------- shared bits ----------

    private void syncHearts() {
        heartsView.setText(hearts + " ♥");
        store.setHearts(hearts);
    }

    private void setProgress(int stepIndex, int totalSteps) {
        bar.setProgress(totalSteps == 0 ? 100 : Math.round(100f * stepIndex / totalSteps));
    }

    private int totalSteps() { return lesson.words.length + 2; } // teach + MCs + match

    private Button primaryButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(17);
        b.setTextColor(Color.WHITE);
        b.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        b.setAllCaps(true);
        b.setBackground(Ui.rounded(Ui.GREEN, Ui.GREEN_DARK, Ui.dp(this, 16)));
        Ui.margins(b, this, 0, 16, 0, 0);
        return b;
    }

    private View heading(String prompt, String title) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        TextView p = Ui.label(this, dark, prompt.toUpperCase(Locale.ENGLISH), 13, Ui.muted(dark), true);
        TextView t = Ui.label(this, dark, title, 26, Ui.text(dark), true);
        Ui.margins(t, this, 0, 4, 0, 12);
        col.addView(p);
        col.addView(t);
        return col;
    }

    // ---------- steps ----------

    private void showTeach() {
        content.removeAllViews();
        setProgress(0, totalSteps());
        content.addView(heading("Learn · Lær ordene", lesson.title));

        for (String[] w : lesson.words) {
            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(Ui.dp(this, 14), Ui.dp(this, 12), Ui.dp(this, 14), Ui.dp(this, 12));
            card.setBackground(Ui.rounded(Ui.card(dark), Ui.line(dark), Ui.dp(this, 16)));
            card.setClickable(true);
            TextView no = Ui.label(this, dark, w[0], 19, Ui.text(dark), true);
            TextView en = Ui.label(this, dark, w[1], 15, Ui.muted(dark), false);
            TextView hint = Ui.label(this, dark, "Tap to hear it · Hør", 12, Ui.BLUE, true);
            card.addView(no);
            card.addView(en);
            card.addView(hint);
            card.setOnClickListener(v -> speak(w[0]));
            Ui.margins(card, this, 0, 0, 0, 10);
            content.addView(card);
        }

        Button start = primaryButton("Start");
        start.setOnClickListener(v -> { step = 1; showMc(0); });
        content.addView(start);
    }

    private List<String> distractors(String no, String en, int count, boolean english) {
        List<String[]> pool = new ArrayList<>(Curriculum.allWords());
        Collections.shuffle(pool);
        List<String> out = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String[] w : pool) {
            if (w[0].equals(no) || w[1].equals(en)) continue;
            String cand = english ? w[1] : w[0];
            if (seen.add(cand)) {
                out.add(cand);
                if (out.size() >= count) break;
            }
        }
        return out;
    }

    private void showMc(int wordIndex) {
        step = wordIndex + 1;
        content.removeAllViews();
        setProgress(step, totalSteps());

        String[] w = lesson.words[wordIndex];
        boolean noToEn = (wordIndex % 2 == 0);
        String promptText = noToEn ? "What does this mean in English?" : "How do you say this in Norwegian?";
        String question = noToEn ? w[0] : w[1];

        content.addView(heading(promptText, question));

        Button listen = new Button(this);
        listen.setText("Listen · Hør på norsk");
        listen.setTextColor(Ui.BLUE);
        listen.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        listen.setAllCaps(false);
        listen.setBackground(Ui.rounded(Ui.card(dark), Ui.BLUE, Ui.dp(this, 14)));
        listen.setOnClickListener(v -> speak(w[0]));
        Ui.margins(listen, this, 0, 0, 0, 14);
        content.addView(listen);

        List<String> options = distractors(w[0], w[1], 3, noToEn);
        options.add(noToEn ? w[1] : w[0]);
        Collections.shuffle(options);

        TextView feedback = Ui.label(this, dark, "", 16, Ui.RED, true);
        feedback.setVisibility(View.GONE);
        Ui.margins(feedback, this, 0, 12, 0, 0);

        Button check = primaryButton("Check");
        check.setEnabled(false);
        check.getBackground().setAlpha(120);

        final String answer = noToEn ? w[1] : w[0];
        final Button[] picked = {null};
        List<Button> optionButtons = new ArrayList<>();

        for (String opt : options) {
            Button b = new Button(this);
            b.setText(opt);
            b.setTextSize(17);
            b.setTextColor(Ui.text(dark));
            b.setAllCaps(false);
            b.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
            b.setPadding(Ui.dp(this, 16), Ui.dp(this, 12), Ui.dp(this, 16), Ui.dp(this, 12));
            b.setBackground(Ui.rounded(Ui.card(dark), Ui.line(dark), Ui.dp(this, 16)));
            b.setOnClickListener(v -> {
                picked[0] = b;
                for (Button ob : optionButtons) {
                    ob.setBackground(Ui.rounded(Ui.card(dark), Ui.line(dark), Ui.dp(this, 16)));
                }
                b.setBackground(Ui.rounded(Ui.card2(dark), Ui.BLUE, Ui.dp(this, 16)));
                check.setEnabled(true);
                check.getBackground().setAlpha(255);
            });
            optionButtons.add(b);
            Ui.margins(b, this, 0, 0, 0, 12);
            content.addView(b);
        }

        content.addView(feedback);
        content.addView(check);

        check.setOnClickListener(v -> {
            if (check.getText().equals("Continue")) {
                if (wordIndex + 1 < lesson.words.length) showMc(wordIndex + 1);
                else showMatch();
                return;
            }
            boolean ok = picked[0] != null && answer.equals(picked[0].getText().toString());
            for (Button ob : optionButtons) {
                ob.setEnabled(false);
                if (answer.equals(ob.getText().toString())) {
                    ob.setBackground(Ui.rounded(Color.parseColor("#14401A"), Ui.GREEN, Ui.dp(this, 16)));
                    ob.setTextColor(Color.parseColor("#8EE06A"));
                } else if (ob == picked[0]) {
                    ob.setBackground(Ui.rounded(Color.parseColor("#4A1414"), Ui.RED, Ui.dp(this, 16)));
                    ob.setTextColor(Color.parseColor("#FF8F8F"));
                }
            }
            feedback.setVisibility(View.VISIBLE);
            if (ok) {
                feedback.setTextColor(Color.parseColor("#8EE06A"));
                feedback.setText("Correct! · Riktig!");
                xpEarned += 2;
                speak(w[0]);
            } else {
                feedback.setTextColor(Color.parseColor("#FF8F8F"));
                feedback.setText("Wrong — correct answer: " + answer);
                mistakes++;
                hearts = Math.max(0, hearts - 1);
                syncHearts();
            }
            check.setText("Continue");
            check.setEnabled(true);
            check.getBackground().setAlpha(255);
        });
    }

    private void showMatch() {
        step = lesson.words.length + 1;
        content.removeAllViews();
        setProgress(step, totalSteps());
        content.addView(heading("Tap matching pairs · Match dem", "Match"));

        TextView feedback = Ui.label(this, dark, "", 16, Ui.RED, true);
        feedback.setVisibility(View.GONE);
        Ui.margins(feedback, this, 0, 10, 0, 0);

        // First 4 words of the lesson as pairs.
        int n = Math.min(4, lesson.words.length);
        List<Integer> leftIdx = new ArrayList<>();
        List<Integer> rightIdx = new ArrayList<>();
        for (int i = 0; i < n; i++) { leftIdx.add(i); rightIdx.add(i); }
        Collections.shuffle(leftIdx);
        Collections.shuffle(rightIdx);

        LinearLayout cols = new LinearLayout(this);
        cols.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout leftCol = new LinearLayout(this);
        leftCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout rightCol = new LinearLayout(this);
        rightCol.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams colLp = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        leftCol.setLayoutParams(colLp);
        LinearLayout.LayoutParams colLp2 = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
        colLp2.setMargins(Ui.dp(this, 12), 0, 0, 0);
        rightCol.setLayoutParams(colLp2);

        Button continueBtn = primaryButton("Continue");
        continueBtn.setEnabled(false);
        continueBtn.getBackground().setAlpha(120);

        final int[] selectedPair = {-1};
        final Button[] selectedButton = {null};
        final int[] matched = {0};
        final boolean[] done = new boolean[n];

        java.util.function.BiConsumer<Button, Integer> onTap = (btn, pairIdx) -> {
            if (done[pairIdx]) return;
            if (selectedButton[0] == null) {
                selectedButton[0] = btn;
                selectedPair[0] = pairIdx;
                btn.setBackground(Ui.rounded(Ui.card2(dark), Ui.BLUE, Ui.dp(this, 16)));
                return;
            }
            if (selectedButton[0] == btn) return;
            // Tapping another button on the SAME side just moves the selection.
            boolean sameSide = java.util.Objects.equals(
                    selectedButton[0].getContentDescription(), btn.getContentDescription());
            if (sameSide) {
                selectedButton[0].setBackground(Ui.rounded(Ui.card(dark), Ui.line(dark), Ui.dp(this, 16)));
                selectedButton[0] = btn;
                selectedPair[0] = pairIdx;
                btn.setBackground(Ui.rounded(Ui.card2(dark), Ui.BLUE, Ui.dp(this, 16)));
                return;
            }
            if (selectedPair[0] == pairIdx) {
                // Pair found — mark both button objects via their tags.
                markDonePair(selectedButton[0], btn);
                done[pairIdx] = true;
                matched[0]++;
                xpEarned += 1;
                selectedButton[0] = null;
                selectedPair[0] = -1;
                feedback.setVisibility(View.GONE);
                if (matched[0] == n) {
                    continueBtn.setEnabled(true);
                    continueBtn.getBackground().setAlpha(255);
                }
            } else {
                mistakes++;
                hearts = Math.max(0, hearts - 1);
                syncHearts();
                feedback.setVisibility(View.VISIBLE);
                feedback.setText("Not a pair — try again.");
                selectedButton[0].setBackground(Ui.rounded(Ui.card(dark), Ui.line(dark), Ui.dp(this, 16)));
                btn.setBackground(Ui.rounded(Ui.card(dark), Ui.line(dark), Ui.dp(this, 16)));
                selectedButton[0] = null;
                selectedPair[0] = -1;
            }
        };

        for (int pairIdx : leftIdx) {
            Button b = matchButton(lesson.words[pairIdx][0]);
            b.setContentDescription("norwegian");
            b.setOnClickListener(v -> onTap.accept(b, pairIdx));
            Ui.margins(b, this, 0, 0, 0, 12);
            leftCol.addView(b);
        }
        for (int pairIdx : rightIdx) {
            Button b = matchButton(lesson.words[pairIdx][1]);
            b.setContentDescription("english");
            b.setOnClickListener(v -> onTap.accept(b, pairIdx));
            Ui.margins(b, this, 0, 0, 0, 12);
            rightCol.addView(b);
        }

        cols.addView(leftCol);
        cols.addView(rightCol);
        content.addView(cols);
        content.addView(feedback);
        content.addView(continueBtn);

        continueBtn.setOnClickListener(v -> showResult());
    }

    private Button matchButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(16);
        b.setTextColor(Ui.text(dark));
        b.setAllCaps(false);
        b.setBackground(Ui.rounded(Ui.card(dark), Ui.line(dark), Ui.dp(this, 16)));
        b.setPadding(Ui.dp(this, 12), Ui.dp(this, 16), Ui.dp(this, 12), Ui.dp(this, 16));
        return b;
    }

    private void markDonePair(Button a, Button b) {
        for (Button btn : new Button[]{a, b}) {
            btn.setBackground(Ui.rounded(Ui.card(dark), Ui.GREEN, Ui.dp(this, 16)));
            btn.setTextColor(Ui.muted(dark));
            btn.setEnabled(false);
            btn.getBackground().setAlpha(110);
        }
    }

    private void showResult() {
        content.removeAllViews();
        setProgress(totalSteps(), totalSteps());

        store.addXp(xpEarned);
        store.setHearts(hearts);
        store.markDone(lesson.id);
        store.touchStreak();

        TextView bird = Ui.label(this, dark, "Lesson complete!", 30, Ui.text(dark), true);
        bird.setGravity(Gravity.CENTER);
        TextView sub = Ui.label(this, dark, "Godt jobbet — well done.", 16, Ui.muted(dark), false);
        sub.setGravity(Gravity.CENTER);
        TextView box = Ui.label(this, dark,
                "+" + xpEarned + " XP   ·   " + mistakes + (mistakes == 1 ? " mistake" : " mistakes")
                        + "   ·   " + hearts + " ♥ left",
                17, Ui.text(dark), true);
        box.setGravity(Gravity.CENTER);
        box.setPadding(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 14));
        box.setBackground(Ui.rounded(Ui.card(dark), Ui.line(dark), Ui.dp(this, 16)));
        Ui.margins(box, this, 0, 18, 0, 6);
        content.addView(bird);
        content.addView(sub);
        content.addView(box);

        Button done = primaryButton("Continue");
        done.setOnClickListener(v -> {
            Intent i = new Intent(this, MainActivity.class);
            i.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
            finish();
        });
        content.addView(done);
    }
}

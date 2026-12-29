package com.skillissuelingo.app;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

/** Home screen: the lesson path. Native views only — no WebView. */
public class MainActivity extends Activity {

    private ProgressStore store;
    private LinearLayout pathBox;
    private TextView streakView, xpView, heartsView;
    private boolean dark;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        store = new ProgressStore(this);

        // First launch: let the user pick a starting point.
        if (!store.isOnboarded()) {
            startActivity(new Intent(this, StartPickerActivity.class));
        }
        buildUi();
    }

    @Override
    protected void onResume() {
        super.onResume();
        buildUi();
    }

    private void buildUi() {
        dark = store.isDark();
        applyBarColors();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Ui.bg(dark));
        // Edge-to-edge (enforced on API 35): keep content clear of the status bar.
        root.setPadding(0, Ui.statusBarHeight(this), 0, 0);

        // ---- Header: row 1 = bird/title/theme, row 2 = stats ----
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.VERTICAL);
        header.setPadding(Ui.dp(this, 16), Ui.dp(this, 8), Ui.dp(this, 16), Ui.dp(this, 10));
        header.setBackgroundColor(Ui.bg(dark));

        LinearLayout headerRow = new LinearLayout(this);
        headerRow.setOrientation(LinearLayout.HORIZONTAL);
        headerRow.setGravity(Gravity.CENTER_VERTICAL);

        ImageView bird = new ImageView(this);
        bird.setImageResource(R.drawable.bird);
        int birdSize = Ui.dp(this, 44);
        bird.setLayoutParams(new LinearLayout.LayoutParams(birdSize, birdSize));

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        TextView appName = Ui.label(this, dark, "SKILL ISSUE LINGO", 16, Ui.text(dark), true);
        TextView appSub = Ui.label(this, dark, "NORSK · FOR KIRKEN", 11, Ui.muted(dark), true);
        titles.addView(appName);
        titles.addView(appSub);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        titleLp.setMargins(Ui.dp(this, 10), 0, 0, 0);
        titles.setLayoutParams(titleLp);
        headerRow.addView(bird);
        headerRow.addView(titles);

        LinearLayout spacer = new LinearLayout(this);
        spacer.setLayoutParams(new LinearLayout.LayoutParams(0, 1, 1f));
        headerRow.addView(spacer);

        Button themeBtn = new Button(this);
        themeBtn.setText(dark ? "Light mode" : "Dark mode");
        themeBtn.setTextSize(13);
        themeBtn.setTextColor(Ui.text(dark));
        themeBtn.setBackground(Ui.rounded(Ui.card(dark), Ui.line(dark), Ui.dp(this, 12)));
        themeBtn.setOnClickListener(v -> {
            store.setDark(!store.isDark());
            recreate();
        });
        headerRow.addView(themeBtn);
        header.addView(headerRow);

        LinearLayout statsRow = new LinearLayout(this);
        statsRow.setOrientation(LinearLayout.HORIZONTAL);
        statsRow.setGravity(Gravity.END);
        streakView = Ui.label(this, dark, "", 14, Color.parseColor("#FF9600"), true);
        xpView = Ui.label(this, dark, "", 14, Ui.GOLD, true);
        heartsView = Ui.label(this, dark, "", 14, Ui.RED, true);
        for (TextView v : new TextView[]{streakView, xpView, heartsView}) {
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(Ui.dp(this, 8), 0, Ui.dp(this, 8), 0);
            v.setLayoutParams(lp);
            statsRow.addView(v);
        }
        LinearLayout.LayoutParams statsLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        statsLp.setMargins(0, Ui.dp(this, 6), 0, 0);
        statsRow.setLayoutParams(statsLp);
        header.addView(statsRow);
        root.addView(header);
        root.addView(divider());

        // ---- Scrollable body ----
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(Ui.dp(this, 16), Ui.dp(this, 14), Ui.dp(this, 16), Ui.dp(this, 24));

        // Advanced users: jump in wherever they like.
        Button startBtn = new Button(this);
        startBtn.setText("Choose starting point  ·  Velg startpunkt");
        startBtn.setTextSize(16);
        startBtn.setTextColor(Color.WHITE);
        startBtn.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        startBtn.setBackground(Ui.rounded(Ui.GREEN, Ui.GREEN_DARK, Ui.dp(this, 16)));
        startBtn.setOnClickListener(v ->
                startActivity(new Intent(this, StartPickerActivity.class)));
        Ui.margins(startBtn, this, 0, 0, 0, 14);
        body.addView(startBtn);

        // Hero card
        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.HORIZONTAL);
        hero.setPadding(Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14), Ui.dp(this, 14));
        hero.setBackground(Ui.rounded(Ui.card(dark), Ui.line(dark), Ui.dp(this, 18)));
        ImageView heroBird = new ImageView(this);
        heroBird.setImageResource(R.drawable.bird);
        int hs = Ui.dp(this, 76);
        heroBird.setLayoutParams(new LinearLayout.LayoutParams(hs, hs));
        LinearLayout heroText = new LinearLayout(this);
        heroText.setOrientation(LinearLayout.VERTICAL);
        TextView heroTitle = Ui.label(this, dark, "Hei! Learn Norwegian for church.", 19, Ui.text(dark), true);
        TextView heroBody = Ui.label(this, dark,
                "Greetings, prayer (bønn), the service (gudstjeneste), everyday church phrases — "
                        + "plus episode 3122: the opening meeting (åpningsmøtet) at the Advent conference "
                        + "in Brunstad. The skeleton bird is watching. (Skill issue.)",
                14, Ui.muted(dark), false);
        heroText.addView(heroTitle);
        heroText.addView(heroBody);
        LinearLayout.LayoutParams htLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        htLp.setMargins(Ui.dp(this, 12), 0, 0, 0);
        heroText.setLayoutParams(htLp);
        hero.addView(heroBird);
        hero.addView(heroText);
        Ui.margins(hero, this, 0, 0, 0, 8);
        body.addView(hero);

        pathBox = new LinearLayout(this);
        pathBox.setOrientation(LinearLayout.VERTICAL);
        body.addView(pathBox);

        TextView note = Ui.label(this, dark,
                "5 units · 15 lessons. Only one small sang lesson — the episode's songs are skipped. "
                        + "Tap a lesson to start. Progress stays on this device.",
                13, Ui.muted(dark), false);
        note.setGravity(Gravity.CENTER);
        Ui.margins(note, this, 12, 16, 12, 10);
        body.addView(note);

        Button resetBtn = new Button(this);
        resetBtn.setText("Reset progress");
        resetBtn.setTextColor(Ui.text(dark));
        resetBtn.setBackground(Ui.rounded(Ui.card(dark), Ui.line(dark), Ui.dp(this, 14)));
        resetBtn.setOnClickListener(v -> {
            store.resetProgress();
            Toast.makeText(this, "Progress reset", Toast.LENGTH_SHORT).show();
            buildUi();
        });
        body.addView(resetBtn);

        scroll.addView(body);
        root.addView(scroll);
        setContentView(root);

        refreshStats();
        renderPath();
    }

    private View divider() {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, Math.max(1, Ui.dp(this, 2))));
        v.setBackgroundColor(Ui.line(dark));
        return v;
    }

    private void applyBarColors() {
        getWindow().setStatusBarColor(Ui.bg(dark));
        getWindow().setNavigationBarColor(Ui.bg(dark));
        getWindow().getDecorView().setSystemUiVisibility(
                dark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
    }

    private void refreshStats() {
        streakView.setText(store.getStreak() + " day streak");
        xpView.setText(store.getXp() + " XP");
        heartsView.setText(store.getHearts() + " ♥");
    }

    private void renderPath() {
        pathBox.removeAllViews();
        int flat = 0;
        for (Curriculum.Unit unit : Curriculum.UNITS) {
            // Unit header
            LinearLayout uh = new LinearLayout(this);
            uh.setOrientation(LinearLayout.VERTICAL);
            uh.setPadding(Ui.dp(this, 16), Ui.dp(this, 12), Ui.dp(this, 16), Ui.dp(this, 12));
            uh.setBackground(Ui.rounded(Color.parseColor(unit.color), 0, Ui.dp(this, 18)));
            TextView ut = Ui.label(this, dark, unit.title, 18, Color.WHITE, true);
            TextView us = Ui.label(this, dark, unit.sub, 14, Color.WHITE, false);
            uh.addView(ut);
            uh.addView(us);
            Ui.margins(uh, this, 0, 22, 0, 14);
            pathBox.addView(uh);

            for (int li = 0; li < unit.lessons.length; li++) {
                Curriculum.Lesson lesson = unit.lessons[li];
                final String lessonId = lesson.id;
                boolean done = store.isDone(lessonId);
                boolean locked = !store.isUnlocked(lessonId);
                int thisFlat = flat;

                // Node + its label live in one holder, so the label always sits
                // under the (offset) node instead of the screen centre.
                LinearLayout holder = new LinearLayout(this);
                holder.setOrientation(LinearLayout.VERTICAL);
                holder.setGravity(Gravity.CENTER_HORIZONTAL);

                // Offset pattern like a Duolingo path: center / right / left
                Button node = new Button(this);
                int nodeSize = Ui.dp(this, 68);
                node.setLayoutParams(new LinearLayout.LayoutParams(nodeSize, nodeSize));
                node.setBackground(Ui.circle(Color.parseColor(unit.color)));
                node.setTextColor(Color.WHITE);
                node.setTextSize(13);
                node.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
                if (done) {
                    node.setText("✓");
                    node.setTextSize(24);
                } else if (locked) {
                    node.setText("🔒");
                    node.setTextSize(18);
                    node.getBackground().setAlpha(140);
                } else {
                    node.setText(String.valueOf(li + 1));
                }
                node.setContentDescription(lesson.title + (done ? ", completed" : locked ? ", locked" : ""));
                node.setOnClickListener(v -> {
                    if (!store.isUnlocked(lessonId)) {
                        Toast.makeText(this,
                                "Locked — finish the lesson before it, or pick a starting point up there.",
                                Toast.LENGTH_LONG).show();
                        return;
                    }
                    if (store.getHearts() <= 0) store.setHearts(5);
                    store.touchStreak();
                    Intent i = new Intent(this, LessonActivity.class);
                    i.putExtra("lessonId", lessonId);
                    startActivity(i);
                });

                TextView lbl = Ui.label(this, dark, lesson.title, 13, Ui.muted(dark), true);
                lbl.setGravity(Gravity.CENTER);
                lbl.setLayoutParams(new LinearLayout.LayoutParams(Ui.dp(this, 116),
                        LinearLayout.LayoutParams.WRAP_CONTENT));
                Ui.margins(lbl, this, 0, 4, 0, 0);
                holder.addView(node);
                holder.addView(lbl);

                // Horizontal offset wrapper (Duolingo-style zig-zag path)
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
                rowLp.setMargins(0, Ui.dp(this, 6), 0, Ui.dp(this, 6));
                row.setLayoutParams(rowLp);
                int phase = thisFlat % 3;
                row.setGravity(phase == 1 ? Gravity.END : phase == 2 ? Gravity.START : Gravity.CENTER_HORIZONTAL);
                row.setPadding(Ui.dp(this, 28), 0, Ui.dp(this, 28), 0);
                row.addView(holder);
                pathBox.addView(row);
                flat++;
            }
        }
    }
}

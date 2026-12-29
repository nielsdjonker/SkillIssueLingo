# Skill Issue Lingo

A Duolingo-style Android app for learning **Norwegian (Bokmål) for church** —
with a skeleton bird instead of the Duolingo bird. Fully native Android
(Java, platform views, no WebView, no external dependencies), fully offline.

## Features

- 5 units, 15 lessons: greetings, faith & prayer (*tro og bønn*), the service
  (*gudstjeneste*), everyday church phrases, and Unit 5 themed on BCC Media
  episode 3122 (*Åpningsmøtet* — the opening meeting at the Advent conference
  in Brunstad). No lyrics or transcript text is included; the episode's songs
  are intentionally skipped except for one tiny *sang* lesson.
- Lesson path with locked lessons, hearts, XP and a daily streak — progress
  is stored on-device only (SharedPreferences). No account, no network.
- Teach cards with tap-to-hear Norwegian (Android TextToSpeech, `nb-NO`),
  multiple-choice questions in both directions, and matching pairs.
- **Pick your starting point:** on first launch (and anytime from the home
  screen) advanced learners can jump straight to any unit/lesson or use a
  level preset (Beginner → Episode 3122). Picking a later start unlocks
  everything up to it; earlier lessons remain available.
- Dark mode by default, with a light-mode toggle.

## Build

Requires JDK 17 and the Android SDK (platform 35).

```bash
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

## Structure

- `MainActivity` — home screen / lesson path
- `StartPickerActivity` — choose a starting point (level presets + every lesson)
- `LessonActivity` — teach cards, multiple choice, matching, result
- `Curriculum` — all units/lessons/words (generated from the original web version)
- `ProgressStore` — on-device progress, streak, hearts, unlocked lessons
- `Ui` — shared dark/light palette and rounded-shape helpers

package com.skillissuelingo.app;

/**
 * Curriculum data — generated from the web version's UNITS block.
 * Bokmal Norwegian, church-focused. No lyrics/transcript text is included.
 */
public final class Curriculum {
    public static final class Lesson {
        public final String id; public final String title; public final String[][] words;
        Lesson(String id, String title, String[][] words) { this.id = id; this.title = title; this.words = words; }
    }
    public static final class Unit {
        public final String title; public final String sub; public final String color; public final Lesson[] lessons;
        Unit(String title, String sub, String color, Lesson[] lessons) {
            this.title = title; this.sub = sub; this.color = color; this.lessons = lessons;
        }
    }
    public static final Unit[] UNITS = {

        new Unit("Unit 1 · Velkommen", "Welcome — greetings and basics", "#58cc02", new Lesson[]{
            new Lesson("u1l1", "Hei og takk", new String[][]{{"Hei", "Hello"}, {"Takk", "Thank you"}, {"Ja", "Yes"}, {"Nei", "No"}, {"Velkommen", "Welcome"}, {"Ha det", "Goodbye"}}),
            new Lesson("u1l2", "I kirken", new String[][]{{"Kirken", "The church"}, {"Menigheten", "The congregation"}, {"Gudstjenesten", "The service"}, {"Bibelen", "The Bible"}, {"Bønnen", "The prayer"}, {"Sangen", "The song"}}),
            new Lesson("u1l3", "Hils pent", new String[][]{{"God morgen", "Good morning"}, {"God kveld", "Good evening"}, {"Hvordan har du det?", "How are you?"}, {"Jeg har det bra, takk.", "I'm fine, thank you."}, {"Ha en fin dag.", "Have a nice day."}, {"Velkommen til kirken.", "Welcome to church."}}),
        }),
        new Unit("Unit 2 · Tro og bønn", "Faith and prayer", "#1cb0f6", new Lesson[]{
            new Lesson("u2l1", "Tro", new String[][]{{"Gud", "God"}, {"Jesus", "Jesus"}, {"Troen", "The faith"}, {"Håpet", "The hope"}, {"Kjærligheten", "The love"}, {"Nåden", "The grace"}}),
            new Lesson("u2l2", "Å be", new String[][]{{"Å be", "To pray"}, {"Jeg ber", "I pray"}, {"Sjelen", "The soul"}, {"Hjertet", "The heart"}, {"Takk til Gud", "Thank God"}, {"Amen", "Amen"}}),
            new Lesson("u2l3", "Be sammen", new String[][]{{"Kan du be for meg?", "Can you pray for me?"}, {"Vi ber sammen.", "We pray together."}, {"Gud hører bønnen.", "God hears the prayer."}, {"Takk for bønnen.", "Thank you for the prayer."}, {"Be stille.", "Pray quietly."}, {"Ære være Gud.", "Glory be to God."}}),
        }),
        new Unit("Unit 3 · Gudstjeneste", "The service, Sunday and community", "#ce82ff", new Lesson[]{
            new Lesson("u3l1", "På søndag", new String[][]{{"Søndagen", "Sunday"}, {"Morgenen", "The morning"}, {"Kvelden", "The evening"}, {"I dag", "Today"}, {"Hver dag", "Every day"}, {"Klokken elleve", "At eleven o'clock"}}),
            new Lesson("u3l2", "I fellesskap", new String[][]{{"Fellesskapet", "The fellowship"}, {"Sannheten", "The truth"}, {"Ydmykheten", "The humility"}, {"Tjenesten", "The service (ministry)"}, {"En venn", "A friend"}, {"En bror", "A brother"}}),
            new Lesson("u3l3", "Sang (liten)", new String[][]{{"Sangen", "The hymn / song"}, {"Vi synger", "We sing"}, {"Lovsangen", "The praise song"}, {"Musikken", "The music"}, {"Verset", "The verse"}, {"Koret", "The choir"}}),
        }),
        new Unit("Unit 4 · Si det i menigheten", "Everyday church phrases", "#ff9600", new Lesson[]{
            new Lesson("u4l1", "Å spørre", new String[][]{{"Hvor er kirken?", "Where is the church?"}, {"Hva betyr det?", "What does it mean?"}, {"Jeg forstår ikke.", "I don't understand."}, {"Kan du gjenta det?", "Can you repeat that?"}, {"Hvor finner jeg Bibelen?", "Where can I find the Bible?"}, {"Når begynner gudstjenesten?", "When does the service begin?"}}),
            new Lesson("u4l2", "Si det pent", new String[][]{{"Vær så snill", "Please"}, {"Unnskyld", "Excuse me"}, {"Takk for i dag.", "Thank you for today."}, {"Gud velsigne deg.", "God bless you."}, {"Fred være med deg.", "Peace be with you."}, {"Velkommen til gudstjenesten.", "Welcome to the service."}}),
            new Lesson("u4l3", "Troens setninger", new String[][]{{"Jesus elsker deg.", "Jesus loves you."}, {"Gud er kjærlighet.", "God is love."}, {"Jeg leser Bibelen hver dag.", "I read the Bible every day."}, {"Gudstjenesten begynner klokken elleve.", "The service begins at eleven o'clock."}, {"Vi synger en sang.", "We sing a song."}, {"Takk, Gud.", "Thank you, God."}}),
        }),
        new Unit("Unit 5 · Åpningsmøtet", "Episode 3122 — Opening meeting, 4 December, Advent conference at Brunstad", "#ff4b8a", new Lesson[]{
            new Lesson("u5l1", "Møtet", new String[][]{{"Åpningsmøtet", "The opening meeting"}, {"Møtet", "The meeting"}, {"Adventkonferansen", "The Advent conference"}, {"Brunstad", "Brunstad"}, {"Desember", "December"}, {"Fredag", "Friday"}}),
            new Lesson("u5l2", "Advent", new String[][]{{"Adventstiden", "The Advent season"}, {"Julen", "Christmas"}, {"Før jul", "Before Christmas"}, {"Lyset", "The light"}, {"Adventsstjernen", "The Advent star"}, {"Freden", "The peace"}}),
            new Lesson("u5l3", "På møtet", new String[][]{{"Velkommen til åpningsmøtet.", "Welcome to the opening meeting."}, {"Møtet er i Brunstad.", "The meeting is at Brunstad."}, {"Vi møtes på fredag.", "We meet on Friday."}, {"Møtet begynner snart.", "The meeting begins soon."}, {"Takk for møtet.", "Thank you for the meeting."}, {"Et fint møte.", "A nice meeting."}}),
        }),
    };

    private Curriculum() {}

    public static int flatIndexOf(String lessonId) {
        int i = 0;
        for (Unit u : UNITS) for (Lesson l : u.lessons) { if (l.id.equals(lessonId)) return i; i++; }
        return -1;
    }
    public static Lesson lessonById(String lessonId) {
        for (Unit u : UNITS) for (Lesson l : u.lessons) if (l.id.equals(lessonId)) return l;
        return null;
    }
    public static Unit unitOf(String lessonId) {
        for (Unit u : UNITS) for (Lesson l : u.lessons) if (l.id.equals(lessonId)) return u;
        return null;
    }
    public static int totalLessons() { int n = 0; for (Unit u : UNITS) n += u.lessons.length; return n; }
    public static Lesson lessonAtFlatIndex(int idx) {
        int i = 0;
        for (Unit u : UNITS) for (Lesson l : u.lessons) { if (i == idx) return l; i++; }
        return null;
    }
    public static java.util.List<String[]> allWords() {
        java.util.List<String[]> all = new java.util.ArrayList<>();
        for (Unit u : UNITS) for (Lesson l : u.lessons) for (String[] w : l.words) all.add(w);
        return all;
    }
}

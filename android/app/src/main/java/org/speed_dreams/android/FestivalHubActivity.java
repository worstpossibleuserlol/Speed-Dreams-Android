package org.speed_dreams.android;

import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.net.Uri;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Original festival-style Android hub for Speed Dreams.
 *
 * This screen only advertises content that is actually installed. The selected
 * track/car is a remembered shortcut; the current Speed Dreams setup UI still
 * owns final race selection. The generated island is a real relief-mesh track
 * with an elevated road profile; unrestricted free-roam streaming is still separate.
 */
public final class FestivalHubActivity extends Activity {
    private static final String PREFS = "speed_dreams_festival";
    private static final String PREF_SELECTED_CAR = "selected_car";
    private static final String PREF_SELECTED_TRACK = "selected_arcade_track";
    private static final String PREF_CHARACTER_GENDER = "character_gender";
    private static final String PREF_SELECTED_ACTIVITY = "selected_festival_activity";
    private static final int COLOR_BG = 0xff07111c;
    private static final int COLOR_PANEL = 0xe6122130;
    private static final int COLOR_PANEL_EDGE = 0xff294257;
    private static final int COLOR_TEXT = 0xfff6f8fb;
    private static final int COLOR_MUTED = 0xffa8b8c8;
    private static final int COLOR_ACCENT = 0xffff704e;
    private static final int COLOR_AQUA = 0xff67dfd1;
    private static final int ARCADE_TRACK_LIMIT = 32;
    private static final long DEALER_REFRESH_MS = 60L * 60L * 1000L;
    private static final String[] DEALER_IDS = {"coast", "summit", "downtown"};
    private static final String[] DEALER_NAMES = {
        "COASTLINE MOTOR CLUB", "SUMMIT PERFORMANCE", "DOWNTOWN AUTOWORKS"
    };

    private final Handler handler = new Handler(Looper.getMainLooper());
    private SharedPreferences preferences;
    private File carsDirectory;
    private File tracksDirectory;
    private String currentPage = "HOME";
    private TextView dealerCountdown;
    private TextView selectionStatus;
    private Runnable dealerTicker;
    private CharacterPreviewView characterPreviewView;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN |
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        );
        preferences = getSharedPreferences(PREFS, MODE_PRIVATE);
        if (!preferences.contains(PREF_CHARACTER_GENDER))
            preferences.edit().putString(PREF_CHARACTER_GENDER, "male").apply();
        File data = new File(getFilesDir(), "speed-dreams-data");
        // Speed Dreams registers car models from cars/models and tracks from
        // tracks/<category>/<track>, not from the category/root folders.
        carsDirectory = new File(data, "cars/models");
        tracksDirectory = new File(data, "tracks");
        render("HOME");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (characterPreviewView != null)
            characterPreviewView.onResume();
        if ("DEALERS".equals(currentPage))
            startDealerTicker();
    }

    @Override
    protected void onPause() {
        stopDealerTicker();
        if (characterPreviewView != null)
            characterPreviewView.onPause();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        stopDealerTicker();
        if (characterPreviewView != null) {
            characterPreviewView.release();
            characterPreviewView = null;
        }
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private int dp(float value) {
        return (int)(getResources().getDisplayMetrics().density * value + 0.5f);
    }

    private void render(String pageName) {
        render(pageName, false);
    }

    private void render(String pageName, boolean fadeIn) {
        stopDealerTicker();
        if (characterPreviewView != null) {
            characterPreviewView.release();
            characterPreviewView = null;
        }
        currentPage = pageName;
        FrameLayout root = new FrameLayout(this);
        root.setAlpha(fadeIn ? 0.0f : 1.0f);
        root.setBackgroundColor(COLOR_BG);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(20), dp(12), dp(20), dp(12));
        root.addView(page, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT));

        page.addView(buildHeader(), new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(50)));

        FrameLayout contentFrame = new FrameLayout(this);
        LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.0f);
        contentParams.topMargin = dp(10);
        page.addView(contentFrame, contentParams);

        View content;
        switch (pageName) {
            case "ARCADE": content = buildArcadePage(); break;
            case "SANDBOX": content = buildSandboxPage(); break;
            case "GARAGE": content = buildGaragePage(); break;
            case "DEALERS": content = buildDealersPage(); break;
            case "MAP": content = buildMapPage(); break;
            case "CINEMATICS": content = buildCinematicsPage(); break;
            case "ACTIVITIES": content = buildActivitiesPage(); break;
            case "SETTINGS": content = buildSettingsPage(); break;
            case "CUSTOMIZE": content = buildCustomizePage(); break;
            case "CHARACTER": content = buildCharacterPage(); break;
            case "CAR_CUSTOMIZE": content = buildCarCustomizationPage(); break;
            case "CROWD": content = buildCrowdPage(); break;
            default: content = buildHomePage();
        }
        contentFrame.addView(content, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(root);
        if (fadeIn)
            root.animate().alpha(1.0f).setDuration(360L).start();
        if ("DEALERS".equals(pageName))
            startDealerTicker();
    }

    /** Fade through black before changing festival scenes. */
    private void transitionToPage(String pageName) {
        View content = findViewById(android.R.id.content);
        if (!(content instanceof FrameLayout)) {
            render(pageName, true);
            return;
        }
        FrameLayout host = (FrameLayout) content;
        View blackout = new View(this);
        blackout.setBackgroundColor(Color.BLACK);
        blackout.setAlpha(0.0f);
        host.addView(blackout, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        blackout.animate().alpha(1.0f).setDuration(240L)
            .withEndAction(() -> render(pageName, true)).start();
    }

    private View buildHeader() {
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.HORIZONTAL);

        TextView emblem = text("SD", 16, Color.WHITE, true);
        emblem.setGravity(Gravity.CENTER);
        emblem.setBackground(shape(COLOR_ACCENT, 0xffffa080, dp(1), dp(9)));
        header.addView(emblem, new LinearLayout.LayoutParams(dp(42), dp(38)));

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setPadding(dp(10), 0, dp(12), 0);
        brand.addView(text("SPEED DREAMS", 12, COLOR_TEXT, true));
        TextView subtitle = text("FESTIVAL EDITION  /  ANDROID", 7, COLOR_MUTED, true);
        subtitle.setLetterSpacing(0.13f);
        brand.addView(subtitle);
        header.addView(brand);

        HorizontalScrollView navigation = new HorizontalScrollView(this);
        navigation.setHorizontalScrollBarEnabled(false);
        navigation.setFillViewport(false);
        LinearLayout tabs = new LinearLayout(this);
        tabs.setGravity(Gravity.CENTER_VERTICAL);
        tabs.setOrientation(LinearLayout.HORIZONTAL);
        String[] names = {"HOME", "ARCADE", "ACTIVITIES", "SANDBOX", "CROWD", "GARAGE", "DEALERS", "MAP", "CINEMATICS", "SETTINGS"};
        for (String tab : names) {
            boolean selected = tab.equals(currentPage) ||
                ("SETTINGS".equals(tab) && ("CUSTOMIZE".equals(currentPage) ||
                 "CHARACTER".equals(currentPage) || "CAR_CUSTOMIZE".equals(currentPage)));
            Button button = navButton(tab, selected);
            button.setOnClickListener(view -> render(tab));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                dp(82), dp(36));
            params.leftMargin = dp(4);
            tabs.addView(button, params);
        }
        navigation.addView(tabs, new HorizontalScrollView.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT));
        header.addView(navigation, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.MATCH_PARENT, 1.0f));
        return header;
    }

    private View buildHomePage() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams mainParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f);
        layout.addView(main, mainParams);

        FrameLayout hero = new FrameLayout(this);
        hero.setBackground(shape(0xff122638, COLOR_PANEL_EDGE, dp(1), dp(18)));
        hero.setClipToOutline(true);
        hero.addView(new FestivalArtworkView(), new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT));
        View scrim = new View(this);
        scrim.setBackground(new android.graphics.drawable.GradientDrawable(
            android.graphics.drawable.GradientDrawable.Orientation.LEFT_RIGHT,
            new int[] {0xf007111c, 0xc807111c, 0x1807111c, 0x0007111c}));
        hero.addView(scrim, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT));

        LinearLayout copy = new LinearLayout(this);
        copy.setGravity(Gravity.CENTER_VERTICAL);
        copy.setOrientation(LinearLayout.VERTICAL);
        copy.setPadding(dp(26), dp(20), dp(12), dp(20));
        FrameLayout.LayoutParams copyParams = new FrameLayout.LayoutParams(
            (int)(getResources().getDisplayMetrics().widthPixels * 0.53f),
            FrameLayout.LayoutParams.MATCH_PARENT,
            Gravity.LEFT | Gravity.CENTER_VERTICAL);
        hero.addView(copy, copyParams);

        TextView tag = text("THE ROAD IS YOURS  /  SEASON 01", 9, COLOR_AQUA, true);
        tag.setLetterSpacing(0.14f);
        copy.addView(tag);
        TextView title = text("CHASE THE\nHORIZON.", 35, COLOR_TEXT, true);
        title.setLetterSpacing(-0.035f);
        title.setLineSpacing(dp(1), 0.92f);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleParams.topMargin = dp(10);
        copy.addView(title, titleParams);
        TextView caption = text(
            "Find your line. Pick your machine. Make every road a story.",
            11, 0xffd5e0e9, false);
        caption.setMaxLines(2);
        LinearLayout.LayoutParams captionParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        captionParams.topMargin = dp(9);
        captionParams.bottomMargin = dp(17);
        copy.addView(caption, captionParams);
        Button enter = primaryButton("ENTER FESTIVAL");
        enter.setOnClickListener(view -> render("ARCADE"));
        copy.addView(enter, new LinearLayout.LayoutParams(dp(190), dp(43)));
        Button intro = smallActionButton("WATCH FESTIVAL INTRO");
        intro.setOnClickListener(view -> launchCutscene());
        LinearLayout.LayoutParams introParams = new LinearLayout.LayoutParams(dp(190), dp(36));
        introParams.topMargin = dp(7);
        copy.addView(intro, introParams);

        LinearLayout side = new LinearLayout(this);
        side.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams sideParams = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.MATCH_PARENT, 0.78f);
        sideParams.leftMargin = dp(12);
        main.addView(hero, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.MATCH_PARENT, 1.8f));
        main.addView(side, sideParams);
        side.addView(modeCard("01  /  ARCADE", "32 CIRCUIT ROTATION",
            "Lap sessions across installed race tracks.", "OPEN ARCADE",
            () -> render("ARCADE")), new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f));
        LinearLayout.LayoutParams sandboxParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f);
        sandboxParams.topMargin = dp(10);
        side.addView(modeCard("02  /  EVENTS", "FESTIVAL ACTIVITIES",
            "Time attack, hill climb, precision and practice briefings.", "VIEW ACTIVITIES",
            () -> render("ACTIVITIES")), sandboxParams);
        LinearLayout.LayoutParams terrainParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f);
        terrainParams.topMargin = dp(8);
        side.addView(modeCard("03  /  TERRAIN", "COAST + HIGHLANDS",
            "A textured relief island with a 4.5 km elevation circuit.", "VIEW TERRAIN",
            () -> render("SANDBOX")), terrainParams);

        LinearLayout footer = new LinearLayout(this);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(70));
        footerParams.topMargin = dp(10);
        layout.addView(footer, footerParams);

        int carCount = listInstalledCars().size();
        int trackCount = listInstalledTracks().size();
        footer.addView(statCard("GARAGE", carCount + " INSTALLED CARS",
            "521-CAR ROSTER: NOT COMPLETE", () -> render("GARAGE")),
            new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1));
        LinearLayout.LayoutParams dealerParams = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.MATCH_PARENT, 1);
        dealerParams.leftMargin = dp(9);
        footer.addView(statCard("ARCADE TRACKS", Math.min(ARCADE_TRACK_LIMIT, trackCount) +
            " / 32 AVAILABLE", "BASED ON INSTALLED CONTENT", () -> render("ARCADE")),
            dealerParams);
        LinearLayout.LayoutParams mapParams = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.MATCH_PARENT, 1);
        mapParams.leftMargin = dp(9);
        footer.addView(statCard("DEALERS", "HOURLY ROTATING STOCK",
            "1–50 CARS PER LOCATION", () -> render("DEALERS")), mapParams);
        return layout;
    }

    private View modeCard(String eyebrow, String heading, String body,
                          String actionLabel, Runnable action) {
        LinearLayout card = cardColumn();
        TextView top = text(eyebrow, 8, COLOR_AQUA, true);
        top.setLetterSpacing(0.12f);
        card.addView(top);
        TextView title = text(heading, 17, COLOR_TEXT, true);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        titleParams.topMargin = dp(6);
        card.addView(title, titleParams);
        TextView description = text(body, 9, COLOR_MUTED, false);
        description.setMaxLines(2);
        LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bodyParams.topMargin = dp(4);
        bodyParams.bottomMargin = dp(8);
        card.addView(description, bodyParams);
        Button button = smallActionButton(actionLabel);
        button.setOnClickListener(view -> action.run());
        card.addView(button, new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(34)));
        return card;
    }

    private View statCard(String title, String value, String hint, Runnable action) {
        LinearLayout card = cardColumn();
        card.setPadding(dp(13), dp(8), dp(10), dp(7));
        TextView heading = text(title, 8, COLOR_MUTED, true);
        heading.setLetterSpacing(0.11f);
        card.addView(heading);
        TextView main = text(value, 14, COLOR_TEXT, true);
        LinearLayout.LayoutParams mainParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        mainParams.topMargin = dp(3);
        card.addView(main, mainParams);
        TextView caption = text(hint, 7, COLOR_AQUA, true);
        caption.setLetterSpacing(0.04f);
        card.addView(caption);
        card.setFocusable(true);
        card.setOnClickListener(view -> action.run());
        return card;
    }

    private View buildArcadePage() {
        LinearLayout page = pageColumn();
        LinearLayout heading = new LinearLayout(this);
        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.setOrientation(LinearLayout.HORIZONTAL);
        heading.addView(text("ARCADE", 27, COLOR_TEXT, true));
        TextView note = text("  /  CIRCUIT SESSIONS", 10, COLOR_AQUA, true);
        heading.addView(note);
        page.addView(heading);

        List<String> tracks = listInstalledTracks();
        int selectable = Math.min(ARCADE_TRACK_LIMIT, tracks.size());
        TextView summary = text(
            selectable + " verified track packages are available (32 shown at once). " +
            "The Festival Island circuit includes real height changes and a generated 3D landscape.",
            10, COLOR_MUTED, false);
        LinearLayout.LayoutParams summaryParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        summaryParams.topMargin = dp(5);
        summaryParams.bottomMargin = dp(9);
        page.addView(summary, summaryParams);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(false);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f);
        page.addView(scroll, scrollParams);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);

        if (tracks.isEmpty()) {
            list.addView(infoCard("NO VALID TRACK PACKAGES",
                "A track is listed only when its XML descriptor and 3D model are both installed."));
            return page;
        }
        for (int start = 0; start < selectable; start += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int column = 0; column < 2 && start + column < selectable; column++) {
                String track = tracks.get(start + column);
                boolean island = "road/festival-island".equals(track);
                LinearLayout tile = selectionTile(String.format("%02d", start + column + 1),
                    track, island ? "3D RELIEF  /  ELEVATION ROUTE" : "3D TRACK  /  INSTALLED",
                    () -> selectTrack(track));
                LinearLayout.LayoutParams tileParams = new LinearLayout.LayoutParams(
                    0, dp(68), 1.0f);
                if (column == 1) tileParams.leftMargin = dp(8);
                row.addView(tile, tileParams);
            }
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(68));
            rowParams.bottomMargin = dp(7);
            list.addView(row, rowParams);
        }
        TextView selection = text("LAST SELECTED: " +
            preferences.getString(PREF_SELECTED_TRACK, "NONE"), 9, COLOR_AQUA, true);
        LinearLayout.LayoutParams selectionParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        selectionParams.topMargin = dp(7);
        page.addView(selection, selectionParams);
        Button launch = primaryButton("OPEN SIMULATOR SETUP");
        launch.setOnClickListener(view -> launchSimulator(
            "The selected circuit is a shortcut only. Confirm the active car and track in Speed Dreams."));
        LinearLayout.LayoutParams launchParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(42));
        launchParams.topMargin = dp(8);
        page.addView(launch, launchParams);
        return page;
    }

    private void selectTrack(String track) {
        preferences.edit().putString(PREF_SELECTED_TRACK, track).apply();
        Toast.makeText(this, "Circuit shortcut saved: " + track,
            Toast.LENGTH_SHORT).show();
        render("ARCADE");
    }



    private View buildCinematicsPage() {
        LinearLayout page = pageColumn();
        page.addView(text("CINEMATICS", 27, COLOR_TEXT, true));
        page.addView(text("FESTIVAL INTRO  /  ORIGINAL ANIMATED SEQUENCE", 9, COLOR_AQUA, true));
        FrameLayout preview = new FrameLayout(this);
        preview.setBackground(shape(0xff102c37, COLOR_PANEL_EDGE, dp(1), dp(15)));
        preview.setClipToOutline(true);
        preview.addView(new FestivalArtworkView(), new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f);
        previewParams.topMargin = dp(9);
        page.addView(preview, previewParams);
        TextView description = text(
            "A short animated festival opener with moving camera framing, a coastal road, " +
            "a car reveal, title cards and fade transitions. It is an original 2D cinematic " +
            "sequence; in-race 3D story cutscenes are not connected to the simulator yet.",
            9, COLOR_MUTED, false);
        LinearLayout.LayoutParams descriptionParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        descriptionParams.topMargin = dp(8);
        page.addView(description, descriptionParams);
        Button play = primaryButton("PLAY FESTIVAL INTRO");
        play.setOnClickListener(view -> launchCutscene());
        LinearLayout.LayoutParams playParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        playParams.topMargin = dp(8);
        page.addView(play, playParams);

        Button characterReveal = primaryButton("PLAY CHARACTER EXIT SCENE");
        characterReveal.setOnClickListener(view -> launchCharacterReveal());
        LinearLayout.LayoutParams revealParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        revealParams.topMargin = dp(6);
        page.addView(characterReveal, revealParams);
        return page;
    }

    private void launchCutscene() {
        startActivity(new Intent(this, FestivalCutsceneActivity.class));
    }

    private void launchCharacterReveal() {
        startActivity(new Intent(this, FestivalCharacterRevealActivity.class));
    }

    private View buildActivitiesPage() {
        LinearLayout page = pageColumn();
        page.addView(text("FESTIVAL ACTIVITIES", 27, COLOR_TEXT, true));
        page.addView(text("EVENT BOARD  /  CHOOSE A BRIEFING", 9, COLOR_AQUA, true));
        TextView note = text(
            "Choose an event brief and venue. The current engine opens its native race setup; " +
            "custom event scoring and free-roam triggers are not injected yet.",
            9, COLOR_MUTED, false);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        noteParams.topMargin = dp(5);
        page.addView(note, noteParams);

        final String[][] activities = {
            {"TIME ATTACK", "Chase a clean-lap target and improve your personal best.",
                "road/festival-island", "LAP TIME"},
            {"HIGHLAND CLIMB", "Follow the island's rising road profile through the hills.",
                "road/festival-island", "ELEVATION"},
            {"COASTLINE RUN", "Build consistency through a flowing circuit session.",
                "road/festival-island", "CONSISTENCY"},
            {"PRECISION DRIVE", "Focus on smooth steering and clean corner exits.",
                "road/festival-island", "CLEAN LINE"},
            {"OPEN PRACTICE", "Choose an installed circuit for a standard practice session.",
                "", "FREE PRACTICE"},
            {"DRIFT PRACTICE", "Work on smooth slides and controlled corner exits.",
                "road/festival-island", "CAR CONTROL"},
            {"ENDURANCE RUN", "Settle into a longer session and keep your pace consistent.",
                "road/festival-island", "LONG RUN"},
            {"WET-WEATHER", "Practice smooth inputs on a lower-grip circuit session.",
                "road/festival-island", "LOW GRIP"},
            {"NIGHT SESSION", "Take a late-session run under the island evening sky.",
                "road/festival-island", "AFTER DARK"},
            {"SPRINT CIRCUIT", "Push for a quick run through a compact lap session.",
                "road/festival-island", "SPRINT"},
            {"RIVAL GHOST", "Set a reference lap and compare your next attempt.",
                "road/festival-island", "PERSONAL BEST"},
            {"PHOTO TOUR", "Drive a clean showcase lap and capture your favourite angles.",
                "road/festival-island", "SHOWCASE"},
            {"CONVOY CRUISE", "Keep a steady pace on a relaxed multi-lap circuit session.",
                "road/festival-island", "STEADY PACE"},
            {"PIT LANE PRACTICE", "Work on controlled entries and exits during a practice briefing.",
                "road/festival-island", "PIT ENTRY"},
            {"CLEAN LAP SERIES", "Focus on consistency across repeated clean-lap attempts.",
                "road/festival-island", "CLEAN LAP"},
            {"DUSK SHOWCASE", "Run the island circuit during the festival sunset presentation.",
                "road/festival-island", "SUNSET RUN"}
        };
        ScrollView scroll = new ScrollView(this);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f);
        scrollParams.topMargin = dp(8);
        page.addView(scroll, scrollParams);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);

        String selectedActivity = preferences.getString(PREF_SELECTED_ACTIVITY, "");
        List<String> installedTracks = listInstalledTracks();
        for (int i = 0; i < activities.length; i++) {
            final int activityIndex = i;
            String[] activity = activities[i];
            LinearLayout card = cardColumn();
            card.setPadding(dp(14), dp(9), dp(14), dp(9));
            card.addView(text(String.format("%02d  /  %s", i + 1, activity[3]),
                8, COLOR_AQUA, true));
            TextView title = text(activity[0], 16, COLOR_TEXT, true);
            LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            titleParams.topMargin = dp(3);
            card.addView(title, titleParams);
            TextView description = text(activity[1], 9, COLOR_MUTED, false);
            LinearLayout.LayoutParams descriptionParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            descriptionParams.topMargin = dp(3);
            card.addView(description, descriptionParams);
            Button start = smallActionButton(
                activity[0].equals(selectedActivity) ? "SELECTED  /  OPEN SIMULATOR" : "SELECT ACTIVITY");
            start.setEnabled(!installedTracks.isEmpty());
            start.setOnClickListener(view -> startFestivalActivity(activityIndex, activities));
            LinearLayout.LayoutParams startParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(34));
            startParams.topMargin = dp(7);
            card.addView(start, startParams);
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cardParams.bottomMargin = dp(7);
            list.addView(card, cardParams);
        }

        LinearLayout briefing = cardColumn();
        briefing.addView(text("FESTIVAL RADIO  /  MARSHAL", 8, COLOR_AQUA, true));
        briefing.addView(text("\"" + FestivalDialogue.marshalLines()[0] + "\"",
            12, COLOR_TEXT, true));
        TextView dialogueStatus = text(
            "Dialogue is text-only for now. No synthetic AI voice or unlicensed recordings are used.",
            8, COLOR_MUTED, false);
        LinearLayout.LayoutParams dialogueParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialogueParams.topMargin = dp(4);
        briefing.addView(dialogueStatus, dialogueParams);
        LinearLayout.LayoutParams briefingParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        briefingParams.topMargin = dp(6);
        page.addView(briefing, briefingParams);
        return page;
    }

    private void startFestivalActivity(int index, String[][] activities) {
        List<String> tracks = listInstalledTracks();
        if (tracks.isEmpty()) {
            Toast.makeText(this, "Install at least one valid track first.", Toast.LENGTH_LONG).show();
            return;
        }
        String preferredTrack = activities[index][2];
        String venue = tracks.contains(preferredTrack) ? preferredTrack : tracks.get(0);
        preferences.edit()
            .putString(PREF_SELECTED_ACTIVITY, activities[index][0])
            .putString(PREF_SELECTED_TRACK, venue)
            .apply();
        launchSimulator(
            activities[index][0] + " briefing saved for " + venue +
            ". The native race setup opens next; custom event scoring is not wired yet.");
    }

    private View buildSandboxPage() {
        LinearLayout page = pageColumn();
        page.addView(text("SANDBOX", 27, COLOR_TEXT, true));
        TextView subtitle = text("THE ISLAND  /  COASTAL RELIEF + HIGHLANDS", 9, COLOR_AQUA, true);
        subtitle.setLetterSpacing(0.10f);
        page.addView(subtitle);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f);
        bodyParams.topMargin = dp(10);
        page.addView(body, bodyParams);

        FrameLayout mapFrame = new FrameLayout(this);
        mapFrame.setBackground(shape(0xff102c37, COLOR_PANEL_EDGE, dp(1), dp(15)));
        mapFrame.setClipToOutline(true);
        mapFrame.addView(new IslandMapView(), new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        body.addView(mapFrame, new LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.MATCH_PARENT, 1.55f));

        LinearLayout details = cardColumn();
        LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.MATCH_PARENT, 0.82f);
        detailsParams.leftMargin = dp(10);
        body.addView(details, detailsParams);
        details.addView(text("WORLD STATUS", 8, COLOR_AQUA, true));
        details.addView(text("3D RELIEF INSTALLED", 17, COLOR_TEXT, true));
        TextView status = text(
            "Festival Island now contains a textured heightfield, coastal shelves, mountain ridges, " +
            "forest and rock scatter, plus a 4.5 km road with a matching non-flat physics profile. " +
            "Free-roam streaming and traffic are not part of this build yet.",
            10, COLOR_MUTED, false);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        statusParams.topMargin = dp(7);
        details.addView(status, statusParams);
        details.addView(text("LANDSCAPE FEATURES", 8, COLOR_AQUA, true));
        String[] features = {
            "MOUNTAIN RIDGES", "COASTAL SHORELINE", "FOREST STANDS",
            "ROCK FIELDS", "ELEVATED ASPHALT LOOP"
        };
        for (String feature : features) {
            TextView item = text("•  " + feature, 9, COLOR_TEXT, true);
            LinearLayout.LayoutParams itemParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            itemParams.topMargin = dp(5);
            details.addView(item, itemParams);
        }
        Button drive = primaryButton("DRIVE THE ISLAND CIRCUIT");
        drive.setOnClickListener(view -> {
            preferences.edit().putString(PREF_SELECTED_TRACK, "road/festival-island").apply();
            launchSimulator("Festival Island shortcut saved. Confirm it in the simulator track selector.");
        });
        LinearLayout.LayoutParams driveParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        driveParams.topMargin = dp(12);
        details.addView(drive, driveParams);
        TextView unavailable = text("FREE-ROAM WORLD STREAMING: NOT YET AVAILABLE",
            8, COLOR_ACCENT, true);
        unavailable.setLetterSpacing(0.04f);
        LinearLayout.LayoutParams unavailableParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        unavailableParams.topMargin = dp(10);
        details.addView(unavailable, unavailableParams);
        TextView crowdStatus = text(
            "PEDESTRIANS ARE NOT SPAWNED IN THIS ENGINE YET. Non-graphic dialogue lines are prepared, " +
            "but live crowd AI and collision reactions need an on-foot world simulation.",
            8, COLOR_MUTED, false);
        LinearLayout.LayoutParams crowdParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        crowdParams.topMargin = dp(7);
        details.addView(crowdStatus, crowdParams);
        return page;
    }

    private View buildGaragePage() {
        LinearLayout page = pageColumn();
        List<String> cars = listInstalledCars();
        page.addView(text("GARAGE", 27, COLOR_TEXT, true));
        TextView status = text(cars.size() + " VERIFIED INSTALLED VEHICLE MODELS  /  521 TARGET ROSTER",
            9, COLOR_AQUA, true);
        status.setLetterSpacing(0.06f);
        page.addView(status);
        TextView detail = text(
            "The list is read from cars/models and filtered to real model XML packages. " +
            "A remembered shortcut does not replace the simulator's active driver assignment.",
            9, COLOR_MUTED, false);
        LinearLayout.LayoutParams detailParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        detailParams.topMargin = dp(5);
        page.addView(detail, detailParams);

        ScrollView scroll = new ScrollView(this);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f);
        scrollParams.topMargin = dp(8);
        page.addView(scroll, scrollParams);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(list);
        if (cars.isEmpty()) {
            list.addView(infoCard("GARAGE EMPTY", "No valid cars/models/<model>/<model>.xml packages were found."));
        } else {
            String selected = preferences.getString(PREF_SELECTED_CAR, "");
            for (int start = 0; start < cars.size(); start += 2) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                for (int col = 0; col < 2 && start + col < cars.size(); col++) {
                    String car = cars.get(start + col);
                    LinearLayout tile = vehicleCard(
                        String.format("%03d", start + col + 1), car,
                        car.equals(selected) ? "REMEMBERED SHORTCUT" : "INSTALLED MODEL",
                        () -> selectCar(car));
                    LinearLayout.LayoutParams tileParams = new LinearLayout.LayoutParams(
                        0, dp(66), 1.0f);
                    if (col == 1) tileParams.leftMargin = dp(8);
                    row.addView(tile, tileParams);
                }
                LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(66));
                rowParams.bottomMargin = dp(7);
                list.addView(row, rowParams);
            }
        }
        selectionStatus = text("CURRENT SHORTCUT: " +
            preferences.getString(PREF_SELECTED_CAR, "NONE"), 9, COLOR_AQUA, true);
        LinearLayout.LayoutParams selectedParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        selectedParams.topMargin = dp(6);
        page.addView(selectionStatus, selectedParams);
        Button open = primaryButton("OPEN SIMULATOR GARAGE");
        open.setOnClickListener(view -> launchSimulator(
            "Open the simulator garage to confirm the active driver vehicle."));
        LinearLayout.LayoutParams openParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(42));
        openParams.topMargin = dp(8);
        page.addView(open, openParams);
        Button customize = primaryButton("CUSTOMIZE SELECTED VEHICLE");
        customize.setOnClickListener(view -> openCarCustomization());
        LinearLayout.LayoutParams customizeParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        customizeParams.topMargin = dp(6);
        page.addView(customize, customizeParams);
        return page;
    }

    private void selectCar(String car) {
        preferences.edit().putString(PREF_SELECTED_CAR, car).apply();
        Toast.makeText(this, "Garage shortcut saved: " + car,
            Toast.LENGTH_SHORT).show();
        render("GARAGE");
    }

    private View buildDealersPage() {
        LinearLayout page = pageColumn();
        page.addView(text("CAR DEALERS", 27, COLOR_TEXT, true));
        TextView summary = text(
            "Each location rolls a different stock list of 1–50 unique installed cars. " +
            "Stock is saved locally and rotates once per hour.",
            9, COLOR_MUTED, false);
        LinearLayout.LayoutParams summaryParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        summaryParams.topMargin = dp(4);
        page.addView(summary, summaryParams);

        dealerCountdown = text("", 9, COLOR_AQUA, true);
        LinearLayout.LayoutParams countdownParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        countdownParams.topMargin = dp(4);
        page.addView(dealerCountdown, countdownParams);

        ScrollView scroll = new ScrollView(this);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f);
        scrollParams.topMargin = dp(8);
        page.addView(scroll, scrollParams);
        LinearLayout dealers = new LinearLayout(this);
        dealers.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(dealers);

        List<String> allCars = listInstalledCars();
        for (int i = 0; i < DEALER_IDS.length; i++) {
            String id = DEALER_IDS[i];
            List<String> stock = getDealerStock(id, allCars);
            LinearLayout dealer = cardColumn();
            TextView name = text(DEALER_NAMES[i], 13, COLOR_TEXT, true);
            name.setLetterSpacing(0.06f);
            dealer.addView(name);
            TextView count = text(stock.size() + " CARS IN STOCK  /  RANDOMIZED",
                8, COLOR_AQUA, true);
            LinearLayout.LayoutParams countParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            countParams.topMargin = dp(4);
            dealer.addView(count, countParams);
            if (stock.isEmpty()) {
                dealer.addView(text("NO INSTALLED VEHICLES AVAILABLE", 9, COLOR_MUTED, false));
            } else {
                int maxVisible = Math.min(8, stock.size());
                for (int item = 0; item < maxVisible; item++) {
                    TextView model = text("•  " + stock.get(item), 9, COLOR_TEXT, false);
                    LinearLayout.LayoutParams modelParams = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    modelParams.topMargin = dp(3);
                    dealer.addView(model, modelParams);
                }
                if (stock.size() > maxVisible) {
                    dealer.addView(text("+ " + (stock.size() - maxVisible) +
                        " MORE IN THIS ROTATION", 8, COLOR_MUTED, true));
                }
            }
            LinearLayout.LayoutParams dealerParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            dealerParams.bottomMargin = dp(8);
            dealers.addView(dealer, dealerParams);
        }
        if (allCars.isEmpty())
            dealers.addView(infoCard("NO STOCK", "Install vehicle content to populate dealer inventories."));
        return page;
    }

    private List<String> getDealerStock(String dealerId, List<String> installedCars) {
        ArrayList<String> available = new ArrayList<>(installedCars);
        if (available.isEmpty())
            return available;

        String stockKey = "dealer_" + dealerId + "_stock";
        String expiryKey = "dealer_" + dealerId + "_expires";
        long now = System.currentTimeMillis();
        long expires = preferences.getLong(expiryKey, 0L);
        String saved = preferences.getString(stockKey, "");
        if (expires <= now || saved.isEmpty()) {
            Collections.shuffle(available, new Random());
            int upperBound = Math.min(50, available.size());
            int count = 1 + new Random().nextInt(upperBound);
            ArrayList<String> rolled = new ArrayList<>(available.subList(0, count));
            StringBuilder encoded = new StringBuilder();
            for (String car : rolled) {
                if (encoded.length() > 0) encoded.append('\n');
                encoded.append(car);
            }
            saved = encoded.toString();
            expires = now + DEALER_REFRESH_MS;
            preferences.edit()
                .putString(stockKey, saved)
                .putLong(expiryKey, expires)
                .apply();
        }

        ArrayList<String> result = new ArrayList<>();
        for (String name : saved.split("\\n")) {
            if (!name.isEmpty() && installedCars.contains(name))
                result.add(name);
        }
        return result;
    }

    private void startDealerTicker() {
        stopDealerTicker();
        dealerTicker = new Runnable() {
            @Override public void run() {
                if (!"DEALERS".equals(currentPage) || isFinishing() || isDestroyed())
                    return;
                updateDealerCountdown();
                handler.postDelayed(this, 1000L);
            }
        };
        handler.post(dealerTicker);
    }

    private void stopDealerTicker() {
        if (dealerTicker != null) {
            handler.removeCallbacks(dealerTicker);
            dealerTicker = null;
        }
    }

    private void updateDealerCountdown() {
        if (dealerCountdown == null)
            return;
        long earliest = Long.MAX_VALUE;
        for (String id : DEALER_IDS)
            earliest = Math.min(earliest,
                preferences.getLong("dealer_" + id + "_expires", 0L));
        long remaining = Math.max(0L, earliest - System.currentTimeMillis());
        long seconds = remaining / 1000L;
        long hours = seconds / 3600L;
        long minutes = (seconds % 3600L) / 60L;
        long secs = seconds % 60L;
        dealerCountdown.setText(String.format(
            java.util.Locale.US, "NEXT STOCK REFRESH  /  %02d:%02d:%02d",
            hours, minutes, secs));
    }


    private View buildSettingsPage() {
        LinearLayout page = pageColumn();
        page.addView(text("SETTINGS", 27, COLOR_TEXT, true));
        page.addView(text("PROFILE  /  CUSTOMIZATION  /  PREFERENCES", 9, COLOR_AQUA, true));
        TextView profile = text(
            "PLAYER CHARACTER: " + preferences.getString(PREF_CHARACTER_GENDER, "male").toUpperCase() +
            "  /  BLACK SHIRT  /  BLACK PANTS",
            10, COLOR_TEXT, true);
        LinearLayout.LayoutParams profileParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        profileParams.topMargin = dp(8);
        page.addView(profile, profileParams);
        Button customize = primaryButton("OPEN CUSTOMIZE");
        customize.setOnClickListener(view -> render("CUSTOMIZE"));
        LinearLayout.LayoutParams customizeParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(44));
        customizeParams.topMargin = dp(10);
        page.addView(customize, customizeParams);
        page.addView(infoCard("DISPLAY & CONTROLS",
            "Graphics, audio, steering and gamepad settings remain in the simulator's native settings."));
        return page;
    }

    private View buildCustomizePage() {
        LinearLayout page = pageColumn();
        page.addView(text("CUSTOMIZE", 27, COLOR_TEXT, true));
        page.addView(text("MAKE THE FESTIVAL DRIVER YOURS", 9, COLOR_AQUA, true));

        LinearLayout character = cardColumn();
        character.addView(text("CHARACTER", 16, COLOR_TEXT, true));
        character.addView(text(
            "Choose the male or female character preview. Both wear a black shirt and black pants.",
            9, COLOR_MUTED, false));
        Button openCharacter = primaryButton("CUSTOMIZE CHARACTER");
        openCharacter.setOnClickListener(view -> render("CHARACTER"));
        LinearLayout.LayoutParams characterButtonParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        characterButtonParams.topMargin = dp(8);
        character.addView(openCharacter, characterButtonParams);
        LinearLayout.LayoutParams characterParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        characterParams.topMargin = dp(10);
        page.addView(character, characterParams);

        LinearLayout vehicle = cardColumn();
        vehicle.addView(text("VEHICLE APPEARANCE", 16, COLOR_TEXT, true));
        vehicle.addView(text("Save appearance presets for an installed garage vehicle.",
            9, COLOR_MUTED, false));
        Button openVehicle = primaryButton("CUSTOMIZE VEHICLE");
        openVehicle.setOnClickListener(view -> openCarCustomization());
        LinearLayout.LayoutParams vehicleButtonParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        vehicleButtonParams.topMargin = dp(8);
        vehicle.addView(openVehicle, vehicleButtonParams);
        LinearLayout.LayoutParams vehicleParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        vehicleParams.topMargin = dp(8);
        page.addView(vehicle, vehicleParams);
        return page;
    }

    private View buildCharacterPage() {
        LinearLayout page = pageColumn();
        page.addView(text("CHARACTER", 27, COLOR_TEXT, true));
        page.addView(text("PLAYER CUSTOMIZATION  /  DEFAULT: MALE", 9, COLOR_AQUA, true));
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f);
        bodyParams.topMargin = dp(8);
        page.addView(body, bodyParams);

        FrameLayout previewFrame = new FrameLayout(this);
        previewFrame.setBackground(shape(0xff0b1b27, COLOR_PANEL_EDGE, dp(1), dp(15)));
        characterPreviewView = new CharacterPreviewView(this);
        characterPreviewView.setCharacter(preferences.getString(PREF_CHARACTER_GENDER, "male"));
        characterPreviewView.setAnimation(0);
        previewFrame.addView(characterPreviewView, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        body.addView(previewFrame, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.MATCH_PARENT, 1.0f));

        LinearLayout controls = cardColumn();
        LinearLayout.LayoutParams controlsParams = new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.MATCH_PARENT, 1.0f);
        controlsParams.leftMargin = dp(10);
        body.addView(controls, controlsParams);
        String selectedGender = preferences.getString(PREF_CHARACTER_GENDER, "male");
        controls.addView(text("MODEL", 8, COLOR_AQUA, true));

        LinearLayout genderRow = new LinearLayout(this);
        genderRow.setOrientation(LinearLayout.HORIZONTAL);
        Button male = smallActionButton("MALE");
        Button female = smallActionButton("FEMALE");
        boolean maleSelected = "male".equals(selectedGender);
        male.setTextColor(maleSelected ? Color.WHITE : COLOR_MUTED);
        female.setTextColor(maleSelected ? COLOR_MUTED : Color.WHITE);
        male.setBackground(shape(maleSelected ? 0xff355568 : 0xff172a38,
            COLOR_AQUA, dp(1), dp(7)));
        female.setBackground(shape(maleSelected ? 0xff172a38 : 0xff355568,
            COLOR_AQUA, dp(1), dp(7)));
        male.setOnClickListener(view -> saveCharacterGender("male"));
        female.setOnClickListener(view -> saveCharacterGender("female"));
        genderRow.addView(male, new LinearLayout.LayoutParams(0, dp(38), 1.0f));
        LinearLayout.LayoutParams femaleParams = new LinearLayout.LayoutParams(0, dp(38), 1.0f);
        femaleParams.leftMargin = dp(6);
        genderRow.addView(female, femaleParams);
        LinearLayout.LayoutParams genderParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        genderParams.topMargin = dp(5);
        controls.addView(genderRow, genderParams);

        TextView outfit = text("OUTFIT  /  BLACK SHIRT + BLACK PANTS", 9, COLOR_TEXT, true);
        LinearLayout.LayoutParams outfitParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        outfitParams.topMargin = dp(13);
        controls.addView(outfit, outfitParams);
        controls.addView(text("ANIMATION PREVIEW", 8, COLOR_AQUA, true));
        addAnimationButton(controls, "IDLE", 0);
        addAnimationButton(controls, "WALK", 1);
        addAnimationButton(controls, "RUN", 3);
        addAnimationButton(controls, "EXIT VEHICLE", 2);
        addAnimationButton(controls, "LOOK AROUND", 4);
        addAnimationButton(controls, "CELEBRATE", 5);

        TextView limitation = text(
            "This is a live 3D menu avatar preview. The on-foot world character, actual vehicle-exit control " +
            "and gameplay animation system are not connected to the racing engine yet.",
            8, COLOR_MUTED, false);
        LinearLayout.LayoutParams limitationParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        limitationParams.topMargin = dp(9);
        controls.addView(limitation, limitationParams);
        return page;
    }

    private void saveCharacterGender(String gender) {
        preferences.edit().putString(PREF_CHARACTER_GENDER, gender).apply();
        render("CHARACTER");
    }

    private void addAnimationButton(LinearLayout parent, String label, int animation) {
        Button button = smallActionButton("PREVIEW  /  " + label);
        button.setOnClickListener(view -> {
            if (characterPreviewView != null)
                characterPreviewView.setAnimation(animation);
        });
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(34));
        params.topMargin = dp(5);
        parent.addView(button, params);
    }

    private void openCarCustomization() {
        List<String> cars = listInstalledCars();
        if (cars.isEmpty()) {
            Toast.makeText(this, "No installed cars are available to customize.", Toast.LENGTH_LONG).show();
            return;
        }
        String selected = preferences.getString(PREF_SELECTED_CAR, "");
        if (!cars.contains(selected))
            preferences.edit().putString(PREF_SELECTED_CAR, cars.get(0)).apply();
        transitionToPage("CAR_CUSTOMIZE");
    }

    private View buildCarCustomizationPage() {
        LinearLayout page = pageColumn();
        String selected = preferences.getString(PREF_SELECTED_CAR, "");
        List<String> installed = listInstalledCars();
        page.addView(text("VEHICLE CUSTOMIZATION", 25, COLOR_TEXT, true));
        page.addView(text("GARAGE STUDIO  /  FADE TRANSITION", 9, COLOR_AQUA, true));
        if (installed.isEmpty()) {
            page.addView(infoCard("NO VEHICLE AVAILABLE",
                "Install a valid cars/models package before opening the customizer."));
            return page;
        }
        if (!installed.contains(selected)) selected = installed.get(0);
        final String selectedCar = selected;
        page.addView(text(selectedCar, 12, COLOR_TEXT, true));

        ScrollView scroll = new ScrollView(this);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f);
        scrollParams.topMargin = dp(6);
        page.addView(scroll, scrollParams);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(content);

        FrameLayout preview = new FrameLayout(this);
        preview.setBackground(shape(0xff101e2a, COLOR_PANEL_EDGE, dp(1), dp(13)));
        File imageFile = new File(new File(carsDirectory, selectedCar), selectedCar + "-preview.jpg");
        if (imageFile.isFile() && imageFile.length() > 0) {
            ImageView image = new ImageView(this);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setImageURI(Uri.fromFile(imageFile));
            image.setColorFilter(paintColor(selectedCar), android.graphics.PorterDuff.Mode.MULTIPLY);
            preview.addView(image, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        } else {
            preview.addView(new VehiclePlaceholderView(), new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        }
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(145));
        previewParams.bottomMargin = dp(8);
        content.addView(preview, previewParams);

        addPresetRow(content, selectedCar, "PAINT", "paint",
            new String[] {"FACTORY", "MIDNIGHT BLUE", "CRIMSON", "SILVER", "GRAPHITE",
                "RACING GREEN", "SUNSET ORANGE", "PEARL WHITE", "BLACKOUT"});
        addPresetRow(content, selectedCar, "WHEELS", "wheels",
            new String[] {"STOCK", "SPOKE", "RALLY", "SPORT", "MULTI-SPOKE", "FORGED"});
        addPresetRow(content, selectedCar, "WINDOW TINT", "tint",
            new String[] {"CLEAR", "LIGHT SMOKE", "DARK SMOKE"});
        addPresetRow(content, selectedCar, "SUSPENSION PRESET", "suspension",
            new String[] {"ROAD", "SPORT", "TRACK", "LOW RIDE", "RALLY HEIGHT"});

        TextView disclaimer = text(
            "These selections are saved per car and shown in the garage preview. The native vehicle mesh, " +
            "materials and suspension physics are not modified yet.",
            8, COLOR_MUTED, false);
        LinearLayout.LayoutParams disclaimerParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        disclaimerParams.topMargin = dp(6);
        content.addView(disclaimer, disclaimerParams);

        Button done = primaryButton("DONE  /  RETURN TO GARAGE");
        done.setOnClickListener(view -> transitionToPage("GARAGE"));
        LinearLayout.LayoutParams doneParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(40));
        doneParams.topMargin = dp(7);
        page.addView(done, doneParams);
        return page;
    }

    private int paintColor(String car) {
        String paintName = preferences.getString("vehicle_" + car + "_paint", "FACTORY");
        switch (paintName) {
            case "MIDNIGHT BLUE": return 0xff7296c2;
            case "CRIMSON": return 0xffcc6666;
            case "SILVER": return 0xffd3dbe1;
            case "GRAPHITE": return 0xff737e88;
            case "RACING GREEN": return 0xff5c9975;
            case "SUNSET ORANGE": return 0xffe18b57;
            case "PEARL WHITE": return 0xffe8ecef;
            case "BLACKOUT": return 0xff34383e;
            default: return 0xffffffff;
        }
    }

    private void addPresetRow(LinearLayout parent, String car, String label,
                              String key, String[] options) {
        LinearLayout section = new LinearLayout(this);
        section.setOrientation(LinearLayout.VERTICAL);
        section.addView(text(label, 8, COLOR_AQUA, true));
        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout choices = new LinearLayout(this);
        choices.setOrientation(LinearLayout.HORIZONTAL);
        String prefKey = "vehicle_" + car + "_" + key;
        String selected = preferences.getString(prefKey, options[0]);
        for (String option : options) {
            Button choice = smallActionButton(option);
            boolean active = option.equals(selected);
            choice.setTextColor(active ? Color.WHITE : COLOR_MUTED);
            choice.setBackground(shape(active ? 0xff355568 : 0xff172a38,
                active ? COLOR_AQUA : COLOR_PANEL_EDGE, dp(1), dp(7)));
            choice.setOnClickListener(view -> {
                preferences.edit().putString(prefKey, option).apply();
                render("CAR_CUSTOMIZE");
            });
            LinearLayout.LayoutParams choiceParams = new LinearLayout.LayoutParams(
                dp(116), dp(34));
            choiceParams.rightMargin = dp(6);
            choices.addView(choice, choiceParams);
        }
        scroll.addView(choices, new HorizontalScrollView.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(38));
        scrollParams.topMargin = dp(4);
        section.addView(scroll, scrollParams);
        LinearLayout.LayoutParams sectionParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sectionParams.bottomMargin = dp(7);
        parent.addView(section, sectionParams);
    }


    private View buildCrowdPage() {
        LinearLayout page = pageColumn();
        page.addView(text("FESTIVAL CROWD", 27, COLOR_TEXT, true));
        page.addView(text("PEDESTRIAN AI PREVIEW  /  NON-CONTACT DEMONSTRATION",
            9, COLOR_AQUA, true));

        FrameLayout previewFrame = new FrameLayout(this);
        previewFrame.setBackground(shape(0xff0b1b27, COLOR_PANEL_EDGE, dp(1), dp(15)));
        characterPreviewView = new CharacterPreviewView(this);
        characterPreviewView.setCrowdDemo(true);
        previewFrame.addView(characterPreviewView, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f);
        previewParams.topMargin = dp(8);
        page.addView(previewFrame, previewParams);

        TextView dialogue = text(
            "Festival crowd is moving along the promenade. Choose a safe interaction preview.",
            10, COLOR_TEXT, true);
        LinearLayout.LayoutParams dialogueParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        dialogueParams.topMargin = dp(7);
        page.addView(dialogue, dialogueParams);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams actionsParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(42));
        actionsParams.topMargin = dp(6);
        page.addView(actions, actionsParams);

        Button reset = smallActionButton("RESET");
        Button stepAside = smallActionButton("STEP ASIDE");
        Button annoyed = smallActionButton("ANGRY REACTION");
        Button report = smallActionButton("REPORT TO MARSHAL");
        actions.addView(reset, new LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.MATCH_PARENT, 0.75f));
        LinearLayout.LayoutParams stepParams = new LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.MATCH_PARENT, 1.0f);
        stepParams.leftMargin = dp(5);
        actions.addView(stepAside, stepParams);
        LinearLayout.LayoutParams annoyedParams = new LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.MATCH_PARENT, 1.1f);
        annoyedParams.leftMargin = dp(5);
        actions.addView(annoyed, annoyedParams);
        LinearLayout.LayoutParams reportParams = new LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.MATCH_PARENT, 1.15f);
        reportParams.leftMargin = dp(5);
        actions.addView(report, reportParams);

        reset.setOnClickListener(view -> {
            if (characterPreviewView != null) characterPreviewView.setReaction(0);
            dialogue.setText("The crowd returns to its normal promenade walk.");
        });
        stepAside.setOnClickListener(view -> {
            if (characterPreviewView != null) characterPreviewView.setReaction(1);
            String[] lines = FestivalDialogue.stepAsideLines();
            dialogue.setText(lines[new Random().nextInt(lines.length)]);
        });
        annoyed.setOnClickListener(view -> {
            if (characterPreviewView != null) characterPreviewView.setReaction(2);
            String[] lines = FestivalDialogue.annoyedLines();
            dialogue.setText(lines[new Random().nextInt(lines.length)]);
        });
        report.setOnClickListener(view -> {
            if (characterPreviewView != null) characterPreviewView.setReaction(3);
            String[] lines = FestivalDialogue.reportIncidentLines();
            dialogue.setText(lines[new Random().nextInt(lines.length)]);
        });

        TextView limitation = text(
            "This scene uses third-party rigged characters in a separate 3D preview. " +
            "It is not connected to the race physics or live island traffic. People move away, " +
            "react verbally to a close pass, or notify a marshal. No contact, injury, takedown " +
            "or carjacking behaviour is simulated. Dialogue is text-only until real voice actors " +
            "and redistributable recordings are available.",
            8, COLOR_MUTED, false);
        LinearLayout.LayoutParams limitationParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        limitationParams.topMargin = dp(6);
        page.addView(limitation, limitationParams);
        return page;
    }

    private View buildMapPage() {
        LinearLayout page = pageColumn();
        page.addView(text("WORLD MAP", 27, COLOR_TEXT, true));
        TextView note = text(
            "FESTIVAL ISLAND  /  3D HEIGHTFIELD + ELEVATED 4.5 KM LOOP",
            8, COLOR_AQUA, true);
        note.setLetterSpacing(0.07f);
        page.addView(note);
        FrameLayout frame = new FrameLayout(this);
        frame.setBackground(shape(0xff102c37, COLOR_PANEL_EDGE, dp(1), dp(15)));
        frame.setClipToOutline(true);
        frame.addView(new IslandMapView(), new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout.LayoutParams frameParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f);
        frameParams.topMargin = dp(9);
        page.addView(frame, frameParams);
        TextView disclaimer = text(
            "This shaded relief preview is built from the same island height function as the generated " +
            "track mesh. Use ARCADE to launch the installed circuit; unrestricted free-roam streaming " +
            "and live event triggers are not implemented.",
            9, COLOR_MUTED, false);
        LinearLayout.LayoutParams disclaimerParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        disclaimerParams.topMargin = dp(7);
        page.addView(disclaimer, disclaimerParams);
        return page;
    }

    private LinearLayout selectionTile(String number, String name, String detail,
                                        Runnable action) {
        LinearLayout tile = cardColumn();
        tile.setPadding(dp(12), dp(8), dp(10), dp(7));
        tile.setFocusable(true);
        LinearLayout heading = new LinearLayout(this);
        heading.setOrientation(LinearLayout.HORIZONTAL);
        TextView id = text(number, 8, COLOR_ACCENT, true);
        heading.addView(id);
        TextView title = text("  " + name, 11, COLOR_TEXT, true);
        title.setMaxLines(1);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        heading.addView(title, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f));
        tile.addView(heading);
        TextView label = text(detail, 7, COLOR_AQUA, true);
        label.setLetterSpacing(0.07f);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        labelParams.topMargin = dp(4);
        tile.addView(label, labelParams);
        tile.setFocusable(true);
        tile.setOnFocusChangeListener((view, focused) -> {
            view.animate().scaleX(focused ? 1.025f : 1.0f)
                .scaleY(focused ? 1.025f : 1.0f).setDuration(110L).start();
            view.setElevation(focused ? dp(7) : dp(1));
            view.setBackground(shape(focused ? 0xff203d50 : COLOR_PANEL,
                focused ? COLOR_AQUA : COLOR_PANEL_EDGE, focused ? dp(2) : dp(1), dp(14)));
        });
        tile.setOnClickListener(view -> action.run());
        return tile;
    }


    /** Show the model's actual engine preview image when the installed pack includes one. */
    private LinearLayout vehicleCard(String number, String car, String detail, Runnable action) {
        LinearLayout card = cardColumn();
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(10), dp(8), dp(12), dp(8));

        FrameLayout media = new FrameLayout(this);
        media.setBackground(shape(0xff10202c, 0xff334b5c, dp(1), dp(9)));
        LinearLayout.LayoutParams mediaParams = new LinearLayout.LayoutParams(dp(120), dp(70));
        mediaParams.rightMargin = dp(12);
        card.addView(media, mediaParams);

        File preview = new File(new File(carsDirectory, car), car + "-preview.jpg");
        if (preview.isFile() && preview.length() > 0) {
            ImageView image = new ImageView(this);
            image.setScaleType(ImageView.ScaleType.FIT_CENTER);
            image.setAdjustViewBounds(true);
            image.setContentDescription(car + " installed vehicle preview");
            image.setImageURI(Uri.fromFile(preview));
            image.setColorFilter(paintColor(car), android.graphics.PorterDuff.Mode.MULTIPLY);
            media.addView(image, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        } else {
            media.addView(new VehiclePlaceholderView(), new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.MATCH_PARENT));
        }

        LinearLayout labels = new LinearLayout(this);
        labels.setOrientation(LinearLayout.VERTICAL);
        labels.setGravity(Gravity.CENTER_VERTICAL);
        labels.addView(text(number + "  /  MODEL", 7, COLOR_ACCENT, true));
        TextView name = text(car, 13, COLOR_TEXT, true);
        name.setMaxLines(2);
        labels.addView(name);
        TextView state = text(detail, 7, COLOR_AQUA, true);
        state.setLetterSpacing(0.06f);
        LinearLayout.LayoutParams stateParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stateParams.topMargin = dp(4);
        labels.addView(state, stateParams);
        card.addView(labels, new LinearLayout.LayoutParams(
            0, ViewGroup.LayoutParams.MATCH_PARENT, 1.0f));

        card.setFocusable(true);
        card.setOnFocusChangeListener((view, focused) -> {
            view.animate().scaleX(focused ? 1.025f : 1.0f)
                .scaleY(focused ? 1.025f : 1.0f).setDuration(110L).start();
            view.setElevation(focused ? dp(7) : dp(1));
            view.setBackground(shape(focused ? 0xff203d50 : COLOR_PANEL,
                focused ? COLOR_AQUA : COLOR_PANEL_EDGE, focused ? dp(2) : dp(1), dp(14)));
        });
        card.setOnClickListener(view -> action.run());
        return card;
    }

    /** Small original fallback only; it is never presented as an installed car model. */
    private final class VehiclePlaceholderView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        VehiclePlaceholderView() {
            super(FestivalHubActivity.this);
            setContentDescription("Preview image not supplied by this vehicle package");
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            if (width <= 0 || height <= 0) return;
            float scale = Math.min(width / 150.0f, height / 76.0f);
            canvas.save();
            canvas.translate((width - 150.0f * scale) / 2.0f,
                (height - 76.0f * scale) / 2.0f);
            canvas.scale(scale, scale);
            paint.setColor(0xff050b10);
            canvas.drawOval(new RectF(14, 50, 138, 69), paint);
            Path body = new Path();
            body.moveTo(9, 49);
            body.lineTo(18, 36);
            body.lineTo(40, 29);
            body.lineTo(55, 14);
            body.quadTo(64, 8, 82, 10);
            body.lineTo(105, 15);
            body.lineTo(124, 32);
            body.lineTo(142, 39);
            body.lineTo(146, 49);
            body.close();
            paint.setShader(new LinearGradient(10, 12, 145, 52,
                0xffc6d2da, 0xff60798b, Shader.TileMode.CLAMP));
            canvas.drawPath(body, paint);
            paint.setShader(null);
            paint.setColor(0xff132838);
            Path glass = new Path();
            glass.moveTo(52, 17);
            glass.lineTo(62, 12);
            glass.lineTo(80, 14);
            glass.lineTo(96, 18);
            glass.lineTo(108, 31);
            glass.lineTo(41, 31);
            glass.close();
            canvas.drawPath(glass, paint);
            paint.setColor(0xff070c10);
            canvas.drawCircle(39, 51, 11, paint);
            canvas.drawCircle(116, 51, 11, paint);
            paint.setColor(0xff8eacbf);
            canvas.drawCircle(39, 51, 5, paint);
            canvas.drawCircle(116, 51, 5, paint);
            paint.setColor(0xffe8f2f7);
            canvas.drawRoundRect(new RectF(129, 39, 143, 44), 2, 2, paint);
            canvas.restore();
        }
    }

    private View infoCard(String title, String body) {
        LinearLayout card = cardColumn();
        card.addView(text(title, 13, COLOR_TEXT, true));
        TextView description = text(body, 9, COLOR_MUTED, false);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topMargin = dp(5);
        card.addView(description, params);
        return card;
    }

    private LinearLayout pageColumn() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        return page;
    }

    private LinearLayout cardColumn() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(15), dp(12), dp(15), dp(11));
        card.setBackground(shape(COLOR_PANEL, COLOR_PANEL_EDGE, dp(1), dp(14)));
        return card;
    }

    private Button navButton(String label, boolean selected) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextSize(8);
        button.setLetterSpacing(0.06f);
        button.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        button.setTextColor(selected ? Color.WHITE : COLOR_MUTED);
        button.setPadding(dp(7), 0, dp(7), 0);
        button.setMinWidth(0);
        button.setFocusable(true);
        button.setBackground(shape(selected ? 0xff263f50 : 0x00102030,
            selected ? COLOR_AQUA : 0x00263a4a, selected ? dp(1) : 0, dp(7)));
        button.setOnFocusChangeListener((view, focused) -> {
            view.animate().scaleX(focused ? 1.06f : 1.0f)
                .scaleY(focused ? 1.06f : 1.0f).setDuration(100L).start();
            view.setElevation(focused ? dp(6) : 0f);
            if (focused && !selected)
                button.setBackground(shape(0xff203c4e, COLOR_AQUA, dp(2), dp(7)));
            else
                button.setBackground(shape(selected ? 0xff263f50 : 0x00102030,
                    selected ? COLOR_AQUA : 0x00263a4a, selected ? dp(1) : 0, dp(7)));
        });
        return button;
    }

    private Button primaryButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextSize(10);
        button.setLetterSpacing(0.10f);
        button.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        button.setTextColor(Color.WHITE);
        button.setBackground(shape(COLOR_ACCENT, 0xffffa080, dp(1), dp(8)));
        return button;
    }

    private Button smallActionButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextSize(8);
        button.setLetterSpacing(0.08f);
        button.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        button.setTextColor(COLOR_TEXT);
        button.setBackground(shape(0xff20364a, 0xff3c5a70, dp(1), dp(7)));
        return button;
    }

    private TextView text(String value, float size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold)
            view.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        return view;
    }

    private android.graphics.drawable.GradientDrawable shape(
        int fill, int stroke, int strokeWidth, int radius) {
        android.graphics.drawable.GradientDrawable drawable =
            new android.graphics.drawable.GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(radius);
        if (strokeWidth > 0)
            drawable.setStroke(strokeWidth, stroke);
        return drawable;
    }

    private List<String> listDirectories(File directory) {
        ArrayList<String> result = new ArrayList<>();
        String[] names = directory == null ? null : directory.list();
        if (names == null)
            return result;
        Arrays.sort(names, String.CASE_INSENSITIVE_ORDER);
        for (String name : names) {
            if (new File(directory, name).isDirectory() && !name.startsWith("."))
                result.add(name);
        }
        return result;
    }

    /** List only engine-readable cars/models/<id>/<id>.xml entries. */
    private List<String> listInstalledCars() {
        ArrayList<String> result = new ArrayList<>();
        for (String id : listDirectories(carsDirectory)) {
            File descriptor = new File(new File(carsDirectory, id), id + ".xml");
            if (descriptor.isFile())
                result.add(id);
        }
        return result;
    }

    /** List category/track pairs only when the descriptor and its 3D model exist. */
    private List<String> listInstalledTracks() {
        ArrayList<String> result = new ArrayList<>();
        for (String category : listDirectories(tracksDirectory)) {
            File categoryDirectory = new File(tracksDirectory, category);
            for (String id : listDirectories(categoryDirectory)) {
                File trackDirectory = new File(categoryDirectory, id);
                File descriptor = new File(trackDirectory, id + ".xml");
                if (!descriptor.isFile())
                    continue;
                String modelName = readTrackModelName(descriptor);
                if (modelName != null && new File(trackDirectory, modelName).isFile())
                    result.add(category + "/" + id);
            }
        }
        Collections.sort(result, String.CASE_INSENSITIVE_ORDER);
        return result;
    }

    private String readTrackModelName(File descriptor) {
        try (java.io.BufferedReader reader =
                 new java.io.BufferedReader(new java.io.FileReader(descriptor))) {
            String line;
            while ((line = reader.readLine()) != null) {
                int marker = line.indexOf("name=\"3d description\"");
                if (marker < 0)
                    continue;
                int value = line.indexOf("val=\"", marker);
                if (value < 0)
                    continue;
                int start = value + 5;
                int end = line.indexOf('"', start);
                if (end > start)
                    return line.substring(start, end);
            }
        } catch (java.io.IOException error) {
            android.util.Log.w("FestivalHub", "Could not inspect track " + descriptor, error);
        }
        // Most standard track packs name their visual scene track.ac.
        File defaultModel = new File(descriptor.getParentFile(), "track.ac");
        return defaultModel.isFile() ? "track.ac" : null;
    }

    private void launchSimulator(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        startActivity(new Intent(this, SpeedDreamsActivity.class));
    }

    private void moveFestivalTab(int direction) {
        String[] tabs = {"HOME", "ARCADE", "ACTIVITIES", "SANDBOX", "CROWD", "GARAGE", "DEALERS", "MAP", "CINEMATICS", "SETTINGS"};
        int current = 0;
        for (int i = 0; i < tabs.length; i++) {
            if (tabs[i].equals(currentPage)) {
                current = i;
                break;
            }
        }
        int next = (current + direction + tabs.length) % tabs.length;
        render(tabs[next]);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BUTTON_B || keyCode == KeyEvent.KEYCODE_ESCAPE) {
            if ("CHARACTER".equals(currentPage) || "CUSTOMIZE".equals(currentPage)) {
                render("SETTINGS");
                return true;
            }
            if ("CAR_CUSTOMIZE".equals(currentPage)) {
                transitionToPage("GARAGE");
                return true;
            }
            if (!"HOME".equals(currentPage)) {
                render("HOME");
                return true;
            }
        }
        if (keyCode == KeyEvent.KEYCODE_BUTTON_L1 || keyCode == KeyEvent.KEYCODE_PAGE_UP) {
            moveFestivalTab(-1);
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_BUTTON_R1 || keyCode == KeyEvent.KEYCODE_PAGE_DOWN) {
            moveFestivalTab(1);
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public void onBackPressed() {
        if ("CHARACTER".equals(currentPage) || "CUSTOMIZE".equals(currentPage)) {
            render("SETTINGS");
            return;
        }
        if ("CAR_CUSTOMIZE".equals(currentPage)) {
            transitionToPage("GARAGE");
            return;
        }
        if (!"HOME".equals(currentPage)) {
            render("HOME");
            return;
        }
        new android.app.AlertDialog.Builder(this)
            .setTitle("LEAVE THE FESTIVAL?")
            .setMessage("Return to Android?")
            .setPositiveButton("EXIT", (dialog, which) -> finish())
            .setNegativeButton("STAY", null)
            .show();
    }

    /** Original sunset/coastal-road artwork drawn at runtime; no external game art. */
    private final class FestivalArtworkView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        FestivalArtworkView() { super(FestivalHubActivity.this); }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) return;

            paint.setShader(new LinearGradient(0, 0, w * 0.22f, h,
                new int[] {0xff122f43, 0xff315b70, 0xffe28a61},
                null, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(null);

            paint.setColor(0x66ffe3a5);
            canvas.drawCircle(w * 0.79f, h * 0.25f, Math.min(w, h) * 0.13f, paint);
            paint.setColor(0x22fff2d2);
            canvas.drawCircle(w * 0.79f, h * 0.25f, Math.min(w, h) * 0.19f, paint);

            Path far = new Path();
            far.moveTo(0, h * 0.55f);
            far.lineTo(w * 0.18f, h * 0.31f);
            far.lineTo(w * 0.31f, h * 0.47f);
            far.lineTo(w * 0.49f, h * 0.25f);
            far.lineTo(w * 0.68f, h * 0.51f);
            far.lineTo(w * 0.83f, h * 0.34f);
            far.lineTo(w, h * 0.53f);
            far.lineTo(w, h);
            far.lineTo(0, h);
            far.close();
            paint.setColor(0xff244454);
            canvas.drawPath(far, paint);

            Path coast = new Path();
            coast.moveTo(0, h * 0.71f);
            coast.lineTo(w * 0.22f, h * 0.56f);
            coast.lineTo(w * 0.39f, h * 0.66f);
            coast.lineTo(w * 0.62f, h * 0.48f);
            coast.lineTo(w * 0.77f, h * 0.66f);
            coast.lineTo(w, h * 0.57f);
            coast.lineTo(w, h);
            coast.lineTo(0, h);
            coast.close();
            paint.setColor(0xff172f3c);
            canvas.drawPath(coast, paint);

            paint.setShader(new LinearGradient(0, h * 0.68f, 0, h,
                0xff244c57, 0xff07121c, Shader.TileMode.CLAMP));
            canvas.drawRect(0, h * 0.68f, w, h, paint);
            paint.setShader(null);

            Path road = new Path();
            road.moveTo(w * 0.73f, h * 0.54f);
            road.cubicTo(w * 0.72f, h * 0.69f, w * 0.46f, h * 0.72f, w * 0.54f, h);
            road.lineTo(w * 0.92f, h);
            road.cubicTo(w * 0.79f, h * 0.78f, w * 0.90f, h * 0.68f, w * 0.84f, h * 0.54f);
            road.close();
            paint.setColor(0xff111a22);
            canvas.drawPath(road, paint);
            paint.setColor(0x77e7e0d0);
            paint.setStrokeWidth(dp(2));
            paint.setStyle(Paint.Style.STROKE);
            Path lane = new Path();
            lane.moveTo(w * 0.785f, h * 0.58f);
            lane.cubicTo(w * 0.80f, h * 0.73f, w * 0.57f, h * 0.79f, w * 0.74f, h);
            canvas.drawPath(lane, paint);
            paint.setStyle(Paint.Style.FILL);

            // Small original sports-car silhouette, kept abstract and unbranded.
            canvas.save();
            canvas.translate(w * 0.73f, h * 0.77f);
            canvas.scale(Math.min(w, h) / 330.0f, Math.min(w, h) / 330.0f);
            paint.setColor(0x88030b11);
            canvas.drawOval(new RectF(-105, 29, 112, 63), paint);
            Path body = new Path();
            body.moveTo(-118, 28);
            body.lineTo(-102, -2);
            body.lineTo(-66, -18);
            body.lineTo(-43, -51);
            body.quadTo(-27, -63, 7, -62);
            body.lineTo(51, -59);
            body.lineTo(83, -33);
            body.lineTo(113, -9);
            body.lineTo(118, 19);
            body.lineTo(88, 39);
            body.lineTo(-90, 39);
            body.close();
            paint.setShader(new LinearGradient(-90, -60, 100, 40,
                0xfff0eee6, 0xff6c8290, Shader.TileMode.CLAMP));
            canvas.drawPath(body, paint);
            paint.setShader(null);
            paint.setColor(0xff132737);
            Path glass = new Path();
            glass.moveTo(-53, -47);
            glass.lineTo(-28, -56);
            glass.lineTo(43, -53);
            glass.lineTo(70, -34);
            glass.lineTo(-42, -31);
            glass.close();
            canvas.drawPath(glass, paint);
            paint.setColor(0xff05090d);
            canvas.drawRoundRect(new RectF(-87, 20, -49, 61), 12, 12, paint);
            canvas.drawRoundRect(new RectF(53, 20, 91, 61), 12, 12, paint);
            paint.setColor(0xffffbd92);
            canvas.drawRoundRect(new RectF(94, -7, 116, 1), 3, 3, paint);
            canvas.restore();

            paint.setColor(0x55ffffff);
            paint.setStrokeWidth(dp(1));
            canvas.drawLine(w * 0.06f, h * 0.89f, w * 0.35f, h * 0.89f, paint);
        }
    }

    /** Isometric relief preview derived from the same original island heightfield. */
    private final class IslandMapView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final String[] names = {
            "FESTIVAL", "COAST RUN", "HIGHLAND PASS",
            "DRIFT PARK", "AIRFIELD", "OLD TOWN"
        };
        private final float[][] points = {
            {0.0f, 0.0f}, {820.0f, 20.0f}, {980.0f, 1320.0f},
            {-180.0f, 720.0f}, {760.0f, 520.0f}, {320.0f, 1080.0f}
        };
        private int selected = 0;
        private float lastScale = 1.0f;
        private float lastCenterX = 0.0f;
        private float lastCenterY = 0.0f;

        IslandMapView() {
            super(FestivalHubActivity.this);
            setClickable(true);
            setFocusable(true);
        }

        private double terrainElevation(double x, double y) {
            double nx = (x - 350.0) / 1450.0;
            double ny = (y - 575.0) / 1510.0;
            double radius = Math.sqrt(nx * nx + ny * ny);
            double angle = Math.atan2(ny, nx);
            double coast = 1.0
                + 0.045 * Math.sin(3.0 * angle + 0.65)
                + 0.025 * Math.sin(7.0 * angle - 0.8)
                + 0.016 * Math.cos(11.0 * angle + 0.2);
            double boundary = coast - radius;
            if (boundary <= 0.0)
                return -18.0;
            double radial = Math.max(0.0, Math.min(1.0, boundary));
            double base = 10.0 + 132.0 * Math.pow(radial, 1.18);
            double peaks =
                138.0 * Math.exp(-(
                    Math.pow((x - 430.0) / 270.0, 2)
                    + Math.pow((y - 730.0) / 310.0, 2))) +
                112.0 * Math.exp(-(
                    Math.pow((x - 940.0) / 300.0, 2)
                    + Math.pow((y - 1160.0) / 340.0, 2))) +
                72.0 * Math.exp(-(
                    Math.pow((x + 340.0) / 245.0, 2)
                    + Math.pow((y - 440.0) / 260.0, 2))) +
                54.0 * Math.exp(-(
                    Math.pow((x - 40.0) / 410.0, 2)
                    + Math.pow((y - 1330.0) / 240.0, 2)));
            double rolling = (
                10.0 * Math.sin(x / 175.0 + Math.sin(y / 290.0))
                + 8.0 * Math.sin(y / 148.0 + x / 360.0)
                + 5.0 * Math.cos((x - y) / 115.0)
            ) * Math.min(1.0, radial * 2.8);
            double shore = 5.0 * Math.min(1.0, boundary / 0.13);
            return Math.max(1.5, base + peaks + rolling + shore);
        }

        private float[] project(float x, float y, double z, float width, float height) {
            float scale = Math.min(width / 3300.0f, height / 2500.0f) * 1.18f;
            lastScale = scale;
            lastCenterX = width * 0.5f;
            lastCenterY = height * 0.51f;
            float sx = lastCenterX + (((x - 350.0f) - (y - 575.0f)) * 0.48f) * scale;
            float sy = lastCenterY + (((x - 350.0f) + (y - 575.0f)) * 0.22f
                - (float)z * 0.70f) * scale;
            return new float[] {sx, sy};
        }

        private double baseRoadHeight(double distance) {
            double phase = 2.0 * Math.PI * distance / 4500.0;
            return 82.0 + 20.0 * Math.sin(2.0 * phase + 0.15)
                + 10.0 * Math.sin(5.0 * phase + 0.4);
        }

        private double baseRoadGrade(double distance) {
            double phase = 2.0 * Math.PI * distance / 4500.0;
            return 20.0 * 2.0 * Math.PI * 2.0 / 4500.0
                    * Math.cos(2.0 * phase + 0.15)
                + 10.0 * 2.0 * Math.PI * 5.0 / 4500.0
                    * Math.cos(5.0 * phase + 0.4);
        }

        /** Mirrors the cubic spline used by the generated Track v5 descriptor. */
        private double segmentRoadElevation(double segmentStart, double segmentLength,
                                            double localDistance) {
            double t = Math.max(0.0, Math.min(1.0, localDistance / segmentLength));
            double t2 = t * t;
            double t3 = t2 * t;
            double z0 = baseRoadHeight(segmentStart);
            double z1 = baseRoadHeight(segmentStart + segmentLength);
            double m0 = baseRoadGrade(segmentStart) * segmentLength;
            double m1 = baseRoadGrade(segmentStart + segmentLength) * segmentLength;
            return (2.0 * t3 - 3.0 * t2 + 1.0) * z0
                + (t3 - 2.0 * t2 + t) * m0
                + (-2.0 * t3 + 3.0 * t2) * z1
                + (t3 - t2) * m1;
        }

        private Path festivalRoute(float width, float height) {
            Path route = new Path();
            float x = 0.0f, y = 0.0f, heading = 0.0f;
            float distance = 0.0f;
            boolean first = true;
            float[] straightLengths = {700.44255f, 450.0f, 700.44255f, 450.0f};
            for (int section = 0; section < 8; section++) {
                if ((section & 1) == 0) {
                    float length = straightLengths[section / 2];
                    int steps = 28;
                    for (int j = 0; j <= steps; j++) {
                        if (section > 0 && j == 0) continue;
                        float along = length * j / steps;
                        float px = x + along * (float)Math.cos(heading);
                        float py = y + along * (float)Math.sin(heading);
                        double z = segmentRoadElevation(distance, length, along);
                        float[] point = project(px, py, z, width, height);
                        if (first) { route.moveTo(point[0], point[1]); first = false; }
                        else route.lineTo(point[0], point[1]);
                    }
                    x += length * (float)Math.cos(heading);
                    y += length * (float)Math.sin(heading);
                    distance += length;
                } else {
                    float radius = 350.0f;
                    float arc = (float)(Math.PI / 2.0);
                    float cx = x - radius * (float)Math.sin(heading);
                    float cy = y + radius * (float)Math.cos(heading);
                    float start = heading - (float)Math.PI / 2.0f;
                    int steps = 24;
                    for (int j = 1; j <= steps; j++) {
                        float angle = arc * j / steps;
                        float px = cx + radius * (float)Math.cos(start + angle);
                        float py = cy + radius * (float)Math.sin(start + angle);
                        double z = segmentRoadElevation(distance, radius * arc, radius * angle);
                        float[] point = project(px, py, z, width, height);
                        route.lineTo(point[0], point[1]);
                    }
                    float end = start + arc;
                    x = cx + radius * (float)Math.cos(end);
                    y = cy + radius * (float)Math.sin(end);
                    heading += arc;
                    distance += radius * arc;
                }
            }
            route.close();
            return route;
        }

        private void drawRelief(Canvas canvas, float width, float height) {
            final int columns = 72;
            final int rows = 78;
            final float minX = -1000.0f, maxX = 1700.0f;
            final float minY = -900.0f, maxY = 2000.0f;
            float dx = (maxX - minX) / columns;
            float dy = (maxY - minY) / rows;
            // Painter's order follows the isometric depth axis.
            for (int depth = 0; depth <= columns + rows; depth++) {
                for (int iy = Math.max(0, depth - columns);
                     iy <= Math.min(rows - 1, depth); iy++) {
                    int ix = depth - iy;
                    if (ix < 0 || ix >= columns || iy < 0 || iy >= rows) continue;
                    float x0 = minX + ix * dx;
                    float y0 = minY + iy * dy;
                    double z00 = terrainElevation(x0, y0);
                    double z10 = terrainElevation(x0 + dx, y0);
                    double z11 = terrainElevation(x0 + dx, y0 + dy);
                    double z01 = terrainElevation(x0, y0 + dy);
                    if (z00 < 0 || z10 < 0 || z11 < 0 || z01 < 0) continue;
                    float[] p00 = project(x0, y0, z00, width, height);
                    float[] p10 = project(x0 + dx, y0, z10, width, height);
                    float[] p11 = project(x0 + dx, y0 + dy, z11, width, height);
                    float[] p01 = project(x0, y0 + dy, z01, width, height);
                    float average = (float)((z00 + z10 + z11 + z01) * 0.25);
                    float slope = (float)(Math.abs(z00 - z11) + Math.abs(z10 - z01));
                    int base;
                    if (average < 22.0f) {
                        base = 0xffb8a77a;
                    } else if (average > 150.0f || slope > 105.0f) {
                        base = 0xff77756a;
                    } else if (average > 100.0f) {
                        base = 0xff4e6750;
                    } else {
                        base = 0xff527b55;
                    }
                    int variation = ((ix * 13 + iy * 7) % 9) - 4;
                    int r = Math.max(0, Math.min(255, Color.red(base) + variation));
                    int g = Math.max(0, Math.min(255, Color.green(base) + variation));
                    int b = Math.max(0, Math.min(255, Color.blue(base) + variation));
                    paint.setColor(Color.rgb(r, g, b));
                    paint.setStyle(Paint.Style.FILL);
                    Path cell = new Path();
                    cell.moveTo(p00[0], p00[1]);
                    cell.lineTo(p10[0], p10[1]);
                    cell.lineTo(p11[0], p11[1]);
                    cell.lineTo(p01[0], p01[1]);
                    cell.close();
                    canvas.drawPath(cell, paint);
                    if ((ix + iy) % 4 == 0) {
                        paint.setColor(0x1bdeead0);
                        paint.setStyle(Paint.Style.STROKE);
                        paint.setStrokeWidth(dp(0.55f));
                        canvas.drawPath(cell, paint);
                    }
                }
            }
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float width = getWidth();
            float height = getHeight();
            if (width <= 0 || height <= 0) return;

            paint.setShader(new LinearGradient(0, 0, width, height,
                0xff0a4055, 0xff061c2a, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, width, height, paint);
            paint.setShader(null);
            drawRelief(canvas, width, height);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            paint.setStrokeWidth(dp(7));
            paint.setColor(0xff182027);
            Path route = festivalRoute(width, height);
            canvas.drawPath(route, paint);
            paint.setStrokeWidth(dp(1.2f));
            paint.setColor(0xffe7dcb8);
            canvas.drawPath(route, paint);
            paint.setStyle(Paint.Style.FILL);

            for (int i = 0; i < points.length; i++) {
                float[] marker = project(points[i][0], points[i][1],
                    terrainElevation(points[i][0], points[i][1]) + 14.0,
                    width, height);
                paint.setColor(i == selected ? COLOR_ACCENT : COLOR_AQUA);
                canvas.drawCircle(marker[0], marker[1], dp(i == selected ? 7 : 5), paint);
                paint.setColor(0xff07111c);
                canvas.drawCircle(marker[0], marker[1], dp(2), paint);
            }

            paint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            paint.setTextSize(dp(10));
            paint.setColor(Color.WHITE);
            canvas.drawText("SELECTED  /  " + names[selected], dp(14), dp(22), paint);
            paint.setTextSize(dp(7));
            paint.setColor(0xddeaf4f4);
            canvas.drawText("3D RELIEF PREVIEW  /  COAST • FOREST • HIGHLANDS", dp(14), dp(35), paint);
            paint.setTypeface(android.graphics.Typeface.DEFAULT);
        }

        @Override public boolean onTouchEvent(android.view.MotionEvent event) {
            if (event.getAction() == android.view.MotionEvent.ACTION_UP) {
                float width = getWidth();
                float height = getHeight();
                float best = Float.MAX_VALUE;
                int nearest = selected;
                for (int i = 0; i < points.length; i++) {
                    float[] marker = project(points[i][0], points[i][1],
                        terrainElevation(points[i][0], points[i][1]) + 14.0,
                        width, height);
                    float dx = event.getX() - marker[0];
                    float dy = event.getY() - marker[1];
                    float distance = dx * dx + dy * dy;
                    if (distance < best) {
                        best = distance;
                        nearest = i;
                    }
                }
                selected = nearest;
                invalidate();
                Toast.makeText(FestivalHubActivity.this,
                    names[selected] + "  /  map region marker",
                    Toast.LENGTH_SHORT).show();
                return true;
            }
            return true;
        }
    }
}

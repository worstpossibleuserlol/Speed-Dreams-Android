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
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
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
 * owns final race selection. The open-world map is deliberately a preview until
 * a traversable world and its streaming/runtime systems exist.
 */
public final class FestivalHubActivity extends Activity {
    private static final String PREFS = "speed_dreams_festival";
    private static final String PREF_SELECTED_CAR = "selected_car";
    private static final String PREF_SELECTED_TRACK = "selected_arcade_track";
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
        File data = new File(getFilesDir(), "speed-dreams-data");
        carsDirectory = new File(data, "cars");
        tracksDirectory = new File(data, "tracks");
        render("HOME");
    }

    @Override
    protected void onResume() {
        super.onResume();
        if ("DEALERS".equals(currentPage))
            startDealerTicker();
    }

    @Override
    protected void onPause() {
        stopDealerTicker();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        stopDealerTicker();
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private int dp(float value) {
        return (int)(getResources().getDisplayMetrics().density * value + 0.5f);
    }

    private void render(String pageName) {
        stopDealerTicker();
        currentPage = pageName;
        FrameLayout root = new FrameLayout(this);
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
            default: content = buildHomePage();
        }
        contentFrame.addView(content, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT));
        setContentView(root);
        if ("DEALERS".equals(pageName))
            startDealerTicker();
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
        brand.setPadding(dp(10), 0, dp(14), 0);
        brand.addView(text("SPEED DREAMS", 13, COLOR_TEXT, true));
        TextView subtitle = text("FESTIVAL EDITION  /  ANDROID", 7, COLOR_MUTED, true);
        subtitle.setLetterSpacing(0.13f);
        brand.addView(subtitle);
        header.addView(brand);

        View spacer = new View(this);
        header.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1.0f));

        String[] tabs = {"HOME", "ARCADE", "SANDBOX", "GARAGE", "DEALERS", "MAP"};
        for (String tab : tabs) {
            Button button = navButton(tab, tab.equals(currentPage));
            button.setOnClickListener(view -> render(tab));
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, dp(34));
            params.leftMargin = dp(4);
            header.addView(button, params);
        }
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
        side.addView(modeCard("02  /  SANDBOX", "ISLAND WORLD PREVIEW",
            "Explore the original festival map concept.", "VIEW WORLD",
            () -> render("SANDBOX")), sandboxParams);

        LinearLayout footer = new LinearLayout(this);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(70));
        footerParams.topMargin = dp(10);
        layout.addView(footer, footerParams);

        int carCount = listDirectories(carsDirectory).size();
        int trackCount = listDirectories(tracksDirectory).size();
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
        List<String> tracks = listDirectories(tracksDirectory);
        int selectable = Math.min(ARCADE_TRACK_LIMIT, tracks.size());
        TextView summary = text(
            selectable + " of 32 arcade track slots are backed by installed track folders. " +
            "Select a track, then confirm the final race setup in Speed Dreams.",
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
            list.addView(infoCard("NO TRACK DATA INSTALLED",
                "Install the verified expansion package before entering an arcade session."));
            return page;
        }
        for (int start = 0; start < selectable; start += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int column = 0; column < 2 && start + column < selectable; column++) {
                String track = tracks.get(start + column);
                LinearLayout tile = selectionTile(String.format("%02d", start + column + 1),
                    track, "CIRCUIT  /  INSTALLED",
                    () -> selectTrack(track));
                LinearLayout.LayoutParams tileParams = new LinearLayout.LayoutParams(
                    0, dp(63), 1.0f);
                if (column == 1) tileParams.leftMargin = dp(8);
                row.addView(tile, tileParams);
            }
            LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(63));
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
            "Arcade shortcut saved. Confirm your vehicle and track in the simulator setup."));
        LinearLayout.LayoutParams launchParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, dp(42));
        launchParams.topMargin = dp(8);
        page.addView(launch, launchParams);
        return page;
    }

    private void selectTrack(String track) {
        preferences.edit().putString(PREF_SELECTED_TRACK, track).apply();
        Toast.makeText(this, "Arcade track remembered: " + track,
            Toast.LENGTH_SHORT).show();
        render("ARCADE");
    }

    private View buildSandboxPage() {
        LinearLayout page = pageColumn();
        page.addView(text("SANDBOX", 27, COLOR_TEXT, true));
        TextView subtitle = text("THE ISLAND  /  OPEN-ROAD CONCEPT", 9, COLOR_AQUA, true);
        subtitle.setLetterSpacing(0.13f);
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
        details.addView(text("MAP PREVIEW ONLY", 18, COLOR_TEXT, true));
        TextView status = text(
            "The island shown here is original concept artwork. A drivable open world, " +
            "terrain streaming, traffic, activities and sandbox vehicle physics are not " +
            "implemented in this build.",
            10, COLOR_MUTED, false);
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        statusParams.topMargin = dp(7);
        details.addView(status, statusParams);
        details.addView(text("PLANNED ACTIVITY TYPES", 8, COLOR_AQUA, true));
        String[] activities = {
            "SCENIC ROUTES", "TIME TRIAL GATES", "SPEED CAMERAS",
            "DRIFT ZONES", "SPRINT EVENTS", "DISCOVERY POINTS"
        };
        for (String activity : activities) {
            TextView item = text("•  " + activity, 9, COLOR_TEXT, true);
            LinearLayout.LayoutParams itemParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            itemParams.topMargin = dp(5);
            details.addView(item, itemParams);
        }
        TextView unavailable = text("OPEN-WORLD DRIVING: NOT YET AVAILABLE",
            8, COLOR_ACCENT, true);
        unavailable.setLetterSpacing(0.05f);
        LinearLayout.LayoutParams unavailableParams = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        unavailableParams.topMargin = dp(12);
        details.addView(unavailable, unavailableParams);
        return page;
    }

    private View buildGaragePage() {
        LinearLayout page = pageColumn();
        List<String> cars = listDirectories(carsDirectory);
        page.addView(text("GARAGE", 27, COLOR_TEXT, true));
        TextView status = text(cars.size() + " INSTALLED VEHICLE PACKAGES  /  521 TARGET ROSTER",
            9, COLOR_AQUA, true);
        status.setLetterSpacing(0.08f);
        page.addView(status);
        TextView detail = text(
            "Only installed models are listed as available. The remaining roster slots do not " +
            "have verified vehicle assets yet. Final driver-car assignment still happens in the simulator setup.",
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
            list.addView(infoCard("GARAGE EMPTY", "No installed vehicle directories were found."));
        } else {
            String selected = preferences.getString(PREF_SELECTED_CAR, "");
            for (int start = 0; start < cars.size(); start += 2) {
                LinearLayout row = new LinearLayout(this);
                row.setOrientation(LinearLayout.HORIZONTAL);
                for (int col = 0; col < 2 && start + col < cars.size(); col++) {
                    String car = cars.get(start + col);
                    LinearLayout tile = selectionTile(
                        String.format("%03d", start + col + 1), car,
                        car.equals(selected) ? "REMEMBERED SELECTION" : "INSTALLED VEHICLE",
                        () -> selectCar(car));
                    LinearLayout.LayoutParams tileParams = new LinearLayout.LayoutParams(
                        0, dp(62), 1.0f);
                    if (col == 1) tileParams.leftMargin = dp(8);
                    row.addView(tile, tileParams);
                }
                LinearLayout.LayoutParams rowParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(62));
                rowParams.bottomMargin = dp(7);
                list.addView(row, rowParams);
            }
        }
        selectionStatus = text("CURRENT SELECTION: " +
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

        List<String> allCars = listDirectories(carsDirectory);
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

    private View buildMapPage() {
        LinearLayout page = pageColumn();
        page.addView(text("WORLD MAP", 27, COLOR_TEXT, true));
        TextView note = text(
            "ORIGINAL FESTIVAL ISLAND CONCEPT  /  NOT THE FORZA HORIZON 1 MAP",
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
            "This is a 2D navigational concept only. It does not contain a drivable 3D island, " +
            "streaming terrain, or implemented event triggers.",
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
        tile.setOnClickListener(view -> action.run());
        return tile;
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
        button.setBackground(shape(selected ? 0xff263f50 : 0x00102030,
            selected ? COLOR_AQUA : 0x00263a4a, selected ? dp(1) : 0, dp(7)));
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
            if (new File(directory, name).isDirectory())
                result.add(name);
        }
        return result;
    }

    private void launchSimulator(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
        startActivity(new Intent(this, SpeedDreamsActivity.class));
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BUTTON_B || keyCode == KeyEvent.KEYCODE_ESCAPE) {
            if (!"HOME".equals(currentPage)) {
                render("HOME");
                return true;
            }
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public void onBackPressed() {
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

    /** Stylized, original island overview; marker taps identify concept activities only. */
    private final class IslandMapView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final String[] names = {
            "FESTIVAL", "COAST RUN", "HIGHLAND PASS",
            "DRIFT PARK", "AIRFIELD", "OLD TOWN"
        };
        private final float[][] points = {
            {0.50f, 0.50f}, {0.19f, 0.30f}, {0.68f, 0.20f},
            {0.77f, 0.59f}, {0.34f, 0.76f}, {0.78f, 0.84f}
        };
        private int selected = 0;

        IslandMapView() { super(FestivalHubActivity.this); setClickable(true); }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float w = getWidth();
            float h = getHeight();
            if (w <= 0 || h <= 0) return;

            paint.setShader(new LinearGradient(0, 0, w, h,
                0xff123c49, 0xff09212c, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, w, h, paint);
            paint.setShader(null);

            Path island = new Path();
            island.moveTo(w * 0.18f, h * 0.14f);
            island.cubicTo(w * 0.31f, h * 0.04f, w * 0.47f, h * 0.12f, w * 0.56f, h * 0.10f);
            island.cubicTo(w * 0.79f, h * 0.14f, w * 0.90f, h * 0.32f, w * 0.86f, h * 0.48f);
            island.cubicTo(w * 0.94f, h * 0.67f, w * 0.78f, h * 0.90f, w * 0.58f, h * 0.89f);
            island.cubicTo(w * 0.42f, h * 0.98f, w * 0.20f, h * 0.82f, w * 0.15f, h * 0.66f);
            island.cubicTo(w * 0.04f, h * 0.47f, w * 0.07f, h * 0.25f, w * 0.18f, h * 0.14f);
            island.close();
            paint.setColor(0xff527b68);
            canvas.drawPath(island, paint);
            paint.setColor(0xff6d9270);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(3));
            canvas.drawPath(island, paint);
            paint.setStyle(Paint.Style.FILL);

            Path ridge = new Path();
            ridge.moveTo(w * 0.20f, h * 0.54f);
            ridge.cubicTo(w * 0.32f, h * 0.32f, w * 0.48f, h * 0.44f, w * 0.59f, h * 0.25f);
            ridge.cubicTo(w * 0.69f, h * 0.19f, w * 0.76f, h * 0.38f, w * 0.78f, h * 0.48f);
            paint.setColor(0xff355b51);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(18));
            canvas.drawPath(ridge, paint);
            paint.setStyle(Paint.Style.FILL);

            Path road = new Path();
            road.moveTo(w * 0.19f, h * 0.30f);
            road.cubicTo(w * 0.37f, h * 0.40f, w * 0.28f, h * 0.59f, w * 0.50f, h * 0.50f);
            road.cubicTo(w * 0.72f, h * 0.40f, w * 0.70f, h * 0.69f, w * 0.78f, h * 0.84f);
            paint.setColor(0xffd6c9a1);
            paint.setStrokeWidth(dp(4));
            paint.setStyle(Paint.Style.STROKE);
            canvas.drawPath(road, paint);
            paint.setStyle(Paint.Style.FILL);

            paint.setTextSize(dp(9));
            paint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            paint.setColor(0xbbe9f3e8);
            canvas.drawText("NORTH RIDGE", w * 0.38f, h * 0.18f, paint);
            canvas.drawText("SOUTH COAST", w * 0.42f, h * 0.93f, paint);

            for (int i = 0; i < points.length; i++) {
                float x = w * points[i][0];
                float y = h * points[i][1];
                paint.setColor(i == selected ? COLOR_ACCENT : COLOR_AQUA);
                canvas.drawCircle(x, y, dp(i == selected ? 8 : 6), paint);
                paint.setColor(0xee07111c);
                canvas.drawCircle(x, y, dp(2), paint);
            }

            paint.setColor(Color.WHITE);
            paint.setTextSize(dp(10));
            paint.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
            canvas.drawText("SELECTED  /  " + names[selected], dp(14), dp(22), paint);
            paint.setTextSize(dp(7));
            paint.setColor(0xbbeaf4f4);
            canvas.drawText("CONCEPT MAP  •  NOT A LIVE GAME WORLD", dp(14), dp(35), paint);
        }

        @Override public boolean onTouchEvent(android.view.MotionEvent event) {
            if (event.getAction() == android.view.MotionEvent.ACTION_UP) {
                float w = getWidth();
                float h = getHeight();
                float best = Float.MAX_VALUE;
                int nearest = selected;
                for (int i = 0; i < points.length; i++) {
                    float dx = event.getX() - w * points[i][0];
                    float dy = event.getY() - h * points[i][1];
                    float distance = dx * dx + dy * dy;
                    if (distance < best) {
                        best = distance;
                        nearest = i;
                    }
                }
                selected = nearest;
                invalidate();
                Toast.makeText(FestivalHubActivity.this,
                    names[selected] + "  /  activity concept marker",
                    Toast.LENGTH_SHORT).show();
                return true;
            }
            return true;
        }
    }
}

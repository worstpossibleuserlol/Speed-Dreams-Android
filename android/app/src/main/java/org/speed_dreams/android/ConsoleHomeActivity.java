package org.speed_dreams.android;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.InputDevice;
import android.view.KeyEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextClock;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;

/**
 * Native Android front-end for the Speed Dreams simulator.
 * The actual race UI and simulation still run in the SDL engine.
 */
public final class ConsoleHomeActivity extends Activity {
    private static final int COLOR_BG = 0xff080c13;
    private static final int COLOR_PANEL = 0xff111a26;
    private static final int COLOR_PANEL_ALT = 0xff172333;
    private static final int COLOR_TEXT = 0xfff5f7fa;
    private static final int COLOR_MUTED = 0xff96a4b8;
    private static final int COLOR_ACCENT = 0xffff654f;
    private static final int COLOR_TEAL = 0xff54d4c2;
    private static final String PREFS = "speed_dreams_console_ui";
    private static final String PREF_MOTION = "ui_motion";
    private static final String PREF_HAPTICS = "ui_haptics";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private SharedPreferences preferences;
    private ValueAnimator entranceAnimator;
    private HeroArtworkView heroArtwork;
    private Button playButton;
    private TextView controllerStatus;
    private boolean launchingGame;

    private final Runnable controllerRefresh = new Runnable() {
        @Override
        public void run() {
            if (isFinishing() || isDestroyed())
                return;
            updateControllerStatus();
            handler.postDelayed(this, 2500L);
        }
    };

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
        buildHomeScreen();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateControllerStatus();
        if (heroArtwork != null && preferences.getBoolean(PREF_MOTION, true))
            heroArtwork.startAnimation();
        if (launchingGame && playButton != null) {
            launchingGame = false;
            playButton.setEnabled(true);
            playButton.setText("START DRIVING");
        }
        handler.removeCallbacks(controllerRefresh);
        handler.postDelayed(controllerRefresh, 2500L);
    }

    @Override
    protected void onPause() {
        handler.removeCallbacks(controllerRefresh);
        if (heroArtwork != null)
            heroArtwork.stopAnimation();
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        if (entranceAnimator != null) {
            entranceAnimator.cancel();
            entranceAnimator = null;
        }
        if (heroArtwork != null)
            heroArtwork.stopAnimation();
        super.onDestroy();
    }

    private int dp(float value) {
        return (int)(getResources().getDisplayMetrics().density * value + 0.5f);
    }

    private void buildHomeScreen() {
        FrameLayout root = new FrameLayout(this);
        root.setBackground(new LinearGradientDrawable(COLOR_BG, 0xff0d1724));
        root.setFocusableInTouchMode(true);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(22), dp(15), dp(22), dp(15));
        FrameLayout.LayoutParams pageParams = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        );
        root.addView(page, pageParams);

        page.addView(buildTopBar(), new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(54)));

        LinearLayout.LayoutParams heroParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.0f);
        heroParams.topMargin = dp(12);
        heroParams.bottomMargin = dp(12);
        page.addView(buildMainContent(), heroParams);

        page.addView(buildFeatureStrip(), new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(78)));

        setContentView(root);
        playButton.requestFocus();

        if (preferences.getBoolean(PREF_MOTION, true)) {
            root.setAlpha(0.0f);
            root.setTranslationY(dp(8));
            entranceAnimator = ValueAnimator.ofFloat(0.0f, 1.0f);
            entranceAnimator.setDuration(360L);
            entranceAnimator.setInterpolator(new DecelerateInterpolator());
            entranceAnimator.addUpdateListener(animation -> {
                float value = (float)animation.getAnimatedValue();
                root.setAlpha(value);
                root.setTranslationY(dp(8) * (1.0f - value));
            });
            entranceAnimator.start();
            heroArtwork.startAnimation();
        }
    }

    private View buildTopBar() {
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);

        TextView monogram = new TextView(this);
        monogram.setText("SD");
        monogram.setTextColor(Color.WHITE);
        monogram.setTextSize(17);
        monogram.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        monogram.setGravity(Gravity.CENTER);
        monogram.setBackground(rounded(COLOR_ACCENT, 0xffd94e3c, 0, dp(9)));
        bar.addView(monogram, new LinearLayout.LayoutParams(dp(44), dp(40)));

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setPadding(dp(11), 0, 0, 0);
        TextView name = text("SPEED DREAMS", 15, COLOR_TEXT, true);
        name.setLetterSpacing(0.12f);
        TextView edition = text("MOTORSPORT SIMULATION", 8, COLOR_MUTED, true);
        edition.setLetterSpacing(0.15f);
        brand.addView(name);
        brand.addView(edition);
        bar.addView(brand);

        View spacer = new View(this);
        bar.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1));

        TextView offline = chip("OFFLINE READY", COLOR_TEAL);
        bar.addView(offline);

        controllerStatus = chip("CHECKING INPUT…", COLOR_MUTED);
        LinearLayout.LayoutParams controllerParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, dp(28));
        controllerParams.leftMargin = dp(8);
        bar.addView(controllerStatus, controllerParams);

        TextClock clock = new TextClock(this);
        clock.setFormat12Hour("EEE  •  h:mm a");
        clock.setFormat24Hour("EEE  •  HH:mm");
        clock.setTextColor(COLOR_MUTED);
        clock.setTextSize(10);
        clock.setGravity(Gravity.CENTER);
        clock.setPadding(dp(12), 0, 0, 0);
        LinearLayout.LayoutParams clockParams = new LinearLayout.LayoutParams(
            dp(112), LinearLayout.LayoutParams.MATCH_PARENT);
        bar.addView(clock, clockParams);
        return bar;
    }

    private View buildMainContent() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);

        FrameLayout hero = buildHeroPanel();
        LinearLayout.LayoutParams heroParams = new LinearLayout.LayoutParams(0,
            LinearLayout.LayoutParams.MATCH_PARENT, 1.9f);
        heroParams.rightMargin = dp(12);
        row.addView(hero, heroParams);

        LinearLayout side = new LinearLayout(this);
        side.setOrientation(LinearLayout.VERTICAL);
        side.addView(buildSessionCard(), new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.0f));
        LinearLayout.LayoutParams contentParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1.0f);
        contentParams.topMargin = dp(10);
        side.addView(buildContentCard(), contentParams);
        LinearLayout.LayoutParams controlsParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(48));
        controlsParams.topMargin = dp(10);
        side.addView(buildUtilityActions(), controlsParams);

        row.addView(side, new LinearLayout.LayoutParams(0,
            LinearLayout.LayoutParams.MATCH_PARENT, 0.88f));
        return row;
    }

    private FrameLayout buildHeroPanel() {
        FrameLayout frame = new FrameLayout(this);
        frame.setBackground(rounded(COLOR_PANEL, 0xff26384c, dp(1), dp(18)));
        frame.setClipToOutline(true);

        heroArtwork = new HeroArtworkView();
        frame.addView(heroArtwork, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT));

        View scrim = new View(this);
        scrim.setBackground(new LinearGradientDrawable(
            new int[] {0xf2080c13, 0xd9080c13, 0x33080c13, 0x00080c13},
            GradientDirection.LEFT_RIGHT));
        frame.addView(scrim, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT));

        LinearLayout copy = new LinearLayout(this);
        copy.setOrientation(LinearLayout.VERTICAL);
        copy.setGravity(Gravity.CENTER_VERTICAL);
        copy.setPadding(dp(25), dp(22), dp(12), dp(20));
        FrameLayout.LayoutParams copyParams = new FrameLayout.LayoutParams(
            (int)(getResources().getDisplayMetrics().widthPixels * 0.49f),
            FrameLayout.LayoutParams.MATCH_PARENT,
            Gravity.LEFT | Gravity.CENTER_VERTICAL);
        frame.addView(copy, copyParams);

        TextView eyebrow = chip("ANDROID EDITION   /   SEASON 01", COLOR_ACCENT);
        LinearLayout.LayoutParams eyebrowParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, dp(25));
        eyebrowParams.bottomMargin = dp(13);
        copy.addView(eyebrow, eyebrowParams);

        TextView headline = text("PUSH BEYOND\nTHE APEX", 32, COLOR_TEXT, true);
        headline.setLineSpacing(dp(1), 0.94f);
        headline.setLetterSpacing(-0.025f);
        copy.addView(headline);

        TextView description = text(
            "Your next session starts here. Choose your line and take the wheel.",
            11, 0xffc0cad7, false);
        description.setMaxLines(2);
        description.setLineSpacing(dp(2), 1.0f);
        LinearLayout.LayoutParams descriptionParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        descriptionParams.topMargin = dp(9);
        descriptionParams.bottomMargin = dp(17);
        copy.addView(description, descriptionParams);

        playButton = actionButton("START DRIVING", true);
        playButton.setContentDescription("Start Speed Dreams");
        playButton.setOnClickListener(view -> launchSimulator());
        LinearLayout.LayoutParams playParams = new LinearLayout.LayoutParams(dp(188), dp(44));
        copy.addView(playButton, playParams);

        TextView hint = text("A / ENTER   SELECT", 8, 0xffb5c1cf, true);
        hint.setLetterSpacing(0.12f);
        LinearLayout.LayoutParams hintParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        hintParams.topMargin = dp(12);
        copy.addView(hint, hintParams);

        TextView buildTag = chip("SIMULATION  •  BUILD 0.1", COLOR_MUTED);
        FrameLayout.LayoutParams tagParams = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT, dp(25),
            Gravity.RIGHT | Gravity.TOP);
        tagParams.setMargins(0, dp(14), dp(14), 0);
        frame.addView(buildTag, tagParams);
        return frame;
    }

    private View buildSessionCard() {
        LinearLayout card = cardColumn();
        TextView eyebrow = text("SESSION PROFILE", 9, COLOR_ACCENT, true);
        eyebrow.setLetterSpacing(0.15f);
        card.addView(eyebrow);

        TextView title = text("RACE SIMULATION", 18, COLOR_TEXT, true);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.topMargin = dp(7);
        card.addView(title, titleParams);

        TextView body = text("Real vehicle handling, changing weather and detailed track surfaces.",
            10, COLOR_MUTED, false);
        body.setMaxLines(2);
        body.setLineSpacing(dp(2), 1.0f);
        LinearLayout.LayoutParams bodyParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        bodyParams.topMargin = dp(5);
        card.addView(body, bodyParams);

        TextView footer = chip("SINGLE PLAYER  /  OFFLINE", COLOR_TEAL);
        LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, dp(24));
        footerParams.topMargin = dp(12);
        card.addView(footer, footerParams);
        return card;
    }

    private View buildContentCard() {
        LinearLayout card = cardColumn();
        TextView eyebrow = text("YOUR COLLECTION", 9, COLOR_ACCENT, true);
        eyebrow.setLetterSpacing(0.15f);
        card.addView(eyebrow);

        File data = new File(getFilesDir(), "speed-dreams-data");
        File cars = new File(data, "cars");
        File tracks = new File(data, "tracks");
        boolean carsReady = new File(data, "cars").isDirectory();
        boolean tracksReady = new File(data, "tracks").isDirectory();
        int vehicleCount = countChildDirectories(cars);
        int trackCount = countChildDirectories(tracks);

        card.addView(statusLine("VEHICLE LIBRARY", carsReady));
        card.addView(statusLine("TRACK LIBRARY", tracksReady));

        TextView inventory = text(
            vehicleCount + " VEHICLES     " + trackCount + " LOCATIONS",
            8, COLOR_TEAL, true);
        inventory.setLetterSpacing(0.06f);
        LinearLayout.LayoutParams inventoryParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        inventoryParams.topMargin = dp(7);
        card.addView(inventory, inventoryParams);

        TextView note = text("CONTENT STORED ON THIS DEVICE", 7, COLOR_MUTED, true);
        note.setLetterSpacing(0.11f);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        noteParams.topMargin = dp(5);
        card.addView(note, noteParams);
        return card;
    }

    private static int countChildDirectories(File directory) {
        if (!directory.isDirectory())
            return 0;
        String[] names = directory.list();
        if (names == null)
            return 0;
        int count = 0;
        for (String name : names) {
            if (new File(directory, name).isDirectory())
                count++;
        }
        return count;
    }

    private View statusLine(String label, boolean ready) {
        LinearLayout line = new LinearLayout(this);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);
        TextView indicator = text(ready ? "●" : "○", 10,
            ready ? COLOR_TEAL : COLOR_MUTED, true);
        line.addView(indicator);
        TextView title = text(label, 8, COLOR_TEXT, true);
        title.setLetterSpacing(0.055f);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.leftMargin = dp(7);
        line.addView(title, titleParams);

        View spacer = new View(this);
        line.addView(spacer, new LinearLayout.LayoutParams(0, 1, 1.0f));
        TextView state = text(ready ? "AVAILABLE" : "NOT INSTALLED", 7,
            ready ? COLOR_TEAL : COLOR_MUTED, true);
        state.setLetterSpacing(0.045f);
        line.addView(state);

        LinearLayout.LayoutParams lineParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(25));
        lineParams.topMargin = dp(5);
        line.setLayoutParams(lineParams);
        return line;
    }

    private View buildUtilityActions() {
        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);

        Button garage = smallButton("GARAGE");
        garage.setOnClickListener(view -> {
            performUiHaptic(view);
            showLibraryBrowser();
        });
        actions.addView(garage, weightParams(1.0f));

        Button options = smallButton("OPTIONS");
        options.setOnClickListener(view -> {
            performUiHaptic(view);
            showOptions();
        });
        actions.addView(options, weightParams(1.0f, dp(7)));

        Button controls = smallButton("CONTROLS");
        controls.setOnClickListener(view -> {
            performUiHaptic(view);
            showControls();
        });
        actions.addView(controls, weightParams(1.0f, dp(7)));
        return actions;
    }

    private View buildFeatureStrip() {
        LinearLayout strip = new LinearLayout(this);
        strip.setOrientation(LinearLayout.HORIZONTAL);
        strip.addView(featureCard("01", "DYNAMIC WEATHER", "Rain and changing conditions"),
            weightParams(1.0f));
        strip.addView(featureCard("02", "WET-SURFACE GRIP", "Water film and tyre response"),
            weightParams(1.0f, dp(9)));
        strip.addView(featureCard("03", "COCKPIT RAIN FX", "Moving droplets and wipers"),
            weightParams(1.0f, dp(9)));
        return strip;
    }

    private View featureCard(String number, String title, String detail) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_VERTICAL);
        card.setPadding(dp(13), dp(7), dp(10), dp(7));
        card.setBackground(rounded(0xff101925, 0xff1e2c3c, dp(1), dp(11)));

        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        TextView tag = text(number, 8, COLOR_ACCENT, true);
        tag.setLetterSpacing(0.08f);
        top.addView(tag);
        TextView heading = text(title, 9, COLOR_TEXT, true);
        heading.setLetterSpacing(0.05f);
        LinearLayout.LayoutParams headingParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        headingParams.leftMargin = dp(8);
        top.addView(heading, headingParams);
        card.addView(top);

        TextView caption = text(detail, 8, COLOR_MUTED, false);
        LinearLayout.LayoutParams captionParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        captionParams.topMargin = dp(4);
        card.addView(caption, captionParams);
        return card;
    }

    private LinearLayout.LayoutParams weightParams(float weight) {
        return weightParams(weight, 0);
    }

    private LinearLayout.LayoutParams weightParams(float weight, int leftMargin) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
            LinearLayout.LayoutParams.MATCH_PARENT, weight);
        params.leftMargin = leftMargin;
        return params;
    }

    private LinearLayout cardColumn() {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(15), dp(13), dp(15), dp(12));
        card.setBackground(rounded(COLOR_PANEL, 0xff1e2c3c, dp(1), dp(14)));
        return card;
    }

    private Button actionButton(String label, boolean primary) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextSize(11);
        button.setLetterSpacing(0.11f);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setTextColor(Color.WHITE);
        button.setGravity(Gravity.CENTER);
        button.setPadding(dp(12), 0, dp(12), 0);
        button.setBackground(rounded(primary ? COLOR_ACCENT : COLOR_PANEL_ALT,
            primary ? 0xffff8c73 : 0xff35485d, dp(1), dp(9)));
        button.setFocusable(true);
        button.setFocusableInTouchMode(true);
        button.setSoundEffectsEnabled(false);
        button.setOnFocusChangeListener((view, hasFocus) -> {
            if (preferences.getBoolean(PREF_MOTION, true)) {
                view.animate().scaleX(hasFocus ? 1.025f : 1.0f)
                    .scaleY(hasFocus ? 1.025f : 1.0f).setDuration(110L).start();
                view.setElevation(dp(hasFocus ? 5 : 0));
            } else {
                view.setScaleX(1.0f);
                view.setScaleY(1.0f);
                view.setElevation(0.0f);
            }
            if (hasFocus && preferences.getBoolean(PREF_HAPTICS, true))
                view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
        });
        return button;
    }

    private Button smallButton(String label) {
        Button button = actionButton(label, false);
        button.setTextSize(9);
        button.setLetterSpacing(0.08f);
        button.setBackground(rounded(0xff172333, 0xff35485d, dp(1), dp(8)));
        return button;
    }

    private void performUiHaptic(View view) {
        if (preferences.getBoolean(PREF_HAPTICS, true))
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
    }

    private TextView text(String value, float size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold)
            view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private TextView chip(String value, int accent) {
        TextView view = text(value, 8, accent, true);
        view.setLetterSpacing(0.09f);
        view.setGravity(Gravity.CENTER);
        view.setPadding(dp(9), 0, dp(9), 0);
        view.setBackground(rounded(0x222c3e50, 0x55384c63, dp(1), dp(7)));
        return view;
    }

    private android.graphics.drawable.GradientDrawable rounded(
        int fill, int stroke, int strokeWidth, int radius) {
        android.graphics.drawable.GradientDrawable shape =
            new android.graphics.drawable.GradientDrawable();
        shape.setColor(fill);
        shape.setCornerRadius(radius);
        if (strokeWidth > 0)
            shape.setStroke(strokeWidth, stroke);
        return shape;
    }

    private void updateControllerStatus() {
        if (controllerStatus == null)
            return;
        boolean connected = false;
        for (int id : InputDevice.getDeviceIds()) {
            InputDevice device = InputDevice.getDevice(id);
            if (device == null)
                continue;
            int sources = device.getSources();
            if ((sources & InputDevice.SOURCE_GAMEPAD) == InputDevice.SOURCE_GAMEPAD ||
                (sources & InputDevice.SOURCE_JOYSTICK) == InputDevice.SOURCE_JOYSTICK) {
                connected = true;
                break;
            }
        }
        controllerStatus.setText(connected ? "CONTROLLER READY" : "KEYBOARD / TOUCH");
        controllerStatus.setTextColor(connected ? COLOR_TEAL : COLOR_MUTED);
    }

    private void showLibraryBrowser() {
        File data = new File(getFilesDir(), "speed-dreams-data");
        showLibraryList("INSTALLED VEHICLES", new File(data, "cars"),
            "TRACK LOCATIONS", new File(data, "tracks"), true);
    }

    private void showLibraryList(
        String title, File directory, String alternateTitle, File alternateDirectory,
        boolean vehicleList) {
        java.util.ArrayList<String> installed = new java.util.ArrayList<>();
        String[] names = directory.list();
        if (names != null) {
            java.util.Arrays.sort(names, String.CASE_INSENSITIVE_ORDER);
            for (String name : names) {
                if (new File(directory, name).isDirectory())
                    installed.add(name);
            }
        }
        String[] entries = installed.toArray(new String[installed.size()]);
        AlertDialog.Builder dialog = new AlertDialog.Builder(this)
            .setTitle(title + "  /  " + entries.length);

        if (entries.length == 0) {
            dialog.setMessage("No installed entries were found in this library.\n\nInstall the game content package to populate it.");
        } else {
            dialog.setItems(entries, (window, which) -> new AlertDialog.Builder(this)
                .setTitle(entries[which])
                .setMessage(vehicleList
                    ? "Installed vehicle content. Choose a car from the simulator's own setup screen before a race."
                    : "Installed track content. Choose a location from the simulator's race setup screen.")
                .setPositiveButton("DONE", null)
                .show());
        }
        dialog.setNeutralButton(alternateTitle,
            (window, which) -> showLibraryList(alternateTitle, alternateDirectory,
                title, directory, !vehicleList));
        dialog.setNegativeButton("CLOSE", null);
        dialog.show();
    }

    private void showOptions() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(20), dp(8), dp(20), dp(4));

        CheckBox motion = new CheckBox(this);
        motion.setText("Subtle menu animations");
        motion.setTextColor(COLOR_TEXT);
        motion.setChecked(preferences.getBoolean(PREF_MOTION, true));
        motion.setButtonTintList(android.content.res.ColorStateList.valueOf(COLOR_ACCENT));
        panel.addView(motion);

        CheckBox haptics = new CheckBox(this);
        haptics.setText("Interface haptic feedback");
        haptics.setTextColor(COLOR_TEXT);
        haptics.setChecked(preferences.getBoolean(PREF_HAPTICS, true));
        haptics.setButtonTintList(android.content.res.ColorStateList.valueOf(COLOR_ACCENT));
        panel.addView(haptics);

        new AlertDialog.Builder(this)
            .setTitle("INTERFACE OPTIONS")
            .setView(panel)
            .setPositiveButton("SAVE", (dialog, which) -> {
                preferences.edit()
                    .putBoolean(PREF_MOTION, motion.isChecked())
                    .putBoolean(PREF_HAPTICS, haptics.isChecked())
                    .apply();
                if (heroArtwork != null) {
                    if (motion.isChecked())
                        heroArtwork.startAnimation();
                    else
                        heroArtwork.stopAnimation();
                }
                Toast.makeText(this, "Interface preferences saved.", Toast.LENGTH_SHORT).show();
            })
            .setNegativeButton("CANCEL", null)
            .show();
    }

    private void showControls() {
        new AlertDialog.Builder(this)
            .setTitle("MENU CONTROLS")
            .setMessage(
                "CONTROLLER\nD-pad  •  Move between buttons\nA / South  •  Select\nB / East  •  Back\n\n" +
                "KEYBOARD\nArrow keys  •  Move focus\nEnter / Space  •  Select\nEscape  •  Back\n\n" +
                "Touch  •  Tap an action button\n\nThese shortcuts control this home screen. In-game controls are handled by the simulator."
            )
            .setPositiveButton("GOT IT", null)
            .show();
    }

    private void launchSimulator() {
        if (launchingGame)
            return;
        launchingGame = true;
        playButton.setEnabled(false);
        playButton.setText("LOADING SIMULATOR…");
        if (preferences.getBoolean(PREF_HAPTICS, true))
            playButton.performHapticFeedback(HapticFeedbackConstants.CONFIRM);
        try {
            startActivity(new Intent(this, SpeedDreamsActivity.class));
        } catch (RuntimeException error) {
            launchingGame = false;
            playButton.setEnabled(true);
            playButton.setText("START DRIVING");
            Toast.makeText(this, "Could not start the simulator: " +
                error.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_BUTTON_A ||
            keyCode == KeyEvent.KEYCODE_DPAD_CENTER ||
            keyCode == KeyEvent.KEYCODE_ENTER ||
            keyCode == KeyEvent.KEYCODE_NUMPAD_ENTER) {
            View focused = getCurrentFocus();
            if (focused instanceof Button && focused.isEnabled())
                return focused.performClick();
        }
        if (keyCode == KeyEvent.KEYCODE_BUTTON_B || keyCode == KeyEvent.KEYCODE_ESCAPE) {
            onBackPressed();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }

    @Override
    public void onBackPressed() {
        new AlertDialog.Builder(this)
            .setTitle("LEAVE THE FESTIVAL?")
            .setMessage("Return to Android?")
            .setPositiveButton("EXIT", (dialog, which) -> finish())
            .setNegativeButton("STAY", null)
            .show();
    }

    private final class HeroArtworkView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float pulse = 0.5f;
        private ValueAnimator animator;

        HeroArtworkView() {
            super(ConsoleHomeActivity.this);
        }

        void startAnimation() {
            if (animator != null || !preferences.getBoolean(PREF_MOTION, true))
                return;
            animator = ValueAnimator.ofFloat(0.25f, 0.85f);
            animator.setDuration(2600L);
            animator.setRepeatMode(ValueAnimator.REVERSE);
            animator.setRepeatCount(ValueAnimator.INFINITE);
            animator.addUpdateListener(value -> {
                pulse = (float)value.getAnimatedValue();
                invalidate();
            });
            animator.start();
        }

        void stopAnimation() {
            if (animator != null) {
                animator.cancel();
                animator = null;
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            final float width = getWidth();
            final float height = getHeight();
            if (width <= 0 || height <= 0)
                return;

            paint.setShader(new LinearGradient(0, 0, width, height,
                new int[] {0xff172c40, 0xff243c51, 0xff101923},
                null, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, width, height, paint);
            paint.setShader(null);

            // Low-contrast technical grid: visible only as a little depth.
            paint.setColor(0x223c8295);
            paint.setStrokeWidth(dp(1));
            for (int x = (int)(width * 0.52f); x < width; x += dp(25))
                canvas.drawLine(x, 0, x, height, paint);
            for (int y = dp(18); y < height; y += dp(25))
                canvas.drawLine(width * 0.48f, y, width, y, paint);

            Path horizon = new Path();
            horizon.moveTo(width * 0.48f, height * 0.68f);
            horizon.lineTo(width, height * 0.42f);
            horizon.lineTo(width, height);
            horizon.lineTo(width * 0.48f, height);
            horizon.close();
            paint.setColor(0x3327a4a1);
            canvas.drawPath(horizon, paint);

            // Abstract road perspective and lane markers.
            Path road = new Path();
            road.moveTo(width * 0.80f, height * 0.47f);
            road.lineTo(width * 0.55f, height);
            road.lineTo(width * 1.08f, height);
            road.close();
            paint.setColor(0x55040910);
            canvas.drawPath(road, paint);
            paint.setColor(0x55e3ecef);
            paint.setStrokeWidth(dp(2));
            canvas.drawLine(width * 0.80f, height * 0.48f, width * 0.72f, height, paint);
            canvas.drawLine(width * 0.84f, height * 0.48f, width * 0.92f, height, paint);

            // Original, generic performance-car silhouette. It is decorative
            // artwork and does not depict a licensed vehicle model.
            drawCar(canvas, width * 0.76f, height * 0.69f,
                Math.min(width * 0.43f, height * 1.00f));

            paint.setColor((int)(pulse * 58.0f) << 24 | 0x00ff684e);
            paint.setStrokeWidth(dp(3));
            canvas.drawLine(width * 0.57f, height * 0.19f,
                width * 0.95f, height * 0.19f, paint);
            paint.setColor(0x44ffffff);
            paint.setStrokeWidth(dp(1));
            canvas.drawLine(width * 0.58f, height * 0.22f,
                width * 0.81f, height * 0.22f, paint);
        }

        private void drawCar(Canvas canvas, float centerX, float centerY, float scale) {
            canvas.save();
            canvas.translate(centerX, centerY);
            canvas.scale(scale / 240.0f, scale / 240.0f);

            paint.setColor(0x88708091);
            paint.setStyle(Paint.Style.FILL);
            RectF shadow = new RectF(-112, 24, 116, 70);
            canvas.drawOval(shadow, paint);

            Path body = new Path();
            body.moveTo(-118, 28);
            body.lineTo(-105, -2);
            body.lineTo(-76, -19);
            body.lineTo(-48, -57);
            body.quadTo(-34, -69, -8, -69);
            body.lineTo(47, -68);
            body.quadTo(69, -67, 84, -47);
            body.lineTo(109, -17);
            body.lineTo(122, 9);
            body.lineTo(111, 34);
            body.lineTo(82, 43);
            body.lineTo(-87, 43);
            body.close();
            paint.setShader(new LinearGradient(-80, -60, 90, 45,
                0xffdce6eb, 0xff53697c, Shader.TileMode.CLAMP));
            canvas.drawPath(body, paint);
            paint.setShader(null);

            Path glass = new Path();
            glass.moveTo(-54, -50);
            glass.lineTo(-33, -63);
            glass.lineTo(40, -62);
            glass.lineTo(69, -42);
            glass.lineTo(-45, -40);
            glass.close();
            paint.setColor(0xff142333);
            canvas.drawPath(glass, paint);

            paint.setColor(0xff080c13);
            canvas.drawRoundRect(new RectF(-92, 23, -48, 66), 15, 15, paint);
            canvas.drawRoundRect(new RectF(52, 23, 97, 66), 15, 15, paint);
            paint.setColor(0xffaebbc7);
            canvas.drawRoundRect(new RectF(-84, 29, -57, 61), 10, 10, paint);
            canvas.drawRoundRect(new RectF(60, 29, 88, 61), 10, 10, paint);
            paint.setColor(0xffff765f);
            canvas.drawRoundRect(new RectF(91, -2, 116, 7), 3, 3, paint);
            canvas.drawRoundRect(new RectF(-113, -2, -91, 7), 3, 3, paint);

            paint.setColor(0x99ff654f);
            paint.setStrokeWidth(2.2f);
            canvas.drawLine(-75, 12, 82, 12, paint);
            canvas.restore();
        }
    }

    private static final class LinearGradientDrawable
        extends android.graphics.drawable.GradientDrawable {
        LinearGradientDrawable(int startColor, int endColor) {
            setOrientation(Orientation.TL_BR);
            setColors(new int[] {startColor, endColor});
        }

        LinearGradientDrawable(int[] colors, GradientDirection direction) {
            setOrientation(direction == GradientDirection.LEFT_RIGHT
                ? Orientation.LEFT_RIGHT : Orientation.TL_BR);
            setColors(colors);
        }
    }

    private enum GradientDirection {
        LEFT_RIGHT, TOP_BOTTOM
    }
}

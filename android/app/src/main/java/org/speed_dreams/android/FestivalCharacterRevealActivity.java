package org.speed_dreams.android;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Character exit/reveal cinematic using the pinned Quaternius rigged model preview. */
public final class FestivalCharacterRevealActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private CharacterPreviewView preview;
    private View blackout;
    private TextView title;
    private TextView subtitle;
    private LinearLayout actions;
    private boolean revealed;
    private boolean destroyed;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
            WindowManager.LayoutParams.FLAG_FULLSCREEN);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_FULLSCREEN |
            View.SYSTEM_UI_FLAG_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY |
            View.SYSTEM_UI_FLAG_LAYOUT_STABLE |
            View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION |
            View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
        );

        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        preview = new CharacterPreviewView(this);
        root.addView(preview, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        title = new TextView(this);
        title.setText("OUT OF THE CAR.");
        title.setTextColor(Color.WHITE);
        title.setTextSize(30);
        title.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setLetterSpacing(0.08f);
        title.setAlpha(0.0f);
        FrameLayout.LayoutParams titleParams = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, dp(70), Gravity.CENTER);
        titleParams.leftMargin = dp(22);
        titleParams.rightMargin = dp(22);
        root.addView(title, titleParams);

        subtitle = new TextView(this);
        subtitle.setText("THE FESTIVAL IS WAITING.");
        subtitle.setTextColor(0xffc7d8e2);
        subtitle.setTextSize(12);
        subtitle.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setLetterSpacing(0.14f);
        subtitle.setAlpha(0.0f);
        FrameLayout.LayoutParams subtitleParams = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, dp(36), Gravity.CENTER);
        subtitleParams.topMargin = dp(106);
        subtitleParams.leftMargin = dp(20);
        subtitleParams.rightMargin = dp(20);
        root.addView(subtitle, subtitleParams);

        blackout = new View(this);
        blackout.setBackgroundColor(Color.BLACK);
        root.addView(blackout, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        Button skip = actionButton("SHOW CHARACTER");
        FrameLayout.LayoutParams skipParams = new FrameLayout.LayoutParams(
            dp(190), dp(42), Gravity.RIGHT | Gravity.TOP);
        skipParams.setMargins(0, dp(18), dp(20), 0);
        root.addView(skip, skipParams);
        skip.setOnClickListener(view -> reveal());

        actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setVisibility(View.GONE);
        Button replay = actionButton("REPLAY");
        Button back = actionButton("RETURN TO FESTIVAL");
        replay.setOnClickListener(view -> replay());
        back.setOnClickListener(view -> finish());
        actions.addView(replay, new LinearLayout.LayoutParams(dp(150), dp(44)));
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(dp(210), dp(44));
        backParams.leftMargin = dp(10);
        actions.addView(back, backParams);
        FrameLayout.LayoutParams actionParams = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM);
        actionParams.bottomMargin = dp(26);
        root.addView(actions, actionParams);

        setContentView(root);
        String gender = getSharedPreferences("speed_dreams_festival", MODE_PRIVATE)
            .getString("character_gender", "male");
        preview.setPreviewReadyListener(() -> {
            if (!destroyed) reveal();
        });
        preview.setCharacter(gender);
        preview.setAnimation(2);
    }

    private int dp(float value) {
        return (int)(getResources().getDisplayMetrics().density * value + 0.5f);
    }

    private Button actionButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextSize(10);
        button.setLetterSpacing(0.08f);
        button.setTypeface(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD);
        button.setTextColor(Color.WHITE);
        button.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(0xff203b4d));
        return button;
    }

    private void reveal() {
        if (destroyed || revealed || blackout == null) return;
        revealed = true;
        preview.setAnimation(2);
        blackout.animate().alpha(0.0f).setDuration(850L)
            .setInterpolator(new AccelerateDecelerateInterpolator())
            .withEndAction(() -> {
                if (destroyed) return;
                title.animate().alpha(1.0f).setDuration(420L).start();
                subtitle.animate().alpha(1.0f).setStartDelay(180L).setDuration(440L).start();
                handler.postDelayed(() -> {
                    if (destroyed) return;
                    title.animate().alpha(0.0f).setDuration(400L).start();
                    subtitle.animate().alpha(0.0f).setDuration(400L).start();
                    preview.setAnimation(0);
                    actions.setVisibility(View.VISIBLE);
                    actions.setAlpha(0.0f);
                    actions.animate().alpha(1.0f).setStartDelay(400L).setDuration(420L).start();
                }, 2200L);
            }).start();
    }

    private void replay() {
        if (destroyed || preview == null) return;
        revealed = false;
        actions.setVisibility(View.GONE);
        title.setAlpha(0.0f);
        subtitle.setAlpha(0.0f);
        blackout.setAlpha(1.0f);
        preview.setAnimation(2);
        reveal();
    }

    @Override protected void onResume() {
        super.onResume();
        if (preview != null) preview.onResume();
    }

    @Override protected void onPause() {
        if (preview != null) preview.onPause();
        super.onPause();
    }

    @Override protected void onDestroy() {
        destroyed = true;
        handler.removeCallbacksAndMessages(null);
        if (preview != null) {
            preview.release();
            preview = null;
        }
        super.onDestroy();
    }
}

package org.speed_dreams.android;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Original animated, non-interactive festival intro cinematic. */
public final class FestivalCutsceneActivity extends Activity {
    private FestivalCutsceneView cutscene;
    private LinearLayout actions;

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
        cutscene = new FestivalCutsceneView(this, () -> runOnUiThread(
            () -> actions.setVisibility(View.VISIBLE)));
        root.addView(cutscene, new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));

        Button skip = actionButton("SKIP INTRO", 0xff1b2c3d);
        FrameLayout.LayoutParams skipParams = new FrameLayout.LayoutParams(
            dp(150), dp(42), Gravity.RIGHT | Gravity.TOP);
        skipParams.setMargins(0, dp(18), dp(20), 0);
        root.addView(skip, skipParams);
        skip.setOnClickListener(view -> finish());

        actions = new LinearLayout(this);
        actions.setGravity(Gravity.CENTER);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setVisibility(View.GONE);
        Button replay = actionButton("REPLAY", 0xff263f50);
        Button back = actionButton("RETURN TO FESTIVAL", 0xffff704e);
        replay.setOnClickListener(view -> {
            actions.setVisibility(View.GONE);
            cutscene.restart();
        });
        back.setOnClickListener(view -> finish());
        actions.addView(replay, new LinearLayout.LayoutParams(dp(150), dp(44)));
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(dp(190), dp(44));
        backParams.leftMargin = dp(10);
        actions.addView(back, backParams);
        FrameLayout.LayoutParams actionParams = new FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM);
        actionParams.bottomMargin = dp(26);
        root.addView(actions, actionParams);
        setContentView(root);
    }

    private int dp(float value) {
        return (int)(getResources().getDisplayMetrics().density * value + 0.5f);
    }

    private Button actionButton(String label, int color) {
        Button button = new Button(this);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextSize(10);
        button.setLetterSpacing(0.08f);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setTextColor(Color.WHITE);
        button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(color));
        return button;
    }

    private static final class FestivalCutsceneView extends View {
        private static final float DURATION_SECONDS = 16.5f;
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Runnable finished;
        private long startedAt;
        private boolean isFinished;

        FestivalCutsceneView(Activity context, Runnable finished) {
            super(context);
            this.finished = finished;
            setLayerType(View.LAYER_TYPE_HARDWARE, null);
            restart();
        }

        void restart() {
            startedAt = SystemClock.elapsedRealtime();
            isFinished = false;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float elapsed = Math.max(0.0f,
                (SystemClock.elapsedRealtime() - startedAt) / 1000.0f);
            float t = Math.min(1.0f, elapsed / DURATION_SECONDS);
            float width = getWidth();
            float height = getHeight();
            if (width <= 0 || height <= 0) return;
            canvas.save();
            canvas.scale(width / 1280.0f, height / 720.0f);

            // Sky, dusk gradient, sun and moving cloud bands.
            paint.setShader(new LinearGradient(0, 0, 0, 720,
                new int[] {0xff102c45, 0xff426b80, 0xffe79a70, 0xfff3bc83},
                new float[] {0.0f, 0.46f, 0.78f, 1.0f}, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, 1280, 720, paint);
            paint.setShader(null);
            float sunY = 300.0f + 45.0f * (float)Math.sin(t * Math.PI);
            paint.setColor(0x66ffe9b5);
            canvas.drawCircle(905, sunY, 115, paint);
            paint.setColor(0xffffdba0);
            canvas.drawCircle(905, sunY, 73, paint);

            float cloudShift = (elapsed * 11.0f) % 1450.0f;
            paint.setColor(0x35fff0d7);
            for (int i = 0; i < 5; i++) {
                float x = i * 330.0f - cloudShift;
                canvas.drawOval(new RectF(x, 116 + i * 16, x + 210, 145 + i * 16), paint);
                canvas.drawOval(new RectF(x + 58, 100 + i * 16, x + 255, 144 + i * 16), paint);
            }

            // Distant ridges and layered coastal highlands.
            Path far = new Path();
            far.moveTo(0, 440);
            far.lineTo(130, 340);
            far.lineTo(245, 395);
            far.lineTo(400, 266);
            far.lineTo(552, 395);
            far.lineTo(700, 300);
            far.lineTo(850, 400);
            far.lineTo(1010, 275);
            far.lineTo(1145, 360);
            far.lineTo(1280, 315);
            far.lineTo(1280, 720);
            far.lineTo(0, 720);
            far.close();
            paint.setColor(0xff244653);
            canvas.drawPath(far, paint);

            Path near = new Path();
            near.moveTo(0, 494);
            near.lineTo(155, 420);
            near.lineTo(295, 460);
            near.lineTo(470, 350);
            near.lineTo(645, 465);
            near.lineTo(825, 380);
            near.lineTo(1015, 470);
            near.lineTo(1148, 405);
            near.lineTo(1280, 468);
            near.lineTo(1280, 720);
            near.lineTo(0, 720);
            near.close();
            paint.setColor(0xff142f3b);
            canvas.drawPath(near, paint);

            // Water and shoreline.
            paint.setShader(new LinearGradient(0, 470, 0, 720,
                0xff356c79, 0xff0a2532, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 470, 1280, 720, paint);
            paint.setShader(null);
            paint.setColor(0x77d6ede2);
            paint.setStrokeWidth(2.0f);
            for (int i = 0; i < 16; i++) {
                float y = 500 + i * 12;
                float x = (i * 91 + elapsed * (15 + i)) % 1320 - 20;
                canvas.drawLine(x, y, x + 50 + (i % 4) * 18, y, paint);
            }

            // Animated, non-interactive festival crowd silhouettes along the promenade.
            drawFestivalCrowd(canvas, elapsed);

            // Sweeping road that connects the coast to the ridge line.
            Path road = new Path();
            road.moveTo(682, 445);
            road.cubicTo(690, 510, 890, 580, 1040, 720);
            road.lineTo(1280, 720);
            road.cubicTo(1120, 590, 990, 510, 760, 445);
            road.close();
            paint.setColor(0xff18222a);
            canvas.drawPath(road, paint);
            paint.setColor(0x99e4e0d1);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(3);
            Path lane = new Path();
            lane.moveTo(720, 451);
            lane.cubicTo(776, 520, 1000, 590, 1150, 720);
            canvas.drawPath(lane, paint);
            paint.setStyle(Paint.Style.FILL);

            // Original unbranded vehicle silhouette moving along the scenic bend.
            float carX = 180.0f + 860.0f * smooth(Math.max(0.0f, Math.min(1.0f, (elapsed - 2.0f) / 12.0f)));
            float carY = 568.0f - 54.0f * smooth(Math.max(0.0f, Math.min(1.0f, (elapsed - 2.0f) / 12.0f)));
            drawCar(canvas, carX, carY, 1.0f - 0.18f * t);

            // Letterbox bars and scene titles.
            paint.setColor(0xff03080d);
            canvas.drawRect(0, 0, 1280, 38, paint);
            canvas.drawRect(0, 682, 1280, 720, paint);
            String title;
            String subtitle;
            if (elapsed < 3.8f) {
                title = "THE ISLAND AWAITS";
                subtitle = "A NEW ROAD. A NEW SEASON.";
            } else if (elapsed < 7.6f) {
                title = "FIND YOUR LINE";
                subtitle = "COASTAL ROADS  /  HIGHLAND PASSES";
            } else if (elapsed < 11.8f) {
                title = "MAKE IT YOURS";
                subtitle = "FESTIVAL ISLAND  /  YOUR STORY STARTS HERE.";
            } else {
                title = "SPEED DREAMS FESTIVAL";
                subtitle = "THE ROAD IS YOURS.";
            }
            paint.setColor(Color.WHITE);
            paint.setTypeface(Typeface.create(Typeface.DEFAULT, Typeface.BOLD));
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTextSize(42);
            canvas.drawText(title, 640, 565, paint);
            paint.setTextSize(16);
            paint.setColor(0xffd7e4eb);
            canvas.drawText(subtitle, 640, 600, paint);

            // Fade in at the opening and fade to black at the ending.
            int fadeAlpha = 0;
            if (elapsed < 1.0f) fadeAlpha = (int)(255 * (1.0f - elapsed));
            if (elapsed > DURATION_SECONDS - 1.2f)
                fadeAlpha = Math.max(fadeAlpha,
                    (int)(255 * Math.min(1.0f, (elapsed - (DURATION_SECONDS - 1.2f)) / 1.2f)));
            if (fadeAlpha > 0) {
                paint.setColor(Color.argb(fadeAlpha, 0, 0, 0));
                canvas.drawRect(0, 0, 1280, 720, paint);
            }
            canvas.restore();

            if (!isFinished && elapsed >= DURATION_SECONDS) {
                isFinished = true;
                if (finished != null) finished.run();
            } else if (!isFinished) {
                postInvalidateOnAnimation();
            }
        }


        private void drawFestivalCrowd(Canvas canvas, float elapsed) {
            int[] outfits = {0xff14232d, 0xff26343d, 0xff182b35, 0xff33434a};
            for (int i = 0; i < 7; i++) {
                float sway = (float)Math.sin(elapsed * 1.8f + i * 0.72f);
                float x = 116.0f + i * 48.0f + sway * 3.0f;
                float y = 488.0f + (i % 2) * 6.0f;
                paint.setColor(0x66030a10);
                canvas.drawOval(new RectF(x - 10, y + 1, x + 11, y + 6), paint);
                paint.setColor(0xffbd8e72);
                canvas.drawCircle(x, y - 26, 5.5f, paint);
                paint.setColor(outfits[i % outfits.length]);
                canvas.drawRoundRect(new RectF(x - 5.5f, y - 19, x + 5.5f, y + 1),
                    3.5f, 3.5f, paint);
                paint.setStrokeWidth(3.2f);
                paint.setStrokeCap(Paint.Cap.ROUND);
                paint.setColor(0xffbd8e72);
                float wave = i == 2 ? (float)Math.sin(elapsed * 3.1f) * 8.0f : sway * 2.0f;
                canvas.drawLine(x - 4, y - 15, x - 10, y - 7, paint);
                canvas.drawLine(x + 4, y - 15, x + 10, y - 7 + wave, paint);
                paint.setStrokeWidth(3.5f);
                paint.setColor(0xff101820);
                canvas.drawLine(x - 2.5f, y, x - 4, y + 13, paint);
                canvas.drawLine(x + 2.5f, y, x + 4, y + 13, paint);
            }
            paint.setStrokeCap(Paint.Cap.BUTT);
        }

        private float smooth(float value) {
            return value * value * (3.0f - 2.0f * value);
        }

        private void drawCar(Canvas canvas, float x, float y, float scale) {
            canvas.save();
            canvas.translate(x, y);
            canvas.scale(scale, scale);
            paint.setColor(0x99030a10);
            canvas.drawOval(new RectF(-125, 30, 132, 69), paint);
            Path body = new Path();
            body.moveTo(-133, 28);
            body.lineTo(-112, -7);
            body.lineTo(-67, -18);
            body.lineTo(-39, -53);
            body.quadTo(-16, -68, 25, -62);
            body.lineTo(74, -55);
            body.lineTo(110, -22);
            body.lineTo(133, -7);
            body.lineTo(139, 25);
            body.lineTo(110, 42);
            body.lineTo(-112, 42);
            body.close();
            paint.setShader(new LinearGradient(-100, -65, 110, 45,
                0xffdce4e7, 0xff526b7d, Shader.TileMode.CLAMP));
            canvas.drawPath(body, paint);
            paint.setShader(null);
            paint.setColor(0xff152b3a);
            Path glass = new Path();
            glass.moveTo(-51, -48);
            glass.lineTo(-28, -59);
            glass.lineTo(30, -53);
            glass.lineTo(67, -29);
            glass.lineTo(-39, -29);
            glass.close();
            canvas.drawPath(glass, paint);
            paint.setColor(0xff05080b);
            canvas.drawRoundRect(new RectF(-93, 18, -47, 65), 13, 13, paint);
            canvas.drawRoundRect(new RectF(59, 18, 105, 65), 13, 13, paint);
            paint.setColor(0xffffd5a0);
            canvas.drawRoundRect(new RectF(114, -4, 138, 5), 4, 4, paint);
            canvas.restore();
        }
    }
}

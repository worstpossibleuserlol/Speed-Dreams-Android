package org.speed_dreams.android;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.graphics.Typeface;
import android.content.res.ColorStateList;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/** First-run installer: extracts packaged game data off the UI thread. Native libraries are installed by Android. */
public final class BootstrapActivity extends Activity {
    private TextView status;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        int spacing = (int) (getResources().getDisplayMetrics().density * 24.0f);
        layout.setPadding(spacing, spacing, spacing, spacing);
        layout.setBackgroundColor(0xff080b10);

        TextView brand = new TextView(this);
        brand.setText("SPEED DREAMS");
        brand.setTextColor(0xfff5f7fa);
        brand.setTextSize(30);
        brand.setLetterSpacing(0.12f);
        brand.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        layout.addView(brand);

        TextView edition = new TextView(this);
        edition.setText("ANDROID EDITION  /  MOTORSPORT SIMULATION");
        edition.setTextColor(0xff8290a3);
        edition.setTextSize(11);
        edition.setLetterSpacing(0.10f);
        LinearLayout.LayoutParams editionParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT);
        editionParams.topMargin = (int) (spacing * 0.45f);
        layout.addView(edition, editionParams);

        status = new TextView(this);
        status.setTextColor(0xffd6dde7);
        status.setTextSize(14);
        status.setLetterSpacing(0.02f);
        status.setText("Preparing game data…");
        LinearLayout.LayoutParams statusParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT);
        statusParams.topMargin = spacing * 2;
        layout.addView(status, statusParams);

        ProgressBar progress = new ProgressBar(this, null,
            android.R.attr.progressBarStyleHorizontal);
        progress.setIndeterminate(true);
        progress.setProgressTintList(ColorStateList.valueOf(0xffff6847));
        progress.setProgressBackgroundTintList(ColorStateList.valueOf(0xff263140));
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            (int) (getResources().getDisplayMetrics().density * 4.0f));
        progressParams.topMargin = spacing;
        layout.addView(progress, progressParams);
        setContentView(layout);

        new Thread(() -> installRuntime()).start();
    }

    private void installRuntime() {
        File root = getFilesDir();
        File marker = new File(root, "speed-dreams-install-v1.complete");
        File data = new File(root, "speed-dreams-data");
        if (marker.isFile() && data.isDirectory()) {
            launchGame();
            return;
        }

        try {
            runOnUiThread(() -> status.setText("Installing game data…"));
            copyAssetTree("speed-dreams-data", data);
            File settings = new File(root, "settings");
            if (!settings.exists() && !settings.mkdirs()) {
                throw new IOException("Cannot create settings directory.");
            }
            if (!marker.createNewFile() && !marker.isFile()) {
                throw new IOException("Could not write installation marker.");
            }
            launchGame();
        } catch (IOException error) {
            runOnUiThread(() -> status.setText("Installation failed: " + error.getMessage()));
        }
    }

    private void launchGame() {
        runOnUiThread(() -> {
            Intent intent = new Intent(this, SpeedDreamsActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void copyAssetTree(String assetPath, File destination) throws IOException {
        String[] children = getAssets().list(assetPath);
        if (children != null && children.length > 0) {
            if (!destination.exists() && !destination.mkdirs()) {
                throw new IOException("Cannot create " + destination);
            }
            for (String child : children) {
                copyAssetTree(assetPath + "/" + child, new File(destination, child));
            }
            return;
        }

        File parent = destination.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Cannot create " + parent);
        }
        try (InputStream input = getAssets().open(assetPath);
             FileOutputStream output = new FileOutputStream(destination)) {
            byte[] buffer = new byte[64 * 1024];
            int count;
            while ((count = input.read(buffer)) != -1) {
                output.write(buffer, 0, count);
            }
            output.getFD().sync();
        }
    }
}

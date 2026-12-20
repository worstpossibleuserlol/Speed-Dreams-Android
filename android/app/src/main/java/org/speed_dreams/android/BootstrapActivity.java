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
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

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
        File marker = new File(root, "speed-dreams-install-v2.complete");
        File data = new File(root, "speed-dreams-data");
        if (marker.isFile() && data.isDirectory()) {
            launchGame();
            return;
        }

        try {
            File expansion = new File(getObbDir(), "main.1.org.speed_dreams.android.obb");
            if (!expansion.isFile()) {
                runOnUiThread(() -> status.setText(
                    "Game data is missing. Copy main.1.org.speed_dreams.android.obb to " +
                    getObbDir().getAbsolutePath() + " and reopen the game."));
                return;
            }
            runOnUiThread(() -> status.setText("Installing verified expansion data…"));
            extractExpansion(expansion, data);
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

    private void extractExpansion(File archive, File destination) throws IOException {
        File staging = new File(getFilesDir(), "speed-dreams-data.installing");
        deleteTree(staging);
        if (!staging.mkdirs()) throw new IOException("Cannot create staging directory.");
        String root = staging.getCanonicalPath() + File.separator;
        long totalBytes = 0;
        int entries = 0;
        try (ZipFile zip = new ZipFile(archive)) {
            Enumeration<? extends ZipEntry> items = zip.entries();
            Set<String> seenPaths = new HashSet<>();
            byte[] buffer = new byte[64 * 1024];
            while (items.hasMoreElements()) {
                ZipEntry entry = items.nextElement();
                if (++entries > 100000) throw new IOException("Expansion has too many entries.");
                String name = entry.getName();
                if (name.startsWith("/") || name.contains("..") || name.indexOf(92) >= 0
                    || name.indexOf(0) >= 0 || !seenPaths.add(name))
                    throw new IOException("Unsafe expansion path: " + name);
                String prefix = "speed-dreams-data/";
                if (!name.startsWith(prefix)) throw new IOException("Unexpected expansion root.");
                String relative = name.substring(prefix.length());
                if (relative.isEmpty()) continue;
                File target = new File(staging, relative);
                if (!target.getCanonicalPath().startsWith(root))
                    throw new IOException("Expansion path escapes data directory.");
                if (entry.isDirectory()) {
                    if (!target.isDirectory() && !target.mkdirs())
                        throw new IOException("Cannot create " + target);
                    continue;
                }
                long declared = entry.getSize();
                if (declared < 0 || declared > 2L * 1024 * 1024 * 1024)
                    throw new IOException("Invalid expansion entry size: " + name);
                totalBytes += declared;
                if (totalBytes > 20L * 1024 * 1024 * 1024)
                    throw new IOException("Expansion exceeds the 20 GiB safety limit.");
                File parent = target.getParentFile();
                if (parent != null && !parent.isDirectory() && !parent.mkdirs())
                    throw new IOException("Cannot create " + parent);
                CRC32 crc = new CRC32();
                try (InputStream input = zip.getInputStream(entry);
                     FileOutputStream output = new FileOutputStream(target)) {
                    long written = 0;
                    int count;
                    while ((count = input.read(buffer)) != -1) {
                        written += count;
                        if (written > declared) throw new IOException("Entry exceeds declared size.");
                        crc.update(buffer, 0, count);
                        output.write(buffer, 0, count);
                    }
                    if (written != declared) throw new IOException("Truncated expansion entry: " + name);
                    if (crc.getValue() != entry.getCrc())
                        throw new IOException("Expansion checksum mismatch: " + name);
                    output.getFD().sync();
                }
            }
        } catch (IOException error) {
            deleteTree(staging);
            throw error;
        }
        deleteTree(destination);
        if (!staging.renameTo(destination)) {
            deleteTree(staging);
            throw new IOException("Could not activate installed game data.");
        }
    }

    private void deleteTree(File file) {
        if (file == null || !file.exists()) return;
        File[] children = file.listFiles();
        if (children != null) for (File child : children) deleteTree(child);
        file.delete();
    }

}

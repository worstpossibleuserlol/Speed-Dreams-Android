package org.speed_dreams.android;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Enumeration;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import java.util.zip.CRC32;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/** First-run installer with verified background extraction and recoverable errors. */
public final class BootstrapActivity extends Activity {
    private TextView status;
    private TextView details;
    private ProgressBar progress;
    private Button retryButton;
    private Button copyPathButton;
    private volatile boolean installRunning = false;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        int spacing = dp(24);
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
        editionParams.topMargin = dp(10);
        layout.addView(edition, editionParams);

        View divider = new View(this);
        divider.setBackgroundColor(0xff263140);
        LinearLayout.LayoutParams dividerParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(1));
        dividerParams.topMargin = spacing;
        dividerParams.bottomMargin = spacing;
        layout.addView(divider, dividerParams);

        status = new TextView(this);
        status.setTextColor(0xfff5f7fa);
        status.setTextSize(15);
        status.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        status.setGravity(Gravity.CENTER);
        status.setText("Preparing game data…");
        layout.addView(status);

        details = new TextView(this);
        details.setTextColor(0xff9aa8ba);
        details.setTextSize(12);
        details.setGravity(Gravity.CENTER);
        details.setText("Verifying the expansion archive before installation.");
        LinearLayout.LayoutParams detailsParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT);
        detailsParams.topMargin = dp(10);
        layout.addView(details, detailsParams);

        progress = new ProgressBar(this, null,
            android.R.attr.progressBarStyleHorizontal);
        progress.setIndeterminate(false);
        progress.setMax(1000);
        progress.setProgress(0);
        progress.setProgressTintList(ColorStateList.valueOf(0xffff6847));
        progress.setProgressBackgroundTintList(ColorStateList.valueOf(0xff263140));
        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, dp(5));
        progressParams.topMargin = spacing;
        progressParams.bottomMargin = dp(8);
        layout.addView(progress, progressParams);

        retryButton = createActionButton("RETRY INSTALL", 0xffd84f35);
        retryButton.setVisibility(View.GONE);
        retryButton.setOnClickListener(view -> startInstall());
        layout.addView(retryButton, actionParams());

        copyPathButton = createActionButton("COPY OBB FOLDER", 0xff263140);
        copyPathButton.setVisibility(View.GONE);
        copyPathButton.setOnClickListener(view -> copyObbPath());
        LinearLayout.LayoutParams copyParams = actionParams();
        copyParams.topMargin = dp(8);
        layout.addView(copyPathButton, copyParams);

        setContentView(layout);
        startInstall();
    }

    private int dp(float value) {
        return (int)(getResources().getDisplayMetrics().density * value + 0.5f);
    }

    private Button createActionButton(String label, int backgroundColor) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextSize(12);
        button.setLetterSpacing(0.06f);
        button.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        button.setAllCaps(false);
        button.setTextColor(0xfff5f7fa);
        button.setBackgroundTintList(ColorStateList.valueOf(backgroundColor));
        return button;
    }

    private LinearLayout.LayoutParams actionParams() {
        return new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT);
    }

    private void startInstall() {
        if (installRunning)
            return;
        installRunning = true;
        retryButton.setEnabled(false);
        retryButton.setVisibility(View.GONE);
        copyPathButton.setVisibility(View.GONE);
        progress.setVisibility(View.VISIBLE);
        progress.setProgress(0);
        status.setText("Preparing game data…");
        details.setText("Verifying the expansion archive before installation.");
        Thread worker = new Thread(() -> {
            try {
                installRuntime();
            } finally {
                runOnUiThread(() -> {
                    installRunning = false;
                    if (retryButton.getVisibility() == View.VISIBLE)
                        retryButton.setEnabled(true);
                });
            }
        }, "speed-dreams-installer");
        worker.start();
    }

    private void installRuntime() {
        File root = getFilesDir();
        File marker = new File(root, "speed-dreams-install-v2.complete");
        File data = new File(root, "speed-dreams-data");
        if (marker.isFile() && hasCompleteGameData(data)) {
            launchGame();
            return;
        }

        try {
            File expansion = new File(getObbDir(), "main.1.org.speed_dreams.android.obb");
            if (!expansion.isFile()) {
                runOnUiThread(() -> {
                    status.setText("Game data package not found");
                    details.setText("Copy main.1.org.speed_dreams.android.obb into:\n" +
                        getObbDir().getAbsolutePath() +
                        "\nThen tap RETRY INSTALL.");
                    progress.setVisibility(View.GONE);
                    copyPathButton.setVisibility(View.VISIBLE);
                    retryButton.setVisibility(View.VISIBLE);
                    retryButton.setEnabled(true);
                });
                return;
            }

            runOnUiThread(() -> {
                status.setText("Installing verified game data");
                details.setText("Checking every file while extracting into private storage.");
            });
            extractExpansion(expansion, data);
            validateInstalledData(data);

            File settings = new File(root, "settings");
            if (!settings.exists() && !settings.mkdirs()) {
                throw new IOException("Cannot create settings directory.");
            }
            if (!marker.createNewFile() && !marker.isFile()) {
                throw new IOException("Could not write installation marker.");
            }
            runOnUiThread(() -> {
                progress.setProgress(1000);
                status.setText("Installation complete");
                details.setText("Starting Speed Dreams…");
            });
            launchGame();
        } catch (IOException error) {
            runOnUiThread(() -> {
                status.setText("Installation failed");
                details.setText(error.getMessage() == null
                    ? "The expansion archive could not be installed."
                    : error.getMessage());
                progress.setVisibility(View.GONE);
                retryButton.setVisibility(View.VISIBLE);
                retryButton.setEnabled(true);
            });
        }
    }

    private boolean hasCompleteGameData(File data) {
        if (data == null || !data.isDirectory())
            return false;
        final String[] required = {"cars", "tracks", "drivers", "config", "data"};
        for (String directory : required) {
            if (!new File(data, directory).isDirectory())
                return false;
        }
        return true;
    }

    private void validateInstalledData(File data) throws IOException {
        final String[] required = {"cars", "tracks", "drivers", "config", "data"};
        for (String directory : required) {
            if (!new File(data, directory).isDirectory())
                throw new IOException("Expansion is missing the required " + directory + "/ directory.");
        }
    }

    private void recoverPreviousInstall(File destination) throws IOException {
        File previous = new File(getFilesDir(), "speed-dreams-data.previous");
        if (!destination.exists() && previous.exists()) {
            if (!previous.renameTo(destination))
                throw new IOException("Could not restore the previous game-data directory.");
        } else if (destination.exists() && previous.exists()) {
            // A destination plus backup means the last staged directory was
            // already activated. Its stale backup is no longer required.
            deleteTree(previous);
        }
    }

    private void copyObbPath() {
        ClipboardManager clipboard =
            (ClipboardManager)getSystemService(CLIPBOARD_SERVICE);
        if (clipboard == null) {
            Toast.makeText(this, "Clipboard is unavailable.", Toast.LENGTH_SHORT).show();
            return;
        }
        String path = getObbDir().getAbsolutePath();
        clipboard.setPrimaryClip(ClipData.newPlainText("Speed Dreams OBB folder", path));
        Toast.makeText(this, "OBB folder path copied.", Toast.LENGTH_SHORT).show();
    }

    private String formatBytes(long bytes) {
        final double kib = 1024.0;
        final double mib = kib * 1024.0;
        final double gib = mib * 1024.0;
        if (bytes >= gib)
            return String.format(Locale.US, "%.2f GiB", bytes / gib);
        if (bytes >= mib)
            return String.format(Locale.US, "%.1f MiB", bytes / mib);
        if (bytes >= kib)
            return String.format(Locale.US, "%.0f KiB", bytes / kib);
        return bytes + " B";
    }

    private void updateInstallProgress(long completed, long expected) {
        final int value = expected <= 0 ? 1000
            : (int)Math.min(1000L, (completed * 1000L) / expected);
        final String message = formatBytes(completed) + " / " + formatBytes(expected);
        runOnUiThread(() -> {
            progress.setProgress(value);
            status.setText("Installing verified game data");
            details.setText(message + " written; checking per-file CRCs");
        });
    }

    private void launchGame() {
        runOnUiThread(() -> {
            Intent intent = new Intent(this, FestivalHubActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void extractExpansion(File archive, File destination) throws IOException {
        recoverPreviousInstall(destination);
        File previous = new File(getFilesDir(), "speed-dreams-data.previous");
        File staging = new File(getFilesDir(), "speed-dreams-data.installing");
        deleteTree(staging);
        if (!staging.mkdirs()) throw new IOException("Cannot create staging directory.");
        String root = staging.getCanonicalPath() + File.separator;
        long expectedTotalBytes = 0;
        int entries = 0;
        try (ZipFile zip = new ZipFile(archive)) {
            // Pre-scan sizes so the progress bar is based on actual payload bytes.
            Enumeration<? extends ZipEntry> scan = zip.entries();
            int scannedEntries = 0;
            while (scan.hasMoreElements()) {
                ZipEntry entry = scan.nextElement();
                if (++scannedEntries > 100000)
                    throw new IOException("Expansion has too many entries.");
                if (entry.isDirectory()) continue;
                long declared = entry.getSize();
                if (declared < 0 || declared > 2L * 1024 * 1024 * 1024)
                    throw new IOException("Invalid expansion entry size: " + entry.getName());
                expectedTotalBytes += declared;
                if (expectedTotalBytes > 20L * 1024 * 1024 * 1024)
                    throw new IOException("Expansion exceeds the 20 GiB safety limit.");
            }

            // Refuse the install before writing if private storage cannot
            // hold the expanded archive plus a small filesystem safety margin.
            final long safetyMarginBytes = 128L * 1024L * 1024L;
            final long availableBytes = staging.getUsableSpace();
            final long requiredBytes = expectedTotalBytes + safetyMarginBytes;
            if (availableBytes > 0 && availableBytes < requiredBytes) {
                throw new IOException("Not enough free storage. Need at least " +
                    formatBytes(requiredBytes) + "; available " + formatBytes(availableBytes) + ".");
            }

            Enumeration<? extends ZipEntry> items = zip.entries();
            Set<String> seenPaths = new HashSet<>();
            byte[] buffer = new byte[64 * 1024];
            long totalBytes = 0;
            long copiedBytes = 0;
            long lastProgressBytes = 0;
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
                        copiedBytes += count;
                        if (copiedBytes - lastProgressBytes >= 1024 * 1024) {
                            updateInstallProgress(copiedBytes, expectedTotalBytes);
                            lastProgressBytes = copiedBytes;
                        }
                    }
                    if (written != declared) throw new IOException("Truncated expansion entry: " + name);
                    if (crc.getValue() != entry.getCrc())
                        throw new IOException("Expansion checksum mismatch: " + name);
                    output.getFD().sync();
                }
                if (copiedBytes != lastProgressBytes) {
                    updateInstallProgress(copiedBytes, expectedTotalBytes);
                    lastProgressBytes = copiedBytes;
                }
            }
        } catch (IOException error) {
            deleteTree(staging);
            throw error;
        }
        // Validate the staged layout before replacing the current install.
        try {
            validateInstalledData(staging);
        } catch (IOException error) {
            deleteTree(staging);
            throw error;
        }

        final boolean hadPrevious = destination.exists();
        if (hadPrevious && !destination.renameTo(previous)) {
            deleteTree(staging);
            throw new IOException("Could not preserve the existing game-data directory.");
        }

        if (!staging.renameTo(destination)) {
            if (hadPrevious && !previous.renameTo(destination)) {
                throw new IOException("Activation failed; the previous game-data backup remains at " +
                    previous.getAbsolutePath());
            }
            deleteTree(staging);
            throw new IOException("Could not activate installed game data; previous data was restored.");
        }

        if (hadPrevious)
            deleteTree(previous);
    }

    private void deleteTree(File file) {
        if (file == null || !file.exists()) return;
        File[] children = file.listFiles();
        if (children != null) for (File child : children) deleteTree(child);
        file.delete();
    }
}

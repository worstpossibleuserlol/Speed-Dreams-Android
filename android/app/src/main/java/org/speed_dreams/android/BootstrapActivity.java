package org.speed_dreams.android;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;

/** First-run installer: extracts the packaged base data and native modules off the UI thread. */
public final class BootstrapActivity extends Activity {
    private TextView status;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(48, 48, 48, 48);
        layout.setBackgroundColor(0xff080b10);

        status = new TextView(this);
        status.setTextColor(0xfff2f4f8);
        status.setTextSize(18);
        status.setText("Preparing Speed Dreams…");
        layout.addView(status);

        ProgressBar progress = new ProgressBar(this);
        progress.setIndeterminate(true);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT);
        params.topMargin = 28;
        layout.addView(progress, params);
        setContentView(layout);

        new Thread(() -> installRuntime()).start();
    }

    private void installRuntime() {
        File root = getFilesDir();
        File marker = new File(root, "speed-dreams-install-v1.complete");
        File data = new File(root, "speed-dreams-data");
        File libs = new File(root, "speed-dreams-libs");
        if (marker.isFile() && data.isDirectory() && libs.isDirectory()) {
            launchGame();
            return;
        }

        try {
            runOnUiThread(() -> status.setText("Installing game data…"));
            copyAssetTree("speed-dreams-data", data);
            runOnUiThread(() -> status.setText("Installing engine modules…"));
            copyAssetTree("speed-dreams-libs", libs);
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

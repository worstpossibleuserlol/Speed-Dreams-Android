package org.speed_dreams.android;

import java.io.File;
import org.libsdl.app.SDLActivity;

/** SDL2 Android entry activity. SDL2 is statically linked into libmain.so. */
public final class SpeedDreamsActivity extends SDLActivity {
    @Override
    protected String[] getLibraries() {
        return new String[] { "main" };
    }

    @Override
    protected String[] getArguments() {
        File root = getFilesDir();
        File data = new File(new File(root, "speed-dreams-data"), "data");
        File libraries = new File(getApplicationInfo().nativeLibraryDir);
        File settings = new File(root, "settings");
        return new String[] {
            "--datadir", data.getAbsolutePath(),
            "--libdir", libraries.getAbsolutePath(),
            "--bindir", libraries.getAbsolutePath(),
            "--localdir", settings.getAbsolutePath()
        };
    }
}

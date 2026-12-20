package org.speed_dreams.android;

import org.libsdl.app.SDLActivity;

/** SDL2 Android entry activity. SDL2 is statically linked into libmain.so. */
public final class SpeedDreamsActivity extends SDLActivity {
    @Override
    protected String[] getLibraries() {
        return new String[] { "main" };
    }
}

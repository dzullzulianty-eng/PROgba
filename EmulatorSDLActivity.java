package com.gbapocketpro.engine;

import android.os.Bundle;
import android.view.WindowManager;
import org.libsdl.app.SDLActivity;

/** SDL activity that starts mGBA directly with the ROM copied by the launcher. */
public final class EmulatorSDLActivity extends SDLActivity {
    public static final String EXTRA_ROM_PATH = "com.gbapocketpro.extra.ROM_PATH";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        super.onCreate(savedInstanceState);
    }

    @Override
    protected String[] getArguments() {
        String romPath = getIntent() != null ? getIntent().getStringExtra(EXTRA_ROM_PATH) : null;
        if (romPath == null || romPath.trim().isEmpty()) {
            return new String[0];
        }
        return new String[] { romPath };
    }
}

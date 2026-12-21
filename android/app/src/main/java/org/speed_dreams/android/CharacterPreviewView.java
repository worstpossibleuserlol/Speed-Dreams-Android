package org.speed_dreams.android;

import android.content.Context;
import android.graphics.Color;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * Offline Three.js preview for the pinned Quaternius CC0 humanoid models.
 * It is a customization/crowd preview, not the Speed Dreams world renderer.
 */
public final class CharacterPreviewView extends WebView {
    private String character = "male";
    private int animation;
    private int reaction;
    private boolean crowdDemo;
    private boolean pageReady;
    private boolean released;
    private boolean modelReady;
    private Runnable previewReadyListener;

    public CharacterPreviewView(Context context) {
        super(context);
        WebSettings settings = getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(false);
        settings.setAllowFileAccessFromFileURLs(true);
        settings.setAllowUniversalAccessFromFileURLs(false);
        settings.setBlockNetworkLoads(true);
        setBackgroundColor(Color.rgb(10, 27, 41));
        setOverScrollMode(OVER_SCROLL_NEVER);
        setFocusable(false);
        setWebChromeClient(new WebChromeClient());
        addJavascriptInterface(new PreviewBridge(), "AndroidPreview");
        setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                pageReady = true;
                applyState();
            }
        });
        loadPreview();
    }

    public void setPreviewReadyListener(Runnable listener) {
        previewReadyListener = listener;
        if (modelReady && listener != null)
            post(listener);
    }

    private final class PreviewBridge {
        @JavascriptInterface
        public void onReady() {
            post(() -> {
                if (released) return;
                modelReady = true;
                if (previewReadyListener != null)
                    previewReadyListener.run();
            });
        }
    }

    public void setCharacter(String gender) {
        character = "female".equalsIgnoreCase(gender) ? "female" : "male";
        runPreviewCommand("setCharacter", "'" + character + "'");
    }

    /** 0 idle, 1 walk, 2 exit-vehicle preview, 3 run, 4 look around, 5 celebrate. */
    public void setAnimation(int value) {
        animation = Math.max(0, Math.min(5, value));
        runPreviewCommand("setAnimation", Integer.toString(animation));
    }

    /** Load the multi-character festival walkway scene. */
    public void setCrowdDemo(boolean enabled) {
        if (crowdDemo == enabled)
            return;
        crowdDemo = enabled;
        pageReady = false;
        modelReady = false;
        loadPreview();
    }

    /** 0 reset, 1 step aside, 2 annoyed near-miss response, 3 report to marshal. */
    public void setReaction(int value) {
        reaction = Math.max(0, Math.min(3, value));
        runPreviewCommand("setReaction", Integer.toString(reaction));
    }

    private void loadPreview() {
        if (released)
            return;
        String mode = crowdDemo ? "?mode=crowd" : "";
        loadUrl("file:///android_asset/character-preview.html" + mode);
    }

    private void applyState() {
        if (!pageReady || released)
            return;
        if (!crowdDemo) {
            runPreviewCommand("setCharacter", "'" + character + "'");
            runPreviewCommand("setAnimation", Integer.toString(animation));
        } else {
            runPreviewCommand("setReaction", Integer.toString(reaction));
        }
    }

    private void runPreviewCommand(String function, String argument) {
        if (!pageReady || released)
            return;
        evaluateJavascript(
            "if(window.FestivalPreview&&window.FestivalPreview." + function + ")" +
            "window.FestivalPreview." + function + "(" + argument + ");",
            null
        );
    }

    /** Release the WebView when the hub replaces its page. */
    public void release() {
        if (released)
            return;
        released = true;
        pageReady = false;
        modelReady = false;
        previewReadyListener = null;
        stopLoading();
        removeJavascriptInterface("AndroidPreview");
        setWebChromeClient(null);
        setWebViewClient(null);
        removeAllViews();
        destroy();
    }
}

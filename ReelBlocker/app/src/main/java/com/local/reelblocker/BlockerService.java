package com.local.reelblocker;

import android.accessibilityservice.AccessibilityService;
import android.content.SharedPreferences;
import android.graphics.Rect;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import android.widget.Toast;

import java.util.List;
import java.util.Locale;

/**
 * Watches ONLY Facebook, YouTube and Instagram (see res/xml/blocker_config.xml).
 * When a Reels / Shorts screen is detected, it presses Back.
 * It stores nothing except your on/off switches, and it has no internet permission.
 */
public class BlockerService extends AccessibilityService {

    private static final String FB = "com.facebook.katana";
    private static final String YT = "com.google.android.youtube";
    private static final String IG = "com.instagram.android";

    // YouTube Shorts player screens (stable view IDs).
    private static final String[] YT_SHORTS_IDS = {
            YT + ":id/reel_player_page_container",
            YT + ":id/reel_recycler",
            YT + ":id/reel_watch_player",
    };

    // Instagram Reels viewer screens (stable view IDs).
    private static final String[] IG_REELS_IDS = {
            IG + ":id/clips_viewer_view_pager",
            IG + ":id/clips_viewer_container",
    };

    // Facebook hides its view IDs, so we look for the "Reels" title instead.
    // If your Facebook is in another language, add that word here
    // (for example the Macedonian word Facebook uses for Reels).
    private static final String[] FB_REELS_WORDS = { "reels", "reel" };
    private static final String[] FB_VIDEO_TAB_WORDS = { "video" };

    private long lastBlock = 0;
    private long lastCheck = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (event == null || event.getPackageName() == null) return;
        String pkg = event.getPackageName().toString();

        long now = SystemClock.uptimeMillis();
        if (now - lastCheck < 200) return;          // don't check too often (battery)
        lastCheck = now;
        if (now - lastBlock < 1200) return;         // give Back time to work

        SharedPreferences prefs = getSharedPreferences(MainActivity.PREFS, MODE_PRIVATE);
        AccessibilityNodeInfo root = getRootInActiveWindow();
        if (root == null) return;

        boolean block = false;
        String what = "";

        if (pkg.equals(YT) && prefs.getBoolean(MainActivity.KEY_YT, true)) {
            block = hasAnyId(root, YT_SHORTS_IDS);
            what = "Shorts";
        } else if (pkg.equals(IG) && prefs.getBoolean(MainActivity.KEY_IG, true)) {
            block = hasAnyId(root, IG_REELS_IDS);
            what = "Reels";
        } else if (pkg.equals(FB) && prefs.getBoolean(MainActivity.KEY_FB, true)) {
            block = isFacebookReels(root, prefs.getBoolean(MainActivity.KEY_FB_VIDEO, true));
            what = "Reels";
        }

        if (block) {
            lastBlock = now;
            performGlobalAction(GLOBAL_ACTION_BACK);
            Toast.makeText(this, what + " blocked", Toast.LENGTH_SHORT).show();
        }
    }

    private boolean hasAnyId(AccessibilityNodeInfo root, String[] ids) {
        for (String id : ids) {
            List<AccessibilityNodeInfo> found = root.findAccessibilityNodeInfosByViewId(id);
            if (found != null) {
                for (AccessibilityNodeInfo n : found) {
                    if (n.isVisibleToUser()) return true;
                }
            }
        }
        return false;
    }

    // ---------- Facebook ----------

    private int screenHeight;
    private boolean sawTabBar;
    private boolean sawReelsTitle;
    private boolean sawSelectedVideoTab;

    private boolean isFacebookReels(AccessibilityNodeInfo root, boolean blockVideoTab) {
        screenHeight = getResources().getDisplayMetrics().heightPixels;
        sawTabBar = false;
        sawReelsTitle = false;
        sawSelectedVideoTab = false;
        walk(root, 0);

        // Full-screen Reels viewer: a "Reels" title at the top and the
        // main tab bar is hidden.
        if (sawReelsTitle && !sawTabBar) return true;
        // Optional: the "Video" tab (which is mostly Reels) is selected.
        return blockVideoTab && sawSelectedVideoTab;
    }

    private void walk(AccessibilityNodeInfo node, int depth) {
        if (node == null || depth > 40) return;

        String text = lower(node.getText());
        String desc = lower(node.getContentDescription());

        // Facebook's main tabs have descriptions like "Video, tab 3 of 6".
        if (desc.contains(", tab ") || (desc.contains("tab ") && desc.contains(" of "))) {
            sawTabBar = true;
            if (node.isSelected() && startsWithAny(desc, FB_VIDEO_TAB_WORDS)) {
                sawSelectedVideoTab = true;
            }
        } else if (node.isVisibleToUser()
                && (equalsAny(text, FB_REELS_WORDS) || equalsAny(desc, FB_REELS_WORDS))) {
            Rect r = new Rect();
            node.getBoundsInScreen(r);
            if (r.top < screenHeight * 0.15) sawReelsTitle = true;
        }

        for (int i = 0; i < node.getChildCount(); i++) {
            walk(node.getChild(i), depth + 1);
        }
    }

    private static String lower(CharSequence cs) {
        return cs == null ? "" : cs.toString().trim().toLowerCase(Locale.ROOT);
    }

    private static boolean equalsAny(String s, String[] words) {
        for (String w : words) if (s.equals(w)) return true;
        return false;
    }

    private static boolean startsWithAny(String s, String[] words) {
        for (String w : words) if (s.startsWith(w)) return true;
        return false;
    }

    @Override
    public void onInterrupt() { }
}

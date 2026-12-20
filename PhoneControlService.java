package com.skypilot.ai;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;

public class PhoneControlService extends AccessibilityService {
    private static PhoneControlService instance;
    public static PhoneControlService getInstance() { return instance; }
    @Override public void onServiceConnected() { super.onServiceConnected(); instance = this; }
    @Override public void onAccessibilityEvent(AccessibilityEvent event) { }
    @Override public void onInterrupt() { }
    public void goHome() { performGlobalAction(GLOBAL_ACTION_HOME); }
    public void goBack() { performGlobalAction(GLOBAL_ACTION_BACK); }
    public void openRecents() { performGlobalAction(GLOBAL_ACTION_RECENTS); }
    @Override public void onDestroy() { instance = null; super.onDestroy(); }
}

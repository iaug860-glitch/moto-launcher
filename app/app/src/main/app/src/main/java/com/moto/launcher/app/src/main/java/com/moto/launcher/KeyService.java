package com.moto.launcher;

import android.accessibilityservice.AccessibilityService;
import android.content.Intent;
import android.view.KeyEvent;
import android.view.accessibility.AccessibilityEvent;

public class KeyService extends AccessibilityService {

    private long downTime = 0;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
    }

    @Override
    public void onInterrupt() {
    }

    @Override
    protected boolean onKeyEvent(KeyEvent event) {
        int code = event.getKeyCode();
        if (code != KeyEvent.KEYCODE_VOLUME_UP && code != KeyEvent.KEYCODE_VOLUME_DOWN)
            return super.onKeyEvent(event);

        if (event.getAction() == KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
            downTime = System.currentTimeMillis();
            return true;
        }
        if (event.getAction() == KeyEvent.ACTION_UP) {
            long held = System.currentTimeMillis() - downTime;
            if (held > 600) {
                sendAction("SELECT");
            } else {
                sendAction(code == KeyEvent.KEYCODE_VOLUME_UP ? "UP" : "DOWN");
            }
            return true;
        }
        return true;
    }

    private void sendAction(String action) {
        Intent i = new Intent(this, MainActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        i.putExtra("key_action", action);
        startActivity(i);
    }
}

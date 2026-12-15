package com.sping.assistant;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.AccessibilityServiceInfo;
import android.os.Handler;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Toast;

public class SpingAssistantService extends AccessibilityService {

    private boolean isRunning = true;

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {
        if (!isRunning) return;

        AccessibilityNodeInfo rootNode = getRootInActiveWindow();
        if (rootNode == null) return;

        scanAndTriggerOrder(rootNode);
        rootNode.recycle();
    }

    private void scanAndTriggerOrder(AccessibilityNodeInfo node) {
        if (node == null) return;

        CharSequence text = node.getText();
        CharSequence desc = node.getContentDescription();

        String content = "";
        if (text != null) content = text.toString().toLowerCase();
        else if (desc != null) content = desc.toString().toLowerCase();

        // Bắt chuỗi đếm ngược hoặc nút nhận đơn
        if (content.contains("được nhận đơn sau") || content.contains("sau 3 giây") || content.contains("vuốt để nhận")) {
            performClickOnNode(node);
        }

        for (int i = 0; i < node.getChildCount(); i++) {
            AccessibilityNodeInfo child = node.getChild(i);
            if (child != null) {
                scanAndTriggerOrder(child);
                child.recycle();
            }
        }
    }

    private void performClickOnNode(AccessibilityNodeInfo node) {
        AccessibilityNodeInfo target = node;
        while (target != null) {
            if (target.isClickable()) {
                target.performAction(AccessibilityNodeInfo.ACTION_CLICK);
                Toast.makeText(this, "Đã tự động bắt đơn siêu tốc!", Toast.LENGTH_SHORT).show();
                break;
            }
            target = target.getParent();
        }
    }

    @Override
    public void onInterrupt() {
        isRunning = false;
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        AccessibilityServiceInfo info = new AccessibilityServiceInfo();
        info.eventTypes = AccessibilityEvent.TYPES_ALL_MASK;
        info.feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC;
        info.flags = AccessibilityServiceInfo.DEFAULT | AccessibilityServiceInfo.FLAG_RETRIEVE_WINDOW_CONTENT;
        info.notificationTimeout = 30;
        setServiceInfo(info);
        Toast.makeText(this, "Sping Assistant đã sẵn sàng!", Toast.LENGTH_SHORT).show();
    }
}

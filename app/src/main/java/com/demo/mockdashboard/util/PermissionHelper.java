package com.demo.mockdashboard.util;

import android.app.Activity;
import android.os.Build;

public class PermissionHelper {
    public static boolean ensureMediaAccess(Activity activity) {
        // ACTION_OPEN_DOCUMENT does not require storage permissions on API 19+.
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT;
    }
}

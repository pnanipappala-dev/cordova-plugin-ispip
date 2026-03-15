package com.ispip.security;

import android.app.ActivityManager;
import android.content.Context;
import android.os.Build;

import org.apache.cordova.*;
import org.json.JSONArray;

import java.util.List;

public class IsPIPPlugin extends CordovaPlugin {

    @Override
    public boolean execute(String action, JSONArray args, CallbackContext callbackContext) {

        if (action.equals("isPIPActive")) {

            cordova.getActivity().runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    try {
                        Context context = cordova.getActivity().getApplicationContext();
                        boolean pipDetected = isPipActive(context);
                        callbackContext.success(pipDetected ? 1 : 0);
                    } catch (Exception e) {
                        callbackContext.error("Error: " + e.getMessage());
                    }
                }
            });

            return true;
        }

        return false;
    }

    private boolean isPipActive(Context context) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

                ActivityManager am = (ActivityManager)
                        context.getSystemService(Context.ACTIVITY_SERVICE);

                if (am != null) {
                    String myPackage = context.getPackageName();

                    List<ActivityManager.AppTask> tasks = am.getAppTasks();

                    for (ActivityManager.AppTask task : tasks) {
                        ActivityManager.RecentTaskInfo info = task.getTaskInfo();

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                            if (info.isRunning &&
                                info.pictureInPictureParams != null &&
                                !info.baseActivity.getPackageName().equals(myPackage)) {
                                return true;
                            }
                        }
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }
}

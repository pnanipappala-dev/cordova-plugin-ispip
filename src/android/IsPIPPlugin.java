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

                    List<ActivityManager.RunningTaskInfo> tasks = am.getRunningTasks(10);

                    if (tasks != null) {
                        for (ActivityManager.RunningTaskInfo task : tasks) {

                            if (task.topActivity == null) continue;

                            String taskPackage = task.topActivity.getPackageName();

                            // Skip our own app
                            if (taskPackage.equals(myPackage)) continue;

                            // Check if this task is in PiP mode
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                if (task.isRunning && task.numActivities > 0) {
                                    // PiP tasks have exactly 1 activity and are visible
                                    if (task.numActivities == 1 && 
                                        task.topActivity != null) {
                                        return true;
                                    }
                                }
                            } else {
                                // Android 8 & 9 fallback
                                if (task.numActivities == 1) {
                                    return true;
                                }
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

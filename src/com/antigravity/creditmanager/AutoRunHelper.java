package com.antigravity.creditmanager;

import java.io.IOException;

public class AutoRunHelper {
    private static final String REG_KEY = "Software\\Microsoft\\Windows\\CurrentVersion\\Run";
    private static final String APP_NAME = "AntigravityCreditManager";

    public static void setAutoRun(boolean enable) {
        try {
            String javaPath = System.getProperty("java.home") + "\\bin\\javaw.exe";
            String jarPath = new java.io.File(App.class.getProtectionDomain().getCodeSource().getLocation().toURI()).getPath();
            String command = "\"" + javaPath + "\" -jar \"" + jarPath + "\"";

            if (enable) {
                Runtime.getRuntime().exec(new String[]{"reg", "add", "HKEY_CURRENT_USER\\" + REG_KEY, "/v", APP_NAME, "/t", "REG_SZ", "/d", command, "/f"});
            } else {
                Runtime.getRuntime().exec(new String[]{"reg", "delete", "HKEY_CURRENT_USER\\" + REG_KEY, "/v", APP_NAME, "/f"});
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

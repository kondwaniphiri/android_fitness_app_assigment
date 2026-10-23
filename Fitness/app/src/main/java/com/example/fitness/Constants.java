package com.example.fitness;

import android.os.Build;

public class Constants {

    public static final String ROOT_URL;

    static {
        // Detect common emulator indicators and choose the appropriate host mapping.
        boolean isEmulator = false;
        try {
            String fingerprint = Build.FINGERPRINT == null ? "" : Build.FINGERPRINT;
            String model = Build.MODEL == null ? "" : Build.MODEL;
            String product = Build.PRODUCT == null ? "" : Build.PRODUCT;
            if (fingerprint.startsWith("generic") || fingerprint.startsWith("unknown")
                    || model.contains("google_sdk") || model.contains("Emulator")
                    || product.contains("sdk") || product.contains("emulator")) {
                isEmulator = true;
            }
        } catch (Throwable t) {
            isEmulator = false;
        }

        if (isEmulator) {
            // Common emulator mappings to host machine's localhost
            // - Android Emulator (Android Studio): 10.0.2.2
            // - Genymotion emulator: 10.0.3.2
            // Try the most common first, other code (or the user) can override if needed.
            ROOT_URL = "http://10.0.2.2/api_endpoints/API_endpoint.php";
            // Note: if you use Genymotion or a custom emulator, change this to 10.0.3.2 or set up a reverse proxy.
        } else {
            // On a physical device you can forward the host port to the device (adb reverse) and use localhost:8080
            // If you prefer using the machine's LAN IP (e.g., 192.168.x.y), replace with that address.
            ROOT_URL = "http://127.0.0.1:8080/api_endpoints/API_endpoint.php";
        }
    }

}

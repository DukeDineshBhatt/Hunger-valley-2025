package my.dinesh.hungervalley;

import android.content.Context;
import android.util.Log;

import com.google.firebase.FirebaseApp;
import com.google.firebase.appcheck.BuildConfig;
import com.google.firebase.appcheck.FirebaseAppCheck;
import com.google.firebase.appcheck.debug.DebugAppCheckProviderFactory;
import com.google.firebase.appcheck.playintegrity.PlayIntegrityAppCheckProviderFactory;

public class MyApplication extends android.app.Application {

    private static final String TAG = "HungerValley_APP";
    private static Context context;

    public static Context getContext() {
        return context;
    }

    @Override
    public void onCreate() {
        super.onCreate();

        Log.e(TAG, "==========================================");
        Log.e(TAG, "APPLICATION STARTED - MyApplication.onCreate()");
        Log.e(TAG, "==========================================");

        FirebaseApp.initializeApp(this);
        Log.e(TAG, "Firebase initialized");

        FirebaseAppCheck firebaseAppCheck = FirebaseAppCheck.getInstance();

        // Use Debug provider for development/testing
        if (BuildConfig.DEBUG) {
            Log.e(TAG, "DEBUG MODE: Using Debug App Check Provider");
            firebaseAppCheck.installAppCheckProviderFactory(
                    DebugAppCheckProviderFactory.getInstance()
            );
            Log.e(TAG, "Debug App Check Provider installed successfully");
        } else {
            Log.e(TAG, "PRODUCTION MODE: Using Play Integrity Provider");
            firebaseAppCheck.installAppCheckProviderFactory(
                    PlayIntegrityAppCheckProviderFactory.getInstance()
            );
        }

        context = getApplicationContext();
        Log.e(TAG, "Application context saved");
        Log.e(TAG, "==========================================");
    }
}
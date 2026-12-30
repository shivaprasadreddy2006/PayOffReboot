package com.dhruvtej.payoff;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.view.View;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

public class ValuePassHelper extends Application {
    public View onTopView;
    public static volatile boolean accessibilityEnabled = false;
    private static SharedPreferences encryptedTransactionPrefs;

    public static synchronized SharedPreferences getEncryptedTransactionPrefs(Context context) {
        if (encryptedTransactionPrefs == null) {
            try {
                Context appContext = context.getApplicationContext();
                MasterKey masterKey = new MasterKey.Builder(appContext)
                        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                        .build();
                encryptedTransactionPrefs = EncryptedSharedPreferences.create(
                        appContext,
                        "TRANSACTION_DATA_ENCRYPTED",
                        masterKey,
                        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
                );
            } catch (Exception e) {
                throw new RuntimeException("Failed to initialize encrypted transaction preferences", e);
            }
        }
        return encryptedTransactionPrefs;
    }

    void setOnTopView(View onTopView){
        this.onTopView = onTopView;
    }

    View getOnTopView(){
        return onTopView;
    }
}

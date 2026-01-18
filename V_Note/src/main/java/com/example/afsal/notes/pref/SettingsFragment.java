package com.example.afsal.notes.pref;

import android.os.Bundle;
import androidx.preference.PreferenceFragmentCompat;
import com.example.afsal.notes.R;

public class SettingsFragment extends PreferenceFragmentCompat {
    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.pref_general, rootKey);
    }
}
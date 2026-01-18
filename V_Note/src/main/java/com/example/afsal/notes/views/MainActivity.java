package com.example.afsal.notes.views;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import androidx.preference.PreferenceManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import androidx.appcompat.app.AppCompatActivity;
import android.util.Log;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.content.IntentFilter;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.view.KeyEvent;
import android.os.Handler;
import android.os.Looper;
import android.os.Build;

import com.example.afsal.notes.kiosk.KioskPreferences;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import com.example.afsal.notes.R;
import com.example.afsal.notes.controller.NoteController;
import com.example.afsal.notes.model.Note;
import com.example.afsal.notes.pref.SettingsActivity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainActivity extends AppCompatActivity implements ListView.OnItemClickListener {

    public static final String KEY = "NOTE_KEY";
    public static final int NEW_NOTE = 100;
    public static final int DELETE_ID = 1010;
    public static final int SHARE_ID = 1011;
    public static final String DATA = "NOTE_DATA";
    public static final int UPDATE_NOTE = 101;

    long currentNote;
    ListView listHolder;
    ArrayAdapter adapter;
    Map<String, String> noteMap;
    List<String> noteListVals;
    List<String> noteListKeys;
    NoteController dataHandeler;

    private KioskPreferences kioskPrefs;
    private BroadcastReceiver systemDialogsReceiver;
    private Handler uiHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_first_act);

        dataHandeler = new NoteController(this);
        listHolder = findViewById(R.id.listView);
        listHolder.setOnItemClickListener(this);

        noteMap = dataHandeler.getAllNotes();
        noteListVals = new ArrayList<>(noteMap.values());
        noteListKeys = new ArrayList<>(noteMap.keySet());

        adapter = new ArrayAdapter<>(getBaseContext(), R.layout.list_lay, noteListVals);
        listHolder.setAdapter(adapter);

        registerForContextMenu(listHolder);

        FloatingActionButton fab = findViewById(R.id.fab);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                createNewNote();
            }
        });

        handleIncomingData();

        SharedPreferences myPrefs = PreferenceManager.getDefaultSharedPreferences(this);
        Boolean fullRequest = myPrefs.getBoolean("full_screen_switch", false);
        if (fullRequest) {
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                    WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }

        // Initialize kiosk preferences and enable guest immersive UI if enabled
        kioskPrefs = new KioskPreferences(this);
        if (kioskPrefs.isGuestMode()) {
            enableGuestImmersiveMode();
            registerSystemDialogsReceiver();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Re-apply guest immersive mode in case system UI reappeared
        if (kioskPrefs != null && kioskPrefs.isGuestMode()) {
            enableGuestImmersiveMode();
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus && kioskPrefs != null && kioskPrefs.isGuestMode()) {
            enableGuestImmersiveMode();
        }
    }

    /**
     * Enable immersive full-screen guest UI: hide status and navigation bars.
     */
    private void enableGuestImmersiveMode() {
        // For Android R and later prefer WindowInsetsController, but to keep compatibility
        // use the legacy flags which work back to KITKAT.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            );
        } else {
            getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                    WindowManager.LayoutParams.FLAG_FULLSCREEN);
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setNavigationBarColor(android.graphics.Color.TRANSPARENT);
            getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);
        }
    }

    private void registerSystemDialogsReceiver() {
        if (systemDialogsReceiver != null) return;

        systemDialogsReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(android.content.Context context, android.content.Intent intent) {
                if (intent == null) return;
                String action = intent.getAction();
                if (Intent.ACTION_CLOSE_SYSTEM_DIALOGS.equals(action)) {
                    String reason = intent.getStringExtra("reason");
                    // Reasons: "homekey", "recentapps", "lock", "globalactions"
                    if (reason != null && kioskPrefs != null && kioskPrefs.isGuestMode()) {
                        if ("homekey".equals(reason) || "recentapps".equals(reason) || "globalactions".equals(reason)) {
                            Log.d("MainActivity", "SYSTEM DIALOG BLOCKED: " + reason);
                            // Re-open the app after a small delay to let system settle
                            uiHandler.postDelayed(() -> bringAppToFront(), 250);
                        }
                    }
                }
            }
        };

        IntentFilter filter = new IntentFilter(Intent.ACTION_CLOSE_SYSTEM_DIALOGS);
        // From Android 13 (TIRAMISU) the OS requires new receiver-export flags for dynamic receivers.
        // To remain compatible with projects compiled against older SDKs, resolve the flag at runtime
        // via reflection instead of referencing Context.RECEIVER_NOT_EXPORTED at compile time.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            try {
                int flag = 0;
                try {
                    java.lang.reflect.Field f = android.content.Context.class.getField("RECEIVER_NOT_EXPORTED");
                    flag = f.getInt(null);
                } catch (Exception e) {
                    // Field not available on this compile/runtime - leave flag 0
                    flag = 0;
                }

                // Try to invoke the 3-arg registerReceiver(Context, IntentFilter, int) via reflection
                try {
                    java.lang.reflect.Method m = Context.class.getMethod("registerReceiver", BroadcastReceiver.class, IntentFilter.class, int.class);
                    m.invoke(this, systemDialogsReceiver, filter, flag);
                } catch (NoSuchMethodException nsme) {
                    // Fallback to the older 2-arg call
                    registerReceiver(systemDialogsReceiver, filter);
                }
            } catch (Exception e) {
                // If anything goes wrong, fall back to the two-arg registration
                registerReceiver(systemDialogsReceiver, filter);
            }
        } else {
            registerReceiver(systemDialogsReceiver, filter);
        }
    }

    private void unregisterSystemDialogsReceiver() {
        if (systemDialogsReceiver != null) {
            try {
                unregisterReceiver(systemDialogsReceiver);
            } catch (IllegalArgumentException ignored) {
            }
            systemDialogsReceiver = null;
        }
    }

    private void bringAppToFront() {
        try {
            Intent i = new Intent(this, MainActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(i);
        } catch (Exception e) {
            Log.e("MainActivity", "Failed to bring app to front", e);
        }
    }

    @Override
    public void onUserLeaveHint() {
        super.onUserLeaveHint();
        // This is commonly called when user presses Home or switches apps
        if (kioskPrefs != null && kioskPrefs.isGuestMode()) {
            Log.d("MainActivity", "onUserLeaveHint - attempting to keep app in front");
            uiHandler.postDelayed(() -> bringAppToFront(), 300);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (kioskPrefs != null && kioskPrefs.isGuestMode()) {
            // Try to reopen app quickly if it loses focus
            uiHandler.postDelayed(() -> bringAppToFront(), 400);
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (kioskPrefs != null && kioskPrefs.isGuestMode()) {
            uiHandler.postDelayed(() -> bringAppToFront(), 500);
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterSystemDialogsReceiver();
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (kioskPrefs != null && kioskPrefs.isGuestMode()) {
            int keyCode = event.getKeyCode();
            // Block recent apps, back, and volume keys while guest mode is active
            if (keyCode == KeyEvent.KEYCODE_APP_SWITCH
                    || keyCode == KeyEvent.KEYCODE_BACK
                    || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN
                    || keyCode == KeyEvent.KEYCODE_VOLUME_UP
                    || keyCode == KeyEvent.KEYCODE_HOME) {
                Log.d("MainActivity", "Blocked hardware key: " + keyCode);
                return true; // consume
            }
        }
        return super.dispatchKeyEvent(event);
    }

    private void handleIncomingData() {
        Intent intent = getIntent();
        String action = intent.getAction();
        String type = intent.getType();
        if (Intent.ACTION_SEND.equals(action) && type != null) {
            if ("text/plain".equals(type)) {
                String sharedText = intent.getStringExtra(Intent.EXTRA_TEXT);
                if (sharedText != null) {
                    createNewNote(sharedText);
                }
            }
        }
    }

    public void createNewNote() {
        Intent newIntent = new Intent(getBaseContext(), NewNote.class);
        Note note = dataHandeler.getNewNoteObject();
        newIntent.putExtra(KEY, note.getKey());
        newIntent.putExtra(DATA, "");
        startActivityForResult(newIntent, NEW_NOTE);
    }

    public void createNewNote(String data) {
        Intent newIntent = new Intent(getBaseContext(), NewNote.class);
        Note note = dataHandeler.getNewNoteObject();
        newIntent.putExtra(KEY, note.getKey());
        newIntent.putExtra(DATA, data);
        startActivityForResult(newIntent, NEW_NOTE);
    }

    @Override
    public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
        Note tempNote = new Note();
        tempNote.setData(noteListVals.get(position));
        tempNote.setKey(noteListKeys.get(position));

        Intent newIntent = new Intent(getBaseContext(), NewNote.class);
        newIntent.putExtra(KEY, tempNote.getKey());
        newIntent.putExtra(DATA, tempNote.getData());
        startActivityForResult(newIntent, UPDATE_NOTE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK)
            switch (requestCode) {
                case NEW_NOTE:
                    String key = data.getStringExtra(NewNote.KEY_ID);
                    String value = data.getStringExtra(NewNote.DATA_ID);
                    Log.d("LOG", "Back From NEW_NOTE Activity --- " + data);
                    Note note = dataHandeler.getNewNoteObject();
                    note.setKey(key);
                    note.setData(value);
                    dataHandeler.addNewNote(note);
                    Toast.makeText(this, "Note Saved", Toast.LENGTH_SHORT).show();
                    Refresh();
                    break;
                case UPDATE_NOTE:
                    key = data.getStringExtra(NewNote.KEY_ID);
                    value = data.getStringExtra(NewNote.DATA_ID);
                    Log.d("LOG", "Back From UPDATE Activity --- " + data);
                    note = dataHandeler.getNewNoteObject();
                    note.setKey(key);
                    note.setData(value);
                    dataHandeler.addNewNote(note);
                    Toast.makeText(this, "Note Updated", Toast.LENGTH_SHORT).show();
                    Refresh();
                    break;
            }
        else
            Toast.makeText(this, "Note Discarded", Toast.LENGTH_LONG).show();

    }

    private void Refresh() {
        noteMap = dataHandeler.getAllNotes();
        adapter = new ArrayAdapter<>(getBaseContext(), R.layout.list_lay, new ArrayList(noteMap.values()));
        noteListKeys.clear();
        noteListVals.clear();
        noteListVals = new ArrayList<>(noteMap.values());
        noteListKeys = new ArrayList<>(noteMap.keySet());
        listHolder.setAdapter(adapter);
        adapter.notifyDataSetChanged();
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        currentNote = ((AdapterView.AdapterContextMenuInfo) menuInfo).id;
        menu.add(0, DELETE_ID, 0, "Delete");
        menu.add(0, SHARE_ID, 1, "Share");
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case DELETE_ID:
                int location = (int) currentNote;
                Log.d("LOG", "Item to delete - KEY - " + noteListKeys.get(location) + " - VAL - " + noteListVals.get(location));
                Note deleteNote = new Note();
                deleteNote.setData(noteListVals.get(location));
                deleteNote.setKey(noteListKeys.get(location));
                dataHandeler.deleteNote(deleteNote);
                Toast.makeText(getBaseContext(), "Note Deleted", Toast.LENGTH_SHORT).show();
                Refresh();
                break;
            case SHARE_ID:
                location = (int) currentNote;
                Intent share = new Intent(Intent.ACTION_SEND);
                share.setType("text/plain");
                share.putExtra(Intent.EXTRA_TEXT, noteListVals.get(location));
                startActivity(Intent.createChooser(share, "Share Note With "));
        }
        return true;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.basic_menu, menu);
        
        // Add Guest Mode Settings option for admin
        Intent intent = getIntent();
        boolean isAdmin = intent.getBooleanExtra("IS_ADMIN", false);
        if (isAdmin) {
            menu.add(0, 9999, 0, "Guest Mode Settings");
        }
        
        return true;
    }
    
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 9999) {
            // Launch Guest Mode Settings
            Intent intent = new Intent(this, com.example.afsal.notes.kiosk.AdminSettingsActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    public void loadPreferences(MenuItem item) {
        Intent intent = new Intent(this, SettingsActivity.class);
        startActivity(intent);
    }

    /**
     * Test method to demonstrate Android 15 background launch restrictions
     * Add this to the menu to test background launch behavior
     */
    public void testBackgroundLaunch(MenuItem item) {
        Intent serviceIntent = new Intent(this, com.example.afsal.notes.test.BackgroundLaunchTestService.class);
        startService(serviceIntent);
        Toast.makeText(this, "Test started! Put app in background within 5 seconds", Toast.LENGTH_LONG).show();
    }

    /**
     * Enhanced test for ALL Android 15 restrictions including PendingIntent
     */
    public void testEnhancedBackgroundLaunch(MenuItem item) {
        Intent serviceIntent = new Intent(this, com.example.afsal.notes.test.BackgroundLaunchTestService.class);
        startService(serviceIntent);
        Toast.makeText(this, "Enhanced test started! Put app in background NOW!\nTests run at 5s, 10s, 15s intervals", Toast.LENGTH_LONG).show();
    }

    /**
     * PendingIntent test using AlarmManager - the REAL Android 15 test
     */
    public void testPendingIntentBackgroundLaunch(MenuItem item) {
        com.example.afsal.notes.test.PendingIntentBackgroundTest.scheduleTests(this);
    }

    /**
     * FORCE FAILURE TEST: Try to trigger Android 15 restriction
     */
    public void testForceBackgroundLaunchFailure(MenuItem item) {
        Intent serviceIntent = new Intent(this, com.example.afsal.notes.test.ForceBackgroundLaunchFailure.class);
        startService(serviceIntent);
    }

    /**
     * EXTREME TEST: Kill app then try to launch
     */
    public void testKillAppAndLaunch(MenuItem item) {
        com.example.afsal.notes.test.KillAppAndLaunchTest.scheduleAndKillApp(this);
    }

    /**
     * TEST: PendingIntent blocking without opt-in
     */
    public void testPendingIntentBlocking(MenuItem item) {
        com.example.afsal.notes.test.PendingIntentBlockingTest.scheduleTest(this);
    }

    /**
     * PURE THREAD TEST: Should actually trigger the restriction!
     */
    public void testPureBackgroundThread(MenuItem item) {
        Intent serviceIntent = new Intent(this, com.example.afsal.notes.test.PureBackgroundThreadTest.class);
        startService(serviceIntent);
    }
}

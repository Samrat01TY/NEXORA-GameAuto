package com.nexora.gameauto.automatch;

import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.ArrayList;
import java.util.List;

public class AutoMatchPositionManager {
    private static final String PREFS_NAME = "nexora_auto_match_positions";
    private static final String KEY_POSITIONS = "positions";
    private static final String KEY_VISIBLE_SLOTS = "visible_slots";
    public static final int MAX_SLOTS = 10;

    private final SharedPreferences preferences;
    private final List<AutoMatchPosition> positions = new ArrayList<>();

    public AutoMatchPositionManager(Context context) {
        preferences = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        load();
    }

    public synchronized int getVisibleSlotCount() {
        return Math.max(1, Math.min(MAX_SLOTS,
                preferences.getInt(KEY_VISIBLE_SLOTS, 1)));
    }

    public synchronized boolean addSlot() {
        int count = getVisibleSlotCount();
        if (count >= MAX_SLOTS) return false;
        preferences.edit().putInt(KEY_VISIBLE_SLOTS, count + 1).apply();
        return true;
    }

    public synchronized List<AutoMatchPosition> getPositions() {
        return new ArrayList<>(positions);
    }

    public synchronized AutoMatchPosition getPosition(int slotNumber) {
        if (slotNumber < 1 || slotNumber > MAX_SLOTS) return null;
        return positions.get(slotNumber - 1);
    }

    public synchronized boolean savePosition(
            int slotNumber, String name, float x, float y) {
        AutoMatchPosition position = getPosition(slotNumber);
        if (position == null) return false;

        position.setName(name);
        position.setX(x);
        position.setY(y);
        position.setSaved(true);
        save();
        return true;
    }

    public synchronized void updatePosition(int slotNumber, float x, float y) {
        AutoMatchPosition position = getPosition(slotNumber);
        if (position == null) return;
        position.setX(x);
        position.setY(y);
        save();
    }

    public synchronized void resetPosition(int slotNumber) {
        AutoMatchPosition position = getPosition(slotNumber);
        if (position == null) return;

        position.setName("");
        position.setX(0.5f);
        position.setY(0.5f);
        position.setSaved(false);
        save();
    }

    private void load() {
        positions.clear();
        for (int i = 1; i <= MAX_SLOTS; i++) {
            positions.add(new AutoMatchPosition(i));
        }

        String raw = preferences.getString(KEY_POSITIONS, null);
        if (raw == null) return;

        try {
            JSONArray array = new JSONArray(raw);
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                int slot = item.optInt("slot", -1);
                AutoMatchPosition position = getPosition(slot);
                if (position == null) continue;

                position.setName(item.optString("name", ""));
                position.setX((float) item.optDouble("x", 0.5));
                position.setY((float) item.optDouble("y", 0.5));
                position.setSaved(item.optBoolean("saved", false));
            }
        } catch (Exception ignored) {
            positions.clear();
            for (int i = 1; i <= MAX_SLOTS; i++) {
                positions.add(new AutoMatchPosition(i));
            }
        }
    }

    private synchronized void save() {
        JSONArray array = new JSONArray();
        try {
            for (AutoMatchPosition position : positions) {
                JSONObject item = new JSONObject();
                item.put("slot", position.getSlotNumber());
                item.put("name", position.getName());
                item.put("x", position.getX());
                item.put("y", position.getY());
                item.put("saved", position.isSaved());
                array.put(item);
            }
            preferences.edit().putString(KEY_POSITIONS, array.toString()).apply();
        } catch (Exception ignored) {
        }
    }
}

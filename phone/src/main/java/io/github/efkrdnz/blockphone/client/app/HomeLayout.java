package io.github.efkrdnz.blockphone.client.app;

import io.github.efkrdnz.blockphone.client.api.PhoneApp;
import io.github.efkrdnz.blockphone.client.api.PhoneApps;
import io.github.efkrdnz.blockphone.client.settings.PhoneSettings;
import io.github.efkrdnz.blockphone.BlockPhone;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import net.minecraft.util.Identifier;

/**
 * Which apps are on the home screen and in what order, saved in the phone settings. Apps
 * from a newly installed mod are added at the end once; apps the player removed stay off,
 * and apps of a mod that is gone are skipped (and come back if the mod does).
 */
public final class HomeLayout {
    private HomeLayout() {
    }

    public static List<PhoneApp> apps() {
        List<String> home = sync();
        return home.stream().map(id -> PhoneApps.get(Identifier.tryParse(id))).filter(Objects::nonNull)
                .filter(PhoneApp::available).toList();
    }

    public static boolean contains(PhoneApp app) {
        return sync().contains(app.id().toString());
    }

    public static void add(PhoneApp app) {
        List<String> home = sync();
        if (!home.contains(app.id().toString())) {
            home.add(app.id().toString());
            PhoneSettings.save();
        }
    }

    public static void remove(PhoneApp app) {
        if (app.removable() && sync().remove(app.id().toString())) {
            PhoneSettings.save();
        }
    }

    /** Moves {@code app} to {@code index} among the apps shown on the home screen. */
    public static void move(PhoneApp app, int index) {
        List<PhoneApp> shown = new ArrayList<>(apps());
        if (!shown.remove(app)) {
            return;
        }
        shown.add(Math.max(0, Math.min(index, shown.size())), app);
        List<String> home = sync();
        // Keep apps of missing mods and locked apps, after the ones shown.
        List<String> hidden = home.stream().filter(id -> {
            PhoneApp a = PhoneApps.get(Identifier.tryParse(id));
            return a == null || !a.available();
        }).toList();
        home.clear();
        shown.forEach(a -> home.add(a.id().toString()));
        home.addAll(hidden);
        PhoneSettings.save();
    }

    /** The saved home list, with apps never seen before added to it. */
    private static List<String> sync() {
        PhoneSettings.Data data = PhoneSettings.get();
        boolean changed = false;
        if (data.home == null) {
            data.home = new ArrayList<>();
            changed = true;
        }
        // BlockPhone's own apps first, then addons in the order they registered.
        List<PhoneApp> all = new ArrayList<>(PhoneApps.all());
        all.sort(Comparator.comparing(app -> !app.id().getNamespace().equals(BlockPhone.MOD_ID)));
        for (PhoneApp app : all) {
            if (!app.available()) {
                // Not "seen" yet: added to the home screen once it is unlocked.
                continue;
            }
            String id = app.id().toString();
            if (!data.known.contains(id)) {
                data.known.add(id);
                if (!data.home.contains(id)) {
                    data.home.add(id);
                }
                changed = true;
            } else if (!app.removable() && !data.home.contains(id)) {
                data.home.add(id);
                changed = true;
            }
        }
        if (changed) {
            PhoneSettings.save();
        }
        return data.home;
    }
}

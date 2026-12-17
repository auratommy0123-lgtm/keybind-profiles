package dev.keybindprofiles;

import dev.keybindprofiles.mixin.KeyBindsScreenAccessor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class ProfileBar {
    private static String selected;
    private static Screen barScreen;

    public static void build(KeyBindsScreen screen, HeaderAndFooterLayout layout, Screen parent) {
        Minecraft client = Minecraft.getInstance();
        if (!Profiles.exists(Profiles.DEFAULT)) Profiles.save(Profiles.DEFAULT, false);
        if (selected == null || !Profiles.list().contains(selected)) selected = Profiles.active();

        barScreen = screen;
        layout.setHeaderHeight(56);
        LinearLayout column = LinearLayout.vertical().spacing(4);
        column.defaultCellSetting().alignHorizontallyCenter();
        column.addChild(new StringWidget(screen.getTitle(), client.font));
        column.addChild(row(screen, parent));
        layout.addToHeader(column);
    }

    /** True if this screen already shows the full profile row. */
    public static boolean hasRow(Screen screen) {
        return screen == barScreen;
    }

    /** The profile controls. screen is null when they're shown away from Key Binds. */
    static LinearLayout row(KeyBindsScreen screen, Screen parent) {
        Minecraft client = Minecraft.getInstance();
        if (!Profiles.exists(Profiles.DEFAULT)) Profiles.save(Profiles.DEFAULT, false);
        if (selected == null || !Profiles.list().contains(selected)) selected = Profiles.active();
        LinearLayout row = LinearLayout.horizontal().spacing(3);

        Button delete = Button.builder(Component.literal("X"), b -> confirm(parent,
            "Delete profile \"" + selected + "\"?", () -> {
                Profiles.delete(selected);
                selected = Profiles.active();
            })).width(20).build();

        Button selector = row.addChild(Button.builder(label(), b -> {
            List<String> names = Profiles.list();
            int step = client.hasShiftDown() ? names.size() - 1 : 1;
            selected = names.get((names.indexOf(selected) + step) % names.size());
            b.setMessage(label());
            delete.active = !Profiles.DEFAULT.equals(selected);
        }).width(130).build());

        row.addChild(Button.builder(Component.literal("Load"), b -> {
            boolean ok = Profiles.load(selected);
            if (ok && screen != null) {
                ((KeyBindsScreenAccessor) screen).keybindprofiles$getList().resetMappingAndUpdateButtons();
                screen.selectedKey = null;
            }
            if (ok) selector.setMessage(label());
            b.setMessage(Component.literal(ok ? "Loaded" : "Failed"));
        }).width(50).build());

        row.addChild(Button.builder(Component.literal("Save"), b -> {
            // Ask before overwriting a profile that isn't the one in use.
            if (!selected.equals(Profiles.active())) {
                confirm(parent, "Overwrite \"" + selected + "\" with your current keys?", () -> {
                    if (Profiles.save(selected, false)) Profiles.setActive(selected);
                });
                return;
            }
            b.setMessage(Component.literal(Profiles.save(selected, false) ? "Saved" : "Failed"));
        }).width(50).build());

        row.addChild(Button.builder(Component.literal("New"), b ->
            client.gui.setScreen(new NewProfileScreen(parent))).width(40).build());

        delete.active = !Profiles.DEFAULT.equals(selected);
        row.addChild(delete);
        return row;
    }

    static void select(String name) {
        selected = name;
    }

    /** Opens a fresh Key Binds screen so every label is current. */
    static void reopen(Screen parent) {
        Minecraft client = Minecraft.getInstance();
        client.gui.setScreen(new KeyBindsScreen(parent, client.options));
    }

    private static void confirm(Screen parent, String question, Runnable action) {
        Minecraft.getInstance().gui.setScreen(new ConfirmScreen(yes -> {
            if (yes) action.run();
            reopen(parent);
        }, Component.literal("Keybind Profiles"), Component.literal(question)));
    }

    private static Component label() {
        return Component.literal(selected + (selected.equals(Profiles.active()) ? " (in use)" : ""));
    }
}

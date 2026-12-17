package dev.keybindprofiles;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class NewProfileScreen extends Screen {
    private final Screen parent;
    private boolean vanillaDefaults;
    private String typed = "";

    public NewProfileScreen(Screen parent) {
        super(Component.literal("New Keybind Profile"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = height / 2 - 60;
        addRenderableWidget(new StringWidget(x, y, 200, 12, title, font));
        EditBox box = new EditBox(font, x, y + 18, 200, 20, Component.literal("Profile name"));
        box.setMaxLength(32);
        box.setValue(typed);
        addRenderableWidget(box);
        StringWidget error = addRenderableWidget(
            new StringWidget(x - 50, y + 92, 300, 12, Component.empty(), font));

        addRenderableWidget(Button.builder(startLabel(), b -> {
            vanillaDefaults = !vanillaDefaults;
            b.setMessage(startLabel());
        }).bounds(x, y + 42, 200, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Create"), b -> {
            String name = box.getValue().trim();
            String problem = Profiles.validate(name);
            if (problem == null && !Profiles.save(name, vanillaDefaults)) problem = "Couldn't write the file";
            if (problem != null) {
                error.setMessage(Component.literal(problem));
                return;
            }
            // Current keys are already in use; vanilla defaults need Load first.
            if (!vanillaDefaults) Profiles.setActive(name);
            ProfileBar.select(name);
            ProfileBar.reopen(parent);
        }).bounds(x, y + 68, 98, 20).build());

        addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> onClose())
            .bounds(x + 102, y + 68, 98, 20).build());

        box.setResponder(text -> typed = text);
        setInitialFocus(box);
    }

    private Component startLabel() {
        return Component.literal("Start from: " + (vanillaDefaults ? "Vanilla defaults" : "Current keys"));
    }

    @Override
    public void onClose() {
        ProfileBar.reopen(parent);
    }
}

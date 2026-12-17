package dev.keybindprofiles;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Used when another mod has replaced the Key Binds layout. */
public class ProfileScreen extends Screen {
    private final Screen parent;

    public ProfileScreen(Screen parent) {
        super(Component.literal("Keybind Profiles"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        LinearLayout column = LinearLayout.vertical().spacing(10);
        column.defaultCellSetting().alignHorizontallyCenter();
        column.addChild(new StringWidget(title, font));
        column.addChild(ProfileBar.row(null, parent));
        column.addChild(Button.builder(Component.literal("Done"), b -> onClose()).width(150).build());
        column.arrangeElements();
        column.setPosition((width - column.getWidth()) / 2, (height - column.getHeight()) / 2);
        column.visitWidgets(this::addRenderableWidget);
    }

    @Override
    public void onClose() {
        ProfileBar.reopen(parent);
    }
}

package dev.keybindprofiles.mixin;

import dev.keybindprofiles.ProfileBar;
import dev.keybindprofiles.ProfileScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Adds a corner button when the full row couldn't be added (e.g. with Controlling).
@Mixin(Screen.class)
public abstract class ScreenMixin {
    @Shadow
    protected abstract <T extends GuiEventListener & Renderable & NarratableEntry> T addRenderableWidget(T widget);

    @Unique
    private Button keybindprofiles$button;

    @Inject(method = {"init(II)V", "rebuildWidgets"}, at = @At("TAIL"))
    private void keybindprofiles$corner(CallbackInfo ci) {
        Screen self = (Screen) (Object) this;
        if (!(self instanceof KeyBindsScreen) || ProfileBar.hasRow(self)) return;
        if (keybindprofiles$button != null && self.children().contains(keybindprofiles$button)) return;
        // The Controls screen is where Done on Key Binds should end up.
        Screen parent = ((OptionsSubScreenAccessor) self).keybindprofiles$getLastScreen();
        keybindprofiles$button = addRenderableWidget(Button.builder(Component.literal("Profiles"),
            b -> Minecraft.getInstance().gui.setScreen(new ProfileScreen(parent)))
            .bounds(4, 4, 56, 20).build());
    }
}

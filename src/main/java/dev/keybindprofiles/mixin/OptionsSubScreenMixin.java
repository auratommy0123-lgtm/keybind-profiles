package dev.keybindprofiles.mixin;

import dev.keybindprofiles.ProfileBar;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.client.gui.screens.options.controls.KeyBindsScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// addTitle lives in the parent class, so we hook it there and only act on Key Binds.
@Mixin(OptionsSubScreen.class)
public abstract class OptionsSubScreenMixin {
    @Shadow @Final public HeaderAndFooterLayout layout;
    @Shadow @Final protected Screen lastScreen;

    @Inject(method = "addTitle", at = @At("HEAD"), cancellable = true)
    private void keybindprofiles$header(CallbackInfo ci) {
        if ((Object) this instanceof KeyBindsScreen screen) {
            ProfileBar.build(screen, layout, lastScreen);
            ci.cancel();
        }
    }
}

package peakeordevelopment.peakeorclient.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import peakeordevelopment.peakeorclient.systems.modules.Modules;
import peakeordevelopment.peakeorclient.systems.modules.render.ItemHighlight;

@Mixin(SlotWidget.class)
public abstract class SlotWidgetMixin {
    @Shadow
    public abstract Slot slot();

    @Inject(method = "extractWidgetRenderState", at = @At("HEAD"))
    private void peakeor$highlight(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        int color = Modules.get().get(ItemHighlight.class).getColor(slot().getItem());
        if (color == -1) return;
        SlotWidget widget = (SlotWidget) (Object) this;
        int x = widget.getX() + 1;
        int y = widget.getY() + 1;
        graphics.fill(x, y, x + 16, y + 16, color);
    }

    @ModifyReturnValue(method = "showTooltipWithItemInHand", at = @At("RETURN"))
    private boolean peakeor$showContainedItemTooltip(boolean original) {
        return original || slot().getItem().getTooltipImage().orElse(null) instanceof ClientTooltipComponent component
            && component.showTooltipWithItemInHand();
    }
}

package fi.fastrail.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {

    @Shadow private int rightClickDelay;
    @Shadow public LocalPlayer player;

    /**
     * startUseItem() sets rightClickDelay = 4 on every right-click.
     * After it has run, reset it to 0 if the player holds rails or a TNT minecart.
     */
    @Inject(method = "startUseItem", at = @At("RETURN"))
    private void fastrail$removeDelay(CallbackInfo ci) {
        if (this.player == null) return;
        if (fastrail$isFast(this.player.getItemInHand(InteractionHand.MAIN_HAND))
                || fastrail$isFast(this.player.getItemInHand(InteractionHand.OFF_HAND))) {
            this.rightClickDelay = 0;
        }
    }

    private static boolean fastrail$isFast(ItemStack stack) {
        return !stack.isEmpty()
                && (stack.is(ItemTags.RAILS) || stack.is(Items.TNT_MINECART));
    }
}

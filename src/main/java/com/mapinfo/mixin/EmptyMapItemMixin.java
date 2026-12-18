package com.mapinfo.mixin;

import com.mapinfo.MapCreationContext;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EmptyMapItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Recuerda quién usa el mapa vacío mientras el juego crea el mapa lleno. */
@Mixin(EmptyMapItem.class)
public class EmptyMapItemMixin {

    @Inject(method = "use", at = @At("HEAD"))
    private void mapinfo$begin(Level level, Player player, InteractionHand hand,
                               CallbackInfoReturnable<InteractionResult> cir) {
        if (player instanceof ServerPlayer serverPlayer) {
            MapCreationContext.CURRENT = serverPlayer;
        }
    }

    @Inject(method = "use", at = @At("RETURN"))
    private void mapinfo$end(Level level, Player player, InteractionHand hand,
                             CallbackInfoReturnable<InteractionResult> cir) {
        MapCreationContext.CURRENT = null;
    }
}

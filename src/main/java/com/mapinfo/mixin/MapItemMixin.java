package com.mapinfo.mixin;

import com.mapinfo.MapCreationContext;
import com.mapinfo.MapInfo;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(MapItem.class)
public class MapItemMixin extends Item {

    public MapItemMixin(Item.Properties properties) {
        super(properties);
    }

    /** Servidor: al crearse un mapa por un jugador, guardar creador y coordenadas. */
    @Inject(method = "create", at = @At("RETURN"))
    private static void mapinfo$stampCreator(ServerLevel level, int x, int z, byte scale,
                                             boolean trackingPosition, boolean unlimitedTracking,
                                             CallbackInfoReturnable<ItemStack> cir) {
        ServerPlayer player = MapCreationContext.CURRENT;
        if (player != null) {
            MapInfo.stampCreated(cir.getReturnValue(), player);
        }
    }

    /** Cliente: datos para el tooltip (solo se usa al pasar el cursor sobre el item). */
    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        return Optional.of(MapInfo.read(stack));
    }
}

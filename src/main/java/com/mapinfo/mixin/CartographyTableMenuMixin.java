package com.mapinfo.mixin;

import com.mapinfo.MapInfo;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CartographyTableMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Detecta cuando la mesa de cartografía ofrece una COPIA de un mapa. */
@Mixin(CartographyTableMenu.class)
public class CartographyTableMenuMixin {

    @Inject(method = "slotsChanged", at = @At("TAIL"))
    private void mapinfo$markDuplicate(Container container, CallbackInfo ci) {
        AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;

        // Slot 0 = mapa, slot 1 = papel/cristal/mapa vacío, slot 2 = resultado.
        ItemStack result = menu.getSlot(2).getItem();
        ItemStack second = menu.getSlot(1).getItem();

        if (result.is(Items.FILLED_MAP) && result.getCount() == 2 && second.is(Items.MAP)) {
            MapInfo.markPendingDuplicate(result);
        }
    }
}

package me.sshcrack.mc_talking.item;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
/*? if neoforge {*/
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomModelData;
/*?}*/
/*? if >=26 {*/
/*import java.util.List;
*//*?}*/

/** Switches a talking device between its idle and its active model. */
public final class TalkingDeviceModel {
    private TalkingDeviceModel() {
    }

    public static void setActive(ItemStack stack, boolean active) {
        /*? if forge {*/
        /*stack.getOrCreateTag().putInt("CustomModelData", active ? 1 : 0);
        *//*?} elif >=26 {*/
        /*stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(active ? 1F : 0F), List.of(), List.of(), List.of()));
        *//*?} else {*/
        stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(active ? 1 : 0));
        /*?}*/
    }

    /** Shows the idle model on every talking device in the inventory. */
    public static void deactivateAll(Inventory inventory) {
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.getItem() instanceof CitizenTalkingDevice) setActive(stack, false);
        }
    }
}

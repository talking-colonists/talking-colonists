package me.sshcrack.mc_talking.item;

import me.sshcrack.mc_talking.client.HandbookWindow;
import net.minecraft.world.InteractionHand;
/*? if >=26 {*/
/*import net.minecraft.world.InteractionResult;
*//*?} else {*/
import net.minecraft.world.InteractionResultHolder;
/*?}*/
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** The Colony Handbook: opens a window with one chapter per feature (Talking Colonists and its addons). */
public class ColonyHandbookItem extends Item {
    public ColonyHandbookItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    /*? if >=26 {*/
    /*@Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        openOnClient(level);
        return InteractionResult.SUCCESS;
    }
    *//*?} else {*/
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        openOnClient(level);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }
    /*?}*/

    private static void openOnClient(Level level) {
        // The guides are registered on the client too, so the window needs nothing from the server.
        if (level.isClientSide()) HandbookWindow.openHandbook();
    }
}

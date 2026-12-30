package me.sshcrack.mc_talking.manager.prompt;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
/*? if >=26 {*/
/*import net.minecraft.world.entity.ai.attributes.Attributes;
*//*?} else {*/
import net.minecraft.world.item.ArmorItem;
/*?}*/
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** How the player a citizen talks to looks to them: health and armour, e.g. "wounded (8/20 HP), no armor". */
public final class PlayerStateViews {
    private PlayerStateViews() {
    }

    public static @Nullable String describe(@Nullable ServerPlayer speakingTo) {
        if (speakingTo == null) {
            return null;
        }
        float health = speakingTo.getHealth();
        float maxHealth = speakingTo.getMaxHealth();
        int armorValue = speakingTo.getArmorValue();
        StringBuilder ps = new StringBuilder();
        float healthPct = health / Math.max(1.0f, maxHealth);
        if (healthPct > 0.75f) ps.append("healthy");
        else if (healthPct > 0.50f) ps.append("lightly wounded");
        else if (healthPct > 0.25f) ps.append("wounded");
        else ps.append("severely injured");
        ps.append(" (").append(Math.round(health)).append("/").append(Math.round(maxHealth)).append(" HP)");
        if (armorValue > 0) {
            int wornPieces = 0;
            float bestToughness = 0;
            String bestArmorName = "";
            EquipmentSlot[] toCheck = {
                    EquipmentSlot.HEAD,
                    EquipmentSlot.CHEST,
                    EquipmentSlot.LEGS,
                    EquipmentSlot.FEET
            };
            for (EquipmentSlot slot : toCheck) {
                ItemStack itemStack = speakingTo.getItemBySlot(slot);
                if (itemStack.isEmpty())
                    continue;
                float toughness = armorToughness(itemStack, slot);
                if (toughness >= 0) {
                    if (toughness > bestToughness) {
                        bestToughness = toughness;
                        bestArmorName = itemStack.getDisplayName().getString();
                    }
                    wornPieces++;
                }
            }
            ps.append(", wearing ").append(wornPieces).append(" armor pieces");
            if (!bestArmorName.isEmpty())
                ps.append(String.format(" (best: %s)", bestArmorName));
        } else {
            ps.append(", no armor");
        }
        return ps.toString();
    }

    /** The toughness of a worn armor piece, or -1 if the item is not armor. */
    private static float armorToughness(ItemStack stack, EquipmentSlot slot) {
        /*? if >=26 {*/
        /*boolean[] armor = {false};
        double[] toughness = {0};
        stack.forEachModifier(slot, (attribute, modifier) -> {
            if (attribute.is(Attributes.ARMOR)) armor[0] = true;
            else if (attribute.is(Attributes.ARMOR_TOUGHNESS)) toughness[0] += modifier.amount();
        });
        return armor[0] ? (float) toughness[0] : -1;
        *//*?} else {*/
        return stack.getItem() instanceof ArmorItem armor ? armor.getToughness() : -1;
        /*?}*/
    }
}

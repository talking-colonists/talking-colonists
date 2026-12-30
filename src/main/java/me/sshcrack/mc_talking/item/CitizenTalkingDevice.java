package me.sshcrack.mc_talking.item;

import me.sshcrack.mc_talking.util.NbtCompat;
import me.sshcrack.mc_talking.util.PlayerCompat;
import com.minecolonies.api.entity.citizen.AbstractEntityCitizen;
import com.minecolonies.core.entity.visitor.VisitorCitizen;
import me.sshcrack.mc_talking.api.conversation.ConversationKind;
import me.sshcrack.mc_talking.internal.api.ConversationRuleRuntime;
import me.sshcrack.mc_talking.ConversationManager;
import me.sshcrack.mc_talking.McTalkingVoicechatPlugin;
import me.sshcrack.mc_talking.internal.audio.VoicechatAccess;
import net.minecraft.ChatFormatting;
/*? if forge {*/
/*import net.minecraft.nbt.CompoundTag;
 *//*?}*/
/*? if neoforge {*/
import net.minecraft.core.component.DataComponents;
/*?}*/
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
/*? if >=26 {*/
/*import net.minecraft.world.InteractionResult;
*//*?} else {*/
import net.minecraft.world.InteractionResultHolder;
/*?}*/
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
/*? if neoforge {*/
import net.minecraft.world.item.component.CustomData;
/*?}*/
/*? if >=26 {*/
/*import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.component.TooltipDisplay;
*//*?}*/
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
/*? if forge {*/
/*import org.jetbrains.annotations.Nullable;
 *//*?}*/

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import me.sshcrack.mc_talking.config.McTalkingConfig;

public class CitizenTalkingDevice extends Item {
    private static final double MODEL_UPDATE_CHANCE = 0.25D;
    /*? if forge {*/
    /*private static final String TAG_TALKING_PLAYER = "talkingPlayer";
    *//*?}*/

    public CitizenTalkingDevice(Item.Properties properties) {
        /*? if forge {*/
        /*super(properties.stacksTo(1));
         *//*?}*/
        /*? if neoforge {*/
        super(properties.stacksTo(1).component(DataComponents.CUSTOM_DATA, CustomData.EMPTY));
        /*?}*/
    }

    @Nullable
    private UUID getUuidFromItem(ItemStack stack) {
        /*? if forge {*/
        /*CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(TAG_TALKING_PLAYER))
            return null;

        return tag.getUUID(TAG_TALKING_PLAYER);
        *//*?}*/
        /*? if neoforge {*/
        var stackData = stack.get(DataComponents.CUSTOM_DATA);
        if (stackData == null)
            return null;

        var comp = stackData.copyTag();
        if (!comp.contains("talkingPlayer"))
            return null;

        /*? if >=26 {*/
        /*return comp.read("talkingPlayer", net.minecraft.core.UUIDUtil.CODEC).orElse(null);
        *//*?} else {*/
        return comp.getUUID("talkingPlayer");
        /*?}*/
        /*?}*/
    }

    @Override
    public boolean isFoil(@NotNull ItemStack stack) {
        UUID uuid = getUuidFromItem(stack);
        if (uuid == null) {
            return false;
        }

        return ConversationManager.isPlayerInConversation(uuid);
    }

    private void appendTooltip(Consumer<Component> tooltip) {
        tooltip.accept(Component.translatable("item.mc_talking.talking_device.tooltip")
                .withStyle(ChatFormatting.GRAY));
    }

    /*? if forge {*/

	/*@Override
	public void appendHoverText(ItemStack pStack, @Nullable Level pLevel, List<Component> tooltipComponents, TooltipFlag pIsAdvanced) {
	 appendTooltip(tooltipComponents::add);
	 super.appendHoverText(pStack, pLevel, tooltipComponents, pIsAdvanced);
	}

    *//*?}*/

    /*? if >=26 {*/
    /*@Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull TooltipDisplay display,
                                @NotNull Consumer<Component> tooltip, @NotNull TooltipFlag tooltipFlag) {
        appendTooltip(tooltip);
        super.appendHoverText(stack, context, display, tooltip, tooltipFlag);
    }
    *//*?} elif neoforge {*/
    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context, @NotNull List<Component> tooltipComponents,
                                @NotNull TooltipFlag tooltipFlag) {
        appendTooltip(tooltipComponents::add);
        super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
    }
    /*?}*/

    /*? if >=26 {*/
    /*@Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull ServerLevel level, @NotNull Entity entity, @Nullable EquipmentSlot slot) {
        super.inventoryTick(stack, level, entity, slot);
        updateModel(stack);
    }
    *//*?} else {*/
    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull Level level, @NotNull Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        updateModel(stack);
    }
    /*?}*/

    private void updateModel(ItemStack stack) {
        if (java.util.concurrent.ThreadLocalRandom.current().nextDouble() > MODEL_UPDATE_CHANCE) return;
        UUID uuid = getUuidFromItem(stack);
        TalkingDeviceModel.setActive(stack, uuid != null && ConversationManager.isPlayerInConversation(uuid));
    }

    /*? if >=26 {*/
    /*@Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        endConversationOnServer(level, player);
        return InteractionResult.SUCCESS;
    }
    *//*?} else {*/
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        endConversationOnServer(level, player);
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }
    /*?}*/

    private static void endConversationOnServer(Level level, Player player) {
        if (!level.isClientSide() && ConversationManager.isPlayerInConversation(player.getUUID())) {
            ConversationManager.endConversation(player.getUUID(), false);
            PlayerCompat.showActionBar((ServerPlayer) player, Component.translatable("mc_talking.conversation_ended"));
        }
    }

    @Override
    public boolean onLeftClickEntity(@NotNull ItemStack stack, @NotNull Player player, @NotNull Entity entity) {
        if (!(entity instanceof AbstractEntityCitizen citizen)) {
            return false; // Allow normal attack behavior for non-citizens
        }

        if (player.level().isClientSide()) {
            return true; // Prevent attack on client side
        }

        if (entity instanceof VisitorCitizen
                && !ConversationRuleRuntime.addonsAllowVisitor(citizen, ConversationKind.PLAYER)) {
            player.sendSystemMessage(
                    Component.translatable("mc_talking.invalid_on_visitor")
                            .withStyle(ChatFormatting.RED)
            );

            return true; // Prevent attack on visitors
        }

        ServerPlayer serverPlayer = (ServerPlayer) player;
        UUID playerId = serverPlayer.getUUID();
        LivingEntity current = ConversationManager.getActiveEntityForPlayer(playerId);
        if (current != null && current.getUUID().equals(citizen.getUUID())) {
            ConversationManager.endConversation(playerId, false);
            PlayerCompat.showActionBar(serverPlayer, Component.translatable("mc_talking.conversation_ended"));
            return true;
        }
        // Check if API key is set
        if (!McTalkingConfig.hasGeminiApiKey()) {
            serverPlayer.sendSystemMessage(
                    Component.translatable("mc_talking.no_key")
                            .withStyle(ChatFormatting.RED)
            );
            return true; // Still prevent attack
        }

        if (!ConversationManager.canCitizenSpeak(citizen, true)) {
            serverPlayer.sendSystemMessage(
                    Component.translatable("mc_talking.talking_device.error.citizen_not_available")
                            .withStyle(ChatFormatting.RED)
            );

            return true; // Prevent attack on sleeping citizens
        }

        // Check if voice chat API is initialized
        if (!VoicechatAccess.isReady()) {
            serverPlayer.sendSystemMessage(
                    Component.translatable("mc_talking.talking_device.error.voice_chat_not_initialized")
                            .withStyle(ChatFormatting.RED)
            );
            return true; // Still prevent attack
        }

        if (McTalkingVoicechatPlugin.shouldDisableColoniesTicks(serverPlayer)) {
            serverPlayer.sendSystemMessage(
                    Component.translatable("mc_talking.talking_device.error.voice_chat_disabled")
                            .withStyle(ChatFormatting.RED)
            );

            return true;
        }

        // Use the centralized startConversation method. Do not update the item or
        // show a success message if the configured AI capacity is currently full.
        if (!ConversationManager.startPlayerConversation(serverPlayer, citizen)) {
            return true;
        }

        /*? if forge {*/
        /*CompoundTag tag = stack.getOrCreateTag();
        tag.putUUID(TAG_TALKING_PLAYER, playerId);
        *//*?}*/
        /*? if neoforge {*/

        var compD = stack.get(DataComponents.CUSTOM_DATA);
        if (compD == null) {
            compD = CustomData.EMPTY;
        }

        var comp = compD.copyTag();
        NbtCompat.putUuid(comp, "talkingPlayer", playerId);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(comp));
        /*?}*/
        TalkingDeviceModel.setActive(stack, true);

        serverPlayer.sendSystemMessage(
                Component.translatable("mc_talking.talking_device.started_conversation", citizen.getName())
                        .withStyle(ChatFormatting.GREEN)
        );

        citizen.getNavigation().stop();
        citizen.getLookControl().setLookAt(player);

        return true; // Prevent normal attack behavior
    }
}

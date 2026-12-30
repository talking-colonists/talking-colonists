package me.sshcrack.mc_talking.item;

import com.minecolonies.api.entity.citizen.AbstractEntityCitizen;
import me.sshcrack.mc_talking.conversations.CitizenConversation;
import me.sshcrack.mc_talking.network.AiStatus;
import me.sshcrack.mc_talking.util.AiStatusHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
/*? if >=26 {*/
/*import net.minecraft.world.InteractionResult;
*//*?} else {*/
import net.minecraft.world.InteractionResultHolder;
/*?}*/
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import me.sshcrack.mc_talking.config.McTalkingConfig;

public class ConversationCreatorDevice extends Item {
    public ConversationCreatorDevice(Properties properties) {
        super(properties.stacksTo(1));
    }

    private final Set<AbstractEntityCitizen> conversationParticipants = new HashSet<>();

    @Override
    public boolean onLeftClickEntity(@NotNull ItemStack stack, @NotNull Player player, @NotNull Entity entity) {
        if (!(entity instanceof AbstractEntityCitizen citizen)) {
            return false; // Allow normal attack behavior for non-citizens
        }

        if (player.level().isClientSide()) {
            return true; // Prevent attack on client side
        }

        conversationParticipants.add(citizen);
        player.sendSystemMessage(Component.translatable("mc_talking.conversation_creator.added_citizen", citizen.getName()).withStyle(ChatFormatting.GREEN));

        return true; // Prevent normal attack behavior
    }

    @Override
    public boolean onDroppedByPlayer(@NotNull ItemStack item, @NotNull Player player) {
        conversationParticipants.clear();

        return true;
    }

    /*? if >=26 {*/
    /*@NotNull
    @Override
    public InteractionResult use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand usedHand) {
        startConversation(level, player);
        return InteractionResult.PASS;
    }
    *//*?} else {*/
    @NotNull
    @Override
    public InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand usedHand) {
        startConversation(level, player);
        return InteractionResultHolder.pass(player.getItemInHand(usedHand));
    }
    /*?}*/

    private void startConversation(Level level, Player player) {
        if (level.isClientSide()) return;

        if (!McTalkingConfig.INSTANCE.instance().enableCitizenToCitizenConversation) {
            player.sendSystemMessage(Component.translatable("mc_talking.conversation_creator.c2c_disabled").withStyle(ChatFormatting.RED));
            return;
        }

        List<AbstractEntityCitizen> participants = new ArrayList<>(conversationParticipants);
        var conversation = new CitizenConversation(player.level().getServer(), participants);
        conversation.performConversation();

        player.sendSystemMessage(Component.translatable("mc_talking.conversation_creator.started_conversation", participants.size()).withStyle(ChatFormatting.GREEN));
        conversation.setOnStateChanged(newState -> {
            AiStatus newStatus = switch (newState) {
                case GENERATING -> AiStatus.THINKING;
                case PLAYING_AUDIO -> AiStatus.IN_CONVERSATION;
                case ENDED -> AiStatus.NONE;
            };

            for (AbstractEntityCitizen participant : participants) {
                AiStatusHelper.setAiStatusSynced(participant, newStatus);
            }
        });
    }
}

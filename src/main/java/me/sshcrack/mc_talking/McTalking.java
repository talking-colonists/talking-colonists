package me.sshcrack.mc_talking;

import com.mojang.logging.LogUtils;
import me.sshcrack.mc_talking.client.ConfigScreenOpener;
import me.sshcrack.mc_talking.config.McTalkingConfig;
import me.sshcrack.mc_talking.listener.ColonyEventSubscriber;
import me.sshcrack.mc_talking.manager.tools.AITools;
import me.sshcrack.mc_talking.manager.DefaultCitizenPromptProvider;
import me.sshcrack.mc_talking.internal.prompt.PromptRuntime;
import me.sshcrack.mc_talking.network.AiStatusPayload;
import me.sshcrack.mc_talking.network.TalkToCitizenPayload;
import me.sshcrack.mc_talking.registry.ModItems;
import net.minecraft.server.level.ServerPlayer;
/*? if forge {*/
/*import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
*//*?}*/
/*? if neoforge {*/
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
/*?}*/
/*? if neoforge && <26 {*/
import net.neoforged.neoforge.network.handling.DirectionalPayloadHandler;
/*?}*/
import org.slf4j.Logger;

/**
 * Main mod class for McTalking - a mod that enables citizens in MineColonies
 * to talk using AI voice chat.
 */
@Mod(McTalking.MODID)
public class McTalking {
    @SuppressWarnings("SpellCheckingInspection")
    public static final String MODID = "mc_talking";
    public static final Logger LOGGER = LogUtils.getLogger();

    /*? if forge {*/
    /*public McTalking() {
        initialize();

        ModLoadingContext.get().registerExtensionPoint(
                ConfigScreenHandler.ConfigScreenFactory.class,
                () -> new ConfigScreenHandler.ConfigScreenFactory((client, parent) -> ConfigScreenOpener.screen(parent))
        );

        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        MinecraftForge.EVENT_BUS.register(new ServerEventHandler());
        ModItems.register(modEventBus);
        modEventBus.addListener(net.minecraftforge.eventbus.api.EventPriority.NORMAL, this::onCommonSetup);
    }
    *//*?}*/

    /*? if neoforge {*/
    public McTalking(IEventBus modEventBus, ModContainer modContainer) {
        initialize();

        ModLoadingContext.get().registerExtensionPoint(
                IConfigScreenFactory.class,
                () -> (client, parent) -> ConfigScreenOpener.screen(parent)
        );

        NeoForge.EVENT_BUS.register(new ServerEventHandler());
        ModItems.register(modEventBus);
        modEventBus.addListener(this::registerPayloadHandlers);
        modEventBus.addListener(FMLCommonSetupEvent.class, this::onCommonSetup);
    }
    /*?}*/

    private void initialize() {
        PromptRuntime.installDefaultProvider(new DefaultCitizenPromptProvider());
        AITools.register();
        McTalkingConfig.loadConfig();
        AiStatusPayload.registerMessages();
        TalkToCitizenPayload.registerMessages();
    }

    private void onCommonSetup(final FMLCommonSetupEvent event) {
        ColonyEventSubscriber.register();
    }


    /*? if neoforge {*/
    public void registerPayloadHandlers(final RegisterPayloadHandlersEvent event) {
        final var registrar = event.registrar("2");
        /*? if >=26 {*/
        /*registrar.playToClient(AiStatusPayload.TYPE, AiStatusPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> McTalkingClient.updateConversation(payload.citizen(), payload.status(), payload.partner())));
        *//*?} else {*/
        registrar.playToClient(AiStatusPayload.TYPE, AiStatusPayload.STREAM_CODEC, new DirectionalPayloadHandler<>(
                (payload, ctx) -> ctx.enqueueWork(() -> McTalkingClient.updateConversation(payload.citizen(), payload.status(), payload.partner())),
                (a, b) -> {
                }
        ));
        /*?}*/
        registrar.playToServer(TalkToCitizenPayload.TYPE, TalkToCitizenPayload.STREAM_CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer sender) {
                        TalkToCitizenPayload.handleOnServer(sender, payload.citizenEntityId());
                    }
                }));
    }
    /*?}*/
}

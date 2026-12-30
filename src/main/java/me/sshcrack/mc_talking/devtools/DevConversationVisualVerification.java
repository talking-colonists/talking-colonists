package me.sshcrack.mc_talking.devtools;

import com.minecolonies.api.client.render.modeltype.CitizenModel;
/*? if >=26 {*/
/*import com.minecolonies.api.client.render.modeltype.CitizenRenderState;
*//*?}*/
import com.minecolonies.api.entity.citizen.AbstractEntityCitizen;
import com.minecolonies.core.entity.citizen.EntityCitizen;
import me.sshcrack.mc_talking.McTalking;
import me.sshcrack.mc_talking.McTalkingClient;
import me.sshcrack.mc_talking.config.McTalkingConfig;
import me.sshcrack.mc_talking.network.AiStatus;
import me.sshcrack.mc_talking.util.AiStatusHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.block.Blocks;

import java.io.File;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/** Real renderer regression checks and screenshots, confined to disposable auto-quit worlds. */
public final class DevConversationVisualVerification {
    private DevConversationVisualVerification() {}

    public static void prepare(MinecraftServer server, EntityCitizen serverCitizen) throws Exception {
        if (!Boolean.getBoolean("mc_talking.autoQuit")) throw new IllegalStateException("Requires disposable smoke world");
        server.submit(() -> {
            var player = server.getPlayerList().getPlayers().get(0);
            var world = (net.minecraft.server.level.ServerLevel) player.level();
            int x = serverCitizen.blockPosition().getX();
            int z = serverCitizen.blockPosition().getZ();
            int y = Math.max(110, world.getSeaLevel() + 30);
            for (int dx = -5; dx <= 5; dx++) {
                for (int dz = -5; dz <= 6; dz++) {
                    world.setBlockAndUpdate(new BlockPos(x + dx, y - 1, z + dz), Blocks.STONE_BRICKS.defaultBlockState());
                    // The platform can end up inside a mountain; clear head room so nobody suffocates.
                    for (int dy = 0; dy <= 3; dy++) {
                        world.setBlockAndUpdate(new BlockPos(x + dx, y + dy, z + dz), Blocks.AIR.defaultBlockState());
                    }
                }
            }
            /*? if >=26 {*/
            /*world.dimensionType().defaultClock().ifPresent(clock -> server.clockManager().setTotalTicks(clock, 6000));
            server.setWeatherParameters(6000, 0, false, false);
            *//*?} else {*/
            world.setDayTime(6000);
            world.setWeatherParameters(6000, 0, false, false);
            /*?}*/
            serverCitizen.teleportTo(x + .5, y, z + .5);
            serverCitizen.setYRot(0);
            serverCitizen.setYHeadRot(0);
            serverCitizen.yBodyRot = 0;
            player.teleportTo(x + .5, y, z + 3.2);
            player.setYRot(180);
            player.setXRot(0);
        }).get(5, TimeUnit.SECONDS);
    }

    public static void verify(MinecraftServer server, EntityCitizen serverCitizen) throws Exception {
        if (!Boolean.getBoolean("mc_talking.autoQuit")) throw new IllegalStateException("Requires disposable smoke world");
        Minecraft mc = Minecraft.getInstance();
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(10);
        AbstractEntityCitizen citizen = null;
        while (citizen == null && System.nanoTime() < deadline) {
            citizen = mc.submit(() -> mc.level.getEntity(serverCitizen.getId()) instanceof AbstractEntityCitizen c ? c : null)
                    .get(5, TimeUnit.SECONDS);
            if (citizen == null) Thread.sleep(50);
        }
        if (citizen == null) throw new IllegalStateException("Fixture citizen never reached client");
        AbstractEntityCitizen clientCitizen = citizen;
        boolean hideGui = hudHidden(mc);
        int originalFov = mc.options.fov().get();
        boolean reduced = McTalkingConfig.INSTANCE.instance().reducedConversationMotion;
        boolean bubbles = McTalkingConfig.INSTANCE.instance().showConversationBubbles;
        boolean mouths = McTalkingConfig.INSTANCE.instance().showConversationMouths;
        boolean hint = McTalkingConfig.INSTANCE.instance().showConversationHint;
        try {
            mc.submit(() -> {
                McTalkingConfig.INSTANCE.instance().reducedConversationMotion = false;
                McTalkingConfig.INSTANCE.instance().showConversationBubbles = true;
                McTalkingConfig.INSTANCE.instance().showConversationHint = true;
                McTalkingConfig.INSTANCE.instance().showConversationMouths = true;
                mc.player.setYRot(180);
                mc.player.setXRot(0);
                setHudHidden(mc, false);
                mc.options.fov().set(40);
            }).get(5, TimeUnit.SECONDS);
            Thread.sleep(750);
            mc.submit(() -> verifyPoseReset(mc, clientCitizen)).get(5, TimeUnit.SECONDS);
            for (AiStatus status : new AiStatus[]{AiStatus.TALKING, AiStatus.LISTENING, AiStatus.THINKING, AiStatus.ERROR}) {
                server.submit(() -> AiStatusHelper.setAiStatusOnServerThread(serverCitizen, status)).get(5, TimeUnit.SECONDS);
                long statusDeadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
                while (McTalkingClient.getAiStatus(clientCitizen.getUUID()) != status && System.nanoTime() < statusDeadline) {
                    Thread.sleep(50);
                }
                require(McTalkingClient.getAiStatus(clientCitizen.getUUID()) == status, "synced " + status);
                mc.submit(() -> {
                    // Controlled visual fixture: the packet ownership path is checked separately.
                    McTalkingClient.updateConversation(clientCitizen.getUUID(), status, mc.player.getUUID());
                    setHudHidden(mc, status == AiStatus.TALKING);
                    mc.options.fov().set(status == AiStatus.TALKING ? 40 : 55);
                }).get(5, TimeUnit.SECONDS);
                for (int frame = 0; frame < 30; frame++) {
                    if (status == AiStatus.TALKING) me.sshcrack.mc_talking.internal.audio.SpeechEnvelope.accept(
                            clientCitizen.getUUID(), new short[]{8000, -8000});
                    Thread.sleep(20);
                }
                CompletableFuture<Void> saved = new CompletableFuture<>();
                String file = "conversation-" + versionName() + "-" + status.name().toLowerCase(java.util.Locale.ROOT) + ".png";
                mc.execute(() -> screenshot(mc, file, () -> saved.complete(null)));
                saved.get(5, TimeUnit.SECONDS);
            }
            Thread.sleep(200);
            require(me.sshcrack.mc_talking.internal.audio.SpeechEnvelope.opening(clientCitizen.getUUID()) == 0,
                    "mouth closes after playback stops");
            server.submit(() -> AiStatusHelper.setAiStatusOnServerThread(serverCitizen, AiStatus.NONE)).get(5, TimeUnit.SECONDS);
            McTalking.LOGGER.info("MC_TALKING_VISUAL_SUCCESS:poses,reset,reduced-motion,synced-states,screenshots");
        } finally {
            mc.submit(() -> {
                setHudHidden(mc, hideGui);
                mc.options.fov().set(originalFov);
                McTalkingClient.updateConversation(clientCitizen.getUUID(), AiStatus.NONE, new java.util.UUID(0, 0));
                McTalkingConfig.INSTANCE.instance().reducedConversationMotion = reduced;
                McTalkingConfig.INSTANCE.instance().showConversationBubbles = bubbles;
                McTalkingConfig.INSTANCE.instance().showConversationHint = hint;
                McTalkingConfig.INSTANCE.instance().showConversationMouths = mouths;
            }).get(5, TimeUnit.SECONDS);
        }
    }

    private static void verifyPoseReset(Minecraft mc, AbstractEntityCitizen citizen) {
        var renderer = mc.getEntityRenderDispatcher().getRenderer(citizen);
        /*? if >=26 {*/
        /*require(renderer instanceof LivingEntityRenderer<?, ?, ?>, "living citizen renderer");
        var rawModel = ((LivingEntityRenderer<?, ?, ?>) renderer).getModel();
        *//*?} else {*/
        require(renderer instanceof LivingEntityRenderer<?, ?>, "living citizen renderer");
        var rawModel = ((LivingEntityRenderer<?, ?>) renderer).getModel();
        /*?}*/
        require(rawModel instanceof CitizenModel<?>, "profession model preserved");
        CitizenModel<?> model = (CitizenModel<?>) rawModel;
        McTalkingClient.updateAiStatus(citizen.getUUID(), AiStatus.NONE);
        pose(renderer, model, citizen);
        float idleArm = model.rightArm.xRot;
        float idleHead = model.head.xRot;
        McTalkingClient.updateAiStatus(citizen.getUUID(), AiStatus.TALKING);
        pose(renderer, model, citizen);
        require(Math.abs(model.rightArm.xRot - idleArm) > 0.1F, "speaking gesture injected");
        McTalkingClient.updateAiStatus(citizen.getUUID(), AiStatus.NONE);
        pose(renderer, model, citizen);
        require(Math.abs(model.rightArm.xRot - idleArm) < 0.0001F, "shared arm pose restored");
        require(Math.abs(model.head.xRot - idleHead) < 0.0001F, "shared head pose restored");
        McTalkingConfig.INSTANCE.instance().reducedConversationMotion = true;
        McTalkingClient.updateAiStatus(citizen.getUUID(), AiStatus.TALKING);
        pose(renderer, model, citizen);
        require(Math.abs(model.rightArm.xRot - idleArm) < 0.0001F, "reduced motion respected");
        McTalkingConfig.INSTANCE.instance().reducedConversationMotion = false;
        McTalkingClient.updateAiStatus(citizen.getUUID(), AiStatus.NONE);
    }

    /** Poses the shared model for a standing citizen with empty hands. */
    /*? if >=26 {*/
    /*@SuppressWarnings("unchecked")
    private static void pose(EntityRenderer<?, ?> renderer, CitizenModel<?> model, AbstractEntityCitizen citizen) {
        var state = (CitizenRenderState) ((EntityRenderer<AbstractEntityCitizen, ?>) renderer).createRenderState(citizen, 0);
        state.rightArmPose = HumanoidModel.ArmPose.EMPTY;
        state.leftArmPose = HumanoidModel.ArmPose.EMPTY;
        state.walkAnimationPos = 0;
        state.walkAnimationSpeed = 0;
        state.ageInTicks = 19;
        state.yRot = 0;
        state.xRot = 0;
        ((CitizenModel<CitizenRenderState>) model).setupAnim(state);
    }
    *//*?} else {*/
    private static void pose(EntityRenderer<?> renderer, CitizenModel<?> model, AbstractEntityCitizen citizen) {
        model.rightArmPose = HumanoidModel.ArmPose.EMPTY;
        model.leftArmPose = HumanoidModel.ArmPose.EMPTY;
        model.setupAnim(citizen, 0, 0, 19, 0, 0);
    }
    /*?}*/

    private static boolean hudHidden(Minecraft mc) {
        /*? if >=26 {*/
        /*return mc.gui.hud.isHidden();
        *//*?} else {*/
        return mc.options.hideGui;
        /*?}*/
    }

    private static void setHudHidden(Minecraft mc, boolean hidden) {
        /*? if >=26 {*/
        /*if (mc.gui.hud.isHidden() != hidden) mc.gui.hud.toggle();
        *//*?} else {*/
        mc.options.hideGui = hidden;
        /*?}*/
    }

    private static String versionName() {
        /*? if >=26 {*/
        /*return net.minecraft.SharedConstants.getCurrentVersion().name();
        *//*?} else {*/
        return net.minecraft.SharedConstants.getCurrentVersion().getName();
        /*?}*/
    }

    private static void screenshot(Minecraft mc, String file, Runnable saved) {
        File directory = new File("/tmp/colonist-redesign");
        /*? if >=26 {*/
        /*Screenshot.grab(directory, file, mc.gameRenderer.mainRenderTarget(), 1, message -> saved.run());
        *//*?} else {*/
        Screenshot.grab(directory, file, mc.getMainRenderTarget(), message -> saved.run());
        /*?}*/
    }

    private static void require(boolean value, String message) {
        if (!value) throw new IllegalStateException("Visual verification failed: " + message);
    }
}

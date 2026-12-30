/*? if >=26 {*/
/*package me.sshcrack.mc_talking.gametest;

import com.mojang.serialization.MapCodec;
import me.sshcrack.mc_talking.McTalking;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.GameTestInstance;
import net.minecraft.gametest.framework.TestData;
import net.minecraft.gametest.framework.TestEnvironmentDefinition;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Locale;

/^* Registers the {@link GameTest} methods of {@link TalkingColonistsGameTests}. ^/
@EventBusSubscriber(modid = McTalking.MODID)
final class GameTestRegistrar {
    private static final MapCodec<MethodTest> CODEC = TestData.CODEC.xmap(data -> new MethodTest(data, null), MethodTest::data);

    private GameTestRegistrar() {
    }

    /^* Test instances are synced to joining clients in a dev environment, which needs a registered type. ^/
    @SubscribeEvent
    static void registerType(RegisterEvent event) {
        event.register(Registries.TEST_INSTANCE_TYPE, id("method"), () -> CODEC);
    }

    @SubscribeEvent
    static void registerTests(RegisterGameTestsEvent event) {
        for (Method method : TalkingColonistsGameTests.class.getDeclaredMethods()) {
            GameTest test = method.getAnnotation(GameTest.class);
            if (test == null) continue;
            // Tests are batched by environment, so an environment of its own runs a test on its own.
            Holder<TestEnvironmentDefinition<?>> environment = event.registerEnvironment(id(test.batch()));
            event.registerTest(id(method.getName().toLowerCase(Locale.ROOT)), data -> new MethodTest(data, method),
                    new TestData<>(environment, id(test.template()), test.timeoutTicks(), (int) test.setupTicks(), true, Rotation.NONE));
        }
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(McTalking.MODID, path);
    }

    private static final class MethodTest extends GameTestInstance {
        private final Method method;

        private MethodTest(TestData<Holder<TestEnvironmentDefinition<?>>> data, Method method) {
            super(data);
            this.method = method;
        }

        private TestData<Holder<TestEnvironmentDefinition<?>>> data() {
            return info();
        }

        @Override
        public void run(GameTestHelper helper) {
            try {
                method.invoke(null, helper);
            } catch (InvocationTargetException error) {
                if (error.getCause() instanceof RuntimeException cause) throw cause;
                throw new IllegalStateException(error.getCause());
            } catch (IllegalAccessException error) {
                throw new IllegalStateException(error);
            }
        }

        @Override
        public MapCodec<? extends GameTestInstance> codec() {
            return CODEC;
        }

        @Override
        protected MutableComponent typeDescription() {
            return Component.literal("Talking Colonists test method");
        }
    }
}
*//*?}*/

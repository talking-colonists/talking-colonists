package me.sshcrack.mc_talking.registry;

import com.minecolonies.api.creativetab.ModCreativeTabs;
import me.sshcrack.mc_talking.McTalking;
import me.sshcrack.mc_talking.item.CitizenTalkingDevice;
import me.sshcrack.mc_talking.item.ColonyHandbookItem;
import me.sshcrack.mc_talking.item.ConversationCreatorDevice;
import me.sshcrack.mc_talking.item.MumblingTriggerDevice;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
/*? if >=26 {*/
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
*//*?}*/
import java.util.function.Function;
import java.util.function.Supplier;
/*? if forge {*/
/*import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
*//*?}*/
/*? if neoforge {*/
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
/*?}*/

public class ModItems {
    /*? if forge {*/
    /*public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, McTalking.MODID);
     *//*?}*/

    /*? if neoforge {*/
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, McTalking.MODID);
    /*?}*/

    public static final Supplier<Item> TALKING_DEVICE = register("talking_device", CitizenTalkingDevice::new);
    public static final Supplier<Item> CONVERSATION_CREATOR = register("conversation_creator", ConversationCreatorDevice::new);
    public static final Supplier<Item> MUMBLING_TRIGGER_DEVICE = register("mumbling_trigger_device", MumblingTriggerDevice::new);
    public static final Supplier<Item> COLONY_HANDBOOK = register("colony_handbook", ColonyHandbookItem::new);

    private static Supplier<Item> register(String name, Function<Item.Properties, Item> factory) {
        return ITEMS.register(name, () -> factory.apply(properties(name)));
    }

    private static Item.Properties properties(String name) {
        Item.Properties properties = new Item.Properties();
        /*? if >=26 {*/
        /*// Items must know their id before they are created.
        properties.setId(ResourceKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(McTalking.MODID, name)));
        *//*?}*/
        return properties;
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        modEventBus.addListener(ModItems::onBuildCreativeTabs);
    }

    private static void onBuildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == ModCreativeTabs.GENERAL.getKey()) {
            /*? if forge {*/
            /*event.accept(TALKING_DEVICE.get());
            event.accept(COLONY_HANDBOOK.get());
             *//*?}*/
            /*? if neoforge {*/
            event.accept(TALKING_DEVICE.get(), net.minecraft.world.item.CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            event.accept(COLONY_HANDBOOK.get(), net.minecraft.world.item.CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS);
            /*?}*/
        }
    }
}

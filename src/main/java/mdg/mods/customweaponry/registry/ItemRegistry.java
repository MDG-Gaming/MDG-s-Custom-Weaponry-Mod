package mdg.mods.customweaponry.registry;

import mdg.mods.customweaponry.CustomWeaponry;
import mdg.mods.customweaponry.item.AnchorItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ItemRegistry {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, CustomWeaponry.MODID);

    public static final RegistryObject<AnchorItem> ANCHOR =
            ITEMS.register("anchor", AnchorItem::new);
}

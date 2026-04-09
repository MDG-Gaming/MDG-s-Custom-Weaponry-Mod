package mdg.mods.customweaponry.registry;

import mdg.mods.customweaponry.CustomWeaponry;
import mdg.mods.customweaponry.entity.AnchorHookEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class EntityRegistry {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, CustomWeaponry.MODID);

    public static final RegistryObject<EntityType<AnchorHookEntity>> ANCHOR_HOOK =
            ENTITY_TYPES.register("anchor_hook", () ->
                    EntityType.Builder.<AnchorHookEntity>of(AnchorHookEntity::new, MobCategory.MISC)
                            .sized(1f, 1f)
                            .clientTrackingRange(4)
                            .updateInterval(1)
                            .build("anchor_hook"));
}

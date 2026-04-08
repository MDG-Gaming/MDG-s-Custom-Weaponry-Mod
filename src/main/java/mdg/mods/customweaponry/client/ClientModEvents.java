package mdg.mods.customweaponry.client;

import mdg.mods.customweaponry.CustomWeaponry;
import mdg.mods.customweaponry.registry.EntityRegistry;
import mdg.mods.customweaponry.renderer.AnchorRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CustomWeaponry.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(EntityRegistry.ANCHOR_HOOK.get(), AnchorRenderer::new);
    }
}

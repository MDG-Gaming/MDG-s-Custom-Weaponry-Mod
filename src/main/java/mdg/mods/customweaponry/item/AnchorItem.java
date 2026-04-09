package mdg.mods.customweaponry.item;

import mdg.mods.customweaponry.entity.AnchorHookEntity;
import mdg.mods.customweaponry.tiers.ModTiers;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.level.Level;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AnchorItem extends PickaxeItem {
    public static final float BASE_DAMAGE = 6.0f;
    public static final float ATTACK_SPEED = -2.2f;


    private static final Map<UUID, AnchorHookEntity> activeHooks = new HashMap<>();

    public AnchorItem() {
        super(ModTiers.ANCHOR, (int) BASE_DAMAGE, ATTACK_SPEED, new Item.Properties().durability(1200));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (level.isClientSide) return InteractionResultHolder.pass(player.getItemInHand(hand));
        if (hand == InteractionHand.OFF_HAND) return InteractionResultHolder.pass(player.getItemInHand(hand));

        UUID id = player.getUUID();

        if (activeHooks.containsKey(id)) {
            AnchorHookEntity hook = activeHooks.get(id);
            if (!hook.isRemoved()) {
                hook.discard();
            }
            activeHooks.remove(id);
        }
        else {
            AnchorHookEntity hook = new AnchorHookEntity(level, player);
            hook.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);
            level.addFreshEntity(hook);
            activeHooks.put(id, hook);
            level.playSound(null, player.blockPosition(),
                    SoundEvents.CHAIN_PLACE, SoundSource.PLAYERS, 1.0f, 0.8f);
            player.getItemInHand(hand).hurtAndBreak(1, player,
                    p -> p.broadcastBreakEvent(hand));

        }

        return InteractionResultHolder.success(player.getItemInHand(hand));
    }
    
}

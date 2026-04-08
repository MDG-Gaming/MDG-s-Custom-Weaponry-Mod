package mdg.mods.customweaponry.tiers;

import mdg.mods.customweaponry.item.AnchorItem;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.function.Supplier;

public enum ModTiers implements Tier {
    ANCHOR(
            4,
            1200,
            9.5f,
            AnchorItem.BASE_DAMAGE,
            15,
            () -> Ingredient.of(Items.NETHERITE_INGOT)
    );

    private final int level, uses, enchantmentValue;
    private final float speed, attackDamageBonus;
    private final Supplier<Ingredient> repairIngredient;

    ModTiers(int level, int uses, float speed, float attackDamageBonus,
             int enchantmentValue,  Supplier<Ingredient> repairIngredient) {
        this.level = level;
        this.uses = uses;
        this.speed = speed;
        this.attackDamageBonus = attackDamageBonus;
        this.enchantmentValue = enchantmentValue;
        this.repairIngredient = repairIngredient;
    }

    @Override public int getUses() { return uses; }
    @Override public float getSpeed() { return speed; }
    @Override public float getAttackDamageBonus() { return attackDamageBonus; }
    @Override public int getLevel() { return level; }
    @Override public int getEnchantmentValue() { return enchantmentValue; }
    @Override public Ingredient getRepairIngredient() { return repairIngredient.get(); }
}
package com.bossmod.totem;

import com.bossmod.totem.block.NeblinaBlock;
import com.bossmod.totem.entity.BolitaPiedraEntity;
import com.bossmod.totem.item.TirachinasItem;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.MapColor;
import net.minecraft.block.piston.PistonBehavior;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.DeathProtectionComponent;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.consume.ApplyEffectsConsumeEffect;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class TotemOscuroMod implements ModInitializer {
    public static final String MOD_ID = "bossmod_totem";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    // 1. Tótem Oscuro del Boss
    public static final Identifier TOTEM_ID = Identifier.of(MOD_ID, "totem_oscuro_boss");
    public static final RegistryKey<Item> TOTEM_KEY = RegistryKey.of(RegistryKeys.ITEM, TOTEM_ID);

    public static final DeathProtectionComponent CUSTOM_DEATH_PROTECTION = new DeathProtectionComponent(
            List.of(
                    new ApplyEffectsConsumeEffect(List.of(
                            new StatusEffectInstance(StatusEffects.STRENGTH, 10 * 20, 1),     // Fuerza 2 por 10s
                            new StatusEffectInstance(StatusEffects.RESISTANCE, 10 * 20, 3),   // Resistencia 4 por 10s
                            new StatusEffectInstance(StatusEffects.ABSORPTION, 60 * 20, 4),   // Absorción 5 por 1 min
                            new StatusEffectInstance(StatusEffects.REGENERATION, 30 * 20, 1)  // Regeneración 2 por 30s
                    ))
            )
    );

    public static final Item TOTEM_OSCURO_BOSS = Registry.register(
            Registries.ITEM,
            TOTEM_KEY,
            new Item(new Item.Settings()
                    .registryKey(TOTEM_KEY)
                    .maxCount(1)
                    .rarity(Rarity.EPIC)
                    .component(DataComponentTypes.DEATH_PROTECTION, CUSTOM_DEATH_PROTECTION)
            )
    );

    // 2. Bloque de Neblina (Radio 16 bloques)
    public static final Identifier NEBLINA_ID = Identifier.of(MOD_ID, "bloque_neblina");
    public static final RegistryKey<Block> NEBLINA_BLOCK_KEY = RegistryKey.of(RegistryKeys.BLOCK, NEBLINA_ID);
    public static final RegistryKey<Item> NEBLINA_ITEM_KEY = RegistryKey.of(RegistryKeys.ITEM, NEBLINA_ID);

    public static final Block BLOQUE_NEBLINA = Registry.register(
            Registries.BLOCK,
            NEBLINA_BLOCK_KEY,
            new NeblinaBlock(AbstractBlock.Settings.create()
                    .registryKey(NEBLINA_BLOCK_KEY)
                    .mapColor(MapColor.CLEAR)
                    .replaceable()
                    .noCollision()
                    .strength(-1.0F, 3600000.8F)
                    .dropsNothing()
                    .nonOpaque()
                    .pistonBehavior(PistonBehavior.DESTROY)
            )
    );

    public static final Item BLOQUE_NEBLINA_ITEM = Registry.register(
            Registries.ITEM,
            NEBLINA_ITEM_KEY,
            new BlockItem(BLOQUE_NEBLINA, new Item.Settings()
                    .registryKey(NEBLINA_ITEM_KEY)
                    .rarity(Rarity.EPIC)
            )
    );

    // 3. Bolitas de Piedra (Munición del Tirachinas)
    public static final Identifier BOLITAS_ID = Identifier.of(MOD_ID, "bolitas_piedra");
    public static final RegistryKey<Item> BOLITAS_KEY = RegistryKey.of(RegistryKeys.ITEM, BOLITAS_ID);

    public static final Item BOLITAS_PIEDRA = Registry.register(
            Registries.ITEM,
            BOLITAS_KEY,
            new Item(new Item.Settings()
                    .registryKey(BOLITAS_KEY)
                    .maxCount(64)
            )
    );

    // 4. Tirachinas (Mismo daño que un arco, usa Bolitas de Piedra)
    public static final Identifier TIRACHINAS_ID = Identifier.of(MOD_ID, "tirachinas_normal");
    public static final RegistryKey<Item> TIRACHINAS_KEY = RegistryKey.of(RegistryKeys.ITEM, TIRACHINAS_ID);

    public static final Item TIRACHINAS_NORMAL = Registry.register(
            Registries.ITEM,
            TIRACHINAS_KEY,
            new TirachinasItem(new Item.Settings()
                    .registryKey(TIRACHINAS_KEY)
                    .maxDamage(384)
            )
    );

    // 5. Entidad Proyectil Bolita de Piedra
    public static final Identifier BOLITA_ENTITY_ID = Identifier.of(MOD_ID, "bolita_piedra");
    public static final RegistryKey<EntityType<?>> BOLITA_ENTITY_KEY = RegistryKey.of(RegistryKeys.ENTITY_TYPE, BOLITA_ENTITY_ID);

    public static final EntityType<BolitaPiedraEntity> BOLITA_PIEDRA_ENTITY = Registry.register(
            Registries.ENTITY_TYPE,
            BOLITA_ENTITY_KEY,
            EntityType.Builder.<BolitaPiedraEntity>create(BolitaPiedraEntity::new, SpawnGroup.MISC)
                    .dimensions(0.25F, 0.25F)
                    .maxTrackingRange(4)
                    .trackingTickInterval(10)
                    .build(BOLITA_ENTITY_KEY)
    );

    // 6. Apartado propio en el inventario del Modo Creativo
    public static final RegistryKey<ItemGroup> CUSTOM_ITEM_GROUP_KEY = RegistryKey.of(
            RegistryKeys.ITEM_GROUP,
            Identifier.of(MOD_ID, "custom_items")
    );

    public static final ItemGroup CUSTOM_ITEM_GROUP = Registry.register(
            Registries.ITEM_GROUP,
            CUSTOM_ITEM_GROUP_KEY,
            FabricItemGroup.builder()
                    .icon(() -> new ItemStack(TOTEM_OSCURO_BOSS))
                    .displayName(Text.translatable("itemGroup.bossmod_totem.custom_items"))
                    .entries((displayContext, entries) -> {
                        entries.add(TOTEM_OSCURO_BOSS);
                        entries.add(BLOQUE_NEBLINA_ITEM);
                        entries.add(TIRACHINAS_NORMAL);
                        entries.add(BOLITAS_PIEDRA);
                    })
                    .build()
    );

    @Override
    public void onInitialize() {
        LOGGER.info("BossMod Items (Tótem, Neblina, Tirachinas y Bolitas de Piedra) cargado correctamente para 1.21.4!");
    }
}

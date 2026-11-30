package com.bossmod.totem.client;

import com.bossmod.totem.TotemOscuroMod;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.block.BlockState;
import net.minecraft.client.render.entity.FlyingItemEntityRenderer;
import net.minecraft.particle.BlockStateParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;

public class TotemOscuroClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // Renderizador visual del proyectil Bolita de Piedra al disparar el Tirachinas
        EntityRendererRegistry.register(TotemOscuroMod.BOLITA_PIEDRA_ENTITY, FlyingItemEntityRenderer::new);

        // Marcador visual de bloques de Neblina al sostener el ítem en la mano
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.world == null || client.player == null || client.isPaused()) {
                return;
            }

            boolean holdingNeblina = client.player.getMainHandStack().isOf(TotemOscuroMod.BLOQUE_NEBLINA_ITEM)
                    || client.player.getOffHandStack().isOf(TotemOscuroMod.BLOQUE_NEBLINA_ITEM);

            if (!holdingNeblina) {
                return;
            }

            BlockPos playerPos = client.player.getBlockPos();
            Random random = client.world.getRandom();
            BlockState targetState = TotemOscuroMod.BLOQUE_NEBLINA.getDefaultState();

            for (int i = 0; i < 64; i++) {
                int dx = random.nextInt(33) - 16;
                int dy = random.nextInt(33) - 16;
                int dz = random.nextInt(33) - 16;
                BlockPos checkPos = playerPos.add(dx, dy, dz);

                if (client.world.getBlockState(checkPos).isOf(TotemOscuroMod.BLOQUE_NEBLINA)) {
                    client.world.addParticle(
                            new BlockStateParticleEffect(ParticleTypes.BLOCK_MARKER, targetState),
                            checkPos.getX() + 0.5,
                            checkPos.getY() + 0.5,
                            checkPos.getZ() + 0.5,
                            0.0, 0.0, 0.0
                    );
                }
            }
        });
    }
}

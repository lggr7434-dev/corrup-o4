package com.corrupcao;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

public final class Particulas {
	public static ParticleOptions sortear(RandomSource random) {
		return switch (random.nextInt(4)) {
			case 0 -> new DustParticleOptions(0xF800F8, 1.0F);
			case 1 -> new DustParticleOptions(0x0A000C, 1.3F);
			case 2 -> new DustParticleOptions(0x00F0F0, 0.6F);
			default -> ParticleTypes.REVERSE_PORTAL;
		};
	}

	private static boolean bugado(ItemStack stack) {
		return !stack.isEmpty() && BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace().equals(Corrupcao.MOD_ID);
	}

	public static void tick(ServerLevel level) {
		if (level.getGameTime() % 4 != 0) return;
		Set<ItemEntity> feitos = new HashSet<>();
		for (ServerPlayer player : level.players()) {
			int equipados = 0;
			for (EquipmentSlot slot : EquipmentSlot.values()) {
				if (bugado(player.getItemBySlot(slot))) equipados++;
			}
			if (equipados > 0) soltar(level, player.getX(), player.getY() + 1, player.getZ(), equipados);

			List<ItemEntity> chao = level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(32),
					e -> bugado(e.getItem()));
			for (ItemEntity entity : chao) {
				if (!feitos.add(entity)) continue;
				int total = 0;
				for (ItemEntity outro : chao) {
					if (outro.distanceToSqr(entity) <= 16) {
						total += outro.getItem().getCount();
						feitos.add(outro);
					}
				}
				soltar(level, entity.getX(), entity.getY() + 0.3, entity.getZ(), total);
			}
		}
	}

	private static void soltar(ServerLevel level, double x, double y, double z, int quantidade) {
		RandomSource random = level.getRandom();
		double raio = Math.min(0.6 + quantidade * 0.15, 6.0);
		for (int i = 0; i < Math.min(2 + quantidade, 20); i++) {
			level.sendParticles(sortear(random),
					x + (random.nextDouble() - 0.5) * 2 * raio,
					y + (random.nextDouble() - 0.5) * raio,
					z + (random.nextDouble() - 0.5) * 2 * raio,
					1, 0.0, 0.0, 0.0, 0.0);
		}
	}
}

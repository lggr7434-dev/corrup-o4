package com.corrupcao;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.LevelResource;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

/** 10 minutos perto da corrupcao sem a armadura antivirus corrompem o jogador ate ele se curar. */
public final class Infeccao {
	private static final int LIMITE = 10 * 60;
	private static final Identifier VIDA = Identifier.fromNamespaceAndPath(Corrupcao.MOD_ID, "vida_corrompida");

	private static final Map<UUID, Integer> exposicao = new HashMap<>();
	private static final Set<UUID> infectados = new HashSet<>();
	private static Holder<MobEffect> efeito;

	private static final class Efeito extends MobEffect {
		Efeito() {
			super(MobEffectCategory.HARMFUL, 0xF800F8);
		}
	}

	public static void registrar() {
		efeito = Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT,
				Identifier.fromNamespaceAndPath(Corrupcao.MOD_ID, "corrompido"), new Efeito());
		ServerLifecycleEvents.SERVER_STARTED.register(Infeccao::carregar);
		ServerLifecycleEvents.SERVER_STOPPING.register(Infeccao::salvar);
		ServerTickEvents.END_LEVEL_TICK.register(Infeccao::tick);
	}

	public static void curar(ServerPlayer player) {
		exposicao.remove(player.getUUID());
		infectados.remove(player.getUUID());
		player.removeEffect(efeito);
		AttributeInstance vida = player.getAttribute(Attributes.MAX_HEALTH);
		if (vida != null) vida.removeModifier(VIDA);
		player.sendSystemMessage(Component.literal("§a[REBOOT] Seus dados foram restaurados."));
		salvar(player.level().getServer());
	}

	private static void tick(ServerLevel level) {
		if (level.getGameTime() % 20 != 0) return;
		for (ServerPlayer player : List.copyOf(level.players())) {
			if (player.isCreative() || player.isSpectator() || !player.isAlive()) continue;
			UUID id = player.getUUID();
			if (infectados.contains(id)) {
				sintomas(level, player);
				continue;
			}
			int tempo = exposicao.getOrDefault(id, 0);
			tempo = !protegido(player) && pertoDaCorrupcao(level, player.blockPosition()) ? tempo + 1 : Math.max(0, tempo - 1);
			exposicao.put(id, tempo);
			if (tempo == LIMITE / 2) player.sendSystemMessage(Component.literal("§d[AVISO] Seus dados estão instáveis..."));
			if (tempo >= LIMITE) {
				infectados.add(id);
				player.sendSystemMessage(Component.literal("§4[ERRO] §dSeus dados foram corrompidos. Procure a Vacina de Reboot."));
				salvar(level.getServer());
			}
		}
	}

	private static boolean protegido(ServerPlayer player) {
		return player.getItemBySlot(EquipmentSlot.HEAD).is(Corrupcao.HELMET_ANTIVIRUS)
				&& player.getItemBySlot(EquipmentSlot.CHEST).is(Corrupcao.CHESTPLATE_ANTIVIRUS)
				&& player.getItemBySlot(EquipmentSlot.LEGS).is(Corrupcao.LEGGINGS_ANTIVIRUS)
				&& player.getItemBySlot(EquipmentSlot.FEET).is(Corrupcao.BOOTS_ANTIVIRUS);
	}

	private static boolean pertoDaCorrupcao(ServerLevel level, BlockPos centro) {
		for (BlockPos p : BlockPos.betweenClosed(centro.offset(-5, -3, -5), centro.offset(5, 3, 5))) {
			if (level.getBlockState(p).getBlock() instanceof GlitchBlock) return true;
		}
		return false;
	}

	private static void sintomas(ServerLevel level, ServerPlayer player) {
		RandomSource random = level.getRandom();
		player.addEffect(new MobEffectInstance(efeito, -1, 0));
		// 3 coracoes a menos
		AttributeInstance vida = player.getAttribute(Attributes.MAX_HEALTH);
		if (vida != null) {
			vida.addOrReplacePermanentModifier(new AttributeModifier(VIDA, -6.0, AttributeModifier.Operation.ADD_VALUE));
			if (player.getHealth() > player.getMaxHealth()) player.setHealth(player.getMaxHealth());
		}
		if (random.nextInt(25) == 0) teleportar(level, player, random);
		if (random.nextInt(20) == 0) {
			var efeitos = List.of(MobEffects.NAUSEA, MobEffects.SLOWNESS, MobEffects.MINING_FATIGUE, MobEffects.WEAKNESS,
					MobEffects.BLINDNESS);
			player.addEffect(new MobEffectInstance(efeitos.get(random.nextInt(efeitos.size())), 160, 0));
		}
		if (random.nextInt(45) == 0) {
			// embaralha dois espacos da barra de itens
			Inventory inv = player.getInventory();
			int a = random.nextInt(9);
			int b = random.nextInt(9);
			ItemStack primeiro = inv.getItem(a);
			inv.setItem(a, inv.getItem(b));
			inv.setItem(b, primeiro);
		}
	}

	/** Pula para um ponto livre dentro da area 3x3 ao redor. */
	private static void teleportar(ServerLevel level, ServerPlayer player, RandomSource random) {
		BlockPos destino = player.blockPosition().offset(random.nextInt(3) - 1, 0, random.nextInt(3) - 1);
		if (level.getBlockState(destino).isAir() && level.getBlockState(destino.above()).isAir()
				&& !level.getBlockState(destino.below()).isAir() && level.getFluidState(destino.below()).isEmpty()) {
			player.teleportTo(destino.getX() + 0.5, destino.getY(), destino.getZ() + 0.5);
		}
	}

	private static Path arquivo(MinecraftServer server) {
		return server.getWorldPath(LevelResource.ROOT).resolve("corrupcao_infectados.txt");
	}

	private static void carregar(MinecraftServer server) {
		exposicao.clear();
		infectados.clear();
		if (!Files.exists(arquivo(server))) return;
		try {
			for (String linha : Files.readAllLines(arquivo(server))) infectados.add(UUID.fromString(linha.trim()));
		} catch (IOException | IllegalArgumentException e) {
			System.err.println("[corrupcao] nao foi possivel ler os infectados: " + e);
		}
	}

	private static void salvar(MinecraftServer server) {
		try {
			Files.write(arquivo(server), infectados.stream().map(UUID::toString).toList());
		} catch (IOException e) {
			System.err.println("[corrupcao] nao foi possivel salvar os infectados: " + e);
		}
	}
}

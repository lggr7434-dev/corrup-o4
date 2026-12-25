package com.corrupcao;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.storage.LevelResource;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

/** A campanha: a corrupcao avanca a partir de um centro durante 3 horas. */
public final class Campanha {
	private static final int DURACAO = 3 * 60 * 60 * 20;
	private static final String NOME_MOB = "§d§kxx§r §5null §d§kxx";

	private static boolean ativa;
	private static boolean limpando;
	private static int ticks;
	private static int centroX;
	private static int centroZ;

	private static final Map<Block, Block> CORROMPE = new HashMap<>();
	private static final Map<Block, Block> RESTAURA = new HashMap<>();

	private static void par(Block original, Block corrompido) {
		CORROMPE.put(original, corrompido);
		RESTAURA.putIfAbsent(corrompido, original);
	}

	private static void mapear() {
		par(Blocks.GRASS_BLOCK, Corrupcao.GRAMA_CORROMPIDA_1);
		RESTAURA.put(Corrupcao.GRAMA_CORROMPIDA_2, Blocks.GRASS_BLOCK);
		RESTAURA.put(Corrupcao.GRAMA_CORROMPIDA_3, Blocks.GRASS_BLOCK);
		par(Blocks.STONE, Corrupcao.PEDRA_CORROMPIDA);
		for (Map.Entry<String, Block> e : Corrupcao.VARIANTES.entrySet()) {
			Block original = net.minecraft.core.registries.BuiltInRegistries.BLOCK
					.getValue(net.minecraft.resources.Identifier.withDefaultNamespace(e.getKey()));
			par(original, e.getValue());
		}
	}

	public static void registrar() {
		mapear();
		ServerLifecycleEvents.SERVER_STARTED.register(Campanha::carregar);
		ServerLifecycleEvents.SERVER_STOPPING.register(Campanha::salvar);
		ServerTickEvents.END_LEVEL_TICK.register(Campanha::tick);
		ServerLivingEntityEvents.AFTER_DEATH.register((entity, source) -> {
			if (entity instanceof Mob mob && corrompido(mob) && mob.level() instanceof ServerLevel level
					&& level.getRandom().nextInt(3) == 0) {
				level.addFreshEntity(new ItemEntity(level, mob.getX(), mob.getY() + 0.5, mob.getZ(),
						new ItemStack(Corrupcao.FRAGMENTO_BACKUP)));
			}
		});
		CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> dispatcher.register(
				Commands.literal("corrupcao")
						.requires(s -> s.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
						.then(Commands.literal("iniciar").executes(c -> {
							BlockPos pos = BlockPos.containing(c.getSource().getPosition());
							iniciar(c.getSource().getServer(), pos);
							return 1;
						}))
						.then(Commands.literal("parar").executes(c -> {
							parar(c.getSource().getServer());
							return 1;
						}))
						.then(Commands.literal("curar").executes(c -> {
							Infeccao.curar(c.getSource().getPlayerOrException());
							return 1;
						}))
						.then(Commands.literal("limpar").executes(c -> {
							ativa = false;
							limpando = true;
							return responder(c.getSource(), "Restaurando os blocos perto dos jogadores. Use /corrupcao parar para encerrar.");
						}))
						.then(Commands.literal("avancar").executes(c -> {
							ticks = Math.min(DURACAO, ticks + 30 * 60 * 20);
							return responder(c.getSource(), "Corrupção avançada em 30 minutos: " + porcento() + "%");
						}))
						.then(Commands.literal("status").executes(c -> responder(c.getSource(),
								(ativa ? "Corrompendo" : limpando ? "Restaurando" : "Parada") + ", " + porcento() + "%")))));
	}

	private static int responder(CommandSourceStack source, String texto) {
		source.sendSuccess(() -> Component.literal(texto), false);
		return 1;
	}

	private static int porcento() {
		return (int) (100L * ticks / DURACAO);
	}

	public static boolean ativa() {
		return ativa;
	}

	public static void iniciar(MinecraftServer server, BlockPos centro) {
		if (ativa) return;
		ativa = true;
		limpando = false;
		ticks = 0;
		centroX = centro.getX();
		centroZ = centro.getZ();
		avisar(server, "§4[ERRO] §dO servidor começou a se corromper. Os portais caíram.");
		avisar(server, "§7Ative o pacote de recursos 'Corrupção: mobs bugados' em Opções.");
		avisar(server, "§7Derrote mobs corrompidos, junte Fragmentos de Backup e crie o Restaurador.");
		salvar(server);
	}

	public static void parar(MinecraftServer server) {
		ativa = false;
		limpando = false;
		avisar(server, "§a[BACKUP] A corrupção foi interrompida.");
		salvar(server);
	}

	private static void avisar(MinecraftServer server, String texto) {
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			player.sendSystemMessage(Component.literal(texto));
		}
	}

	private static boolean corrompido(Mob mob) {
		return mob.hasCustomName() && mob.getCustomName().getString().equals(NOME_MOB);
	}

	private static void tick(ServerLevel level) {
		if (level.dimension() != Level.OVERWORLD || !(ativa || limpando)) return;
		if (limpando) {
			for (ServerPlayer player : level.players()) espalhar(level, player, 1.0F, RESTAURA, 100000);
			return;
		}
		ticks = Math.min(DURACAO, ticks + 1);
		float avanco = (float) ticks / DURACAO;
		// cresce cada vez mais rapido ate cobrir o mundo inteiro (limite de 30 milhoes de blocos)
		int raio = avanco >= 1.0F ? 60_000_000 : (int) (32 * Math.pow(2, avanco * 20));
		if (ticks % (30 * 60 * 20) == 0) {
			avisar(level.getServer(), "§4[ERRO] §dCorrupção em " + porcento() + "%");
		}
		if (ticks % 600 == 0) salvar(level.getServer());

		for (ServerPlayer player : level.players()) {
			// impede a viagem: o jogador fica sempre em recarga de portal
			player.setPortalCooldown(100);
			espalhar(level, player, 0.1F + avanco * 0.9F, CORROMPE, raio);
			if (ticks % 100 == 0) {
				corromperMobs(level, player, avanco, raio);
				corromperItens(level, player, raio);
			}
			if (ticks % 40 == 0) rachaduras(level, player, avanco);
		}
	}

	private static boolean dentro(int x, int z, int raio) {
		long dx = x - centroX;
		long dz = z - centroZ;
		return dx * dx + dz * dz <= (long) raio * raio;
	}

	/** Sorteia colunas em volta do jogador e troca blocos da superficie para baixo. */
	private static void espalhar(ServerLevel level, ServerPlayer player, float chance, Map<Block, Block> mapa, int raio) {
		RandomSource random = level.getRandom();
		BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
		int colunas = 4 + (int) (chance * 28);
		for (int i = 0; i < colunas; i++) {
			int x = player.getBlockX() + random.nextInt(129) - 64;
			int z = player.getBlockZ() + random.nextInt(129) - 64;
			if (!dentro(x, z, raio) || !level.hasChunkAt(pos.set(x, 0, z))) continue;
			int topo = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
			for (int y = topo; y > topo - 24; y--) {
				trocar(level, pos.set(x, y, z), chance, mapa);
			}
		}
		// pontos soltos, para alcancar cavernas e estruturas subterraneas
		for (int i = 0; i < colunas * 8; i++) {
			int x = player.getBlockX() + random.nextInt(65) - 32;
			int y = player.getBlockY() + random.nextInt(41) - 20;
			int z = player.getBlockZ() + random.nextInt(65) - 32;
			if (dentro(x, z, raio) && level.hasChunkAt(pos.set(x, y, z))) trocar(level, pos, chance, mapa);
		}
	}

	private static void trocar(ServerLevel level, BlockPos pos, float chance, Map<Block, Block> mapa) {
		BlockState state = level.getBlockState(pos);
		if (state.isAir()) return;
		Block novo = mapa.get(state.getBlock());
		if (novo == null && mapa == CORROMPE) {
			if (state.is(BlockTags.LOGS)) novo = CORROMPE.get(Blocks.OAK_LOG);
			else if (state.is(BlockTags.LEAVES)) novo = CORROMPE.get(Blocks.OAK_LEAVES);
			else if (state.is(BlockTags.PLANKS)) novo = CORROMPE.get(Blocks.OAK_PLANKS);
		}
		if (novo == null || level.getRandom().nextFloat() > chance) return;
		if (novo == Corrupcao.GRAMA_CORROMPIDA_1) {
			if (chance > 0.7F) novo = Corrupcao.GRAMA_CORROMPIDA_3;
			else if (chance > 0.4F) novo = Corrupcao.GRAMA_CORROMPIDA_2;
		}
		level.setBlock(pos, novo.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
	}

	private static void corromperMobs(ServerLevel level, ServerPlayer player, float avanco, int raio) {
		List<Mob> mobs = level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(48),
				m -> !m.hasCustomName() && dentro(m.getBlockX(), m.getBlockZ(), raio));
		for (Mob mob : mobs) {
			if (level.getRandom().nextFloat() > 0.02F + avanco * 0.2F) continue;
			mob.setCustomName(Component.literal(NOME_MOB));
			mob.addEffect(new MobEffectInstance(MobEffects.GLOWING, -1, 0));
			mob.addEffect(new MobEffectInstance(MobEffects.SPEED, -1, 1));
			mob.addEffect(new MobEffectInstance(MobEffects.STRENGTH, -1, 1));
		}
	}

	private static void corromperItens(ServerLevel level, ServerPlayer player, int raio) {
		for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, player.getBoundingBox().inflate(48),
				e -> dentro(e.getBlockX(), e.getBlockZ(), raio))) {
			ItemStack stack = entity.getItem();
			Block novo = CORROMPE.get(Block.byItem(stack.getItem()));
			if (novo != null) entity.setItem(new ItemStack(novo, stack.getCount()));
		}
	}

	/** O ceu "quebrando": linhas tortas de particulas bem acima do jogador. */
	private static void rachaduras(ServerLevel level, ServerPlayer player, float avanco) {
		RandomSource random = level.getRandom();
		for (int r = 0; r < 1 + (int) (avanco * 5); r++) {
			double x = player.getX() + random.nextInt(97) - 48;
			double y = player.getY() + 35 + random.nextInt(20);
			double z = player.getZ() + random.nextInt(97) - 48;
			DustParticleOptions cor = new DustParticleOptions(random.nextBoolean() ? 0xF800F8 : 0x0A000C, 4.0F);
			for (int i = 0; i < 30; i++) {
				x += random.nextDouble() * 1.6 - 0.3;
				z += random.nextDouble() * 2.4 - 1.2;
				level.sendParticles(player, cor, true, true, x, y, z, 3, 0.3, 0.1, 0.3, 0.0);
			}
		}
	}

	private static Path arquivo(MinecraftServer server) {
		return server.getWorldPath(LevelResource.ROOT).resolve("corrupcao.properties");
	}

	private static void carregar(MinecraftServer server) {
		ativa = false;
		limpando = false;
		ticks = 0;
		centroX = 0;
		centroZ = 0;
		if (!Files.exists(arquivo(server))) return;
		Properties p = new Properties();
		try (var in = Files.newInputStream(arquivo(server))) {
			p.load(in);
			ativa = Boolean.parseBoolean(p.getProperty("ativa", "false"));
			ticks = Integer.parseInt(p.getProperty("ticks", "0"));
			centroX = Integer.parseInt(p.getProperty("x", "0"));
			centroZ = Integer.parseInt(p.getProperty("z", "0"));
		} catch (IOException | NumberFormatException e) {
			System.err.println("[corrupcao] nao foi possivel ler o estado: " + e);
		}
	}

	private static void salvar(MinecraftServer server) {
		Properties p = new Properties();
		p.setProperty("ativa", Boolean.toString(ativa));
		p.setProperty("ticks", Integer.toString(ticks));
		p.setProperty("x", Integer.toString(centroX));
		p.setProperty("z", Integer.toString(centroZ));
		try (var out = Files.newOutputStream(arquivo(server))) {
			p.store(out, "Campanha Corrupcao");
		} catch (IOException e) {
			System.err.println("[corrupcao] nao foi possivel salvar: " + e);
		}
	}
}

package com.corrupcao;

import java.util.LinkedHashMap;
import java.util.List;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorType;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import java.util.Map;
import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;

public class Corrupcao implements ModInitializer {
	public static final String MOD_ID = "corrupcao";

	public static final Block GRAMA_CORROMPIDA_1 = block("grama_corrompida_1", GlitchBlock::new,
			BlockBehaviour.Properties.of().sound(SoundType.GRASS).strength(0.6F, 0.6F).lightLevel(state -> 6));
	public static final Block GRAMA_CORROMPIDA_2 = block("grama_corrompida_2", GlitchBlock::new,
			BlockBehaviour.Properties.of().sound(SoundType.GRASS).strength(0.6F, 0.6F).lightLevel(state -> 6));
	public static final Block GRAMA_CORROMPIDA_3 = block("grama_corrompida_3", GlitchBlock::new,
			BlockBehaviour.Properties.of().sound(SoundType.GRASS).strength(0.6F, 0.6F).lightLevel(state -> 6));
	public static final Block PEDRA_CORROMPIDA = block("pedra_corrompida", GlitchBlock::new,
			BlockBehaviour.Properties.of().sound(SoundType.STONE).strength(1.5F, 6F).requiresCorrectToolForDrops().lightLevel(state -> 6));
	public static final Block SEM_TEXTURA = block("sem_textura", GlitchBlock::new,
			BlockBehaviour.Properties.of().sound(SoundType.STONE).strength(1.5F, 6F).lightLevel(state -> 6));
	public static final Block ESTATICA = block("estatica", GlitchBlock::new,
			BlockBehaviour.Properties.of().sound(SoundType.SAND).strength(0.8F, 0.8F).lightLevel(state -> 6));
	public static final Block VAZIO = block("vazio", GlitchBlock::new,
			BlockBehaviour.Properties.of().sound(SoundType.WOOL).strength(1F, 6F).lightLevel(state -> 0));
	public static final Block ERRO_CRITICO = block("erro_critico", GlitchBlock::new,
			BlockBehaviour.Properties.of().sound(SoundType.METAL).strength(2F, 6F).lightLevel(state -> 10));
	public static final Block BLOCO_BRANCO = block("bloco_branco", GlitchBlock::new,
			BlockBehaviour.Properties.of().sound(SoundType.STONE).strength(1.5F, 6F).lightLevel(state -> 15));
	public static final Block BLOCO_VOID = block("bloco_void", GlitchBlock::new,
			BlockBehaviour.Properties.of().sound(SoundType.WOOL).strength(1.5F, 6F));

	public static final Item DADO_CORROMPIDO = item("dado_corrompido", new Item.Properties());
	public static final Item ITEM_NULO = item("item_nulo", new Item.Properties());
	public static final Item CHUNK_QUEBRADO = item("chunk_quebrado", new Item.Properties());
	public static final Item PACOTE_PERDIDO = item("pacote_perdido", new Item.Properties());
	public static final Item LOG_SERVIDOR = item("log_servidor", new Item.Properties().stacksTo(1)
			.component(DataComponents.LORE, new ItemLore(List.of(
					Component.translatable("item.corrupcao.log_servidor.lore")))));

	private static final ToolMaterial MATERIAL_CORROMPIDO = new ToolMaterial(
			BlockTags.INCORRECT_FOR_NETHERITE_TOOL, 9999, 30.0F, 40.0F, 30, ItemTags.NETHERITE_TOOL_MATERIALS);

	public static final Item ESPADA_CORROMPIDA = item("espada_corrompida", new Item.Properties()
			.sword(MATERIAL_CORROMPIDO, 5.0F, -1.0F)
			.rarity(Rarity.EPIC)
			.fireResistant()
			.component(DataComponents.UNBREAKABLE, Unit.INSTANCE));

	public static final Item FOICE_CORROMPIDA = item("foice_corrompida", new Item.Properties()
			.sword(MATERIAL_CORROMPIDO, 2.0F, -2.4F).fireResistant().component(DataComponents.UNBREAKABLE, Unit.INSTANCE));
	public static final Item LANCA_CORROMPIDA = item("lanca_corrompida", new Item.Properties()
			.spear(MATERIAL_CORROMPIDO, 2.8F, 0.3F, 1.4F, 1.1F, 2.0F, 1.1F, 0.15F, 0.25F, 0.45F)
			.fireResistant().component(DataComponents.UNBREAKABLE, Unit.INSTANCE));
	public static final Item TRIDENTE_CORROMPIDO = item("tridente_corrompido", TridentItem::new, new Item.Properties()
			.attributes(TridentItem.createAttributes()).component(DataComponents.TOOL, TridentItem.createToolProperties())
			.enchantable(15).fireResistant().component(DataComponents.UNBREAKABLE, Unit.INSTANCE));
	public static final Item CLAVA_CORROMPIDA = item("clava_corrompida", MaceItem::new, new Item.Properties()
			.attributes(MaceItem.createAttributes()).component(DataComponents.TOOL, MaceItem.createToolProperties())
			.enchantable(15).fireResistant().component(DataComponents.UNBREAKABLE, Unit.INSTANCE));

	private static final ArmorMaterial ARMADURA_ESTATICA = armadura("estatica");
	private static final ArmorMaterial ARMADURA_VOID = armadura("void");
	private static final ArmorMaterial ARMADURA_ERRO = armadura("erro");
	public static final Item HELMET_ESTATICA = item("helmet_estatica", new Item.Properties()
			.humanoidArmor(ARMADURA_ESTATICA, ArmorType.HELMET).durability(ArmorType.HELMET.getDurability(60)).fireResistant());
	public static final Item CHESTPLATE_ESTATICA = item("chestplate_estatica", new Item.Properties()
			.humanoidArmor(ARMADURA_ESTATICA, ArmorType.CHESTPLATE).durability(ArmorType.CHESTPLATE.getDurability(60)).fireResistant());
	public static final Item LEGGINGS_ESTATICA = item("leggings_estatica", new Item.Properties()
			.humanoidArmor(ARMADURA_ESTATICA, ArmorType.LEGGINGS).durability(ArmorType.LEGGINGS.getDurability(60)).fireResistant());
	public static final Item BOOTS_ESTATICA = item("boots_estatica", new Item.Properties()
			.humanoidArmor(ARMADURA_ESTATICA, ArmorType.BOOTS).durability(ArmorType.BOOTS.getDurability(60)).fireResistant());
	public static final Item HELMET_VOID = item("helmet_void", new Item.Properties()
			.humanoidArmor(ARMADURA_VOID, ArmorType.HELMET).durability(ArmorType.HELMET.getDurability(60)).fireResistant());
	public static final Item CHESTPLATE_VOID = item("chestplate_void", new Item.Properties()
			.humanoidArmor(ARMADURA_VOID, ArmorType.CHESTPLATE).durability(ArmorType.CHESTPLATE.getDurability(60)).fireResistant());
	public static final Item LEGGINGS_VOID = item("leggings_void", new Item.Properties()
			.humanoidArmor(ARMADURA_VOID, ArmorType.LEGGINGS).durability(ArmorType.LEGGINGS.getDurability(60)).fireResistant());
	public static final Item BOOTS_VOID = item("boots_void", new Item.Properties()
			.humanoidArmor(ARMADURA_VOID, ArmorType.BOOTS).durability(ArmorType.BOOTS.getDurability(60)).fireResistant());
	public static final Item HELMET_ERRO = item("helmet_erro", new Item.Properties()
			.humanoidArmor(ARMADURA_ERRO, ArmorType.HELMET).durability(ArmorType.HELMET.getDurability(60)).fireResistant());
	public static final Item CHESTPLATE_ERRO = item("chestplate_erro", new Item.Properties()
			.humanoidArmor(ARMADURA_ERRO, ArmorType.CHESTPLATE).durability(ArmorType.CHESTPLATE.getDurability(60)).fireResistant());
	public static final Item LEGGINGS_ERRO = item("leggings_erro", new Item.Properties()
			.humanoidArmor(ARMADURA_ERRO, ArmorType.LEGGINGS).durability(ArmorType.LEGGINGS.getDurability(60)).fireResistant());
	public static final Item BOOTS_ERRO = item("boots_erro", new Item.Properties()
			.humanoidArmor(ARMADURA_ERRO, ArmorType.BOOTS).durability(ArmorType.BOOTS.getDurability(60)).fireResistant());

	private static final ArmorMaterial ARMADURA_ANTIVIRUS = armadura("antivirus");
	public static final Item HELMET_ANTIVIRUS = item("helmet_antivirus", new Item.Properties()
			.humanoidArmor(ARMADURA_ANTIVIRUS, ArmorType.HELMET).durability(ArmorType.HELMET.getDurability(40)));
	public static final Item CHESTPLATE_ANTIVIRUS = item("chestplate_antivirus", new Item.Properties()
			.humanoidArmor(ARMADURA_ANTIVIRUS, ArmorType.CHESTPLATE).durability(ArmorType.CHESTPLATE.getDurability(40)));
	public static final Item LEGGINGS_ANTIVIRUS = item("leggings_antivirus", new Item.Properties()
			.humanoidArmor(ARMADURA_ANTIVIRUS, ArmorType.LEGGINGS).durability(ArmorType.LEGGINGS.getDurability(40)));
	public static final Item BOOTS_ANTIVIRUS = item("boots_antivirus", new Item.Properties()
			.humanoidArmor(ARMADURA_ANTIVIRUS, ArmorType.BOOTS).durability(ArmorType.BOOTS.getDurability(40)));
	public static final Item VACINA = item("vacina", ItemVacina::new, new Item.Properties().stacksTo(16));

	private static ArmorMaterial armadura(String nome) {
		return new ArmorMaterial(60, Map.of(ArmorType.HELMET, 4, ArmorType.CHESTPLATE, 9, ArmorType.LEGGINGS, 7, ArmorType.BOOTS, 4),
				25, SoundEvents.ARMOR_EQUIP_DIAMOND, 4.0F, 0.15F, ItemTags.REPAIRS_DIAMOND_ARMOR,
				ResourceKey.create(EquipmentAssets.ROOT_ID, id(nome)));
	}

	public static final Map<String, Block> VARIANTES = new LinkedHashMap<>();

	static {
		variante("dirt", SoundType.GRAVEL, 0.5F);
		variante("cobblestone", SoundType.STONE, 2F);
		variante("sand", SoundType.SAND, 0.5F);
		variante("gravel", SoundType.GRAVEL, 0.6F);
		variante("deepslate", SoundType.STONE, 3F);
		variante("andesite", SoundType.STONE, 1.5F);
		variante("granite", SoundType.STONE, 1.5F);
		variante("diorite", SoundType.STONE, 1.5F);
		variante("oak_log", SoundType.WOOD, 2F);
		variante("spruce_log", SoundType.WOOD, 2F);
		variante("birch_log", SoundType.WOOD, 2F);
		variante("oak_leaves", SoundType.GRASS, 0.2F);
		variante("oak_planks", SoundType.WOOD, 2F);
		variante("spruce_planks", SoundType.WOOD, 2F);
		variante("birch_planks", SoundType.WOOD, 2F);
		variante("glass", SoundType.GLASS, 0.3F);
		variante("bricks", SoundType.STONE, 2F);
		variante("stone_bricks", SoundType.STONE, 1.5F);
		variante("sandstone", SoundType.STONE, 0.8F);
		variante("snow_block", SoundType.SNOW, 0.2F);
		variante("terracotta", SoundType.STONE, 1.2F);
		variante("coal_ore", SoundType.STONE, 3F);
		variante("iron_ore", SoundType.STONE, 3F);
	}

	private static void variante(String nome, SoundType som, float dureza) {
		BlockBehaviour.Properties p = BlockBehaviour.Properties.of().sound(som).strength(dureza, 3.0F);
		if (nome.equals("glass") || nome.equals("oak_leaves")) p = p.noOcclusion();
		VARIANTES.put(nome, block("corrompido_" + nome, GlitchBlock::new, p));
	}

	public static final Item ARQUIVO_INFECTADO = item("arquivo_infectado", props -> new ItemCampanha(props, true),
			new Item.Properties().stacksTo(1));
	public static final Item RESTAURADOR = item("restaurador", props -> new ItemCampanha(props, false),
			new Item.Properties().stacksTo(1).fireResistant());
	public static final Item FRAGMENTO_BACKUP = item("fragmento_backup", new Item.Properties());

	private static Identifier id(String name) {
		return Identifier.fromNamespaceAndPath(MOD_ID, name);
	}

	private static Block block(String name, Function<BlockBehaviour.Properties, Block> factory, BlockBehaviour.Properties properties) {
		BlockItemId ids = BlockItemId.create(id(name), id(name));
		Block block = factory.apply(properties.setId(ids.block()));
		Registry.register(BuiltInRegistries.BLOCK, ids.block(), block);
		Registry.register(BuiltInRegistries.ITEM, ids.item(),
				new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(ids.item())));
		return block;
	}

	private static Item item(String name, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, new Item(properties.setId(key)));
	}

	private static Item item(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(name));
		return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
	}

	@Override
	public void onInitialize() {
		Campanha.registrar();
		Infeccao.registrar();
		// pacote opcional que buga as texturas dos mobs
		FabricLoader.getInstance().getModContainer(MOD_ID).ifPresent(container -> ResourceLoader.registerBuiltinPack(
				id("mobs_bugados"), container, Component.literal("Corrupção: mobs bugados"), PackActivationType.NORMAL));
		ServerTickEvents.END_LEVEL_TICK.register(Particulas::tick);
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("aba"), FabricCreativeModeTab.builder()
				.title(Component.translatable("itemGroup.corrupcao"))
				.icon(() -> new ItemStack(DADO_CORROMPIDO))
				.displayItems((parameters, output) -> {
					var encantamentos = parameters.holders().lookupOrThrow(Registries.ENCHANTMENT);
					ItemStack espada = new ItemStack(ESPADA_CORROMPIDA);
					espada.enchant(encantamentos.getOrThrow(Enchantments.SHARPNESS), 10);
					espada.enchant(encantamentos.getOrThrow(Enchantments.FIRE_ASPECT), 5);
					espada.enchant(encantamentos.getOrThrow(Enchantments.LOOTING), 10);
					espada.enchant(encantamentos.getOrThrow(Enchantments.SWEEPING_EDGE), 5);
					espada.enchant(encantamentos.getOrThrow(Enchantments.KNOCKBACK), 2);
					output.accept(espada);
					output.accept(HELMET_ANTIVIRUS);
					output.accept(CHESTPLATE_ANTIVIRUS);
					output.accept(LEGGINGS_ANTIVIRUS);
					output.accept(BOOTS_ANTIVIRUS);
					output.accept(VACINA);
					output.accept(ARQUIVO_INFECTADO);
					output.accept(FRAGMENTO_BACKUP);
					output.accept(RESTAURADOR);
					VARIANTES.values().forEach(output::accept);
					output.accept(BLOCO_BRANCO);
					output.accept(BLOCO_VOID);
					output.accept(FOICE_CORROMPIDA);
					output.accept(LANCA_CORROMPIDA);
					output.accept(TRIDENTE_CORROMPIDO);
					output.accept(CLAVA_CORROMPIDA);
					output.accept(HELMET_ESTATICA);
					output.accept(CHESTPLATE_ESTATICA);
					output.accept(LEGGINGS_ESTATICA);
					output.accept(BOOTS_ESTATICA);
					output.accept(HELMET_VOID);
					output.accept(CHESTPLATE_VOID);
					output.accept(LEGGINGS_VOID);
					output.accept(BOOTS_VOID);
					output.accept(HELMET_ERRO);
					output.accept(CHESTPLATE_ERRO);
					output.accept(LEGGINGS_ERRO);
					output.accept(BOOTS_ERRO);
					output.accept(GRAMA_CORROMPIDA_1);
					output.accept(GRAMA_CORROMPIDA_2);
					output.accept(GRAMA_CORROMPIDA_3);
					output.accept(PEDRA_CORROMPIDA);
					output.accept(SEM_TEXTURA);
					output.accept(ESTATICA);
					output.accept(VAZIO);
					output.accept(ERRO_CRITICO);
					output.accept(DADO_CORROMPIDO);
					output.accept(ITEM_NULO);
					output.accept(CHUNK_QUEBRADO);
					output.accept(PACOTE_PERDIDO);
					output.accept(LOG_SERVIDOR);
				})
				.build());
	}
}

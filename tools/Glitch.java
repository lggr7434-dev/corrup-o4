import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import javax.imageio.ImageIO;

/** Le as texturas de diamante do Minecraft instalado pelo build e gera as versoes bugadas. */
public class Glitch {
	static final int[] CORES = {0xFFF800F8, 0xFF0A000C, 0xFF00F0F0};

	public static void main(String[] args) throws Exception {
		ZipFile jar = find(Path.of(args[0]));
		Path out = Path.of(args[1], "assets/corrupcao/textures");
		String[][] itens = {{"espada_corrompida", "diamond_sword"}, {"foice_corrompida", "diamond_hoe"},
				{"lanca_corrompida", "diamond_spear"}, {"tridente_corrompido", "trident"}, {"clava_corrompida", "mace"}};
		int seed = 1;
		for (String[] i : itens) item(jar, out, i[0], i[1], seed++, i[1].startsWith("diamond") ? 0 : 0x4AEDD9);
		blocos(jar, Path.of(args[1]));
		antivirus(jar, Path.of(args[1]));
		mobs(jar, Path.of(args[1]).resolve("resourcepacks/mobs_bugados"));
		item(jar, out, "arquivo_infectado", "filled_map", 40, 0);
		item(jar, out, "fragmento_backup", "echo_shard", 41, 0x40FF80);
		item(jar, out, "restaurador", "clock_00", 42, 0x40FF80);
		for (String n : new String[] {"arquivo_infectado", "fragmento_backup", "restaurador"}) {
			write(Path.of(args[1], "assets/corrupcao/models/item/" + n + ".json"),
					"{'parent':'minecraft:item/generated','textures':{'layer0':'corrupcao:item/g_" + n + "'}}");
			write(Path.of(args[1], "assets/corrupcao/items/" + n + ".json"),
					"{'model':{'type':'minecraft:model','model':'corrupcao:item/" + n + "'}}");
		}
		String[] sets = {"estatica", "void", "erro"};
		for (int s = 0; s < sets.length; s++) {
			for (String p : new String[] {"helmet", "chestplate", "leggings", "boots"}) {
				item(jar, out, p + "_" + sets[s], "diamond_" + p, seed++, 0);
			}
			for (String layer : new String[] {"humanoid", "humanoid_leggings", "humanoid_baby"}) {
				String src = "entity/equipment/" + layer + "/diamond";
				if (jar.getEntry("assets/minecraft/textures/" + src + ".png") == null) continue;
				save(glitch(read(jar, src), new Random(100 + s), 14, s), out.resolve("entity/equipment/" + layer + "/" + sets[s] + ".png"));
			}
		}
	}

	static void antivirus(ZipFile jar, Path root) throws Exception {
		Path tex = root.resolve("assets/corrupcao/textures");
		for (String p : new String[] {"helmet", "chestplate", "leggings", "boots"}) {
			String n = p + "_antivirus";
			BufferedImage im = read(jar, "item/diamond_" + p);
			recolor(im, 0x50FF60);
			save(im, tex.resolve("item/g_" + n + ".png"));
			write(root.resolve("assets/corrupcao/models/item/" + n + ".json"),
					"{'parent':'minecraft:item/generated','textures':{'layer0':'corrupcao:item/g_" + n + "'}}");
			write(root.resolve("assets/corrupcao/items/" + n + ".json"), "{'model':{'type':'minecraft:model','model':'corrupcao:item/" + n + "'}}");
		}
		for (String layer : new String[] {"humanoid", "humanoid_leggings", "humanoid_baby"}) {
			String src = "entity/equipment/" + layer + "/diamond";
			if (jar.getEntry("assets/minecraft/textures/" + src + ".png") == null) continue;
			BufferedImage im = read(jar, src);
			recolor(im, 0x50FF60);
			save(im, tex.resolve("entity/equipment/" + layer + "/antivirus.png"));
		}
		write(root.resolve("assets/corrupcao/equipment/antivirus.json"),
				"{'layers':{'humanoid':[{'texture':'corrupcao:antivirus'}],'humanoid_baby':[{'texture':'corrupcao:antivirus'}],'humanoid_leggings':[{'texture':'corrupcao:antivirus'}]}}");
		// vacina e icone do efeito
		BufferedImage vacina = read(jar, "item/potion");
		recolor(vacina, 0x50FF60);
		save(vacina, tex.resolve("item/g_vacina.png"));
		write(root.resolve("assets/corrupcao/models/item/vacina.json"), "{'parent':'minecraft:item/generated','textures':{'layer0':'corrupcao:item/g_vacina'}}");
		write(root.resolve("assets/corrupcao/items/vacina.json"), "{'model':{'type':'minecraft:model','model':'corrupcao:item/vacina'}}");
		BufferedImage icone = new BufferedImage(18, 18, BufferedImage.TYPE_INT_ARGB);
		for (int x = 1; x < 17; x++) for (int y = 1; y < 17; y++) icone.setRGB(x, y, CORES[(x - 1) / 8 == (y - 1) / 8 ? 0 : 1]);
		save(icone, tex.resolve("mob_effect/corrompido.png"));
	}

	/** Copia todas as texturas de entidades, totalmente embaralhadas, para o pacote opcional. */
	static void mobs(ZipFile jar, Path pack) throws Exception {
		Random r = new Random(9);
		for (ZipEntry e : Collections.list(jar.entries())) {
			String nome = e.getName();
			if (!nome.startsWith("assets/minecraft/textures/entity/") || !nome.endsWith(".png") || nome.contains("/equipment/")) continue;
			BufferedImage in = ImageIO.read(jar.getInputStream(e));
			int w = in.getWidth(), h = in.getHeight();
			BufferedImage im = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
			int bloco = Math.max(2, w / 16);
			int dx = 0, tipo = 0;
			for (int y = 0; y < h; y++) {
				if (y % bloco == 0) dx = (r.nextInt(5) - 2) * bloco;
				for (int x = 0; x < w; x++) {
					if (x % bloco == 0) tipo = r.nextInt(5);
					int original = in.getRGB(x, y);
					if ((original >>> 24) == 0) continue;
					// mantem o contorno do modelo e troca o conteudo
					int c = in.getRGB(Math.floorMod(x + dx, w), y);
					if ((c >>> 24) == 0) c = CORES[1];
					if (tipo == 0) c = CORES[0];
					else if (tipo == 1) c = CORES[1];
					else if (tipo == 2 && y % 3 == 0) c = CORES[2];
					im.setRGB(x, y, c);
				}
			}
			save(im, pack.resolve(nome));
		}
		// o formato do pacote vem da propria versao do jogo
		String versao = new String(jar.getInputStream(jar.getEntry("version.json")).readAllBytes());
		var major = java.util.regex.Pattern.compile("\"resource_major\"\\s*:\\s*(\\d+)").matcher(versao);
		var minor = java.util.regex.Pattern.compile("\"resource_minor\"\\s*:\\s*(\\d+)").matcher(versao);
		if (!major.find() || !minor.find()) throw new IOException("Formato de pacote nao encontrado em version.json");
		String formato = "[" + major.group(1) + "," + minor.group(1) + "]";
		write(pack.resolve("pack.mcmeta"), "{'pack':{'description':'Mobs bugados','min_format':" + formato + ",'max_format':" + formato + "}}");
	}

	static void blocos(ZipFile jar, Path out) throws Exception {
		String[] nomes = {"dirt", "cobblestone", "sand", "gravel", "deepslate", "andesite", "granite", "diorite", "oak_log", "spruce_log", "birch_log", "oak_leaves", "oak_planks", "spruce_planks", "birch_planks", "glass", "bricks", "stone_bricks", "sandstone", "snow_block", "terracotta", "coal_ore", "iron_ore"};
		int seed = 500;
		for (String n : nomes) {
			String src = n.equals("snow_block") ? "snow" : n;
			BufferedImage base = read(jar, "block/" + src);
			if (n.equals("oak_leaves")) recolor(base, 0x59AE30);
			Random r = new Random(seed++);
			BufferedImage fixo = glitch(base, r, 1, 0);
			int w = fixo.getWidth();
			for (int i = 0; i < 3; i++) {
				int x = r.nextInt(4) * 4, y = r.nextInt(4) * 4;
				for (int a = x; a < x + 4; a++) for (int b = y; b < y + 4; b++) {
					if ((fixo.getRGB(a, b) >>> 24) != 0) fixo.setRGB(a, b, CORES[i % 2]);
				}
			}
			BufferedImage sheet = new BufferedImage(w, w * 8, BufferedImage.TYPE_INT_ARGB);
			for (int f = 0; f < 8; f++) {
				BufferedImage q = f == 3 || f == 6 ? glitch(fixo, r, 3, 0) : fixo;
				sheet.setRGB(0, f * w, w, w, q.getRGB(0, 0, w, w, null, 0, w), 0, w);
			}
			String id = "corrompido_" + n;
			Path png = out.resolve("assets/corrupcao/textures/block/" + id + ".png");
			save(sheet, png);
			Files.writeString(Path.of(png + ".mcmeta"), "{\"animation\":{\"frametime\":4}}");
			write(out.resolve("assets/corrupcao/blockstates/" + id + ".json"), "{'variants':{'':{'model':'corrupcao:block/" + id + "'}}}");
			write(out.resolve("assets/corrupcao/models/block/" + id + ".json"),
					"{'parent':'minecraft:block/cube_all','textures':{'all':'corrupcao:block/" + id + "'}}");
			write(out.resolve("assets/corrupcao/items/" + id + ".json"), "{'model':{'type':'minecraft:model','model':'corrupcao:block/" + id + "'}}");
			write(out.resolve("data/corrupcao/loot_table/blocks/" + id + ".json"),
					"{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':'corrupcao:" + id + "'}]}]}");
		}
	}

	static void write(Path p, String json) throws IOException {
		Files.createDirectories(p.getParent());
		Files.writeString(p, json.replace('\'', '"'));
	}

	static void item(ZipFile jar, Path out, String name, String src, int seed, int tint) throws Exception {
		BufferedImage base = read(jar, "item/" + src);
		if (tint != 0) recolor(base, tint);
		int w = base.getWidth(), h = base.getHeight();
		BufferedImage sheet = new BufferedImage(w, h * 8, BufferedImage.TYPE_INT_ARGB);
		Random r = new Random(seed);
		int style = name.endsWith("void") ? 1 : name.endsWith("erro") ? 2 : 0;
		BufferedImage fixo = glitch(base, r, 2, style);
		for (int f = 0; f < 8; f++) {
			BufferedImage frame = (f == 2 || f == 3 || f == 6) ? glitch(fixo, r, 4, style) : fixo;
			sheet.setRGB(0, f * h, w, h, frame.getRGB(0, 0, w, h, null, 0, w), 0, w);
		}
		Path png = out.resolve("item/g_" + name + ".png");
		save(sheet, png);
		Files.writeString(Path.of(png + ".mcmeta"), "{\"animation\":{\"frametime\":3}}");
	}

	static void recolor(BufferedImage im, int rgb) {
		for (int y = 0; y < im.getHeight(); y++) for (int x = 0; x < im.getWidth(); x++) {
			int c = im.getRGB(x, y);
			int l = (((c >> 16) & 255) + ((c >> 8) & 255) + (c & 255)) / 3 + 60;
			int rr = Math.min(255, ((rgb >> 16) & 255) * l / 200), g = Math.min(255, ((rgb >> 8) & 255) * l / 200), b = Math.min(255, (rgb & 255) * l / 200);
			im.setRGB(x, y, (c & 0xFF000000) | (rr << 16) | (g << 8) | b);
		}
	}

	/** Desloca faixas e troca pixels por cores de textura faltando, sem perder o formato original. */
	static BufferedImage glitch(BufferedImage src, Random r, int cortes, int style) {
		int w = src.getWidth(), h = src.getHeight();
		BufferedImage im = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		im.setRGB(0, 0, w, h, src.getRGB(0, 0, w, h, null, 0, w), 0, w);
		for (int i = 0; i < cortes; i++) {
			int y = r.nextInt(h), alt = 1 + r.nextInt(2), dx = r.nextBoolean() ? 1 : -1;
			int cor = style == 1 ? CORES[1] : style == 2 ? 0xFFE01020 : CORES[r.nextInt(3)];
			for (int yy = y; yy < Math.min(h, y + alt); yy++) {
				int[] linha = src.getRGB(0, yy, w, 1, null, 0, w);
				for (int x = 0; x < w; x++) {
					int c = x - dx >= 0 && x - dx < w ? linha[x - dx] : 0;
					if ((c >>> 24) != 0 && r.nextInt(3) == 0) c = cor;
					im.setRGB(x, yy, c);
				}
			}
		}
		for (int i = 0; i < w * h / 24; i++) {
			int x = r.nextInt(w), y = r.nextInt(h);
			if ((im.getRGB(x, y) >>> 24) != 0) im.setRGB(x, y, CORES[style == 1 ? 1 : r.nextInt(2)]);
		}
		return im;
	}

	static BufferedImage read(ZipFile jar, String path) throws IOException {
		ZipEntry e = jar.getEntry("assets/minecraft/textures/" + path + ".png");
		if (e == null) throw new IOException("Textura nao encontrada no Minecraft: " + path);
		BufferedImage in = ImageIO.read(jar.getInputStream(e));
		BufferedImage im = new BufferedImage(in.getWidth(), in.getHeight(), BufferedImage.TYPE_INT_ARGB);
		im.createGraphics().drawImage(in, 0, 0, null);
		return im;
	}

	static void save(BufferedImage im, Path p) throws IOException {
		Files.createDirectories(p.getParent());
		ImageIO.write(im, "png", p.toFile());
	}

	static ZipFile find(Path cache) throws IOException {
		try (var walk = Files.walk(cache)) {
			for (Path p : walk.filter(f -> f.toString().endsWith(".jar")).toList()) {
				ZipFile z = new ZipFile(p.toFile());
				if (z.getEntry("assets/minecraft/textures/item/diamond_sword.png") != null) return z;
				z.close();
			}
		}
		throw new IOException("Jar do Minecraft com texturas nao encontrado em " + cache);
	}
}

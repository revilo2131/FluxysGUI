package cleanui.feature;

import cleanui.data.Config;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

/**
 * Cosmetics on your own player: hats and crowns on the head, wings or a cloak on the back, and an extra
 * (orbiting gems, a tail). Smooth meshes (curved sheets, lathed shapes, tubes) wearing a painted texture
 * sheet (tools/GenCosmetics.java), in pixel units on the player model's head or body so they follow every
 * pose. Only your player gets them, and only you see them: nothing is sent to the server.
 */
public final class Cosmetics extends RenderLayer<AvatarRenderState, PlayerModel> {
	public record Item(String id, String name, int color) {}

	public static final List<Item> HEAD = List.of(new Item("NONE", "None", 0), new Item("CROWN", "Crown", 0xF5C542),
			new Item("TOP_HAT", "Top hat", 0x2A2A33), new Item("HALO", "Halo", 0xFFE27A), new Item("BANDANA", "Bandana", 0xC8102E),
			new Item("CAT_EARS", "Cat ears", 0x3A3A40), new Item("HORNS", "Devil horns", 0xB3121E), new Item("WIZARD", "Wizard hat", 0x5B36A8),
			new Item("PARTY", "Party hat", 0xFF5FA2));
	public static final List<Item> BACK = List.of(new Item("NONE", "None", 0), new Item("ANGEL", "Angel wings", 0xFFFFFF),
			new Item("DEMON", "Demon wings", 0xA01428), new Item("VOID", "Void wings", 0xFFFFFF), new Item("BUTTERFLY", "Butterfly", 0x3FA9F5));
	public static final List<Item> CAPES = List.of(new Item("NONE", "None", 0), new Item("GALAXY", "Galaxy", 0xFFFFFF),
			new Item("AURORA", "Aurora", 0xFFFFFF), new Item("EMBER", "Ember", 0xFFFFFF), new Item("OCEAN", "Ocean", 0xFFFFFF),
			new Item("CLOAK", "Royal cloak", 0x9A1C1C), new Item("CLASSIC", "Classic", 0x3F6FE0));
	public static final List<Item> EXTRA = List.of(new Item("NONE", "None", 0), new Item("ORBIT", "Orbiting gems", 0xB070FF),
			new Item("TAIL", "Devil tail", 0xB3121E));
	/** The palette offered in the menu (-1 = the cosmetic's own colour, -2 = rainbow). */
	public static final int[] PALETTE = {-1, 0xF5C542, 0xE03030, 0xFF8A1E, 0xFFE34A, 0x7BE04A, 0x2E9E3E, 0x4AD8E0, 0x3F6FE0,
			0x9B4AE0, 0xFF6FB5, 0xFFFFFF, 0x2B2B30, -2};

	private static final Identifier ATLAS = Identifier.fromNamespaceAndPath("cleanui", "textures/cosmetic/atlas.png"),
			CAPE_SHEET = Identifier.fromNamespaceAndPath("cleanui", "textures/cosmetic/capes.png");
	private static final int GLOW = 0xF000F0, WHITE = 0xFFFFFF, GOLD = 0xF5C542;

	/** A spot on a texture sheet, as fractions of it. */
	record R(Identifier tex, float u0, float v0, float u1, float v1) {
		/** From pixels of the 1024 sheet; must match tools/GenCosmetics.java. */
		static R px(int x, int y, int w, int h) {
			return new R(ATLAS, x / 1024f, y / 1024f, (x + w) / 1024f, (y + h) / 1024f);
		}

		/** From pixels of the capes sheet. */
		static R cape(int x, int y, int w, int h) {
			return new R(CAPE_SHEET, x / 1024f, y / 1024f, (x + w) / 1024f, (y + h) / 1024f);
		}

		/** The top {@code f} of this spot. */
		R top(float f) {
			return new R(tex, u0, v0, u1, v0 + (v1 - v0) * f);
		}

		/** The spot in its sheet's pixels: x, y, w, h (for drawing it in menus). */
		int[] pixels() {
			return new int[]{Math.round(u0 * 1024), Math.round(v0 * 1024), Math.round((u1 - u0) * 1024), Math.round((v1 - v0) * 1024)};
		}
	}

	static final R ANGEL = R.px(0, 0, 512, 384), DEMON = R.px(512, 0, 512, 384), BUTTERFLY = R.px(0, 384, 384, 384),
			CLOTH = R.px(384, 384, 256, 384), TRIM = R.px(640, 384, 64, 384), CROWN = R.px(704, 384, 320, 128),
			RUBY = R.px(704, 512, 64, 64), SAPPHIRE = R.px(768, 512, 64, 64), EMERALD = R.px(704, 576, 64, 64), PEARL = R.px(768, 576, 64, 64),
			FELT = R.px(832, 512, 192, 128), RIBBON = R.px(704, 640, 320, 32), BUCKLE = R.px(704, 672, 64, 64), STAR = R.px(768, 672, 64, 64),
			MOON = R.px(832, 672, 64, 64), EMBLEM = R.px(896, 672, 64, 64), DOT = R.px(960, 672, 64, 64), FUR = R.px(704, 736, 256, 32),
			EAR = R.px(0, 768, 128, 128), EAR_INNER = R.px(0, 896, 128, 128), HORN = R.px(128, 768, 64, 256), HALO_GLOW = R.px(192, 768, 256, 256),
			BANDANA_CLOTH = R.px(448, 768, 256, 256), STRIPES = R.px(704, 768, 128, 128), SPADE = R.px(832, 768, 128, 128),
			FEATHER = R.px(960, 768, 64, 128), METAL = R.px(704, 896, 128, 64), PLAIN = R.px(1010, 1010, 12, 12),
			GALAXY = R.cape(0, 0, 256, 416), AURORA = R.cape(256, 0, 256, 416), EMBER = R.cape(512, 0, 256, 416), OCEAN = R.cape(768, 0, 256, 416),
			VOID = R.cape(0, 448, 512, 384);

	/** A menu card's picture for an item: its texture sheet and spot (x, y, w, h in pixels), or null (the menu shows an item icon). */
	public record Thumb(Identifier tex, int[] px) {}

	public static Thumb thumbnail(String id) {
		R r = switch (id) {
			case "GALAXY" -> GALAXY;
			case "AURORA" -> AURORA;
			case "EMBER" -> EMBER;
			case "OCEAN" -> OCEAN;
			case "CLOAK", "CLASSIC" -> CLOTH;
			case "ANGEL" -> ANGEL;
			case "DEMON" -> DEMON;
			case "VOID" -> VOID;
			case "BUTTERFLY" -> BUTTERFLY;
			default -> null;
		};
		return r == null ? null : new Thumb(r.tex(), r.pixels());
	}

	public Cosmetics(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
		super(parent);
	}

	/** How fast you're moving, 0 (still) .. 1 (sprinting), eased every frame. */
	private static float moving;
	/**
	 * How far each animation has got. They add up a little every frame at a rate set by your speed, so speeding
	 * up or slowing down only changes how fast they go, never where they are (time x speed would jump).
	 */
	private static double capePhase, wingPhase, flutterPhase;
	private static long lastFrame;

	private static float advance(Minecraft mc) {
		long now = System.nanoTime();
		float dt = lastFrame == 0 ? 0 : Math.min(0.1f, (now - lastFrame) / 1e9f);
		lastFrame = now;
		var v = mc.player.getDeltaMovement();
		float target = (float) Math.min(1, Math.sqrt(v.x * v.x + v.z * v.z) * 4.5);
		moving += (target - moving) * (1 - (float) Math.exp(-dt * 2.5f));
		float ticks = dt * 20;
		capePhase += ticks * (0.22 + moving * 0.38);
		wingPhase += ticks * (0.09 + moving * 0.12);
		flutterPhase += ticks * (0.22 + moving * 0.18);
		return moving;
	}

	/** The colour to draw with: the picked one, the cosmetic's own, or a hue that moves with time. */
	static int color(int picked, int own, float age, float offset) {
		if (picked == -2) return 0xFFFFFF & java.awt.Color.HSBtoRGB((age / 120f + offset) % 1f, 0.65f, 1f);
		return picked == -1 ? own : picked;
	}

	static int shade(int rgb, float f) {
		int r = Math.min(255, Math.round((rgb >> 16 & 255) * f)), g = Math.min(255, Math.round((rgb >> 8 & 255) * f)), b = Math.min(255, Math.round((rgb & 255) * f));
		return r << 16 | g << 8 | b;
	}

	static int mix(int a, int b, float t) {
		int r = Math.round((a >> 16 & 255) * (1 - t) + (b >> 16 & 255) * t), g = Math.round((a >> 8 & 255) * (1 - t) + (b >> 8 & 255) * t);
		return r << 16 | g << 8 | Math.round((a & 255) * (1 - t) + (b & 255) * t);
	}

	private static Item find(List<Item> items, String id) {
		for (Item i : items) if (i.id().equals(id)) return i;
		return items.getFirst();
	}

	@Override
	public void submit(PoseStack pose, SubmitNodeCollector nodes, int light, AvatarRenderState s, float yRot, float xRot) {
		Config c = Config.get();
		Minecraft mc = Minecraft.getInstance();
		if (!c.cosmetics || s.isInvisible || mc.player == null || s.id != mc.player.getId()) return;
		float age = s.ageInTicks, speed = advance(mc);
		PlayerModel model = getParentModel();
		if (!c.cosCape.equals("NONE")) {
			pose.pushPose();
			model.body.translateAndRotate(pose);
			pose.scale(1 / 16f, 1 / 16f, 1 / 16f);
			cape(pose, nodes, light, s, c.cosCape, color(c.cosCapeColor, find(CAPES, c.cosCape).color(), age, 0.5f), age, speed, c.cosClothCape);
			pose.popPose();
		}
		if (!c.cosHead.equals("NONE")) {
			pose.pushPose();
			model.head.translateAndRotate(pose);
			pose.scale(1 / 16f, 1 / 16f, 1 / 16f);
			if (!s.headEquipment.isEmpty()) { // sit on the helmet, not inside it
				pose.translate(0, -1, 0);
				pose.scale(1.12f, 1.12f, 1.12f);
			}
			head(pose, nodes, light, c.cosHead, color(c.cosHeadColor, find(HEAD, c.cosHead).color(), age, 0), age);
			pose.popPose();
		}
		if (!c.cosBack.equals("NONE")) {
			pose.pushPose();
			model.body.translateAndRotate(pose);
			pose.scale(1 / 16f, 1 / 16f, 1 / 16f);
			back(pose, nodes, light, c.cosBack, color(c.cosBackColor, find(BACK, c.cosBack).color(), age, 0.33f), age, speed);
			pose.popPose();
		}
		if (!c.cosExtra.equals("NONE")) {
			pose.pushPose();
			model.body.translateAndRotate(pose);
			pose.scale(1 / 16f, 1 / 16f, 1 / 16f);
			extra(pose, nodes, light, c.cosExtra, c.cosExtraColor, find(EXTRA, c.cosExtra).color(), age);
			pose.popPose();
		}
	}

	// ---- head (head space in pixels: top of the head at y = -8, face toward -z, y grows downward) ----

	private static void head(PoseStack pose, SubmitNodeCollector nodes, int light, String id, int col, float age) {
		Mesh m = new Mesh();
		switch (id) {
			case "CROWN" -> {
				m.lathe(0, 0, new float[][]{{4.6f, -9.4f}, {4.3f, -10.8f}, {3.4f, -11.8f}, {1.8f, -12.4f}, {0, -12.5f}}, 24, CLOTH, 1, 0x8A1530); // velvet
				m.lathe(0, 0, new float[][]{{4.85f, -13.6f}, {4.85f, -8.0f}}, 32, CROWN, 4, col); // the band with its points (cut out)
				m.lathe(0, 0, new float[][]{{4.95f, -8.45f}, {4.95f, -8.0f}}, 32, METAL, 4, shade(col, 0.8f)); // rim
				for (int i = 0; i < 4; i++) { // pearls on the points
					double tall = Math.toRadians(i * 90 + 45), mid = Math.toRadians(i * 90);
					m.sphere((float) Math.cos(tall) * 4.85f, -13.55f, (float) Math.sin(tall) * 4.85f, 0.5f, 8, PEARL, WHITE);
					m.sphere((float) Math.cos(mid) * 4.85f, -13.1f, (float) Math.sin(mid) * 4.85f, 0.38f, 8, PEARL, WHITE);
				}
				R[] gems = {SAPPHIRE, EMERALD, SAPPHIRE, RUBY}; // right, back, left, front
				for (int i = 0; i < 4; i++) m.onCylinder(Math.toRadians(i * 90), 5.0f, -8.95f, 1.5f, 1.5f, gems[i], WHITE);
			}
			case "TOP_HAT" -> {
				m.lathe(0, 0, new float[][]{{6.7f, -8.95f}, {6.45f, -8.5f}, {5.9f, -8.25f}, {4.3f, -8.2f}, {3.9f, -8.3f}}, 32, FELT, 2, shade(col, 0.9f)); // curled brim
				m.lathe(0, 0, new float[][]{{6.7f, -8.95f}, {6.4f, -8.3f}, {3.9f, -8.0f}}, 32, FELT, 2, shade(col, 0.75f)); // its underside
				m.lathe(0, 0, new float[][]{{3.9f, -8.3f}, {3.95f, -11.5f}, {4.15f, -15.2f}, {4.05f, -15.55f}, {2.2f, -15.65f}, {0, -15.65f}}, 32, FELT, 2, col);
				m.lathe(0, 0, new float[][]{{4.0f, -10.4f}, {3.99f, -8.35f}}, 32, RIBBON, 2, WHITE); // ribbon band
				m.onCylinder(Math.toRadians(270), 4.1f, -9.35f, 1.7f, 1.5f, BUCKLE, WHITE);
				m.plane(new float[]{4.1f, -16.0f, 1.4f}, new float[]{0, 0, -1.9f}, new float[]{-0.35f, 5.8f, -1.6f}, FEATHER, WHITE); // feather in the band
			}
			case "HALO" -> {
				pose.pushPose();
				pose.translate(0, -12.5f + (float) Math.sin(age * 0.1f) * 0.5f, 0);
				pose.mulPose(Axis.YP.rotationDegrees(age * 1.5f));
				m.ring(0, 0, 0, 5.0f, 0.5f, 40, 8, METAL, col);
				m.plane(new float[]{-7.5f, 0, -7.5f}, new float[]{15, 0, 0}, new float[]{0, 0, 15}, HALO_GLOW, 0xC0000000 | col);
				for (int k = 0; k < 5; k++) { // sparkles circling the other way
					double a = k * Math.PI * 2 / 5 - age * 0.08;
					m.sprite((float) Math.cos(a) * 6.3f, (float) Math.sin(age * 0.2f + k) * 0.8f, (float) Math.sin(a) * 6.3f, 0.9f, DOT, 0xE0000000 | mix(col, WHITE, 0.6f));
				}
				m.flush(pose, nodes, GLOW, Mesh.GLOW);
				pose.popPose();
				return;
			}
			case "BANDANA" -> {
				float h = 4.42f, top = -8.42f, edge = -5.6f;
				R side = BANDANA_CLOTH.top(0.35f);
				m.plane(new float[]{-h, top, -h}, new float[]{2 * h, 0, 0}, new float[]{0, 0, 2 * h}, BANDANA_CLOTH, col) // over the top
						.plane(new float[]{-h, top, -h}, new float[]{2 * h, 0, 0}, new float[]{0, edge - top, 0}, side, col)
						.plane(new float[]{h, top, h}, new float[]{-2 * h, 0, 0}, new float[]{0, edge - top, 0}, side, shade(col, 0.92f))
						.plane(new float[]{-h, top, h}, new float[]{0, 0, -2 * h}, new float[]{0, edge - top, 0}, side, shade(col, 0.95f))
						.plane(new float[]{h, top, -h}, new float[]{0, 0, 2 * h}, new float[]{0, edge - top, 0}, side, shade(col, 0.95f));
				List<float[]> rim = new ArrayList<>(); // a rolled edge round the forehead, rounded at the corners
				for (int k = 0; k < 4; k++)
					for (int j = 0; j <= 4; j++) {
						double a = Math.toRadians(k * 90 + j * 22.5 - 135);
						rim.add(new float[]{(float) (Math.signum(Math.round(Math.cos(a) * 1000)) * 3.85 + Math.cos(a) * 0.65), edge,
								(float) (Math.signum(Math.round(Math.sin(a) * 1000)) * 3.85 + Math.sin(a) * 0.65)});
					}
				m.tube(rim, k -> 0.42f, 6, BANDANA_CLOTH, shade(col, 0.78f), true);
				m.sphere(0, -5.5f, 4.95f, 0.95f, 10, BANDANA_CLOTH, shade(col, 0.8f)); // knot
				for (int s = -1; s <= 1; s += 2) { // two tails off the knot, waving
					int sd = s;
					m.grid(3, 6, (u, v) -> new float[]{sd * (0.2f + u * 1.4f + v * 0.5f), -5.2f + v * (sd < 0 ? 4.6f : 3.8f),
							5.2f + v * 1.6f + (float) Math.sin(age * 0.2f + v * 2.5f + sd) * 0.45f * v}, BANDANA_CLOTH, shade(col, 0.9f));
				}
			}
			case "CAT_EARS" -> {
				for (int s = -1; s <= 1; s += 2) {
					pose.pushPose();
					pose.translate(s * 2.4f, -7.9f, -0.6f);
					float twitch = Math.sin(age * 0.05f + s * 2) > 0.96 ? (float) Math.sin(age * 1.6f) * 14 : 0; // now and then
					pose.mulPose(Axis.ZP.rotationDegrees(s * (10 + twitch)));
					pose.mulPose(Axis.XP.rotationDegrees(-8));
					Surface ear = (u, v) -> new float[]{(u - 0.5f) * 3.8f, -(1 - v) * 4.2f, (u - 0.5f) * (u - 0.5f) * 1.6f + (1 - v) * 0.3f};
					m.grid(4, 4, ear, EAR, col).grid(3, 3, offset(ear, -0.12f), EAR_INNER, WHITE);
					m.flush(pose, nodes, light, Mesh.CUT);
					pose.popPose();
				}
				return;
			}
			case "HORNS" -> {
				for (int s = -1; s <= 1; s += 2) {
					List<float[]> path = new ArrayList<>();
					for (int i = 0; i <= 12; i++) {
						float t = i / 12f;
						path.add(new float[]{s * (2.4f + 2.0f * (float) Math.sin(t * 1.4f)), -7.8f - 5.4f * t + 1.0f * t * t * t, -0.6f + 1.8f * t * t});
					}
					m.tube(path, k -> 1.15f * (1 - k / 12f) + 0.06f, 10, HORN, col, false);
				}
			}
			case "WIZARD" -> {
				m.lathe(0, 0, new float[][]{{6.8f, -8.75f}, {6.5f, -8.3f}, {4.0f, -8.2f}}, 32, FELT, 2, shade(col, 0.85f));
				m.lathe(0, 0, new float[][]{{6.8f, -8.75f}, {6.4f, -8.1f}, {4.0f, -8.0f}}, 32, FELT, 2, shade(col, 0.7f));
				m.ring(0, -8.8f, 0, 6.7f, 0.28f, 36, 6, METAL, GOLD); // gold edge
				m.lathe(0, 0, new float[][]{{4.08f, -9.9f}, {4.06f, -8.3f}}, 32, METAL, 4, GOLD); // band
				m.onCylinder(Math.toRadians(270), 4.15f, -9.1f, 1.3f, 1.3f, SAPPHIRE, WHITE);
				List<float[]> path = new ArrayList<>(); // the cone, its tip drooping to the side
				for (int i = 0; i <= 16; i++) {
					float t = i / 16f;
					path.add(new float[]{4.2f * (float) Math.pow(t, 2.4), -9.8f - 13.5f * t + 3.6f * t * t * t, 0.5f * t});
				}
				IntFunction<Float> coneR = k -> 3.9f * (float) Math.pow(1 - k / 16f, 1.1) + 0.08f;
				m.tube(path, coneR, 20, FELT, col, false);
				float[][] stars = {{2, -1.5f, 1.5f}, {4, 1.1f, 1.0f}, {6, -0.6f, 1.1f}}; // stars: point on the path, sideways, size
				for (float[] d : stars) {
					float[] c = path.get((int) d[0]);
					float r = coneR.apply((int) d[0]);
					float z = -(float) Math.sqrt(Math.max(0.1, r * r - d[1] * d[1])) - 0.08f;
					m.plane(new float[]{c[0] + d[1] - d[2] / 2, c[1] - d[2] / 2, c[2] + z}, new float[]{d[2], 0, 0}, new float[]{0, d[2], 0}, STAR, WHITE);
				}
				float[] mc = path.get(3);
				float mr = coneR.apply(3);
				m.plane(new float[]{mc[0] + 0.3f, mc[1] - 1.0f, mc[2] - (float) Math.sqrt(mr * mr - 1.6f) - 0.08f}, new float[]{1.8f, 0, 0}, new float[]{0, 1.8f, 0}, MOON, WHITE);
				float[] tip = path.getLast();
				m.sphere(tip[0], tip[1] + 0.3f, tip[2], 0.75f, 10, METAL, GOLD); // bell on the tip
			}
			case "PARTY" -> {
				pose.pushPose();
				pose.translate(1.8f, -8.1f, 0);
				pose.mulPose(Axis.ZP.rotationDegrees(14));
				m.lathe(0, 0, new float[][]{{0.06f, -9.6f}, {1.4f, -4.8f}, {2.8f, 0}}, 24, STRIPES, 3, col);
				int[] tinsel = {0xFFE34A, 0xFF6FB5, 0x4AD8E0, 0x7BE04A};
				for (int k = 0; k < 14; k++) {
					double a = k * Math.PI * 2 / 14;
					m.sphere((float) Math.cos(a) * 2.85f, 0.1f, (float) Math.sin(a) * 2.85f, 0.42f, 6, PEARL, tinsel[k % 4]);
				}
				int[] pom = {0xFFE34A, 0xFF6FB5, 0x4AD8E0, 0x7BE04A, WHITE};
				float[][] at = {{0, 0, 0}, {0.55f, 0.3f, 0}, {-0.55f, 0.2f, 0.25f}, {0, 0.3f, 0.6f}, {0.1f, -0.45f, -0.35f}};
				for (int k = 0; k < 5; k++) m.sphere(at[k][0], -10 + at[k][1], at[k][2], 0.6f, 8, PEARL, pom[k]);
				m.flush(pose, nodes, light, Mesh.CUT);
				pose.popPose();
				return;
			}
			default -> {}
		}
		m.flush(pose, nodes, light, Mesh.CUT);
	}

	// ---- capes (body space in pixels: shoulders at y = 0, back at z = 2) ----

	/**
	 * A cape hanging from the shoulders, leaning with your movement like vanilla's. With cloth on, waves run
	 * down it all the time, bigger and faster the faster you move.
	 */
	private static void cape(PoseStack pose, SubmitNodeCollector nodes, int light, AvatarRenderState s, String id, int col, float age, float speed, boolean cloth) {
		Mesh m = new Mesh();
		boolean royal = id.equals("CLOAK");
		if (royal) { // gold clasps with a chain across the front of the shoulders, and a fur collar round the back of the neck
			m.sphere(-3.3f, 0.8f, -2.25f, 0.65f, 10, METAL, GOLD).sphere(3.3f, 0.8f, -2.25f, 0.65f, 10, METAL, GOLD);
			m.tube(List.of(new float[]{-3.2f, 0.85f, -2.3f}, new float[]{0, 1.6f, -2.45f}, new float[]{3.2f, 0.85f, -2.3f}), k -> 0.16f, 5, METAL, shade(GOLD, 0.85f), false);
			List<float[]> collar = new ArrayList<>();
			for (int i = 0; i <= 12; i++) {
				double a = Math.PI * i / 12;
				collar.add(new float[]{(float) Math.cos(a) * 5.0f, -0.4f, 1.6f + (float) Math.sin(a) * 1.6f});
			}
			m.tube(collar, k -> 1.15f, 10, FUR, WHITE, false);
			m.flush(pose, nodes, light, Mesh.CUT);
		}
		pose.pushPose();
		pose.translate(0, 0.1f, 2.15f);
		pose.mulPose(Axis.XP.rotationDegrees(6 + s.capeLean / 2 + s.capeFlap));
		pose.mulPose(Axis.ZP.rotationDegrees(s.capeLean2 / 2));
		float amp = cloth ? 0.22f + speed * 1.05f : 0, width = royal ? 11.6f : 10, flare = royal ? 0.16f : 0.06f;
		double ph = capePhase;
		Surface cape = (u, v) -> {
			float wave = (float) (Math.sin(v * 4.6 - ph + u * 1.7) + 0.35 * Math.sin(v * 9.5 - ph * 1.6 + u * 4.2));
			return new float[]{(u - 0.5f) * width * (1 + flare * v) + amp * 0.22f * v * (float) Math.sin(v * 3 - ph * 0.8),
					v * (royal ? 17 : 16), amp * (float) Math.pow(v, 1.25) * wave + (royal ? v * v * 0.5f : 0)};
		};
		R face = switch (id) {
			case "GALAXY" -> GALAXY;
			case "AURORA" -> AURORA;
			case "EMBER" -> EMBER;
			case "OCEAN" -> OCEAN;
			default -> CLOTH;
		};
		m.grid(10, 18, offset(cape, 0.04f), face, col); // the outside
		m.grid(10, 18, offset(cape, -0.04f), royal ? CLOTH : face, royal ? mix(col, 0x24103A, 0.6f) : shade(col, 0.8f)); // the inside
		if (royal) {
			m.grid(1, 18, sub(offset(cape, 0.09f), 0, 0.045f, 0, 0.96f), TRIM, WHITE).grid(1, 18, sub(offset(cape, 0.09f), 0.955f, 1, 0, 0.96f), TRIM, WHITE)
					.gridAlong(10, sub(offset(cape, 0.09f), 0, 1, 0.955f, 1), TRIM, WHITE);
			float[] e = offset(cape, 0.11f).at(0.5f, 0.32f);
			m.plane(new float[]{e[0] - 1.4f, e[1] - 1.4f, e[2]}, new float[]{2.8f, 0, 0}, new float[]{0, 2.8f, 0}, EMBLEM, WHITE);
		}
		m.flush(pose, nodes, light, Mesh.CUT);
		pose.popPose();
	}

	// ---- wings (body space) ----

	private static void back(PoseStack pose, SubmitNodeCollector nodes, int light, String id, int col, float age, float speed) {
		Mesh m = new Mesh();
		if (id.equals("BUTTERFLY")) { // a slim body between the wings, with curled antennae
			m.tube(List.of(new float[]{0, 0.5f, 3.0f}, new float[]{0, 5, 3.1f}, new float[]{0, 9.5f, 2.9f}), k -> k == 1 ? 0.75f : 0.5f, 8, METAL, 0x2B2B30, false);
			for (int sd = -1; sd <= 1; sd += 2)
				m.tube(List.of(new float[]{sd * 0.3f, 0.6f, 3}, new float[]{sd * 1.2f, -1.8f, 3.2f}, new float[]{sd * 2.2f, -2.8f, 3.3f}, new float[]{sd * 2.6f, -2.3f, 3.3f}),
						k -> 0.14f, 4, METAL, 0x2B2B30, false);
			m.flush(pose, nodes, light, Mesh.CUT);
		}
		for (int side = -1; side <= 1; side += 2) {
			pose.pushPose();
			int sd = side;
			float flap;
			if (id.equals("BUTTERFLY")) {
				pose.translate(sd * 0.5f, 5, 2.9f); // centred on the back
				flap = 15 + 35 * Math.abs((float) Math.sin(flutterPhase));
			} else {
				pose.translate(sd * 1.2f, 1.8f, 2.6f);
				// slow, eased beats; spread wider and beat faster as you speed up
				flap = 18 + (10 + speed * 6) * (float) Math.sin(wingPhase) + speed * 10;
			}
			pose.mulPose(Axis.YP.rotationDegrees(sd * -flap)); // swing back from the body
			pose.mulPose(Axis.ZP.rotationDegrees(sd * -8));
			switch (id) {
				case "ANGEL" -> m.grid(12, 3, wing(sd, 21, 15.75f, 0.55f, 0.3f), ANGEL, col);
				case "DEMON" -> m.grid(12, 3, wing(sd, 21, 15.75f, 0.45f, 0.3f), DEMON, col);
				case "VOID" -> {
					m.grid(12, 3, wing(sd, 22, 16.5f, 0.35f, 0.15f), VOID, col);
					m.flush(pose, nodes, light, Mesh.CUT);
					m.grid(12, 3, offset(wing(sd, 22, 16.5f, 0.35f, 0.15f), 0.05f), VOID, 0x50000000 | mix(col, 0xB070FF, 0.5f)); // a faint glow over it
					m.flush(pose, nodes, GLOW, Mesh.GLOW);
				}
				case "BUTTERFLY" -> m.grid(8, 8, wing(sd, 15, 15, 0.2f, 0.5f), BUTTERFLY, col);
				default -> {}
			}
			m.flush(pose, nodes, light, Mesh.CUT);
			pose.popPose();
		}
	}

	/** A wing out from the root: span w, height h, curving back by {@code bend} radians, root at {@code rootV} of the height. */
	private static Surface wing(int side, float w, float h, float bend, float rootV) {
		return (u, v) -> {
			double a = bend * u;
			float x = (float) (w * Math.sin(a) / bend), z = (float) (w * (1 - Math.cos(a)) / bend);
			return new float[]{side * x, (v - rootV) * h + u * u * 1.5f, z};
		};
	}

	// ---- extra (body space) ----

	private static void extra(PoseStack pose, SubmitNodeCollector nodes, int light, String id, int picked, int own, float age) {
		Mesh m = new Mesh();
		if (id.equals("ORBIT")) {
			for (int k = 0; k < 3; k++) {
				int col = color(picked, k == 0 ? own : k == 1 ? 0x4AD8E0 : 0xFF6FB5, age, k / 3f);
				float bob = (float) Math.sin(age * 0.08f + k * 2) * 1.5f;
				for (int t = 4; t >= 0; t--) { // the gem, and a fading trail of light behind it
					pose.pushPose();
					pose.translate(0, 7 + bob, 0);
					pose.mulPose(Axis.YP.rotationDegrees(age * 4 + k * 120 - t * 7));
					pose.translate(9.5f, 0, 0);
					if (t == 0) {
						pose.mulPose(Axis.YP.rotationDegrees(age * 6));
						m.gem(1.3f, 2.0f, mix(col, WHITE, 0.25f), shade(col, 0.7f)).sprite(0, 0, 0, 2.8f, DOT, 0x70000000 | col);
					} else m.sprite(0, 0, 0, 1.6f - t * 0.25f, DOT, (0xB0 - t * 0x24) << 24 | col);
					m.flush(pose, nodes, GLOW, Mesh.GLOW);
					pose.popPose();
				}
			}
			return;
		}
		if (id.equals("TAIL")) {
			int col = color(picked, own, age, 0.66f);
			List<float[]> path = new ArrayList<>();
			float x = 0, y = 10.5f, z = 2.0f;
			path.add(new float[]{x, y, z});
			for (int i = 0; i < 14; i++) { // each piece swings a little later than the one before
				double a = Math.toRadians(Math.sin(age * 0.15 - i * 0.4) * (8 + i * 3));
				x += (float) Math.sin(a) * 0.8f;
				z += (float) Math.cos(a) * 0.65f;
				y += i < 7 ? 0.25f : -0.55f;
				path.add(new float[]{x, y, z});
			}
			m.tube(path, k -> 0.7f - k * 0.035f, 10, HORN, col, false);
			float[] a = path.get(path.size() - 2), b = path.getLast();
			float dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2], len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
			float sx = dx / len * 3.4f, sy = dy / len * 3.4f, sz = dz / len * 3.4f; // the spade points on along the tail
			m.plane(new float[]{b[0] + sx - 1.6f, b[1] + sy, b[2] + sz}, new float[]{3.2f, 0, 0}, new float[]{-sx, -sy, -sz}, SPADE, col);
			m.flush(pose, nodes, light, Mesh.CUT);
		}
	}

	// ---- meshes ----

	/** A surface over u, v in 0..1, giving a point in pixel units. */
	@FunctionalInterface
	interface Surface {
		float[] at(float u, float v);
	}

	/** The surface pushed along z. */
	static Surface offset(Surface s, float dz) {
		return (u, v) -> {
			float[] p = s.at(u, v);
			return new float[]{p[0], p[1], p[2] + dz};
		};
	}

	/** Part of a surface: u0..u1, v0..v1 of it. */
	static Surface sub(Surface s, float u0, float u1, float v0, float v1) {
		return (u, v) -> s.at(u0 + (u1 - u0) * u, v0 + (v1 - v0) * v);
	}

	static float lerp(float a, float b, float t) {
		return a + (b - a) * t;
	}

	static float[] cross(float[] a, float[] b) {
		return new float[]{a[1] * b[2] - a[2] * b[1], a[2] * b[0] - a[0] * b[2], a[0] * b[1] - a[1] * b[0]};
	}

	static float[] norm(float[] v) {
		float l = (float) Math.sqrt(v[0] * v[0] + v[1] * v[1] + v[2] * v[2]);
		return new float[]{v[0] / l, v[1] / l, v[2] / l};
	}

	/** Quads with texture coordinates and a tint, sent to the renderer in one go. */
	static final class Mesh {
		static final int CUT = 0, CLEAR = 1, GLOW = 2;

		private record Quad(Identifier tex, float[] p, float[] uv, int argb) {}

		private final List<Quad> quads = new ArrayList<>();

		/** Four corners (x, y, z each) with their texture coordinates; colour RGB, or ARGB for see-through. */
		Mesh quad(Identifier tex, float[] p, float[] uv, int color) {
			quads.add(new Quad(tex, p, uv, (color >>> 24) == 0 ? 0xFF000000 | color : color));
			return this;
		}

		private Mesh quad(float[] a, float[] b, float[] c, float[] d, R r, float u0, float v0, float u1, float v1, int color) {
			return quad(r.tex, new float[]{a[0], a[1], a[2], b[0], b[1], b[2], c[0], c[1], c[2], d[0], d[1], d[2]},
					new float[]{lerp(r.u0, r.u1, u0), lerp(r.v0, r.v1, v0), lerp(r.u0, r.u1, u1), lerp(r.v0, r.v1, v0),
							lerp(r.u0, r.u1, u1), lerp(r.v0, r.v1, v1), lerp(r.u0, r.u1, u0), lerp(r.v0, r.v1, v1)}, color);
		}

		/** A flat rectangle from a corner along two edges (u across, v down the texture). */
		Mesh plane(float[] o, float[] across, float[] down, R r, int color) {
			float[] b = {o[0] + across[0], o[1] + across[1], o[2] + across[2]}, d = {o[0] + down[0], o[1] + down[1], o[2] + down[2]};
			return quad(o, b, new float[]{b[0] + down[0], b[1] + down[1], b[2] + down[2]}, d, r, 0, 0, 1, 1, color);
		}

		/** A small glow that looks round from any side: three crossed squares. */
		Mesh sprite(float x, float y, float z, float size, R r, int color) {
			float h = size / 2;
			plane(new float[]{x - h, y - h, z}, new float[]{size, 0, 0}, new float[]{0, size, 0}, r, color);
			plane(new float[]{x, y - h, z - h}, new float[]{0, 0, size}, new float[]{0, size, 0}, r, color);
			return plane(new float[]{x - h, y, z - h}, new float[]{size, 0, 0}, new float[]{0, 0, size}, r, color);
		}

		/** A flat decal on the outside of a cylinder of radius r round the y axis, at angle a (radians; 270 degrees = front). */
		Mesh onCylinder(double a, float r, float y, float w, float h, R reg, int color) {
			float cx = (float) Math.cos(a) * r, cz = (float) Math.sin(a) * r, tx = (float) -Math.sin(a), tz = (float) Math.cos(a);
			return plane(new float[]{cx + tx * w / 2, y - h / 2, cz + tz * w / 2}, new float[]{-tx * w, 0, -tz * w}, new float[]{0, h, 0}, reg, color);
		}

		/** A curved sheet: nx by ny quads over the surface. */
		Mesh grid(int nx, int ny, Surface f, R r, int color) {
			for (int i = 0; i < nx; i++)
				for (int j = 0; j < ny; j++) {
					float u0 = i / (float) nx, u1 = (i + 1) / (float) nx, v0 = j / (float) ny, v1 = (j + 1) / (float) ny;
					quad(f.at(u0, v0), f.at(u1, v0), f.at(u1, v1), f.at(u0, v1), r, u0, v0, u1, v1, color);
				}
			return this;
		}

		/** A one-row strip with the texture running along it (u of the strip = v of the texture), for trims. */
		Mesh gridAlong(int n, Surface f, R r, int color) {
			for (int i = 0; i < n; i++) {
				float u0 = i / (float) n, u1 = (i + 1) / (float) n;
				float[] a = f.at(u0, 0), b = f.at(u1, 0), c = f.at(u1, 1), d = f.at(u0, 1);
				quad(r.tex, new float[]{a[0], a[1], a[2], b[0], b[1], b[2], c[0], c[1], c[2], d[0], d[1], d[2]},
						new float[]{r.u0, lerp(r.v0, r.v1, u0), r.u0, lerp(r.v0, r.v1, u1), r.u1, lerp(r.v0, r.v1, u1), r.u1, lerp(r.v0, r.v1, u0)}, color);
			}
			return this;
		}

		/** Turned round the y axis through (cx, cz): profile rows {radius, y}, the texture repeated {@code repeats} times round. */
		Mesh lathe(float cx, float cz, float[][] profile, int seg, R r, int repeats, int color) {
			for (int i = 0; i < seg; i++) {
				double a0 = Math.PI * 2 * i / seg, a1 = Math.PI * 2 * (i + 1) / seg;
				float s = i * repeats / (float) seg, f0 = s - (float) Math.floor(s), f1 = f0 + repeats / (float) seg;
				for (int j = 0; j < profile.length - 1; j++) {
					float[] p = profile[j], q = profile[j + 1];
					quad(new float[]{cx + (float) Math.cos(a0) * p[0], p[1], cz + (float) Math.sin(a0) * p[0]},
							new float[]{cx + (float) Math.cos(a1) * p[0], p[1], cz + (float) Math.sin(a1) * p[0]},
							new float[]{cx + (float) Math.cos(a1) * q[0], q[1], cz + (float) Math.sin(a1) * q[0]},
							new float[]{cx + (float) Math.cos(a0) * q[0], q[1], cz + (float) Math.sin(a0) * q[0]},
							r, f0, j / (float) (profile.length - 1), f1, (j + 1) / (float) (profile.length - 1), color);
				}
			}
			return this;
		}

		Mesh sphere(float x, float y, float z, float rad, int seg, R r, int color) {
			float[][] prof = new float[seg / 2 + 1][];
			for (int j = 0; j <= seg / 2; j++) {
				double a = Math.PI * j / (seg / 2);
				prof[j] = new float[]{(float) Math.sin(a) * rad, y - (float) Math.cos(a) * rad};
			}
			return lathe(x, z, prof, seg, r, 1, color);
		}

		/** A ring (torus) lying flat round (x, y, z). */
		Mesh ring(float x, float y, float z, float radius, float thick, int seg, int around, R r, int color) {
			List<float[]> path = new ArrayList<>();
			for (int i = 0; i < seg; i++) {
				double a = Math.PI * 2 * i / seg;
				path.add(new float[]{x + (float) Math.cos(a) * radius, y, z + (float) Math.sin(a) * radius});
			}
			return tube(path, k -> thick, around, r, color, true);
		}

		/** A tube along a path of points, radius per point; the texture wraps round (u) and runs along (v). */
		Mesh tube(List<float[]> path, IntFunction<Float> radius, int around, R r, int color, boolean closed) {
			int n = path.size(), segs = closed ? n : n - 1;
			float[][][] rings = new float[n][around][];
			for (int i = 0; i < n; i++) {
				float[] prev = path.get(closed ? (i - 1 + n) % n : Math.max(0, i - 1)), next = path.get(closed ? (i + 1) % n : Math.min(n - 1, i + 1));
				float[] t = norm(new float[]{next[0] - prev[0], next[1] - prev[1], next[2] - prev[2]});
				float[] ref = Math.abs(t[1]) < 0.9f ? new float[]{0, 1, 0} : new float[]{1, 0, 0};
				float[] nrm = norm(cross(t, ref)), bin = cross(t, nrm);
				float rad = radius.apply(i), c[] = path.get(i);
				for (int k = 0; k < around; k++) {
					double a = Math.PI * 2 * k / around;
					float cs = (float) Math.cos(a) * rad, sn = (float) Math.sin(a) * rad;
					rings[i][k] = new float[]{c[0] + nrm[0] * cs + bin[0] * sn, c[1] + nrm[1] * cs + bin[1] * sn, c[2] + nrm[2] * cs + bin[2] * sn};
				}
			}
			for (int i = 0; i < segs; i++) {
				int i2 = (i + 1) % n;
				for (int k = 0; k < around; k++) {
					int k2 = (k + 1) % around;
					quad(rings[i][k], rings[i][k2], rings[i2][k2], rings[i2][k], r, k / (float) around, i / (float) segs,
							(k + 1) / (float) around, (i + 1) / (float) segs, color);
				}
			}
			return this;
		}

		/** A cut gem: two four-sided pyramids, top faces lighter. */
		Mesh gem(float half, float height, int light, int dark) {
			float[][] mid = {{half, 0, 0}, {0, 0, half}, {-half, 0, 0}, {0, 0, -half}};
			for (int i = 0; i < 4; i++) {
				float[] a = mid[i], b = mid[(i + 1) % 4];
				for (int s = -1; s <= 1; s += 2) {
					float[] tip = {0, s * height, 0};
					quad(a, b, tip, tip, PLAIN, 0, 0, 1, 1, (i % 2 == 0 ? 0xE8000000 : 0xD0000000) | (s < 0 ? light : dark));
				}
			}
			return this;
		}

		void flush(PoseStack pose, SubmitNodeCollector nodes, int light, int kind) {
			if (quads.isEmpty()) return;
			for (Identifier tex : new Identifier[]{ATLAS, CAPE_SHEET}) {
				List<Quad> list = quads.stream().filter(q -> q.tex() == tex).toList();
				if (list.isEmpty()) continue;
				RenderType type = switch (kind) {
					case CLEAR -> RenderTypes.entityTranslucent(tex);
					case GLOW -> RenderTypes.entityTranslucentEmissive(tex);
					default -> RenderTypes.entityCutout(tex);
				};
				nodes.submitCustomGeometry(pose, type, (p, vc) -> {
					for (Quad q : list) emit(p, vc, q, light);
				});
			}
			quads.clear();
		}

		private static void emit(PoseStack.Pose p, VertexConsumer vc, Quad q, int light) {
			float[] v = q.p();
			float[] n = norm(cross(new float[]{v[3] - v[0], v[4] - v[1], v[5] - v[2]}, new float[]{v[9] - v[0], v[10] - v[1], v[11] - v[2]}));
			if (Float.isNaN(n[0])) n = norm(cross(new float[]{v[3] - v[0], v[4] - v[1], v[5] - v[2]}, new float[]{v[6] - v[0], v[7] - v[1], v[8] - v[2]}));
			if (Float.isNaN(n[0])) n = new float[]{0, -1, 0};
			for (int i = 0; i < 4; i++)
				vc.addVertex(p, v[i * 3], v[i * 3 + 1], v[i * 3 + 2]).setColor(q.argb()).setUv(q.uv()[i * 2], q.uv()[i * 2 + 1])
						.setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(p, n[0], n[1], n[2]);
		}
	}
}

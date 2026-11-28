package cleanui.feature;

import cleanui.data.Config;
import cleanui.ui.Theme;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Matrix3x2fStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Cosmetics: a dark side panel with category tabs (capes, hats, wings, extras), a search box and a grid of
 * cards (the picked one outlined green), colours under it; you on the right, drag to turn; "Cloth cape"
 * and "Show cosmetics" in the corner. Saved as you click.
 */
public final class CosmeticsScreen extends Screen {
	/** Extra turn for the preview model (InventoryScreenMixin adds it while this screen draws it). */
	public static float spin;

	private static final int TAB = 26, CARD_W = 46, CARD_H = 60, GAP = 6, SWATCH = 11, GREEN = 0xFF3DDC84;

	private record Category(String name, Item icon, List<Cosmetics.Item> items, Function<Config, String> get, BiConsumer<Config, String> set,
	                        Function<Config, Integer> color, BiConsumer<Config, Integer> setColor) {}

	private static final List<Category> CATEGORIES = List.of(
			new Category("Capes", Items.PAINTING, Cosmetics.CAPES, c -> c.cosCape, (c, v) -> c.cosCape = v, c -> c.cosCapeColor, (c, v) -> c.cosCapeColor = v),
			new Category("Hats", Items.GOLDEN_HELMET, Cosmetics.HEAD, c -> c.cosHead, (c, v) -> c.cosHead = v, c -> c.cosHeadColor, (c, v) -> c.cosHeadColor = v),
			new Category("Wings", Items.ELYTRA, Cosmetics.BACK, c -> c.cosBack, (c, v) -> c.cosBack = v, c -> c.cosBackColor, (c, v) -> c.cosBackColor = v),
			new Category("Extras", Items.AMETHYST_SHARD, Cosmetics.EXTRA, c -> c.cosExtra, (c, v) -> c.cosExtra = v, c -> c.cosExtraColor, (c, v) -> c.cosExtraColor = v));

	/** Cards without a texture picture show an item. */
	private static Item icon(String id) {
		return switch (id) {
			case "CROWN" -> Items.GOLDEN_HELMET;
			case "TOP_HAT" -> Items.LEATHER_HELMET;
			case "HALO" -> Items.GOLD_INGOT;
			case "BANDANA" -> Items.LEATHER;
			case "CAT_EARS" -> Items.STRING;
			case "HORNS" -> Items.GOAT_HORN;
			case "WIZARD" -> Items.ENCHANTED_BOOK;
			case "PARTY" -> Items.CAKE;
			case "ORBIT" -> Items.AMETHYST_SHARD;
			case "TAIL" -> Items.BLAZE_ROD;
			default -> Items.AIR;
		};
	}

	/** A clickable spot this frame. */
	private record Hit(int x, int y, int w, int h, Runnable run, String tip) {}

	private final Screen parent;
	private final List<Hit> hits = new ArrayList<>();
	private Category tab = CATEGORIES.getFirst();
	private EditBox search;
	private float turn;
	private boolean dragging;

	public CosmeticsScreen(Screen parent) {
		this(parent, 160);
	}

	/** Starting at this turn (degrees; 0 = facing you, 180 = from behind). */
	public CosmeticsScreen(Screen parent, float turn) {
		super(Component.literal("Cosmetics"));
		this.parent = parent;
		this.turn = turn;
	}

	private int panelW() {
		return Math.min(330, width / 2);
	}

	@Override
	protected void init() {
		int x = 10 + TAB + 10;
		search = addRenderableWidget(new EditBox(font, x + 16, 17, panelW() - TAB - 44, 10, Component.literal("Search")));
		search.setBordered(false);
		search.setHint(Component.literal("search").withColor(0x8A8A99));
		search.setTextColor(0xFFE8E8F0);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		g.fill(0, 0, width, height, 0x40000000); // the world stays visible, a little dimmed
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		hits.clear();
		Config c = Config.get();
		int px = 10, py = 10, pw = panelW(), ph = height - 20;
		// the panel and its tab strip
		g.fill(px, py, px + pw, py + ph, 0xC8121218);
		outline(g, px, py, pw, ph, 0x30FFFFFF);
		g.fill(px, py, px + TAB + 4, py + ph, 0x60000000);
		for (int i = 0; i < CATEGORIES.size(); i++) {
			Category cat = CATEGORIES.get(i);
			int ty = py + 8 + i * (TAB + 4);
			boolean on = cat == tab, over = in(mouseX, mouseY, px + 2, ty, TAB, TAB);
			if (on || over) g.fill(px + 2, ty, px + 2 + TAB, ty + TAB, on ? 0x40FFFFFF : 0x20FFFFFF);
			if (on) g.fill(px, ty + 3, px + 2, ty + TAB - 3, GREEN);
			Theme.item(g, new ItemStack(cat.icon()), px + 2 + (TAB - 16) / 2, ty + (TAB - 16) / 2, 16, on || over ? 1f : 0.6f);
			hits.add(new Hit(px + 2, ty, TAB, TAB, () -> tab = cat, cat.name()));
		}
		// back arrow at the bottom of the strip
		int by = py + ph - TAB - 6;
		boolean overBack = in(mouseX, mouseY, px + 2, by, TAB, TAB);
		if (overBack) g.fill(px + 2, by, px + 2 + TAB, by + TAB, 0x30FFFFFF);
		g.text(font, "←", px + 2 + (TAB - font.width("←")) / 2, by + 9, overBack ? 0xFFFFFFFF : 0xFFAAAAB4, true);
		hits.add(new Hit(px + 2, by, TAB, TAB, this::onClose, "Back"));
		// search box
		int cx = px + TAB + 10, cw = pw - TAB - 18;
		g.fill(cx, py + 3, cx + cw, py + 21, 0x50FFFFFF);
		outline(g, cx, py + 3, cw, 18, search.isFocused() ? 0xA0FFFFFF : 0x40FFFFFF);
		g.text(font, "⌕", cx + 5, py + 8, 0xFF9A9AA8, false);
		// the cards
		String filter = search.getValue().strip().toLowerCase(Locale.ROOT);
		String picked = tab.get().apply(c);
		int cols = Math.max(1, (cw + GAP) / (CARD_W + GAP)), shown = 0, gy = py + 30;
		Cosmetics.Item pickedItem = tab.items().getFirst();
		for (Cosmetics.Item it : tab.items()) {
			if (it.id().equals(picked)) pickedItem = it;
			if (!filter.isEmpty() && !it.name().toLowerCase(Locale.ROOT).contains(filter)) continue;
			int x = cx + (shown % cols) * (CARD_W + GAP), y = gy + (shown / cols) * (CARD_H + GAP);
			card(g, x, y, it, it.id().equals(picked), in(mouseX, mouseY, x, y, CARD_W, CARD_H), tab.color().apply(c));
			hits.add(new Hit(x, y, CARD_W, CARD_H, () -> tab.set().accept(c, it.id()), null));
			shown++;
		}
		if (shown == 0) g.text(font, "Nothing found", cx + 4, gy + 4, 0xFF8A8A99, false);
		// colours for this category
		int sy = gy + ((shown + cols - 1) / cols) * (CARD_H + GAP) + 6;
		g.text(font, "Colour", cx, sy + 1, 0xFFBBBBC8, false);
		int current = tab.color().apply(c);
		for (int k = 0; k < Cosmetics.PALETTE.length; k++) {
			int col = Cosmetics.PALETTE[k], sx = cx + 38 + k * (SWATCH + 2);
			if (sx + SWATCH > cx + cw) break;
			boolean sel = col == current, over = in(mouseX, mouseY, sx, sy, SWATCH, SWATCH - 2);
			g.fill(sx - 1, sy - 1, sx + SWATCH + 1, sy + SWATCH - 1, sel ? GREEN : over ? 0xFFFFFFFF : 0xFF000000);
			if (col == -2) for (int q = 0; q < SWATCH; q++)
				g.fill(sx + q, sy, sx + q + 1, sy + SWATCH - 2, 0xFF000000 | java.awt.Color.HSBtoRGB(q / (float) SWATCH, 0.65f, 1f));
			else {
				g.fill(sx, sy, sx + SWATCH, sy + SWATCH - 2, 0xFF000000 | (col == -1 ? (pickedItem.color() == 0 ? 0x777788 : pickedItem.color()) : col));
				if (col == -1) g.fill(sx + 4, sy + 2, sx + 7, sy + 5, 0xFFFFFFFF);
			}
			hits.add(new Hit(sx, sy, SWATCH, SWATCH - 2, () -> tab.setColor().accept(c, col), col == -1 ? "Its own colour" : col == -2 ? "Rainbow" : null));
		}
		// you, on the right
		int mx0 = px + pw + 10, mx1 = width - 10, my0 = 10, my1 = height - 40;
		if (minecraft.player != null && mx1 - mx0 > 60) {
			spin = turn;
			int ccx = (mx0 + mx1) / 2, size = Math.min((my1 - my0) / 4, (mx1 - mx0) / 2);
			InventoryScreen.extractEntityInInventoryFollowsMouse(g, mx0, my0, mx1, my1, size, -0.1f, ccx, (my0 + my1) / 2f - size, minecraft.player);
			spin = 0;
		}
		String hint = "CLICK AND DRAG TO TURN";
		Matrix3x2fStack pose = g.pose();
		pose.pushMatrix();
		pose.translate(width - 12 - font.width(hint) * 0.6f, height - 50);
		pose.scale(0.6f, 0.6f);
		g.text(font, hint, 0, 0, 0xFF8A8A99, false);
		pose.popMatrix();
		check(g, width - 12, height - 38, "Show cosmetics", c.cosmetics, mouseX, mouseY, () -> c.cosmetics = !c.cosmetics,
				"Only you see these: they're drawn on your screen, nothing is sent to the server.");
		check(g, width - 12, height - 22, "Cloth cape", c.cosClothCape, mouseX, mouseY, () -> c.cosClothCape = !c.cosClothCape,
				"Capes ripple like cloth, more the faster you move. Off: they hang stiff like vanilla's.");
		for (Hit hit : hits)
			if (hit.tip() != null && in(mouseX, mouseY, hit.x(), hit.y(), hit.w(), hit.h()))
				g.setTooltipForNextFrame(font, Component.literal(hit.tip()), mouseX, mouseY);
		super.extractRenderState(g, mouseX, mouseY, delta);
	}

	/** One card: the item's picture (its texture, or an item icon), and its name under it. */
	private void card(GuiGraphicsExtractor g, int x, int y, Cosmetics.Item it, boolean on, boolean over, int picked) {
		g.fill(x, y, x + CARD_W, y + CARD_H, over ? 0x50FFFFFF : 0x30FFFFFF);
		outline(g, x, y, CARD_W, CARD_H, on ? GREEN : 0x30FFFFFF);
		if (on) outline(g, x + 1, y + 1, CARD_W - 2, CARD_H - 2, GREEN);
		int tint = 0xFF000000 | (picked >= 0 ? picked : it.color() == 0 ? 0xFFFFFF : it.color());
		Cosmetics.Thumb thumb = Cosmetics.thumbnail(it.id());
		int areaH = CARD_H - 14;
		if (it.id().equals("NONE")) { // a crossed circle
			int cxm = x + CARD_W / 2, cym = y + areaH / 2 + 2;
			for (int a = 0; a < 360; a += 6) {
				double r = Math.toRadians(a);
				int ox = (int) Math.round(Math.cos(r) * 10), oy = (int) Math.round(Math.sin(r) * 10);
				g.fill(cxm + ox, cym + oy, cxm + ox + 1, cym + oy + 1, 0xFFAAAAB4);
			}
			for (int k = -7; k <= 7; k++) g.fill(cxm + k, cym - k, cxm + k + 1, cym - k + 1, 0xFFAAAAB4);
		} else if (thumb != null) {
			int[] p = thumb.px();
			float sc = Math.min((CARD_W - 8) / (float) p[2], (areaH - 6) / (float) p[3]);
			Matrix3x2fStack pose = g.pose();
			pose.pushMatrix();
			pose.translate(x + (CARD_W - p[2] * sc) / 2, y + 4 + (areaH - 6 - p[3] * sc) / 2);
			pose.scale(sc, sc);
			g.blit(RenderPipelines.GUI_TEXTURED, thumb.tex(), 0, 0, p[0], p[1], p[2], p[3], 1024, 1024, tint);
			pose.popMatrix();
		} else {
			Theme.item(g, new ItemStack(icon(it.id())), x + (CARD_W - 24) / 2, y + (areaH - 24) / 2 + 2, 24, 1f);
			g.fill(x + CARD_W - 9, y + 4, x + CARD_W - 4, y + 9, tint); // its colour
		}
		Matrix3x2fStack pose = g.pose();
		String name = it.name();
		float sc = Math.min(0.75f, (CARD_W - 4) / (float) font.width(name));
		pose.pushMatrix();
		pose.translate(x + (CARD_W - font.width(name) * sc) / 2, y + CARD_H - 10);
		pose.scale(sc, sc);
		g.text(font, name, 0, 0, on ? 0xFFFFFFFF : 0xFFC8C8D2, false);
		pose.popMatrix();
	}

	/** A checkbox with its label to the left, right-aligned at x. */
	private void check(GuiGraphicsExtractor g, int right, int y, String label, boolean on, int mouseX, int mouseY, Runnable flip, String tip) {
		int bx = right - 10, lx = bx - 6 - font.width(label);
		boolean over = in(mouseX, mouseY, lx, y - 2, right - lx, 12);
		g.fill(bx, y, bx + 10, y + 10, on ? 0xFF3A7BD5 : 0x40FFFFFF);
		outline(g, bx, y, 10, 10, over ? 0xFFFFFFFF : 0x80FFFFFF);
		if (on) { // a tick
			for (int k = 0; k < 3; k++) g.fill(bx + 2 + k, y + 5 + k, bx + 3 + k, y + 6 + k, 0xFFFFFFFF);
			for (int k = 0; k < 5; k++) g.fill(bx + 4 + k, y + 7 - k, bx + 5 + k, y + 8 - k, 0xFFFFFFFF);
		}
		g.text(font, label, lx, y + 1, 0xFFE8E8F0, true);
		hits.add(new Hit(lx, y - 2, right - lx, 12, flip, tip));
	}

	private static boolean in(double mx, double my, int x, int y, int w, int h) {
		return mx >= x && mx < x + w && my >= y && my < y + h;
	}

	private static void outline(GuiGraphicsExtractor g, int x, int y, int w, int h, int argb) {
		g.fill(x, y, x + w, y + 1, argb);
		g.fill(x, y + h - 1, x + w, y + h, argb);
		g.fill(x, y, x + 1, y + h, argb);
		g.fill(x + w - 1, y, x + w, y + h, argb);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (super.mouseClicked(event, doubleClick)) return true; // the search box
		for (Hit hit : hits)
			if (in(event.x(), event.y(), hit.x(), hit.y(), hit.w(), hit.h())) {
				hit.run().run();
				Config.get().save();
				return true;
			}
		if (event.x() > 10 + panelW()) { // drag anywhere on the right to turn
			dragging = true;
			return true;
		}
		return false;
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (!dragging) return super.mouseDragged(event, dx, dy);
		turn = (float) ((turn - dx * 1.6) % 360);
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		if (dragging) {
			dragging = false;
			return true;
		}
		return super.mouseReleased(event);
	}

	@Override
	public void onClose() {
		Config.get().save();
		minecraft.setScreenAndShow(parent);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}

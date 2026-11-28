package cleanui.feature;

import cleanui.data.Config;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Cosmetics, in the Scatha Stats frame: you on the left (turning slowly; drag to spin), and for each
 * slot (head, back, extra) its choices and a colour row on the right. Saved as you click.
 */
public final class CosmeticsScreen extends Screen {
	/** Extra turn for the preview model (InventoryScreenMixin adds it while this screen draws it). */
	public static float spin;

	private static final int W = 400, MODEL_W = 132, CHIP_W = 77, CHIP_H = 12, GAP = 3, SWATCH = 11, GOLD = 0xE8B84A;

	private record Slot(String title, List<Cosmetics.Item> items, Function<Config, String> get, BiConsumer<Config, String> set,
	                    Function<Config, Integer> color, BiConsumer<Config, Integer> setColor) {}

	private static final List<Slot> SLOTS = List.of(
			new Slot("HEAD", Cosmetics.HEAD, c -> c.cosHead, (c, v) -> c.cosHead = v, c -> c.cosHeadColor, (c, v) -> c.cosHeadColor = v),
			new Slot("BACK", Cosmetics.BACK, c -> c.cosBack, (c, v) -> c.cosBack = v, c -> c.cosBackColor, (c, v) -> c.cosBackColor = v),
			new Slot("EXTRA", Cosmetics.EXTRA, c -> c.cosExtra, (c, v) -> c.cosExtra = v, c -> c.cosExtraColor, (c, v) -> c.cosExtraColor = v));

	/** A clickable spot this frame. */
	private record Hit(int x, int y, int w, int h, Runnable run, String tip) {}

	private final Screen parent;
	private final List<Hit> hits = new ArrayList<>();
	private float turn = 160; // start looking a little from behind, so wings and cloaks show
	private long last = System.currentTimeMillis();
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

	private static int rows(Slot s) {
		return (s.items().size() + 2) / 3;
	}

	private int panelH() {
		int h = 18 + 16;
		for (Slot s : SLOTS) h += 12 + rows(s) * (CHIP_H + GAP) + SWATCH + 6;
		return h + CHIP_H + 10;
	}

	private int left() {
		return (width - W) / 2;
	}

	private int top() {
		return Math.max(10, (height - panelH()) / 2);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		g.fill(0, 0, width, height, 0x60000000);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		long now = System.currentTimeMillis();
		if (!dragging) turn = (turn + (now - last) * 0.03f) % 360; // a slow turn
		last = now;
		hits.clear();
		Config c = Config.get();
		int x = left(), y = top(), h = panelH();
		ScathaStats.frame(g, font, x, y, W, h, now, Component.literal("Cosmetics"), true, false);
		// you, turning
		int mx0 = x + 10, my0 = y + 18, mx1 = mx0 + MODEL_W, my1 = y + h - 10;
		g.fill(mx0, my0, mx1, my1, 0xA0080412);
		outline(g, mx0, my0, mx1 - mx0, my1 - my0, 0x808A4AE0);
		if (minecraft.player != null) {
			spin = turn;
			int cx = (mx0 + mx1) / 2, cy = (my0 + my1) / 2;
			// mouse at the model's centre: it faces straight ahead, then the spin turns it
			// a little small, so tall hats and halos fit in the frame
			InventoryScreen.extractEntityInInventoryFollowsMouse(g, mx0 + 4, my0 + 4, mx1 - 4, my1 - 16, (my1 - my0) / 4, -0.12f, cx, cy - (my1 - my0) / 6f, minecraft.player);
			spin = 0;
		}
		String hint = "Drag to turn";
		g.text(font, hint, (mx0 + mx1 - font.width(hint)) / 2, my1 - 12, 0xFF9A8AB8, true);
		// the choices
		int rx = mx1 + 10, rw = x + W - 10 - rx, ry = y + 18;
		chip(g, rx, ry, rw, "Show cosmetics: " + (c.cosmetics ? "On" : "Off"), c.cosmetics, mouseX, mouseY,
				() -> c.cosmetics = !c.cosmetics, "Only you see these: they're drawn on your screen, nothing is sent to the server.");
		ry += 16;
		for (Slot s : SLOTS) {
			ScathaStats.divider(g, rx - 10, ry + 4, rw + 20, now);
			int tw = font.width(s.title());
			g.fill(rx + (rw - tw) / 2 - 4, ry, rx + (rw + tw) / 2 + 4, ry + 9, 0xFF140A24);
			g.text(font, s.title(), rx + (rw - tw) / 2, ry + 1, 0xFF000000 | GOLD, true);
			ry += 12;
			String picked = s.get().apply(c);
			for (int i = 0; i < s.items().size(); i++) {
				Cosmetics.Item it = s.items().get(i);
				int cx = rx + (i % 3) * (CHIP_W + GAP), cy = ry + (i / 3) * (CHIP_H + GAP);
				chip(g, cx, cy, CHIP_W, it.name(), it.id().equals(picked), mouseX, mouseY, () -> s.set().accept(c, it.id()), null);
			}
			ry += rows(s) * (CHIP_H + GAP);
			// colour row
			g.text(font, "Colour", rx, ry + 1, 0xFFBBBBBB, true);
			int own = 0;
			for (Cosmetics.Item it : s.items()) if (it.id().equals(picked)) own = it.color();
			int current = s.color().apply(c);
			for (int k = 0; k < Cosmetics.PALETTE.length; k++) {
				int col = Cosmetics.PALETTE[k], sx = rx + 38 + k * (SWATCH + 2);
				boolean sel = col == current, over = mouseX >= sx && mouseX < sx + SWATCH && mouseY >= ry && mouseY < ry + SWATCH - 2;
				g.fill(sx - 1, ry - 1, sx + SWATCH + 1, ry + SWATCH - 1, sel ? 0xFF000000 | GOLD : over ? 0xFFFFFFFF : 0xFF120A06);
				if (col == -2) for (int q = 0; q < SWATCH; q++) // rainbow
					g.fill(sx + q, ry, sx + q + 1, ry + SWATCH - 2, 0xFF000000 | java.awt.Color.HSBtoRGB(q / (float) SWATCH, 0.65f, 1f));
				else {
					g.fill(sx, ry, sx + SWATCH, ry + SWATCH - 2, 0xFF000000 | (col == -1 ? own : col));
					if (col == -1) g.fill(sx + 4, ry + 2, sx + 7, ry + 5, 0xFFFFFFFF); // the "own colour" dot
				}
				hits.add(new Hit(sx, ry, SWATCH, SWATCH - 2, () -> s.setColor().accept(c, col),
						col == -1 ? "Its own colour" : col == -2 ? "Rainbow" : null));
			}
			ry += SWATCH + 6;
		}
		chip(g, rx + rw - 60, y + h - 10 - CHIP_H, 60, "Done", true, mouseX, mouseY, this::onClose, null);
		for (Hit hit : hits)
			if (hit.tip() != null && mouseX >= hit.x() && mouseX < hit.x() + hit.w() && mouseY >= hit.y() && mouseY < hit.y() + hit.h())
				g.setTooltipForNextFrame(font, Component.literal(hit.tip()), mouseX, mouseY);
		super.extractRenderState(g, mouseX, mouseY, delta);
	}

	private void chip(GuiGraphicsExtractor g, int x, int y, int w, String text, boolean on, int mouseX, int mouseY, Runnable run, String tip) {
		boolean over = mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + CHIP_H;
		g.fill(x, y, x + w, y + CHIP_H, on ? 0xFF3A2160 : over ? 0xFF2E1A4A : 0xFF1A0F2E);
		outline(g, x, y, w, CHIP_H, 0xFF000000 | (on ? GOLD : over ? 0xBBBBBB : 0x5A3A8A));
		g.text(font, text, x + (w - font.width(text)) / 2, y + 2, on ? 0xFFFFF1B0 : 0xFFDDDDDD, true);
		hits.add(new Hit(x, y, w, CHIP_H, run, tip));
	}

	private static void outline(GuiGraphicsExtractor g, int x, int y, int w, int h, int argb) {
		g.fill(x, y, x + w, y + 1, argb);
		g.fill(x, y + h - 1, x + w, y + h, argb);
		g.fill(x, y, x + 1, y + h, argb);
		g.fill(x + w - 1, y, x + w, y + h, argb);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		for (Hit hit : hits)
			if (event.x() >= hit.x() && event.x() < hit.x() + hit.w() && event.y() >= hit.y() && event.y() < hit.y() + hit.h()) {
				hit.run().run();
				Config.get().save();
				return true;
			}
		int mx0 = left() + 10;
		if (event.x() >= mx0 && event.x() < mx0 + MODEL_W && event.y() >= top() + 18 && event.y() < top() + panelH() - 10) {
			dragging = true;
			return true;
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
		if (!dragging) return super.mouseDragged(event, dx, dy);
		turn = (float) ((turn - dx * 2) % 360);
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

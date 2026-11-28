import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

/**
 * Paints the cosmetics texture sheet (1024x1024) into src/main/resources: wings, cloak, hats, horns,
 * gems... Grey parts are tinted by the cosmetic's colour in game; coloured parts (gems, ribbon, gold
 * trim, inner ears) are drawn untinted. Regions must match Cosmetics.R_*.
 * Run from the project root: java tools/GenCosmetics.java
 */
class GenCosmetics {
	static final Path OUT = Path.of("src/main/resources/assets/cleanui/textures/cosmetic/atlas.png");
	static final Random RND = new Random(7);
	static Graphics2D g;

	public static void main(String[] args) throws Exception {
		BufferedImage img = new BufferedImage(1024, 1024, BufferedImage.TYPE_INT_ARGB);
		g = img.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
		g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
		angelWing(0, 0, 512, 384);
		demonWing(512, 0, 512, 384);
		butterflyWing(0, 384, 384, 384);
		cloth(384, 384, 256, 384, true);
		goldTrim(640, 384, 64, 384);
		crownBand(704, 384, 320, 128);
		gems(704, 512);
		felt(832, 512, 192, 128);
		ribbon(704, 640, 320, 32);
		buckle(704, 672);
		star(768, 672);
		moon(832, 672);
		emblem(896, 672);
		glowDot(960, 672, 64);
		fur(704, 736, 256, 32);
		earFur(0, 768);
		earInner(0, 896);
		horn(128, 768, 64, 256);
		haloGlow(192, 768, 256);
		bandana(448, 768, 256, 256);
		partyStripes(704, 768, 128, 128);
		spade(832, 768, 128, 128);
		feather(960, 768, 64, 128);
		metal(704, 896, 128, 64);
		g.setColor(Color.WHITE);
		g.fillRect(1008, 1008, 16, 16);
		g.dispose();
		Files.createDirectories(OUT.getParent());
		ImageIO.write(img, "png", OUT.toFile());
		System.out.println("wrote " + OUT);
		// second sheet: capes (256x416 each, front of the cape) and the void wing
		BufferedImage capes = new BufferedImage(1024, 1024, BufferedImage.TYPE_INT_ARGB);
		g = capes.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
		galaxy(0, 0, 256, 416);
		aurora(256, 0, 256, 416);
		ember(512, 0, 256, 416);
		ocean(768, 0, 256, 416);
		voidWing(0, 448, 512, 384);
		g.dispose();
		Path capesOut = OUT.resolveSibling("capes.png");
		ImageIO.write(capes, "png", capesOut.toFile());
		System.out.println("wrote " + capesOut);
	}

	static Color argb(int rgb, float a) {
		return new Color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, Math.round(Math.max(0, Math.min(1, a)) * 255));
	}

	/** Soft round clouds of colour. */
	static void nebula(int x, int y, int w, int h, int[] colors, int count, float alpha) {
		Shape old = g.getClip();
		g.setClip(x, y, w, h);
		for (int i = 0; i < count; i++) {
			float cx = x + RND.nextFloat() * w, cy = y + RND.nextFloat() * h, r = 30 + RND.nextFloat() * 90;
			int c = colors[RND.nextInt(colors.length)];
			g.setPaint(new RadialGradientPaint(cx, cy, r, new float[]{0, 1}, new Color[]{argb(c, alpha * (0.4f + RND.nextFloat() * 0.6f)), argb(c, 0)}));
			g.fill(new Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2));
		}
		g.setClip(old);
	}

	/** Stars: many tiny ones, a few bright ones with a cross of light. */
	static void stars(int x, int y, int w, int h, int count) {
		for (int i = 0; i < count; i++) {
			float sx = x + RND.nextFloat() * w, sy = y + RND.nextFloat() * h, s = RND.nextFloat() < 0.9f ? 1 + RND.nextFloat() * 1.5f : 2.5f + RND.nextFloat() * 2;
			g.setColor(argb(0xFFFFFF, 0.5f + RND.nextFloat() * 0.5f));
			g.fill(new Ellipse2D.Float(sx - s / 2, sy - s / 2, s, s));
			if (s > 2.5f) {
				g.setPaint(new RadialGradientPaint(sx, sy, s * 4, new float[]{0, 1}, new Color[]{argb(0xD8E8FF, 0.7f), argb(0xD8E8FF, 0)}));
				g.fill(new Ellipse2D.Float(sx - s * 4, sy - s * 4, s * 8, s * 8));
				g.setColor(argb(0xFFFFFF, 0.8f));
				g.setStroke(new BasicStroke(1f));
				g.draw(new Line2D.Float(sx - s * 3, sy, sx + s * 3, sy));
				g.draw(new Line2D.Float(sx, sy - s * 3, sx, sy + s * 3));
			}
		}
	}

	static void galaxy(int x, int y, int w, int h) {
		g.setPaint(new GradientPaint(x, y, rgb(0x0B0820), x, y + h, rgb(0x1A0B3A)));
		g.fillRect(x, y, w, h);
		nebula(x, y, w, h, new int[]{0x5B2BB5, 0x8A3BD8, 0x2B4BD8, 0xD040A0, 0x3A1A8A}, 70, 0.45f);
		// a bright swirling band across the middle
		Shape old = g.getClip();
		g.setClip(x, y, w, h);
		for (int i = 0; i < 40; i++) {
			float t = i / 40f, cx = x + w * (0.1f + 0.8f * t), cy = y + h * (0.35f + 0.25f * (float) Math.sin(t * 5)), r = 25 + RND.nextFloat() * 25;
			g.setPaint(new RadialGradientPaint(cx, cy, r, new float[]{0, 1}, new Color[]{argb(0xE8B8FF, 0.25f), argb(0xE8B8FF, 0)}));
			g.fill(new Ellipse2D.Float(cx - r, cy - r, r * 2, r * 2));
		}
		g.setClip(old);
		stars(x, y, w, h, 260);
		edge(x, y, w, h, 0x2A1A50);
	}

	static void aurora(int x, int y, int w, int h) {
		g.setPaint(new GradientPaint(x, y, rgb(0x04101C), x, y + h, rgb(0x0A2A3A)));
		g.fillRect(x, y, w, h);
		stars(x, y, w, h * 2 / 3, 120);
		Shape old = g.getClip();
		g.setClip(x, y, w, h);
		int[] cols = {0x3CFF9A, 0x2AE0D0, 0x9A5BFF};
		for (int band = 0; band < 3; band++) // curtains of light: vertical streaks along a wave
			for (int i = 0; i < w; i += 2) {
				float base = y + h * (0.25f + band * 0.16f) + 30 * (float) Math.sin(i * 0.035 + band * 1.7), len = 90 + 50 * (float) Math.sin(i * 0.08 + band);
				g.setPaint(new GradientPaint(0, base, argb(cols[band], 0.0f), 0, base + len * 0.3f, argb(cols[band], 0.5f), true));
				g.setPaint(new LinearGradientPaint(0, base, 0, base + len, new float[]{0, 0.3f, 1}, new Color[]{argb(cols[band], 0), argb(cols[band], 0.55f), argb(cols[band], 0)}));
				g.fillRect(x + i, (int) base, 2, (int) len);
			}
		g.setClip(old);
		// snowy hills at the bottom
		Path2D hills = new Path2D.Double();
		hills.moveTo(x, y + h);
		for (int i = 0; i <= w; i += 8) hills.lineTo(x + i, y + h - 40 - 18 * Math.sin(i * 0.03) - 10 * Math.sin(i * 0.11));
		hills.lineTo(x + w, y + h);
		hills.closePath();
		g.setPaint(new GradientPaint(0, y + h - 60, rgb(0x0E2030), 0, y + h, rgb(0x050A10)));
		g.fill(hills);
		edge(x, y, w, h, 0x0E3040);
	}

	static void ember(int x, int y, int w, int h) {
		g.setPaint(new GradientPaint(x, y, rgb(0x0A0404), x, y + h, rgb(0x3A0806)));
		g.fillRect(x, y, w, h);
		Shape old = g.getClip();
		g.setClip(x, y, w, h);
		for (int i = 0; i < 26; i++) { // flames rising from the hem
			float fx = x + RND.nextFloat() * w, fh = 120 + RND.nextFloat() * 200, fw = 20 + RND.nextFloat() * 30;
			Path2D f = new Path2D.Double();
			f.moveTo(fx - fw, y + h);
			f.curveTo(fx - fw, y + h - fh * 0.5, fx + fw * 0.6, y + h - fh * 0.6, fx + RND.nextGaussian() * 10, y + h - fh);
			f.curveTo(fx + fw * 0.2, y + h - fh * 0.5, fx + fw * 1.2, y + h - fh * 0.3, fx + fw, y + h);
			f.closePath();
			g.setPaint(new GradientPaint(0, y + h - fh, argb(0xFFD040, 0.0f), 0, y + h, argb(i % 2 == 0 ? 0xFF6A10 : 0xFFB020, 0.65f)));
			g.fill(f);
		}
		for (int i = 0; i < 90; i++) { // embers
			float ex = x + RND.nextFloat() * w, ey = y + RND.nextFloat() * h * 0.8f, s = 1.5f + RND.nextFloat() * 2.5f;
			g.setPaint(new RadialGradientPaint(ex, ey, s * 3, new float[]{0, 1}, new Color[]{argb(0xFFE080, 0.9f), argb(0xFF5010, 0)}));
			g.fill(new Ellipse2D.Float(ex - s * 3, ey - s * 3, s * 6, s * 6));
		}
		g.setClip(old);
		edge(x, y, w, h, 0x501008);
	}

	static void ocean(int x, int y, int w, int h) {
		g.setPaint(new GradientPaint(x, y, rgb(0x2A90D8), x, y + h, rgb(0x061A3A)));
		g.fillRect(x, y, w, h);
		Shape old = g.getClip();
		g.setClip(x, y, w, h);
		for (int i = 0; i < 7; i++) { // light rays from the surface
			float rx = x + RND.nextFloat() * w;
			Path2D ray = new Path2D.Double();
			ray.moveTo(rx - 8, y);
			ray.lineTo(rx + 8, y);
			ray.lineTo(rx + 40, y + h * 0.8);
			ray.lineTo(rx - 10, y + h * 0.8);
			ray.closePath();
			g.setPaint(new GradientPaint(0, y, argb(0xFFFFFF, 0.22f), 0, y + h * 0.8f, argb(0xFFFFFF, 0)));
			g.fill(ray);
		}
		g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		for (int row = 0; row < 12; row++) { // ripples
			Path2D wave = new Path2D.Double();
			float wy = y + 20 + row * 34;
			wave.moveTo(x, wy);
			for (int i = 0; i <= w; i += 4) wave.lineTo(x + i, wy + 5 * Math.sin(i * 0.06 + row));
			g.setColor(argb(0xBFEFFF, 0.18f - row * 0.01f));
			g.draw(wave);
		}
		for (int i = 0; i < 40; i++) { // bubbles
			float bx = x + RND.nextFloat() * w, by = y + h * 0.3f + RND.nextFloat() * h * 0.7f, s = 3 + RND.nextFloat() * 7;
			g.setColor(argb(0xDFF6FF, 0.6f));
			g.setStroke(new BasicStroke(1.5f));
			g.draw(new Ellipse2D.Float(bx, by, s, s));
			g.fill(new Ellipse2D.Float(bx + s * 0.2f, by + s * 0.2f, s * 0.25f, s * 0.25f));
		}
		g.setClip(old);
		edge(x, y, w, h, 0x0A3A60);
	}

	/** A thin darker edge round a cape so it reads against anything. */
	static void edge(int x, int y, int w, int h, int col) {
		g.setColor(argb(col, 1));
		g.setStroke(new BasicStroke(6));
		g.drawRect(x + 3, y + 3, w - 6, h - 6);
	}

	/** Slim dark wing: long blade feathers with glowing violet edges and a few star specks. */
	static void voidWing(int x, int y, int w, int h) {
		g.setClip(x, y, w, h);
		double rx = x + 18, ry = y + 60;
		for (int k = 9; k >= 0; k--) {
			double ang = Math.toRadians(-8 + k * 9), len = 470 - k * 34, bw = 26 - k * 0.8;
			AffineTransform old = g.getTransform();
			g.translate(rx + k * 6, ry + k * 10);
			g.rotate(ang);
			Path2D blade = new Path2D.Double();
			blade.moveTo(0, -bw * 0.4);
			blade.curveTo(len * 0.4, -bw * 0.7, len * 0.85, -bw * 0.3, len, 0);
			blade.curveTo(len * 0.85, bw * 0.3, len * 0.4, bw * 0.7, 0, bw * 0.4);
			blade.closePath();
			g.setPaint(new GradientPaint(0, 0, rgb(0x1A0E30), (float) len, 0, rgb(0x2E1460)));
			g.fill(blade);
			for (int s = 0; s < 8; s++) {
				g.setColor(argb(0xE0C8FF, 0.8f));
				double sx = RND.nextDouble() * len * 0.9, sy = (RND.nextDouble() - 0.5) * bw * 0.5;
				g.fill(new Ellipse2D.Double(sx, sy, 2, 2));
			}
			g.setColor(argb(0xB070FF, 0.95f));
			g.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.draw(blade);
			g.setColor(argb(0xE6D0FF, 0.6f));
			g.setStroke(new BasicStroke(1.2f));
			g.draw(new Line2D.Double(4, 0, len * 0.9, 0));
			g.setTransform(old);
		}
		// the dark bone along the top
		g.setColor(rgb(0x120820));
		g.setStroke(new BasicStroke(16, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(new QuadCurve2D.Double(rx, ry, x + w * 0.5, y + 10, x + w - 20, y + 40));
		g.setColor(argb(0xB070FF, 0.9f));
		g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(new QuadCurve2D.Double(rx, ry - 7, x + w * 0.5, y + 3, x + w - 20, y + 33));
		g.setClip(null);
	}

	static Color gray(float v, float a) {
		v = Math.max(0, Math.min(1, v));
		return new Color(v, v, v, Math.max(0, Math.min(1, a)));
	}

	static Color rgb(int c) {
		return new Color(c);
	}

	/** A feather: a teardrop from its base along an angle, light vane, darker edge and a shaft. */
	static void featherShape(double bx, double by, double angle, double len, double w, float light, float dark) {
		AffineTransform old = g.getTransform();
		g.translate(bx, by);
		g.rotate(angle);
		Path2D p = new Path2D.Double();
		p.moveTo(0, -w * 0.35);
		p.curveTo(len * 0.35, -w * 0.62, len * 0.85, -w * 0.55, len, 0);
		p.curveTo(len * 0.86, w * 0.52, len * 0.35, w * 0.6, 0, w * 0.35);
		p.closePath();
		g.setPaint(new GradientPaint(0, 0, gray(dark, 1), (float) len, 0, gray(light, 1)));
		g.fill(p);
		g.setPaint(new GradientPaint(0, (float) -w * 0.5f, gray(light + 0.05f, 0.0f), 0, (float) w * 0.6f, gray(dark - 0.15f, 0.55f)));
		g.fill(p); // one side shaded
		for (int k = 1; k < 7; k++) { // barbs
			double x = len * k / 7.5;
			g.setColor(gray(dark - 0.05f, 0.25f));
			g.setStroke(new BasicStroke(1.2f));
			g.draw(new Line2D.Double(x, 0, x + len * 0.08, -w * 0.42));
			g.draw(new Line2D.Double(x, 0, x + len * 0.08, w * 0.42));
		}
		g.setColor(gray(dark - 0.2f, 0.9f));
		g.setStroke(new BasicStroke((float) Math.max(1.5, w * 0.06), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(p);
		g.setColor(gray(dark - 0.1f, 1));
		g.setStroke(new BasicStroke((float) Math.max(1.5, w * 0.07), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(new Line2D.Double(0, 0, len * 0.88, 0)); // shaft
		g.setTransform(old);
	}

	static void angelWing(int x, int y, int w, int h) {
		g.setClip(x, y, w, h);
		// the wing's leading edge, root at the left, curving up to the tip
		java.util.function.DoubleFunction<double[]> arm = t -> new double[]{x + 20 + t * (w - 50), y + 70 - Math.sin(t * Math.PI * 0.9) * 40 + t * 10};
		for (int k = 11; k >= 0; k--) { // primaries: long, sweeping out at the tip
			double t = 0.55 + k * 0.04, a = Math.toRadians(70 - k * 4.5);
			double[] b = arm.apply(Math.min(t, 0.99));
			featherShape(b[0], b[1], a, 230 + k * 9, 46, 0.98f, 0.72f);
		}
		for (int k = 13; k >= 0; k--) { // secondaries: under the inner half
			double t = 0.04 + k * 0.042, a = Math.toRadians(88 - k * 1.5);
			double[] b = arm.apply(t);
			featherShape(b[0], b[1], a, 190 + k * 3, 44, 1.0f, 0.78f);
		}
		for (int row = 1; row >= 0; row--) // two rows of short coverts
			for (int k = 0; k < 16; k++) {
				double t = 0.02 + k * 0.06;
				if (t > 0.98) break;
				double[] b = arm.apply(t);
				featherShape(b[0], b[1] + row * 22 - 8, Math.toRadians(80 - k * 2.5), 80 + row * 30 - k * 1.5, 34, 1.0f, 0.84f);
			}
		// the arm itself: a soft rounded bone along the top
		Path2D edge = new Path2D.Double();
		double[] s = arm.apply(0);
		edge.moveTo(s[0], s[1]);
		for (double t = 0.02; t <= 1.0; t += 0.02) {
			double[] p = arm.apply(t);
			edge.lineTo(p[0], p[1]);
		}
		g.setColor(gray(0.95f, 1));
		g.setStroke(new BasicStroke(22, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(edge);
		g.setColor(gray(1f, 1));
		g.setStroke(new BasicStroke(9, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.translate(0, -5);
		g.draw(edge);
		g.translate(0, 5);
		g.setClip(null);
	}

	static void demonWing(int x, int y, int w, int h) {
		g.setClip(x, y, w, h);
		double rx = x + 18, ry = y + 60, wx = x + w * 0.66, wy = y + 30; // root and wrist
		double[][] tips = {{x + w - 18, y + 70}, {x + w - 40, y + 250}, {x + w * 0.62, y + h - 20}, {x + w * 0.36, y + h - 40}, {x + 40, y + h - 90}};
		// membrane: between root, wrist and finger tips, with scalloped edges
		Path2D m = new Path2D.Double();
		m.moveTo(rx, ry);
		m.lineTo(wx, wy);
		m.lineTo(tips[0][0], tips[0][1]);
		for (int i = 0; i < tips.length - 1; i++) {
			double mx = (tips[i][0] + tips[i + 1][0]) / 2, my = (tips[i][1] + tips[i + 1][1]) / 2;
			double cx = mx + (wx - mx) * 0.28, cy = my + (wy - my) * 0.28; // pull the edge in toward the wrist
			m.quadTo(cx, cy, tips[i + 1][0], tips[i + 1][1]);
		}
		m.quadTo(rx + 10, y + h * 0.55, rx, ry + 30);
		m.closePath();
		g.setPaint(new RadialGradientPaint((float) wx, (float) wy, (float) (w * 0.9), new float[]{0, 0.6f, 1},
				new Color[]{gray(0.95f, 1), gray(0.78f, 1), gray(0.55f, 1)}));
		g.fill(m);
		g.setClip(m);
		for (int i = 0; i < 40; i++) { // veins
			double t = RND.nextDouble();
			int f = RND.nextInt(tips.length - 1);
			double ax = wx + (tips[f][0] - wx) * t, ay = wy + (tips[f][1] - wy) * t, bx = wx + (tips[f + 1][0] - wx) * t, by = wy + (tips[f + 1][1] - wy) * t;
			g.setColor(gray(0.45f, 0.35f));
			g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.draw(new QuadCurve2D.Double(ax, ay, (ax + bx) / 2 + RND.nextGaussian() * 10, (ay + by) / 2 + 12, bx, by));
		}
		g.setClip(x, y, w, h);
		g.setColor(gray(0.35f, 0.9f));
		g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(m);
		// bones: arm and fingers, thick and dark with a highlight
		for (float pass = 0; pass < 2; pass++) {
			g.setColor(pass == 0 ? gray(0.18f, 1) : gray(0.42f, 1));
			float thick = pass == 0 ? 1 : 0.4f;
			g.setStroke(new BasicStroke(20 * thick, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.draw(new QuadCurve2D.Double(rx, ry, (rx + wx) / 2, wy - 30, wx, wy));
			for (double[] t : tips) {
				g.setStroke(new BasicStroke(11 * thick, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g.draw(new QuadCurve2D.Double(wx, wy, (wx + t[0]) / 2 + 12, (wy + t[1]) / 2 - 8, t[0], t[1]));
			}
		}
		// joint and claw
		g.setColor(gray(0.25f, 1));
		g.fill(new Ellipse2D.Double(wx - 16, wy - 16, 32, 32));
		Path2D claw = new Path2D.Double();
		claw.moveTo(wx - 6, wy - 12);
		claw.quadTo(wx - 2, wy - 50, wx - 26, wy - 54);
		claw.quadTo(wx + 2, wy - 40, wx + 8, wy - 10);
		claw.closePath();
		g.setColor(gray(0.12f, 1));
		g.fill(claw);
		g.setClip(null);
	}

	static void butterflyWing(int x, int y, int w, int h) {
		g.setClip(x, y, w, h);
		double rx = x + 6, ry = y + h * 0.5;
		Path2D fore = new Path2D.Double(); // the big upper wing
		fore.moveTo(rx, ry);
		fore.curveTo(x + w * 0.2, y + 10, x + w * 0.8, y - 10, x + w - 10, y + h * 0.12);
		fore.curveTo(x + w - 4, y + h * 0.32, x + w * 0.7, y + h * 0.46, rx, ry);
		Path2D hind = new Path2D.Double(); // the rounder lower wing with a little tail
		hind.moveTo(rx, ry);
		hind.curveTo(x + w * 0.5, y + h * 0.48, x + w * 0.82, y + h * 0.7, x + w * 0.62, y + h * 0.86);
		hind.lineTo(x + w * 0.58, y + h - 8);
		hind.lineTo(x + w * 0.5, y + h * 0.88);
		hind.curveTo(x + w * 0.3, y + h * 0.95, x + w * 0.1, y + h * 0.7, rx, ry);
		for (Path2D p : new Path2D[]{hind, fore}) {
			g.setPaint(new RadialGradientPaint((float) rx, (float) ry, w, new float[]{0, 0.7f, 1}, new Color[]{gray(0.7f, 1), gray(1f, 1), gray(0.92f, 1)}));
			g.fill(p);
			Shape oldClip = g.getClip();
			g.clip(p);
			g.setColor(gray(0.08f, 1)); // a black border band with white dots
			g.setStroke(new BasicStroke(26, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.draw(p);
			for (int i = 0; i < 9; i++) { // veins
				double a = Math.toRadians(p == fore ? -50 + i * 8 : 10 + i * 9);
				g.setColor(gray(0.12f, 0.7f));
				g.setStroke(new BasicStroke(2.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
				g.draw(new QuadCurve2D.Double(rx, ry, rx + Math.cos(a) * w * 0.5, ry + Math.sin(a) * w * 0.4 - 20, rx + Math.cos(a) * w * 1.1, ry + Math.sin(a) * w));
			}
			g.setClip(oldClip);
		}
		g.setColor(Color.WHITE);
		double[][] dots = {{0.92, 0.14}, {0.84, 0.08}, {0.95, 0.24}, {0.74, 0.05}, {0.62, 0.84}, {0.7, 0.78}, {0.52, 0.88}};
		for (double[] d : dots) g.fill(new Ellipse2D.Double(x + w * d[0] - 6, y + h * d[1] - 6, 12, 12));
		// eye spot on the upper wing
		double ex = x + w * 0.62, ey = y + h * 0.22;
		g.setColor(gray(0.05f, 1));
		g.fill(new Ellipse2D.Double(ex - 34, ey - 34, 68, 68));
		g.setColor(gray(0.6f, 1));
		g.fill(new Ellipse2D.Double(ex - 24, ey - 24, 48, 48));
		g.setColor(gray(0.05f, 1));
		g.fill(new Ellipse2D.Double(ex - 14, ey - 14, 28, 28));
		g.setColor(Color.WHITE);
		g.fill(new Ellipse2D.Double(ex - 10, ey - 12, 10, 10));
		g.setClip(null);
	}

	/** Woven cloth with soft vertical folds (tinted). */
	static void cloth(int x, int y, int w, int h, boolean folds) {
		for (int px = 0; px < w; px++)
			for (int py = 0; py < h; py++) {
				double fold = folds ? 0.86 + 0.12 * Math.sin(px / (double) w * Math.PI * 7 + Math.sin(py / 60.0) * 0.6) : 0.95;
				double weave = ((px + py) % 4 < 2 ? 0.02 : -0.02) + RND.nextGaussian() * 0.015;
				float v = (float) (fold + weave - py / (double) h * 0.08);
				g.setColor(gray(v, 1));
				g.fillRect(x + px, y + py, 1, 1);
			}
	}

	/** Gold embroidered trim, untinted. */
	static void goldTrim(int x, int y, int w, int h) {
		g.setPaint(new GradientPaint(x, 0, rgb(0x8A5A1A), x + w / 2f, 0, rgb(0xFFE08A), true));
		g.fillRect(x, y, w, h);
		g.setColor(rgb(0x6A4210));
		for (int k = 0; k < h; k += 32) {
			Path2D d = new Path2D.Double();
			d.moveTo(x + w / 2.0, y + k + 4);
			d.lineTo(x + w - 10, y + k + 16);
			d.lineTo(x + w / 2.0, y + k + 28);
			d.lineTo(x + 10, y + k + 16);
			d.closePath();
			g.setStroke(new BasicStroke(3));
			g.draw(d);
			g.setColor(rgb(0xC0182E));
			g.fill(new Ellipse2D.Double(x + w / 2.0 - 4, y + k + 12, 8, 8));
			g.setColor(rgb(0x6A4210));
		}
		g.fillRect(x, y, 4, h);
		g.fillRect(x + w - 4, y, 4, h);
	}

	/** One repeat of a crown band: two tall points with pearls, two small, filigree on the band (tinted metal). */
	static void crownBand(int x, int y, int w, int h) {
		g.setClip(x, y, w, h);
		int bandTop = y + h - 46;
		Path2D s = new Path2D.Double();
		s.moveTo(x, y + h);
		s.lineTo(x, bandTop);
		double[][] pts = {{0.0, 0.14}, {0.25, 0.48}, {0.5, 0.06}, {0.75, 0.48}, {1.0, 0.14}};
		for (int i = 0; i < pts.length - 1; i++) {
			double ax = x + pts[i][0] * w, bx = x + pts[i + 1][0] * w, mx = (ax + bx) / 2;
			s.quadTo(mx - (bx - ax) * 0.2, bandTop - 4, mx, bandTop - 2);
			s.quadTo(mx + (bx - ax) * 0.2, bandTop - 4, bx, y + pts[i + 1][1] * h);
		}
		s.lineTo(x + w, y + h);
		s.closePath();
		g.setPaint(new GradientPaint(0, y, gray(1f, 1), 0, y + h, gray(0.62f, 1)));
		g.fill(s);
		g.setColor(gray(0.45f, 1));
		g.setStroke(new BasicStroke(3, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(s);
		g.setPaint(new GradientPaint(0, bandTop, gray(1f, 1), 0, y + h, gray(0.55f, 1)));
		g.fillRect(x, bandTop + 6, w, h - (bandTop - y) - 6);
		g.setColor(gray(0.45f, 1));
		g.fillRect(x, bandTop + 4, w, 3);
		g.fillRect(x, y + h - 5, w, 3);
		for (int k = 0; k < 8; k++) { // filigree swirls on the band
			double cx = x + (k + 0.5) * w / 8.0;
			g.setStroke(new BasicStroke(2.5f));
			g.setColor(gray(0.5f, 1));
			g.draw(new Arc2D.Double(cx - 12, bandTop + 14, 24, 22, 0, 300, Arc2D.OPEN));
			g.setColor(gray(1f, 0.8f));
			g.fill(new Ellipse2D.Double(cx - 3, bandTop + 22, 6, 6));
		}
		g.setClip(null);
	}

	/** Four cut gems 64x64: ruby, sapphire, emerald, and a white one for tinting. */
	static void gems(int x, int y) {
		int[] cols = {0xD01A34, 0x2A5BE0, 0x1FA855, 0xE8E8F0};
		for (int i = 0; i < 4; i++) {
			int gx = x + (i % 2) * 64, gy = y + (i / 2) * 64;
			Color base = rgb(cols[i]);
			Ellipse2D e = new Ellipse2D.Double(gx + 4, gy + 4, 56, 56);
			g.setPaint(new RadialGradientPaint(gx + 24, gy + 22, 40, new float[]{0, 0.5f, 1}, new Color[]{base.brighter().brighter(), base, base.darker().darker()}));
			g.fill(e);
			g.setColor(new Color(255, 255, 255, 90));
			g.setStroke(new BasicStroke(2));
			for (int k = 0; k < 8; k++) { // facets
				double a = k * Math.PI / 4;
				g.draw(new Line2D.Double(gx + 32, gy + 32, gx + 32 + Math.cos(a) * 26, gy + 32 + Math.sin(a) * 26));
			}
			g.draw(new Ellipse2D.Double(gx + 18, gy + 18, 28, 28));
			g.setColor(new Color(255, 255, 255, 220));
			g.fill(new Ellipse2D.Double(gx + 16, gy + 13, 14, 10));
		}
	}

	static void felt(int x, int y, int w, int h) {
		for (int px = 0; px < w; px++)
			for (int py = 0; py < h; py++) g.setColor(gray((float) (0.9 + RND.nextGaussian() * 0.035), 1));
		for (int px = 0; px < w; px++)
			for (int py = 0; py < h; py++) {
				g.setColor(gray((float) (0.88 + RND.nextGaussian() * 0.04 + 0.05 * Math.sin(px * 0.3) * Math.sin(py * 0.27)), 1));
				g.fillRect(x + px, y + py, 1, 1);
			}
	}

	static void ribbon(int x, int y, int w, int h) {
		g.setPaint(new GradientPaint(0, y, rgb(0xE04050), 0, y + h, rgb(0x701020)));
		g.fillRect(x, y, w, h);
		g.setColor(new Color(255, 255, 255, 70));
		g.fillRect(x, y + 6, w, 3);
		g.setColor(new Color(0, 0, 0, 70));
		for (int k = 0; k < w; k += 6) g.fillRect(x + k, y, 1, h);
	}

	static void buckle(int x, int y) {
		g.setPaint(new GradientPaint(x, y, rgb(0xFFF0A0), x + 64, y + 64, rgb(0x9A6A1A)));
		g.fill(new RoundRectangle2D.Double(x + 4, y + 8, 56, 48, 10, 10));
		g.setColor(rgb(0xB02030));
		g.fill(new Rectangle2D.Double(x + 18, y + 20, 28, 24));
		g.setColor(rgb(0x6A4210));
		g.setStroke(new BasicStroke(3));
		g.draw(new RoundRectangle2D.Double(x + 4, y + 8, 56, 48, 10, 10));
	}

	static void star(int x, int y) {
		Path2D s = new Path2D.Double();
		for (int k = 0; k < 8; k++) {
			double a = k * Math.PI / 4 - Math.PI / 2, r = k % 2 == 0 ? 30 : 9;
			if (k == 0) s.moveTo(x + 32 + Math.cos(a) * r, y + 32 + Math.sin(a) * r);
			else s.lineTo(x + 32 + Math.cos(a) * r, y + 32 + Math.sin(a) * r);
		}
		s.closePath();
		g.setPaint(new RadialGradientPaint(x + 32, y + 32, 30, new float[]{0, 1}, new Color[]{rgb(0xFFFBE0), rgb(0xFFC830)}));
		g.fill(s);
	}

	static void moon(int x, int y) {
		Area a = new Area(new Ellipse2D.Double(x + 6, y + 6, 52, 52));
		a.subtract(new Area(new Ellipse2D.Double(x + 20, y + 0, 50, 50)));
		g.setPaint(new GradientPaint(x, y, rgb(0xFFF6C0), x + 40, y + 60, rgb(0xE0B040)));
		g.fill(a);
	}

	static void emblem(int x, int y) {
		Path2D d = new Path2D.Double();
		d.moveTo(x + 32, y + 2);
		d.lineTo(x + 62, y + 32);
		d.lineTo(x + 32, y + 62);
		d.lineTo(x + 2, y + 32);
		d.closePath();
		g.setPaint(new GradientPaint(x, y, rgb(0xFFF0A0), x + 64, y + 64, rgb(0x9A6A1A)));
		g.fill(d);
		g.setColor(rgb(0x6A4210));
		g.setStroke(new BasicStroke(3));
		g.draw(d);
		g.setPaint(new RadialGradientPaint(x + 28, y + 28, 16, new float[]{0, 1}, new Color[]{rgb(0xFF8090), rgb(0x9A0A20)}));
		g.fill(new Ellipse2D.Double(x + 20, y + 20, 24, 24));
	}

	static void glowDot(int x, int y, int s) {
		g.setPaint(new RadialGradientPaint(x + s / 2f, y + s / 2f, s / 2f, new float[]{0, 0.25f, 1}, new Color[]{gray(1, 1), gray(1, 0.7f), gray(1, 0)}));
		g.fillRect(x, y, s, s);
	}

	static void fur(int x, int y, int w, int h) {
		for (int i = 0; i < 900; i++) {
			double px = x + RND.nextDouble() * w, py = y + RND.nextDouble() * h;
			g.setColor(new Color(0xF0 - RND.nextInt(40), 0xE8 - RND.nextInt(40), 0xD8 - RND.nextInt(40)));
			g.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.draw(new Line2D.Double(px, py, px + RND.nextGaussian() * 3, py + 6 + RND.nextDouble() * 6));
		}
	}

	/** A cat ear: a rounded triangle with fur strokes (tinted). */
	static void earFur(int x, int y) {
		Path2D t = new Path2D.Double();
		t.moveTo(x + 6, y + 124);
		t.quadTo(x + 30, y + 40, x + 64, y + 4);
		t.quadTo(x + 98, y + 40, x + 122, y + 124);
		t.closePath();
		g.setPaint(new GradientPaint(0, y, gray(0.75f, 1), 0, y + 128, gray(1f, 1)));
		g.fill(t);
		Shape old = g.getClip();
		g.clip(t);
		for (int i = 0; i < 500; i++) {
			double px = x + RND.nextDouble() * 128, py = y + RND.nextDouble() * 128;
			g.setColor(gray(0.7f + RND.nextFloat() * 0.3f, 0.6f));
			g.setStroke(new BasicStroke(1.5f));
			g.draw(new Line2D.Double(px, py, px + (px - (x + 64)) * 0.05, py - 8));
		}
		g.setClip(old);
	}

	static void earInner(int x, int y) {
		Path2D t = new Path2D.Double();
		t.moveTo(x + 30, y + 124);
		t.quadTo(x + 44, y + 60, x + 64, y + 26);
		t.quadTo(x + 84, y + 60, x + 98, y + 124);
		t.closePath();
		g.setPaint(new GradientPaint(0, y + 26, rgb(0xFFC8D8), 0, y + 128, rgb(0xE07898)));
		g.fill(t);
		for (int i = 0; i < 60; i++) { // a few light hairs
			double px = x + 40 + RND.nextDouble() * 48, py = y + 70 + RND.nextDouble() * 50;
			g.setColor(new Color(255, 255, 255, 150));
			g.draw(new Line2D.Double(px, py, px + RND.nextGaussian() * 2, py - 10));
		}
	}

	/** Horn: ridges across, lit down one side (u around, v along; tinted). */
	static void horn(int x, int y, int w, int h) {
		for (int py = 0; py < h; py++)
			for (int px = 0; px < w; px++) {
				double around = 0.75 + 0.25 * Math.cos((px / (double) w - 0.3) * Math.PI * 2);
				double ridge = 0.88 + 0.12 * Math.sin(py * 0.45);
				g.setColor(gray((float) (around * ridge * (1 - py / (double) h * 0.35)), 1));
				g.fillRect(x + px, y + py, 1, 1);
			}
	}

	static void haloGlow(int x, int y, int s) {
		float c = s / 2f;
		g.setPaint(new RadialGradientPaint(x + c, y + c, c, new float[]{0, 0.55f, 0.68f, 0.78f, 1},
				new Color[]{gray(1, 0), gray(1, 0), gray(1, 0.75f), gray(1, 0), gray(1, 0)}));
		g.fillRect(x, y, s, s);
	}

	/** Bandana cloth: paisley-ish swirls and dots on plain cloth (tinted). */
	static void bandana(int x, int y, int w, int h) {
		cloth(x, y, w, h, false);
		for (int k = 0; k < 18; k++) {
			double cx = x + (k % 6 + (k / 6 % 2) * 0.5) * w / 6.0 + 10, cy = y + (k / 6) * h / 3.0 + 40;
			g.setColor(gray(1f, 1));
			Path2D p = new Path2D.Double(); // a paisley teardrop
			p.moveTo(cx, cy);
			p.curveTo(cx + 22, cy - 6, cx + 20, cy + 26, cx, cy + 24);
			p.curveTo(cx - 16, cy + 22, cx - 12, cy + 4, cx + 6, cy - 14);
			p.closePath();
			g.setStroke(new BasicStroke(3f));
			g.draw(p);
			g.setColor(gray(0.55f, 1));
			g.fill(new Ellipse2D.Double(cx - 2, cy + 6, 9, 9));
			g.setColor(gray(1f, 1));
			for (int d = 0; d < 5; d++) g.fill(new Ellipse2D.Double(cx + 24 + d * 4, cy + d * 8 - 6, 4, 4));
		}
	}

	static void partyStripes(int x, int y, int w, int h) {
		for (int py = 0; py < h; py++)
			for (int px = 0; px < w; px++) {
				boolean stripe = ((px + py) / 16) % 2 == 0;
				g.setColor(gray(stripe ? 1f : 0.55f, 1));
				g.fillRect(x + px, y + py, 1, 1);
			}
		g.setColor(gray(1f, 1));
		for (int k = 0; k < 10; k++) g.fill(new Ellipse2D.Double(x + RND.nextInt(w - 10), y + RND.nextInt(h - 10), 8, 8));
	}

	static void spade(int x, int y, int w, int h) {
		Path2D p = new Path2D.Double();
		p.moveTo(x + w / 2.0, y + 4);
		p.curveTo(x + w - 4, y + h * 0.45, x + w - 10, y + h * 0.8, x + w / 2.0 + 8, y + h * 0.72);
		p.lineTo(x + w / 2.0 + 4, y + h - 4);
		p.lineTo(x + w / 2.0 - 4, y + h - 4);
		p.lineTo(x + w / 2.0 - 8, y + h * 0.72);
		p.curveTo(x + 10, y + h * 0.8, x + 4, y + h * 0.45, x + w / 2.0, y + 4);
		g.setPaint(new GradientPaint(x, y, gray(1f, 1), x + w, y + h, gray(0.6f, 1)));
		g.fill(p);
		g.setColor(gray(0.4f, 1));
		g.setStroke(new BasicStroke(3));
		g.draw(p);
	}

	static void feather(int x, int y, int w, int h) {
		AffineTransform old = g.getTransform();
		g.translate(x + w / 2.0, y + h - 4);
		g.rotate(-Math.PI / 2);
		g.translate(-(x + w / 2.0), -(y + h - 4));
		featherShape(x + w / 2.0, y + h - 4, 0, h - 8, w * 0.75, 1f, 0.8f);
		g.setTransform(old);
	}

	static void metal(int x, int y, int w, int h) {
		for (int py = 0; py < h; py++)
			for (int px = 0; px < w; px++) {
				double v = 0.7 + 0.3 * Math.pow(Math.max(0, Math.cos((py / (double) h - 0.3) * Math.PI)), 3) + RND.nextGaussian() * 0.02;
				g.setColor(gray((float) v, 1));
				g.fillRect(x + px, y + py, 1, 1);
			}
	}
}

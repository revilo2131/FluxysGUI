package cleanui.data;

import cleanui.CleanUi;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;

/** User settings, saved as config/cleanui.json. Fields are the JSON keys. */
public final class Config {
	private static final Logger LOGGER = LoggerFactory.getLogger(CleanUi.ID);
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve(CleanUi.ID + ".json");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static Config instance;

	public String theme = "cyan";
	/** Style knobs; picking a theme resets them to that theme's own (defaults = the original look). */
	public String frame = "ORNATE";
	public boolean rounded = false;
	public boolean flatBars = false;
	/** Off: no easing or sweeps, for anyone who prefers a still UI. */
	public boolean motion = true;
	/** Percent; the window still shrinks to fit small screens. */
	public int uiScale = 100;

	// which Hypixel menus get a Clean UI page
	public boolean skyblockMenu = true;
	public boolean skills = true;
	public boolean collections = true;
	public boolean storage = true;
	public boolean calendar = true;
	public boolean bestiary = true;
	public boolean pets = true;
	/** Slayer hub and boss pages. */
	public boolean slayer = true;
	/** Skill and collection level tracks. */
	public boolean tracks = true;
	/** Restyle every other Hypixel menu (keeps its own controls). */
	public boolean restyleMenus = true;
	/** Heart of the Mountain / Forest tree. */
	public boolean hotm = true;
	// Scatha gambling (settings page on the Mining skill page)
	/** A slot machine spins on every Scatha kill. */
	public boolean scathaSlots = true;
	/** Which game a kill plays: "SLOTS", "ROULETTE" or "NONE" (no game; a pet drop still gets the walk-in). */
	public String scathaGame = "SLOTS";
	/** "Then I scathe in": on a pet, the buff Scatha walks in (instead of the rarity reel / portal). */
	public boolean scathaWalkIn = false;
	/** Chat hidden while a Scatha is on 3 HP or less, so a pet drop can't be seen early. */
	public boolean scathaHideChat = true;
	/** While rolling: world blurred, HUD hidden. Off: the machine draws over the HUD and you keep control. */
	public boolean scathaFocus = true;
	public boolean scathaSounds = true;
	/** When a Scatha spawns next to you, send your coordinates to party chat (/pc). */
	public boolean scathaAutoCoords = false;
	/** Note block build-up and drop on a pet win. */
	public boolean scathaMusic = true;
	/** The Scatha Stats panel while farming: pets, worm/Scatha kills (all time and this session), streaks. */
	public boolean scathaStats = true;
	/** Scatha Stats, all time: worms and Scathas killed, Scatha pets by rarity (rare, epic, legendary), Scathas since the last pet. */
	public long statWorms = 0, statScathas = 0;
	public int[] statPets = new int[3];
	public int statSincePet = 0;
	/** Scatha Stats on screen: top-left corner (GUI pixels, title plate included) and size in percent; kept on screen when drawn. */
	public int scathaStatsX = 6, scathaStatsY = 5, scathaStatsScale = 100;
	/** While moving it in the editor: snap to a grid of this many pixels. */
	public boolean scathaStatsGrid = true;
	public int scathaStatsGridSize = 8;
	/** Tunnel Vision (active / cooldown / ready) and the 30 s worm spawn cooldown as bars on Scatha Stats. */
	public boolean scathaTimers = true;
	/** The sidebar scoreboard in the Scatha Stats look (off: Minecraft's own). Place: -1 = right edge, centred like vanilla. */
	public boolean scoreboardFancy = true;
	public int scoreboardX = -1, scoreboardY = -1, scoreboardScale = 100;
	/** Title in a rainbow shimmer instead of the server's own colours. */
	public boolean scoreboardShimmer = false;
	/** Blank spacer lines drawn as gem dividers (off: plain gaps). */
	public boolean scoreboardGems = true;
	/** Hide Hypixel's date/server line ("11/22/26 m38AD") and the "www.hypixel.net" footer. */
	public boolean scoreboardHideServer = false, scoreboardHideFooter = false;
	/**
	 * Hand animations, for the item in your main hand only (the empty hand and the offhand stay vanilla).
	 * Swing: style VANILLA / SMOOTH / CHOP / SPIN / PUNCH / SLIDE; motion FULL / ROTATE (no sliding) / NONE (still);
	 * speed and strength in percent. Position: offsets in hundredths of a block, scale in percent, rotation in degrees.
	 * Pull-out: VANILLA / RISE / NONE / SLIDE / SPIN / FLIP / ZOOM / DROP, speed in percent. Cooldown dip: vanilla's
	 * lowered item while the attack recharges (only with the VANILLA pull-out).
	 */
	public boolean handAnim = true;
	public String swingStyle = "VANILLA", swingMotion = "FULL", equipStyle = "VANILLA";
	public int swingSpeed = 100, swingStrength = 100, equipSpeed = 100;
	public int handX = 0, handY = 0, handZ = 0, handScale = 100, handRotX = 0, handRotY = 0, handRotZ = 0;
	public boolean cooldownDip = true;
	/**
	 * Cosmetics on your own player (only you see them): one per slot, "NONE" for nothing. Colours are RGB,
	 * -1 = the cosmetic's own colour, -2 = rainbow.
	 */
	public boolean cosmetics = true;
	public String cosHead = "NONE", cosBack = "NONE", cosExtra = "NONE";
	public int cosHeadColor = -1, cosBackColor = -1, cosExtraColor = -1;
	/** A cape (its own slot, worn with wings), its colour, and cloth: waves that grow as you move. */
	public String cosCape = "NONE";
	public int cosCapeColor = -1;
	public boolean cosClothCape = true;
	/** Tunnel Vision cooldown (s): read from the pickaxe's lore or learned from "is now available", 110 until then. */
	public int tunnelVisionCooldown = 110;
	// Crystal Nucleus runs (also on the Scatha page)
	/** Five crystal slots and a run timer on the HUD during a run. */
	public boolean nucleusTracker = true;
	/** Crystal found fly-in, placed toast, beams when the fifth goes in. */
	public boolean nucleusAnimations = true;
	/** The run's most valuable drop pops up at the finale's climax (if it's worth ~750k+). */
	public boolean nucleusLoot = true;
	/** Tracker place: "LEFT", "RIGHT" or "TOP"; size in percent. */
	public String nucleusTrackerPos = "LEFT";
	public int nucleusTrackerScale = 100;
	/** Run time (coloured against your PB) on the tracker. */
	public boolean nucleusTimer = true;
	/** The finale (beams, loot, stats) over a blurred world with the rest of the HUD hidden. */
	public boolean nucleusFocus = true;
	/** The buff Scatha walks in on a new personal best. */
	public boolean nucleusPbWalkIn = true;
	/** What the five crystals go into: RANDOM (a different one each run), GAUNTLET, ALTAR, REACTOR, CONSTELLATION, CROWN, GOLEM. */
	public String nucleusFinale = "RANDOM";
	/** Vanguard corpse loot: the spinning ouroboros, cut by a katana on a rare drop. */
	public boolean vanguardSnake = true;
	/** Vanguard corpses play the lock being picked (6/6 dye ... 4/6 wisp or key) instead of the snake. */
	public boolean vanguardLockpick = false;
	/** Vanguard animations over a blurred world with the rest of the HUD hidden (you can still walk). */
	public boolean vanguardFocus = true;
	/** Vanguard sounds: Wither spawn, the cut, the picks and each drop's own sound. */
	public boolean vanguardSounds = true;
	/** Confetti when a rare drop bursts out. */
	public boolean vanguardConfetti = true;
	/** The drop's coin value under its name. */
	public boolean vanguardValues = true;
	/** Fastest run, first crystal found to the fifth placed (ms; 0 = none yet). */
	public long nucleusBestMs = 0;
	/** Personal Hypixel API key for networth; stays on this PC, only sent to api.hypixel.net. */
	public String hypixelApiKey = "";

	public static Config get() {
		if (instance == null) {
			instance = new Config();
			try {
				if (Files.exists(FILE)) instance = GSON.fromJson(Files.readString(FILE), Config.class);
			} catch (Exception e) {
				LOGGER.warn("[Clean UI] Couldn't read {}; using defaults", FILE, e); // a broken file shouldn't stop the game
			}
			if (instance == null) instance = new Config();
			if ("CLOAK".equals(instance.cosBack)) { // the cloak used to be a back item
				instance.cosCape = "CLOAK";
				instance.cosBack = "NONE";
			}
		}
		return instance;
	}

	public void save() {
		try {
			Files.writeString(FILE, GSON.toJson(this));
		} catch (Exception e) {
			LOGGER.warn("[Clean UI] Couldn't save {}", FILE, e);
		}
	}
}

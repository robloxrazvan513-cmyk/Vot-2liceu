package ro.vot2liceu.fpsboost;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import org.lwjgl.glfw.GLFW;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class FpsBoostClient implements ClientModInitializer {
    public static boolean enabled = true;
    public static int textColor = 0x55FF55;
    public static int backgroundAlpha = 0x90;
    public static boolean coachEnabled = true;
    public static boolean maceMode = false;
    public static int drillIndex = 0;
    public static int attempts = 0;
    public static int targetAcquired = 0;
    public static int confirmedHits = 0;
    public static int trackingTicks = 0;
    public static String coachMessage = "P = meniu PvP Coach";
    private static boolean settingsKeyWasDown = false;
    private static boolean coachKeyWasDown = false;
    private static boolean attackWasDown = false;
    private static int trackedTargetId = -1;
    private static float lastTargetHealth = -1.0f;

    private static final String[] SWORD_DRILLS = {
            "Aim Training", "Strafing", "W-Tap", "S-Tap", "Sprint Reset",
            "Critical Hits", "Jump Reset", "Hit Select", "Spacing", "Attack Timing",
            "Tracking", "Combo Control", "Rod Practice", "Block-Hit Practice"
    };
    private static final String[] MACE_DRILLS = {
            "Mace Aim", "Wind Charge Jump", "Mace Smash", "Fall Timing",
            "Air Tracking", "Dodge", "Landing Control", "Wind Burst Combo",
            "Density", "Breach", "Target Prediction", "Safe Fall"
    };
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir()
            .resolve("vot2liceu-fps-boost.properties");

    @Override
    public void onInitializeClient() {
        loadConfig();

        HudRenderCallback.EVENT.register((DrawContext context, net.minecraft.client.render.RenderTickCounter tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.options.hudHidden) return;
            if (enabled) {
                String value = "FPS: " + client.getCurrentFps();
                int x = 6, y = 6;
                context.fill(x - 3, y - 2, x + client.textRenderer.getWidth(value) + 4, y + 12,
                        (backgroundAlpha << 24));
                context.drawTextWithShadow(client.textRenderer, Text.literal(value), x, y, textColor);
            }
            if (coachEnabled && client.player != null) {
                String weapon = maceMode ? "BUZDUGAN" : "SABIE";
                String drill = currentDrill();
                int accuracy = attempts == 0 ? 0 : targetAcquired * 100 / attempts;
                String lock = trackedTargetId == -1 ? "Nu ai tinta" : "Tinta urmarita: " + trackingTicks / 20.0f + "s";
                int x = 6, y = enabled ? 23 : 6;
                String[] lines = {
                        "VOT PvP COACH [" + weapon + "]",
                        "Exercitiu: " + drill,
                        "Atacuri: " + attempts + " | Aim corect: " + accuracy + "%",
                        "Lovituri observate: " + confirmedHits + " | " + lock,
                        coachMessage
                };
                int width = 0;
                for (String line : lines) width = Math.max(width, client.textRenderer.getWidth(line));
                context.fill(x - 3, y - 2, x + width + 5, y + lines.length * 11 + 2, 0x99000000);
                for (int i = 0; i < lines.length; i++) {
                    context.drawTextWithShadow(client.textRenderer, Text.literal(lines[i]), x, y + i * 11,
                            i == 0 ? 0x55FFFF : 0xFFFFFF);
                }
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean settingsDown = GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_O) == GLFW.GLFW_PRESS;
            if (settingsDown && !settingsKeyWasDown && client.currentScreen == null) {
                client.setScreen(new FpsBoostConfigScreen());
            }
            settingsKeyWasDown = settingsDown;

            boolean coachDown = GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_P) == GLFW.GLFW_PRESS;
            if (coachDown && !coachKeyWasDown && client.currentScreen == null) {
                client.setScreen(new PvPCoachScreen());
            }
            coachKeyWasDown = coachDown;

            if (client.player == null || client.currentScreen != null) return;

            if (client.crosshairTarget instanceof EntityHitResult hit
                    && hit.getEntity() instanceof LivingEntity target
                    && client.player.distanceTo(target) <= 5.0f) {
                int targetId = target.getId();
                if (trackedTargetId != targetId) {
                    trackedTargetId = targetId;
                    trackingTicks = 0;
                    lastTargetHealth = target.getHealth();
                } else {
                    trackingTicks++;
                    float health = target.getHealth();
                    if (lastTargetHealth >= 0 && health < lastTargetHealth) {
                        confirmedHits++;
                        coachMessage = "Lovitura observata! Continua sa controlezi distanta.";
                    }
                    lastTargetHealth = health;
                }
            } else {
                trackedTargetId = -1;
                trackingTicks = 0;
                lastTargetHealth = -1.0f;
            }

            boolean attackDown = client.options.attackKey.isPressed();
            if (attackDown && !attackWasDown) {
                attempts++;
                if (trackedTargetId != -1) {
                    targetAcquired++;
                    coachMessage = "Bine! Ai avut tinta pe adversar la atac.";
                } else {
                    coachMessage = maceMode
                            ? "Nu ai tinta. Urmareste adversarul inainte de smash."
                            : "Ai ratat tinta. Corecteaza aim-ul si distanta.";
                }
            }
            attackWasDown = attackDown;

            if (client.player.isSprinting() && client.player.isOnGround() && !maceMode) {
                coachMessage = "Sprint activ: exerseaza W-Tap sau S-Tap dupa atac.";
            } else if (maceMode && !client.player.isOnGround()) {
                coachMessage = "Esti in aer: urmareste tinta si pregateste caderea.";
            }
        });
    }

    public static String currentDrill() {
        String[] drills = maceMode ? MACE_DRILLS : SWORD_DRILLS;
        return drills[Math.floorMod(drillIndex, drills.length)];
    }

    public static int accuracyPercent() {
        return attempts == 0 ? 0 : targetAcquired * 100 / attempts;
    }

    public static String currentDrillTip() {
        String drill = currentDrill();
        return switch (drill) {
            case "Aim Training" -> "Tine tinta pe adversar inainte sa ataci.";
            case "Strafing" -> "Mergi A-D alternativ ca sa eviti loviturile.";
            case "W-Tap" -> "Dupa lovitura, elibereaza W scurt, apoi apasa W.";
            case "S-Tap" -> "Dupa lovitura, apasa S scurt, apoi revino cu W.";
            case "Sprint Reset" -> "Reseteaza sprintul intre lovituri pentru combo.";
            case "Critical Hits" -> "Loveste in timp ce cobori din saritura.";
            case "Jump Reset" -> "Sari dupa ce esti lovit pentru a-ti schimba miscarea.";
            case "Hit Select" -> "Asteapta momentul potrivit, apoi loveste primul.";
            case "Spacing" -> "Pastreaza distanta la care sabia poate lovi.";
            case "Attack Timing" -> "Nu tine click apasat; sincronizeaza loviturile.";
            case "Tracking" -> "Urmareste adversarul cu tinta, nu cu miscari bruste.";
            case "Combo Control" -> "Combina tinta, strafing si resetarea sprintului.";
            case "Rod Practice" -> "Foloseste undita pentru a intrerupe apropierea.";
            case "Block-Hit Practice" -> "Alterneaza apararea si atacul cand este sigur.";
            case "Mace Aim" -> "Tine tinta pe adversar in timp ce esti in aer.";
            case "Wind Charge Jump" -> "Foloseste wind charge pentru a castiga inaltime.";
            case "Mace Smash" -> "Ataca de sus si loveste inainte sa atingi solul.";
            case "Fall Timing" -> "Apropie-te de tinta in timpul coborarii.";
            case "Air Tracking" -> "Corecteaza tinta in aer urmarind miscarea.";
            case "Dodge" -> "Schimba directia in aer ca sa eviti atacul.";
            case "Landing Control" -> "Planifica locul unde aterizezi dupa lovitura.";
            case "Wind Burst Combo" -> "Leaga saltul de urmatoarea apropiere asupra tintei.";
            case "Density" -> "Incantația Density creste daunele smash-ului.";
            case "Breach" -> "Breach ajuta impotriva armurii; alege tinta potrivita.";
            case "Target Prediction" -> "Tinteste locul unde va ajunge adversarul.";
            case "Safe Fall" -> "Pastreaza o cale de aterizare sigura dupa atac.";
            default -> "Exerseaza miscarea, tinta si momentul atacului.";
        };
    }

    public static String currentDrillControls() {
        if (maceMode) return "Butoane: SPACE=sari | W/A/S/D=directie | Click stanga=atac";
        return "Butoane: W=inaintare | A/D=stanga-dreapta | Click stanga=atac";
    }

    public static void nextDrill() {
        drillIndex++;
        saveConfig();
    }

    public static void switchWeapon() {
        maceMode = !maceMode;
        drillIndex = 0;
        coachMessage = maceMode ? "Mod Buzdugan: exerseaza caderea si tinta." : "Mod Sabie: exerseaza aim si sprint reset.";
        saveConfig();
    }

    public static void resetStats() {
        attempts = 0;
        targetAcquired = 0;
        confirmedHits = 0;
        trackingTicks = 0;
        coachMessage = "Statistici resetate. Incepe antrenamentul!";
    }

    public static void saveConfig() {
        Properties p = new Properties();
        p.setProperty("enabled", Boolean.toString(enabled));
        p.setProperty("textColor", Integer.toHexString(textColor));
        p.setProperty("backgroundAlpha", Integer.toString(backgroundAlpha));
        p.setProperty("coachEnabled", Boolean.toString(coachEnabled));
        p.setProperty("maceMode", Boolean.toString(maceMode));
        p.setProperty("drillIndex", Integer.toString(drillIndex));
        try {
            Files.createDirectories(CONFIG.getParent());
            try (OutputStream out = Files.newOutputStream(CONFIG)) {
                p.store(out, "VOT 2LICEU FPS BOOST + PVP COACH");
            }
        } catch (Exception e) {
            System.err.println("[VOT 2LICEU] Nu s-au putut salva setarile: " + e.getMessage());
        }
    }

    private static void loadConfig() {
        if (!Files.exists(CONFIG)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(CONFIG)) {
            p.load(in);
            enabled = Boolean.parseBoolean(p.getProperty("enabled", "true"));
            textColor = (int) Long.parseLong(p.getProperty("textColor", "55ff55"), 16);
            backgroundAlpha = Integer.parseInt(p.getProperty("backgroundAlpha", "144"));
            coachEnabled = Boolean.parseBoolean(p.getProperty("coachEnabled", "true"));
            maceMode = Boolean.parseBoolean(p.getProperty("maceMode", "false"));
            drillIndex = Integer.parseInt(p.getProperty("drillIndex", "0"));
        } catch (Exception e) {
            System.err.println("[VOT 2LICEU] Setarile nu au putut fi citite: " + e.getMessage());
        }
    }
}
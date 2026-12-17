package ro.vot2liceu.fpsboost;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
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
    private static boolean settingsKeyWasDown = false;
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir()
            .resolve("vot2liceu-fps-boost.properties");

    @Override
    public void onInitializeClient() {
        loadConfig();

        HudRenderCallback.EVENT.register((DrawContext context, net.minecraft.client.render.RenderTickCounter tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (!enabled || client.options.hudHidden) return;
            String value = "FPS: " + client.getCurrentFps();
            int x = 6;
            int y = 6;
            context.fill(x - 3, y - 2, x + client.textRenderer.getWidth(value) + 4, y + 12,
                    (backgroundAlpha << 24));
            context.drawTextWithShadow(client.textRenderer, Text.literal(value), x, y, textColor);
        });

        // Apasă O în joc pentru a deschide meniul de setări.
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            boolean down = GLFW.glfwGetKey(client.getWindow().getHandle(), GLFW.GLFW_KEY_O) == GLFW.GLFW_PRESS;
            if (down && !settingsKeyWasDown && client.currentScreen == null) {
                client.setScreen(new FpsBoostConfigScreen());
            }
            settingsKeyWasDown = down;
        });
    }

    public static void saveConfig() {
        Properties p = new Properties();
        p.setProperty("enabled", Boolean.toString(enabled));
        p.setProperty("textColor", Integer.toHexString(textColor));
        p.setProperty("backgroundAlpha", Integer.toString(backgroundAlpha));
        try {
            Files.createDirectories(CONFIG.getParent());
            try (OutputStream out = Files.newOutputStream(CONFIG)) {
                p.store(out, "VOT 2LICEU FPS BOOST");
            }
        } catch (Exception e) {
            System.err.println("[VOT 2LICEU FPS BOOST] Nu s-au putut salva setarile: " + e.getMessage());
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
        } catch (Exception e) {
            System.err.println("[VOT 2LICEU FPS BOOST] Setarile nu au putut fi citite: " + e.getMessage());
        }
    }
}
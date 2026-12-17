package ro.vot2liceu.fpsboost;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public final class FpsBoostClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register((DrawContext context, net.minecraft.client.render.RenderTickCounter tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (client.options.hudHidden) return;
            String value = "FPS: " + client.getCurrentFps();
            int x = 6;
            int y = 6;
            context.fill(x - 3, y - 2, x + client.textRenderer.getWidth(value) + 4, y + 12, 0x90000000);
            context.drawTextWithShadow(client.textRenderer, Text.literal(value), x, y, 0x55FF55);
        });
    }
}

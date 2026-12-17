package ro.vot2liceu.fpsboost;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

public final class FpsBoostConfigScreen extends Screen {
    private static final int[] COLORS = {0x55FF55, 0x55FFFF, 0xFF5555, 0xFFFF55, 0xFFFFFF, 0xFF55FF, 0x5599FF};
    private static final String[] COLOR_NAMES = {"Verde", "Cyan", "Roșu", "Galben", "Alb", "Mov", "Albastru"};

    public FpsBoostConfigScreen() {
        super(Text.literal("☰ VOT 2LICEU FPS BOOST"));
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int y = this.height / 4;

        addDrawableChild(ButtonWidget.builder(toggleText(), button -> {
            FpsBoostClient.enabled = !FpsBoostClient.enabled;
            FpsBoostClient.saveConfig();
            button.setMessage(toggleText());
        }).dimensions(center - 100, y, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(colorText(), button -> {
            int current = 0;
            for (int i = 0; i < COLORS.length; i++) {
                if (COLORS[i] == FpsBoostClient.textColor) { current = i; break; }
            }
            FpsBoostClient.textColor = COLORS[(current + 1) % COLORS.length];
            FpsBoostClient.saveConfig();
            button.setMessage(colorText());
        }).dimensions(center - 100, y + 28, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(alphaText(), button -> {
            FpsBoostClient.backgroundAlpha = FpsBoostClient.backgroundAlpha >= 200
                    ? 40 : FpsBoostClient.backgroundAlpha + 40;
            FpsBoostClient.saveConfig();
            button.setMessage(alphaText());
        }).dimensions(center - 100, y + 56, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Susține proiectul - PayPal"), button ->
                Util.getOperatingSystem().open("https://www.paypal.me/vampirea457")
        ).dimensions(center - 100, y + 84, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Gata"), button ->
                MinecraftClient.getInstance().setScreen(null)
        ).dimensions(center - 100, y + 116, 200, 20).build());
    }

    private Text toggleText() {
        return Text.literal("Afișaj FPS: " + (FpsBoostClient.enabled ? "ACTIVAT" : "DEZACTIVAT"));
    }

    private Text colorText() {
        int index = 0;
        for (int i = 0; i < COLORS.length; i++) {
            if (COLORS[i] == FpsBoostClient.textColor) { index = i; break; }
        }
        return Text.literal("Culoare text: " + COLOR_NAMES[index]);
    }

    private Text alphaText() {
        return Text.literal("Transparență fundal: " + FpsBoostClient.backgroundAlpha + "/255");
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, this.height / 4 - 24, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Apasă O în joc pentru a deschide din nou setările."),
                this.width / 2, this.height / 4 + 148, 0xAAAAAA);
        super.render(context, mouseX, mouseY, delta);
    }
}
package ro.vot2liceu.fpsboost;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class PvPCoachScreen extends Screen {
    public PvPCoachScreen() {
        super(Text.literal("VOT 2LICEU - ANTRENAMENT PvP"));
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int y = Math.max(28, this.height / 2 - 91);

        addDrawableChild(ButtonWidget.builder(weaponText(), button -> {
            FpsBoostClient.switchWeapon();
            button.setMessage(weaponText());
        }).dimensions(center - 112, y, 224, 20).build());

        addDrawableChild(ButtonWidget.builder(drillText(), button -> {
            FpsBoostClient.nextDrill();
            button.setMessage(drillText());
        }).dimensions(center - 112, y + 25, 224, 20).build());

        addDrawableChild(ButtonWidget.builder(coachText(), button -> {
            FpsBoostClient.coachEnabled = !FpsBoostClient.coachEnabled;
            FpsBoostClient.saveConfig();
            button.setMessage(coachText());
        }).dimensions(center - 112, y + 50, 224, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Reseteaza statisticile"), button ->
                FpsBoostClient.resetStats()
        ).dimensions(center - 112, y + 75, 224, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Inchide"), button ->
                MinecraftClient.getInstance().setScreen(null)
        ).dimensions(center - 112, y + 100, 224, 20).build());
    }

    private Text weaponText() {
        return Text.literal("Arma: " + (FpsBoostClient.maceMode ? "BUZDUGAN" : "SABIE") + " (schimba)");
    }

    private Text drillText() {
        return Text.literal("Urmatorul exercitiu: " + FpsBoostClient.currentDrill());
    }

    private Text coachText() {
        return Text.literal("HUD antrenor: " + (FpsBoostClient.coachEnabled ? "PORNIT" : "OPRIT"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 12, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal(FpsBoostClient.currentDrillControls()),
                this.width / 2, 31, 0xDDDDDD);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Lectie: " + FpsBoostClient.currentDrillTip()),
                this.width / 2, 45, 0x55FFAA);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Citeste explicatia, apoi repeta exercitiul in joc."),
                this.width / 2, 59, 0xAAAAAA);
        int accuracy = FpsBoostClient.accuracyPercent();
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Atacuri: " + FpsBoostClient.attempts
                        + " | Aim corect: " + accuracy + "%"
                        + " | Lovituri observate: " + FpsBoostClient.confirmedHits),
                this.width / 2, this.height - 42, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Alege sabie sau buzdugan. Apasa P pentru acest meniu."),
                this.width / 2, this.height - 27, 0xAAAAAA);
        super.render(context, mouseX, mouseY, delta);
    }
}
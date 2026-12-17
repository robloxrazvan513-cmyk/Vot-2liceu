package ro.vot2liceu.fpsboost;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

public final class PvPCoachScreen extends Screen {
    public PvPCoachScreen() {
        super(Text.literal("VOT 2LICEU - AI PvP COACH"));
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int y = Math.max(34, this.height / 2 - 82);

        addDrawableChild(ButtonWidget.builder(weaponText(), button -> {
            FpsBoostClient.switchWeapon();
            button.setMessage(weaponText());
        }).dimensions(center - 105, y, 210, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Urmatoarea schema: " + FpsBoostClient.currentDrill()), button -> {
            FpsBoostClient.nextDrill();
            button.setMessage(Text.literal("Urmatoarea schema: " + FpsBoostClient.currentDrill()));
        }).dimensions(center - 105, y + 27, 210, 20).build());

        addDrawableChild(ButtonWidget.builder(coachText(), button -> {
            FpsBoostClient.coachEnabled = !FpsBoostClient.coachEnabled;
            FpsBoostClient.saveConfig();
            button.setMessage(coachText());
        }).dimensions(center - 105, y + 54, 210, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Reseteaza statisticile"), button -> {
            FpsBoostClient.resetStats();
        }).dimensions(center - 105, y + 81, 210, 20).build());

        addDrawableChild(ButtonWidget.builder(Text.literal("Inchide"), button ->
                MinecraftClient.getInstance().setScreen(null)
        ).dimensions(center - 105, y + 108, 210, 20).build());
    }

    private Text weaponText() {
        return Text.literal("Arma: " + (FpsBoostClient.maceMode ? "MACE" : "SWORD") + " (schimba)");
    }

    private Text coachText() {
        return Text.literal("Antrenor pe ecran: " + (FpsBoostClient.coachEnabled ? "PORNIT" : "OPRIT"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 18, 0xFFFFFF);
        context.drawCenteredTextWithShadow(this.textRenderer,
                Text.literal("Alege arma si parcurge schemele una cate una."),
                this.width / 2, this.height - 28, 0xAAAAAA);
        super.render(context, mouseX, mouseY, delta);
    }
}
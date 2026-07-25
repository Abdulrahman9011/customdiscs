package net.customdiscs;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.text.Text;

public class AutoJukeboxScreen extends HandledScreen<AutoJukeboxScreenHandler> {

    public AutoJukeboxScreen(AutoJukeboxScreenHandler handler, PlayerInventory inventory, Text title) {
        super(handler, inventory, title);
        this.backgroundWidth = 186;
        this.backgroundHeight = 186;
        this.playerInventoryTitleY = 88;
    }

    @Override
    protected void init() {
        super.init();
        int left = (width - backgroundWidth) / 2;
        int top = (height - backgroundHeight) / 2;

        this.addDrawableChild(ButtonWidget.builder(Text.of("Play"), b -> click(0))
                .dimensions(left + 8, top + 60, 42, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.of("Pause"), b -> click(1))
                .dimensions(left + 54, top + 60, 42, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.of("Stop"), b -> click(2))
                .dimensions(left + 100, top + 60, 42, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.of("+"), b -> click(3))
                .dimensions(left + 146, top + 60, 16, 20).build());
        this.addDrawableChild(ButtonWidget.builder(Text.of("-"), b -> click(4))
                .dimensions(left + 164, top + 60, 16, 20).build());
    }

    private void click(int buttonId) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.interactionManager != null) {
            client.interactionManager.clickButton(this.handler.syncId, buttonId);
        }
    }

    @Override
    protected void drawBackground(DrawContext context, float delta, int mouseX, int mouseY) {
        int left = (width - backgroundWidth) / 2;
        int top = (height - backgroundHeight) / 2;

        context.fill(left, top, left + backgroundWidth, top + backgroundHeight, 0xFF8B8B8B);
        context.drawBorder(left, top, backgroundWidth, backgroundHeight, 0xFF000000);

        for (int i = 0; i < AutoJukeboxScreenHandler.DISC_SLOTS; i++) {
            int row = i / AutoJukeboxScreenHandler.DISC_COLS;
            int col = i % AutoJukeboxScreenHandler.DISC_COLS;
            int x = left + 12 + col * 18;
            int y = top + 18 + row * 18;
            context.fill(x - 1, y - 1, x + 17, y + 17, 0xFF373737);
        }

        // player inventory slot backgrounds so they don't look "floating"
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 9; j++) {
                int x = left + 8 + j * 18;
                int y = top + 98 + i * 18;
                context.fill(x - 1, y - 1, x + 17, y + 17, 0xFF373737);
            }
        }
        for (int j = 0; j < 9; j++) {
            int x = left + 8 + j * 18;
            int y = top + 160;
            context.fill(x - 1, y - 1, x + 17, y + 17, 0xFF373737);
        }
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        this.drawMouseoverTooltip(context, mouseX, mouseY);
    }
}

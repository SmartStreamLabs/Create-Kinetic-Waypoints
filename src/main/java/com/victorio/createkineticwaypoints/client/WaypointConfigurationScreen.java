package com.victorio.createkineticwaypoints.client;

import com.victorio.createkineticwaypoints.content.menu.WaypointConfigurationMenu;
import com.victorio.createkineticwaypoints.content.network.WaypointVisibility;
import com.victorio.createkineticwaypoints.network.ChangeVisibilityPacket;
import com.victorio.createkineticwaypoints.network.RenameWaypointPacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;

public class WaypointConfigurationScreen extends AbstractContainerScreen<WaypointConfigurationMenu> {
    private EditBox name;
    private WaypointVisibility visibility;

    public WaypointConfigurationScreen(WaypointConfigurationMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageWidth = 260;
        imageHeight = 142;
        visibility = menu.getVisibility();
    }

    @Override
    protected void init() {
        super.init();
        name = new EditBox(font, leftPos + 20, topPos + 42, 220, 18, Component.translatable("screen.create_kinetic_waypoints.name"));
        name.setMaxLength(80);
        name.setValue(menu.getCurrentName());
        addRenderableWidget(name);
        addRenderableWidget(Button.builder(Component.translatable("visibility.create_kinetic_waypoints." + visibility.getSerializedName()),
                        button -> cycleVisibility(button))
                .bounds(leftPos + 20, topPos + 76, 110, 20)
                .build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> confirm())
                .bounds(leftPos + 138, topPos + 104, 50, 20)
                .build());
        addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), button -> onClose())
                .bounds(leftPos + 190, topPos + 104, 50, 20)
                .build());
    }

    private void cycleVisibility(Button button) {
        visibility = switch (visibility) {
            case PERSONAL -> WaypointVisibility.SHARED;
            case SHARED -> WaypointVisibility.GLOBAL;
            case GLOBAL -> WaypointVisibility.PERSONAL;
        };
        button.setMessage(Component.translatable("visibility.create_kinetic_waypoints." + visibility.getSerializedName()));
    }

    private void confirm() {
        PacketDistributor.sendToServer(new RenameWaypointPacket(name.getValue()));
        PacketDistributor.sendToServer(new ChangeVisibilityPacket(visibility));
        onClose();
    }

    @Override
    public void containerTick() {
        super.containerTick();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        graphics.fill(leftPos, topPos, leftPos + imageWidth, topPos + imageHeight, 0xffc89a32);
        graphics.fill(leftPos + 4, topPos + 4, leftPos + imageWidth - 4, topPos + imageHeight - 4, 0xff24231f);
        graphics.drawString(font, Component.translatable("screen.create_kinetic_waypoints.configure"),
                leftPos + 18, topPos + 16, 0xffefe6cf, false);
        graphics.drawString(font, Component.translatable("screen.create_kinetic_waypoints.name"),
                leftPos + 20, topPos + 32, 0xff9a9384, false);
        graphics.drawString(font, Component.translatable("screen.create_kinetic_waypoints.visibility"),
                leftPos + 20, topPos + 65, 0xff9a9384, false);
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (name.keyPressed(keyCode, scanCode, modifiers)) {
            return true;
        }
        if (minecraft != null && minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        return name.charTyped(codePoint, modifiers) || super.charTyped(codePoint, modifiers);
    }
}

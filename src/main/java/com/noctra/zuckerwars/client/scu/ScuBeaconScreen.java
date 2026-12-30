package com.noctra.zuckerwars.client.scu;

import java.util.ArrayList;
import java.util.List;

import com.noctra.zuckerwars.block.scu.ScuBeaconMenu;
import com.noctra.zuckerwars.block.scu.ScuEffects;
import com.noctra.zuckerwars.block.scu.ScuPyramid;
import com.noctra.zuckerwars.network.ScuBeaconPayloads;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * SCU Beacon screen: status (layers, tier, radius, beam), mode toggle (1 Netherite Ingot, clears the effects), tier-locked effect
 * buttons for the current mode (Sanctuary or Suppression; up to 1/2/3 at once by tier), Confirm (1 Netherite Ingot). Drawn with
 * plain fills and vanilla beacon button sprites (white / black Zuckerborg palette).
 */
public class ScuBeaconScreen extends AbstractContainerScreen<ScuBeaconMenu> {
    private static final ResourceLocation BUTTON = ResourceLocation.withDefaultNamespace("container/beacon/button");
    private static final ResourceLocation BUTTON_SELECTED = ResourceLocation.withDefaultNamespace("container/beacon/button_selected");
    private static final ResourceLocation BUTTON_HIGHLIGHTED = ResourceLocation.withDefaultNamespace("container/beacon/button_highlighted");
    private static final ResourceLocation BUTTON_DISABLED = ResourceLocation.withDefaultNamespace("container/beacon/button_disabled");
    private static final ResourceLocation CONFIRM = ResourceLocation.withDefaultNamespace("container/beacon/confirm");

    private final List<EffectButton> effectButtons = new ArrayList<>();
    private Button modeButton;
    private ConfirmButton confirm;
    private int selection = -1;
    private boolean lastMode, lastZcu;

    public ScuBeaconScreen(ScuBeaconMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 230;
        this.imageHeight = 219;
    }

    @Override
    protected void init() {
        super.init();
        effectButtons.clear();
        lastMode = menu.suppression();
        lastZcu = menu.isZcu();
        selection = -1;
        modeButton = null;
        confirm = null;
        // update8: ZCU Beacon exposes ONLY the Logical AI Core slot (no mode/effect/confirm controls)
        if (!lastZcu) {
            modeButton = addRenderableWidget(Button.builder(modeLabel(), b -> PacketDistributor.sendToServer(new ScuBeaconPayloads.SwitchMode(menu.containerId)))
                .bounds(leftPos + 8, topPos + 44, 214, 20).build());
            List<ScuEffects.Entry> list = ScuEffects.list(lastMode);
            int total = list.size() * 24 - 2;
            for (int i = 0; i < list.size(); i++) {
                EffectButton eb = new EffectButton(leftPos + 115 - total / 2 + i * 24, topPos + 72, i, list.get(i));
                effectButtons.add(eb);
                addRenderableWidget(eb);
            }
            confirm = addRenderableWidget(new ConfirmButton(leftPos + 164, topPos + 107));
        }
    }

    Component modeLabel() {
        return Component.translatable(menu.suppression() ? "gui.zuckerwars.scu.switch_to_sanctuary" : "gui.zuckerwars.scu.switch_to_suppression");
    }

    int currentSelection() { return selection < 0 ? menu.mask() : selection; }

    @Override
    public void containerTick() {
        super.containerTick();
        if (menu.isZcu() != lastZcu || (!menu.isZcu() && menu.suppression() != lastMode)) { rebuildWidgets(); return; }
        if (menu.isZcu()) return;
        modeButton.setMessage(modeLabel());
        modeButton.active = menu.hasPayment();
        modeButton.setTooltip(Tooltip.create(Component.translatable("gui.zuckerwars.scu.mode_cost")));
        int tier = menu.tier();
        for (EffectButton b : effectButtons) {
            b.active = b.entry.minTier() <= tier;
            b.selected = (currentSelection() & (1 << b.index)) != 0;
        }
        confirm.active = menu.hasPayment() && currentSelection() != menu.mask() && ScuEffects.valid(menu.suppression(), currentSelection(), tier);
    }

    @Override
    protected void renderLabels(GuiGraphics g, int xm, int ym) {
        if (menu.isZcu()) {
            g.drawString(font, title, 8, 6, 0xFF7BE8FF, false);
            int layers = menu.layers();
            int radius = (int) Math.round(ScuPyramid.radius(Math.max(1, layers)));
            g.drawString(font, Component.translatable("gui.zuckerwars.zcu.auto_effects", radius), 8, 26, 0xFFB5F0FF, false);
            g.drawString(font, Component.translatable("gui.zuckerwars.zcu.effects_list"), 8, 42, 0xFF55C8FF, false);
            g.drawString(font, Component.translatable("gui.zuckerwars.zcu.core_only"), 8, 66, 0xFF9AC8E0, false);
            g.drawString(font, Component.translatable("gui.zuckerwars.zcu.core_slot"), 8, 114, 0xFF7BE8FF, false);
            return;
        }
        g.drawString(font, title, 8, 6, 0xFF101014, false);
        int layers = menu.layers(), tier = menu.tier();
        Component status = layers == 0
            ? Component.translatable("gui.zuckerwars.scu.no_pyramid")
            : Component.translatable("gui.zuckerwars.scu.status", layers, Component.translatable("gui.zuckerwars.scu.tier." + ScuPyramid.TIER_KEYS[Math.max(0, Math.min(6, tier))]), tier, (int) Math.round(ScuPyramid.radius(layers)));
        g.drawString(font, status, 8, 18, 0xFF2A2A33, false);
        Component mode = Component.translatable(menu.suppression() ? "gui.zuckerwars.scu.mode.suppression" : "gui.zuckerwars.scu.mode.sanctuary");
        g.drawString(font, Component.translatable("gui.zuckerwars.scu.mode", mode).append("  ").append(Component.translatable(menu.beam() ? "gui.zuckerwars.scu.beam_ok" : "gui.zuckerwars.scu.beam_blocked")), 8, 30, menu.suppression() ? 0xFF8A1030 : 0xFF0E5A8A, false);
        g.drawString(font, Component.translatable("gui.zuckerwars.scu.max_effects", ScuEffects.maxSelected(tier)), 8, 98, 0xFF2A2A33, false);
        g.drawString(font, Component.translatable("gui.zuckerwars.scu.payment"), 8, 114, 0xFF2A2A33, false);
    }

    @Override
    protected void renderBg(GuiGraphics g, float a, int mouseX, int mouseY) {
        
        int x = leftPos, y = topPos;
        if (menu.isZcu()) {
            g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF081424);
            g.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFF101C2E);
            g.fill(x + 2, y + 128, x + imageWidth - 2, y + 130, 0xFF28A8FF);
            slot(g, x + ScuBeaconMenu.PAY_X, y + ScuBeaconMenu.PAY_Y);
            for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) slot(g, x + ScuBeaconMenu.INV_X + c * 18, y + ScuBeaconMenu.INV_Y + r * 18);
            for (int c = 0; c < 9; c++) slot(g, x + ScuBeaconMenu.INV_X + c * 18, y + ScuBeaconMenu.INV_Y + 58);
            if (!menu.hasPayment()) g.renderItem(new ItemStack(com.noctra.zuckerwars.registry.ModItems.LOGICAL_AI_CORE.get()), x + ScuBeaconMenu.PAY_X - 22, y + ScuBeaconMenu.PAY_Y);
            return;
        }
        g.fill(x, y, x + imageWidth, y + imageHeight, 0xFF0B0B10);
        g.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFFE9EDF2);
        g.fill(x + 2, y + 128, x + imageWidth - 2, y + 130, 0xFF0B0B10);
        slot(g, x + ScuBeaconMenu.PAY_X, y + ScuBeaconMenu.PAY_Y);
        for (int r = 0; r < 3; r++) for (int c = 0; c < 9; c++) slot(g, x + ScuBeaconMenu.INV_X + c * 18, y + ScuBeaconMenu.INV_Y + r * 18);
        for (int c = 0; c < 9; c++) slot(g, x + ScuBeaconMenu.INV_X + c * 18, y + ScuBeaconMenu.INV_Y + 58);
        if (!menu.hasPayment()) g.renderItem(new ItemStack(Items.NETHERITE_INGOT), x + ScuBeaconMenu.PAY_X - 22, y + ScuBeaconMenu.PAY_Y);
    }

    static void slot(GuiGraphics g, int x, int y) {
        g.fill(x - 1, y - 1, x + 17, y + 17, 0xFF373740);
        g.fill(x, y, x + 16, y + 16, 0xFF8B8B95);
    }

    abstract static class SpriteButton extends AbstractButton {
        boolean selected;

        SpriteButton(int x, int y, Component msg) { super(x, y, 22, 22, msg); }

        @Override
        protected void renderWidget(GuiGraphics g, int mouseX, int mouseY, float a) {
            ResourceLocation s = !active ? BUTTON_DISABLED : selected ? BUTTON_SELECTED : isHoveredOrFocused() ? BUTTON_HIGHLIGHTED : BUTTON;
            g.blitSprite(s, getX(), getY(), width, height);
            icon(g);
        }

        abstract void icon(GuiGraphics g);

        @Override
        public void updateWidgetNarration(NarrationElementOutput out) { defaultButtonNarrationText(out); }
    }

    class EffectButton extends SpriteButton {
        final int index;
        final ScuEffects.Entry entry;

        EffectButton(int x, int y, int index, ScuEffects.Entry entry) {
            super(x, y, Component.translatable(entry.effect().value().getDescriptionId()));
            this.index = index;
            this.entry = entry;
            setTooltip(Tooltip.create(Component.translatable(entry.effect().value().getDescriptionId()).append("\n")
                .append(Component.translatable("gui.zuckerwars.scu.requires_tier", entry.minTier(), Component.translatable("gui.zuckerwars.scu.tier." + ScuPyramid.TIER_KEYS[entry.minTier()])))));
        }

        @Override
        void icon(GuiGraphics g) {
            g.blit(getX() + 2, getY() + 2, 0, 18, 18, net.minecraft.client.Minecraft.getInstance().getMobEffectTextures().get(entry.effect()));
        }

        @Override
        public void onPress() {
            int sel = currentSelection() ^ (1 << index);
            if (Integer.bitCount(sel) > ScuEffects.maxSelected(menu.tier())) sel = 1 << index; // over the limit: start a new selection
            selection = sel;
        }
    }

    class ConfirmButton extends SpriteButton {
        ConfirmButton(int x, int y) {
            super(x, y, CommonComponents.GUI_DONE);
            setTooltip(Tooltip.create(Component.translatable("gui.zuckerwars.scu.confirm_cost")));
        }

        @Override
        void icon(GuiGraphics g) { g.blitSprite(CONFIRM, getX() + 2, getY() + 2, 18, 18); }

        @Override
        public void onPress() {
            PacketDistributor.sendToServer(new ScuBeaconPayloads.SetEffects(menu.containerId, currentSelection()));
            selection = -1;
        }
    }
}

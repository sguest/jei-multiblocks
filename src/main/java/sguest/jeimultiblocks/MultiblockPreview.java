package sguest.jeimultiblocks;

import blusunrize.immersiveengineering.api.ManualHelper;
import blusunrize.immersiveengineering.api.multiblocks.MultiblockHandler.IMultiblock;
import blusunrize.lib.manual.SpecialManualElement;
import blusunrize.lib.manual.gui.GuiButtonManualNavigation;
import blusunrize.lib.manual.gui.ManualScreen;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** One IE manual element per displayed recipe, shared by the JEI and EMI adapters. */
public class MultiblockPreview {
    private static final int MODEL_LEFT = 20;
    private static final int LAYER_DOWN = 2, LAYER_UP = 3, PAUSE = 4;
    private final ManualScreen screen = ManualHelper.getManual().getGui(false);
    private final SpecialManualElement element;
    private final List<Button> buttons = new ArrayList<>();
    private final ScreenRectangle area;
    private final float scale, offsetX, offsetY;
    private boolean dragging;
    private int lastX, lastY;

    public MultiblockPreview(IMultiblock multiblock, int materials) {
        element = ManualHelper.MAKE_MULTIBLOCK_ELEMENT.get().create(multiblock);
        // A failed manual reload leaves no screen for the navigation buttons.
        if (screen != null) {
            element.onOpened(screen, 0, 16, buttons);
            press(PAUSE); // Start with the entire structure visible.
        }

        // Fit the manual page between the controls and the five-item material columns.
        int width = Mth.clamp(172 - 20 * ((materials + 4) / 5), 32, 132);
        area = new ScreenRectangle(0, 0, width, 108);
        float diagonal = (float) Math.sqrt(multiblock.getSize(Minecraft.getInstance().level).distSqr(Vec3i.ZERO));
        float diameter = diagonal * multiblock.getManualScale();
        scale = Math.min((width - 8) / 124f, Math.min(100, width - MODEL_LEFT - 8) / diameter);
        offsetX = (width + 8) / 2f - 60 * scale;
        offsetY = area.height() / 2f - (35 + diagonal / 2) * scale;
    }

    public ScreenRectangle getArea() {
        return area;
    }

    private boolean contains(double x, double y) {
        return x >= 0 && x < area.width() && y >= 0 && y < area.height();
    }

    private boolean press(int type) {
        for (Button button : buttons) {
            if (button instanceof GuiButtonManualNavigation nav && nav.type == type) {
                nav.onPress();
                return true;
            }
        }
        return false;
    }

    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        return x >= MODEL_LEFT && contains(x, y) && scrollY != 0 && press(scrollY > 0 ? LAYER_UP : LAYER_DOWN);
    }

    public boolean mouseClicked(double x, double y, int button) {
        if (button != 0 || !contains(x, y)) return false;
        dragging = x >= MODEL_LEFT;
        if (!dragging) return buttons.stream().anyMatch(control -> control.mouseClicked(x, y, button));
        lastX = (int) x;
        lastY = (int) y;
        return true;
    }

    public void drawWidget(GuiGraphics graphics, double mouseX, double mouseY) {
        int x = (int) mouseX, y = (int) mouseY;
        // Track drags here for both viewers since EMI widgets only receive clicks.
        if (dragging) {
            long window = Minecraft.getInstance().getWindow().getWindow();
            dragging = contains(mouseX, mouseY)
                    && GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
            if (dragging && (x != lastX || y != lastY)) {
                // IE bounds-checks book coordinates before applying the drag delta.
                element.mouseDragged(0, 0, 92, 80, 92, 80, 92 - (x - lastX), 80 - (y - lastY), 0);
                lastX = x;
                lastY = y;
            }
        }
        graphics.pose().pushPose();
        graphics.pose().translate(offsetX, offsetY, 0);
        graphics.pose().scale(scale, scale, 1);
        // JEI and EMI already list the materials. Hide IE's "?" and keep its tooltip closed.
        element.render(withoutMaterialHint(graphics), screen, 0, 0, 0, 0);
        graphics.pose().popPose();
        for (Button button : buttons) button.render(graphics, x, y, 0);
    }

    private static GuiGraphics withoutMaterialHint(GuiGraphics graphics) {
        return new GuiGraphics(Minecraft.getInstance(), graphics.bufferSource()) {
            @Override
            public PoseStack pose() {
                return graphics.pose();
            }

            @Override
            public int drawString(Font font, String text, int x, int y, int color) {
                return 0;
            }
        };
    }
}

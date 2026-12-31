package golfinho;

import java.util.ArrayDeque;
import java.util.Deque;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.BlockPos;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

@Mod(modid = "golfinho", name = "Golfinho Client", version = "1.0", clientSideOnly = true)
public class GolfinhoClient {
    private final Minecraft mc = Minecraft.getMinecraft();
    private final KeyBinding zoom = new KeyBinding("Zoom", Keyboard.KEY_C, "Golfinho");
    private final KeyBinding sprint = new KeyBinding("Toggle Sprint", Keyboard.KEY_V, "Golfinho");
    private final Deque<Long> left = new ArrayDeque<Long>();
    private final Deque<Long> right = new ArrayDeque<Long>();
    private boolean sprinting;
    private boolean zooming;
    private float oldFov;

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        ClientRegistry.registerKeyBinding(zoom);
        ClientRegistry.registerKeyBinding(sprint);
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onMouse(InputEvent.MouseInputEvent e) {
        if (!Mouse.getEventButtonState()) return;
        if (Mouse.getEventButton() == 0) left.add(System.currentTimeMillis());
        if (Mouse.getEventButton() == 1) right.add(System.currentTimeMillis());
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.START || mc.thePlayer == null) return;

        int key = mc.gameSettings.keyBindSprint.getKeyCode();
        while (sprint.isPressed()) {
            sprinting = !sprinting;
            if (!sprinting) KeyBinding.setKeyBindState(key, false);
        }
        if (sprinting && mc.currentScreen == null) KeyBinding.setKeyBindState(key, true);
    }

    @SubscribeEvent
    public void onRender(TickEvent.RenderTickEvent e) {
        if (e.phase == TickEvent.Phase.START) {
            boolean want = zoom.isKeyDown() && mc.currentScreen == null;
            if (want && !zooming) {
                oldFov = mc.gameSettings.fovSetting;
                mc.gameSettings.fovSetting = 30F;
                zooming = true;
            } else if (!want && zooming) {
                mc.gameSettings.fovSetting = oldFov;
                zooming = false;
            }
            return;
        }
        if (mc.thePlayer == null || mc.currentScreen != null
                || mc.gameSettings.hideGUI || mc.gameSettings.showDebugInfo) return;

        NetworkPlayerInfo info = mc.getNetHandler().getPlayerInfo(mc.thePlayer.getUniqueID());
        BlockPos p = new BlockPos(mc.thePlayer);
        text("FPS: " + Minecraft.getDebugFPS(), 4);
        text("XYZ: " + p.getX() + " " + p.getY() + " " + p.getZ(), 14);
        text("Ping: " + (info == null ? 0 : info.getResponseTime()) + " ms", 24);
        text("CPS: " + cps(left) + " | " + cps(right), 34);
        if (sprinting) text("Sprint: ON", 44);

        key("W", 26, 58, 20, mc.gameSettings.keyBindForward);
        key("A", 4, 80, 20, mc.gameSettings.keyBindLeft);
        key("S", 26, 80, 20, mc.gameSettings.keyBindBack);
        key("D", 48, 80, 20, mc.gameSettings.keyBindRight);
        key("LMB", 4, 102, 31, mc.gameSettings.keyBindAttack);
        key("RMB", 37, 102, 31, mc.gameSettings.keyBindUseItem);
        key("ESPACO", 4, 124, 64, mc.gameSettings.keyBindJump);
    }

    private int cps(Deque<Long> clicks) {
        long limit = System.currentTimeMillis() - 1000;
        while (!clicks.isEmpty() && clicks.peek() < limit) clicks.poll();
        return clicks.size();
    }

    private void text(String s, int y) {
        mc.fontRendererObj.drawStringWithShadow(s, 4, y, 0x55FFFF);
    }

    private void key(String name, int x, int y, int w, KeyBinding k) {
        boolean down = k.isKeyDown();
        Gui.drawRect(x, y, x + w, y + 20, down ? 0xAAFFFFFF : 0x66000000);
        mc.fontRendererObj.drawString(name, x + (w - mc.fontRendererObj.getStringWidth(name)) / 2,
                y + 6, down ? 0x000000 : 0xFFFFFF);
    }
}

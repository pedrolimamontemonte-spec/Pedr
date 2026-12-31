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
        if

package com.example.autofish;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.projectile.EntityFishHook;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = "autofish", name = "AutoFish", version = "1.0", clientSideOnly = true)
public class AutoFish {
    private final Minecraft mc = Minecraft.getMinecraft();

    private boolean enabled = false;
    private int reelTimer = -1;   // ticks tak rod kheenchna (20 ticks = 1 sec)
    private int castTimer = -1;   // ticks tak dobara phenkna

    @Mod.EventHandler
    public void init(FMLInitializationEvent e) {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent e) {
        if (!Keyboard.getEventKeyState() || Keyboard.isRepeatEvent()
                || Keyboard.getEventKey() != Keyboard.KEY_F10 || mc.thePlayer == null) return;
        enabled = !enabled;
        reelTimer = -1;
        castTimer = -1;
    }

    // Sirf apne bobber ke paas "!!!" dikhe = bite
    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !enabled || mc.thePlayer == null) return;

        EntityFishHook hook = mc.thePlayer.fishEntity;
        if (hook != null && reelTimer < 0 && castTimer < 0
                && hook.ticksExisted > 20 && hasBiteMark(hook)) {
            reelTimer = 5;
        }

        // 25 sec (500 ticks) tak kuch na mile to rod kheench ke dobara phenko
        if (hook != null && reelTimer < 0 && castTimer < 0 && hook.ticksExisted > 500) {
            reelTimer = 0;
        }

        if (reelTimer >= 0 && reelTimer-- == 0) {
            useRod();
            castTimer = 2;
        }
        if (castTimer >= 0 && castTimer-- == 0) {
            useRod();
        }
    }

    // "!!!" ek armor stand ka naam hota hai; apne bobber ke paas wala hi gino
    private boolean hasBiteMark(EntityFishHook hook) {
        for (Object o : mc.theWorld.loadedEntityList) {
            if (!(o instanceof EntityArmorStand)) continue;
            EntityArmorStand stand = (EntityArmorStand) o;
            if (!stand.hasCustomName()) continue;
            String name = EnumChatFormatting.getTextWithoutFormattingCodes(stand.getCustomNameTag());
            double dx = stand.posX - hook.posX, dz = stand.posZ - hook.posZ;
            if ("!!!".equals(name.trim()) && dx * dx + dz * dz < 1.0) return true;
        }
        return false;
    }

    private void useRod() {
        ItemStack held = mc.thePlayer.getHeldItem();
        if (held == null || held.getItem() != Items.fishing_rod) {
            enabled = false;
            return;
        }
        mc.playerController.sendUseItem(mc.thePlayer, mc.theWorld, held);
    }
}

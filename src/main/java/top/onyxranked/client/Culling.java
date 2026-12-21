package top.onyxranked.client;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class Culling {
    private final Map<Entity, int[]> cache = new WeakHashMap<Entity, int[]>();

    @SubscribeEvent
    public void onRender(RenderLivingEvent.Pre event) {
        Minecraft mc = Minecraft.func_71410_x();
        Entity entity = event.entity;
        if (!Settings.culling || entity instanceof EntityPlayer || mc.field_71439_g == null || mc.field_71474_y.field_74320_O != 0) {
            return;
        }
        int tick = mc.field_71439_g.field_70173_aa;
        int[] state = cache.get(entity);
        if (state == null || tick - state[0] >= 2 || tick < state[0]) {
            state = new int[]{tick, visible(mc, entity) ? 1 : 0};
            cache.put(entity, state);
        }
        if (state[1] == 0) {
            event.setCanceled(true);
        }
    }

    private boolean visible(Minecraft mc, Entity entity) {
        double x = mc.field_71439_g.field_70165_t;
        double y = mc.field_71439_g.field_70163_u + mc.field_71439_g.func_70047_e();
        double z = mc.field_71439_g.field_70161_v;
        AxisAlignedBB box = entity.func_174813_aQ();
        double centerX = (box.field_72340_a + box.field_72336_d) / 2;
        double centerY = (box.field_72338_b + box.field_72337_e) / 2;
        double centerZ = (box.field_72339_c + box.field_72334_f) / 2;
        double distance = square(centerX - x) + square(centerY - y) + square(centerZ - z);
        if (distance < 16 || distance > 4096 || clear(mc, x, y, z, centerX, centerY, centerZ)) {
            return true;
        }
        for (int i = 0; i < 8; i++) {
            double targetX = (i & 1) == 0 ? box.field_72340_a - 0.5 : box.field_72336_d + 0.5;
            double targetY = (i & 2) == 0 ? box.field_72338_b : box.field_72337_e + 0.5;
            double targetZ = (i & 4) == 0 ? box.field_72339_c - 0.5 : box.field_72334_f + 0.5;
            if (clear(mc, x, y, z, targetX, targetY, targetZ)) {
                return true;
            }
        }
        return false;
    }

    private boolean clear(Minecraft mc, double x, double y, double z, double targetX, double targetY, double targetZ) {
        double dx = targetX - x;
        double dy = targetY - y;
        double dz = targetZ - z;
        int steps = (int) (Math.sqrt(dx * dx + dy * dy + dz * dz) * 3) + 1;
        for (int i = 1; i < steps; i++) {
            double part = (double) i / steps;
            BlockPos pos = new BlockPos(x + dx * part, y + dy * part, z + dz * part);
            if (mc.field_71441_e.func_180495_p(pos).func_177230_c().func_149662_c()) {
                return false;
            }
        }
        return true;
    }

    private static double square(double value) {
        return value * value;
    }
}

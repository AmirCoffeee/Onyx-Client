package top.onyxranked.client;

import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.audio.SoundManager;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import paulscode.sound.SoundSystem;

public class SoundFix {
    private static final int DELAY = 40;
    private final Deque<Pending> pending = new ArrayDeque<Pending>();
    private int tick;

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onOpen(GuiOpenEvent event) {
        Minecraft mc = Minecraft.func_71410_x();
        if (mc.func_71356_B() && mc.field_71462_r != null && mc.field_71462_r.func_73868_f()) {
            return;
        }
        // Never let a sound cleanup failure escape into the Forge event bus:
        // an exception thrown from a listener is reported as a FATAL crash.
        try {
            purge(mc.func_147118_V());
        } catch (Throwable t) {
            // Ignored: worst case a finished source stays queued until the next GUI opens.
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        tick++;
        if (pending.isEmpty() || tick - pending.peek().tick < DELAY) {
            return;
        }
        // Resolve the *current* SoundSystem instead of trusting the instance captured
        // at purge time. Every resource reload (F3+T, language reload, and OptiFine
        // shader loads, which reload resources and rebuild the sound system) shuts
        // the old SoundSystem down via cleanup() -- which nulls its commandThread --
        // and creates a new one. Calling removeSource() on that dead instance throws
        // a NullPointerException at SoundSystem.java:1258 (commandThread.interrupt()).
        // Entries queued for a previous SoundSystem generation are simply dropped:
        // cleanup() has already destroyed their sources.
        SoundSystem current = resolveCurrentSystem();
        while (!pending.isEmpty() && tick - pending.peek().tick >= DELAY) {
            Pending next = pending.poll();
            if (current == null || next.system != current) {
                continue;
            }
            try {
                current.removeSource(next.id);
            } catch (Throwable t) {
                // Ignored (see onOpen): a failed removal must never crash the game.
            }
        }
    }

    private void purge(SoundHandler handler) throws ReflectiveOperationException {
        SoundManager manager = resolveManager(handler);
        if (manager == null) {
            return;
        }
        SoundSystem system = null;
        Map<?, ?> playing = null;
        for (Field field : SoundManager.class.getDeclaredFields()) {
            field.setAccessible(true);
            Object value = field.get(manager);
            if (value instanceof SoundSystem) {
                system = (SoundSystem) value;
            } else if (value instanceof Map && isPlaying((Map<?, ?>) value)) {
                playing = (Map<?, ?>) value;
            }
        }
        if (system == null || playing == null) {
            return;
        }
        for (Iterator<?> ids = playing.keySet().iterator(); ids.hasNext(); ) {
            String id = (String) ids.next();
            boolean isPlaying;
            try {
                isPlaying = system.playing(id);
            } catch (Throwable t) {
                // The sound system may be mid-reload (shutting down / being rebuilt);
                // skip this entry instead of propagating the failure.
                continue;
            }
            if (!isPlaying) {
                ids.remove();
                pending.add(new Pending(system, id, tick));
            }
        }
    }

    private static SoundSystem resolveCurrentSystem() {
        try {
            Minecraft mc = Minecraft.func_71410_x();
            if (mc == null) {
                return null;
            }
            SoundManager manager = resolveManager(mc.func_147118_V());
            return manager == null ? null : resolveSystem(manager);
        } catch (Throwable t) {
            return null;
        }
    }

    private static SoundManager resolveManager(SoundHandler handler) throws ReflectiveOperationException {
        if (handler == null) {
            return null;
        }
        SoundManager manager = null;
        for (Field field : SoundHandler.class.getDeclaredFields()) {
            if (field.getType() == SoundManager.class) {
                field.setAccessible(true);
                manager = (SoundManager) field.get(handler);
            }
        }
        return manager;
    }

    private static SoundSystem resolveSystem(SoundManager manager) throws ReflectiveOperationException {
        for (Field field : SoundManager.class.getDeclaredFields()) {
            field.setAccessible(true);
            Object value = field.get(manager);
            if (value instanceof SoundSystem) {
                return (SoundSystem) value;
            }
        }
        return null;
    }

    private static boolean isPlaying(Map<?, ?> map) {
        if (map.isEmpty()) {
            return false;
        }
        Map.Entry<?, ?> entry = map.entrySet().iterator().next();
        return entry.getKey() instanceof String && !(entry.getValue() instanceof Integer);
    }

    private static class Pending {
        // Kept only to identify which SoundSystem generation this entry belongs to;
        // it is never invoked on unless it is still the live system (see onTick).
        private final SoundSystem system;
        private final String id;
        private final int tick;

        private Pending(SoundSystem system, String id, int tick) {
            this.system = system;
            this.id = id;
            this.tick = tick;
        }
    }
}

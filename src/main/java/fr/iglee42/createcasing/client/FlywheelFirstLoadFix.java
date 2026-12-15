package fr.iglee42.createcasing.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.Minecraft;

/**
 * With this mod's many models loaded, Flywheel's first build of its objects after joining a world can come out wrong: a
 * huge black shape flickers across the sky near Create machines until the renderers are reloaded once (which is also what
 * switching the Flywheel backend does). Reloading them once, a moment after joining, avoids it.
 */
public final class FlywheelFirstLoadFix
{
	/** Ticks to wait after joining so the world has started to draw. */
	private static final int DELAY_TICKS = 5;

	private static int countdown = -1;

	private FlywheelFirstLoadFix()
	{
	}

	public static void register()
	{
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> countdown = DELAY_TICKS);
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> countdown = -1);
		ClientTickEvents.END_CLIENT_TICK.register(FlywheelFirstLoadFix::tick);
	}

	private static void tick(Minecraft client)
	{
		if (countdown < 0 || client.player == null)
			return;
		if (--countdown == 0)
		{
			countdown = -1;
			client.levelExtractor.allChanged();
		}
	}
}

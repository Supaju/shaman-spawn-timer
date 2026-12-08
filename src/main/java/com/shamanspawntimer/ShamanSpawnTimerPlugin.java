package com.shamanspawntimer;

import com.google.inject.Provides;
import java.util.HashMap;
import java.util.Map;
import javax.inject.Inject;
import lombok.Getter;
import lombok.Value;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.NPC;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.gameval.NpcID;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@Slf4j
@PluginDescriptor(
	name = "Shaman Spawn Timer",
	description = "Shows a countdown above Lizardman shaman spawns until they explode",
	tags = {"lizardman", "shaman", "spawn", "timer", "slayer"}
)
public class ShamanSpawnTimerPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private ShamanSpawnTimerConfig config;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private ShamanSpawnTimerOverlay overlay;

	/** Live spawns, read by the overlay. */
	@Getter
	private final Map<NPC, Spawn> spawns = new HashMap<>();

	private int lastSpawnTick = -1;
	private int spawnsThisTick;

	@Override
	protected void startUp()
	{
		overlayManager.add(overlay);
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		spawns.clear();
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		NPC npc = event.getNpc();
		if (!isSpawn(npc))
		{
			return;
		}

		// spawns arriving on the same tick are one set; each later one in the set lasts longer
		// ponytail: assumes explosion order matches NpcSpawned order; the chat report checks this
		int tick = client.getTickCount();
		if (tick != lastSpawnTick)
		{
			lastSpawnTick = tick;
			spawnsThisTick = 0;
		}
		spawns.put(npc, new Spawn(tick, spawnsThisTick++));
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		NPC npc = event.getNpc();
		Spawn spawn = spawns.remove(npc);
		if (spawn == null)
		{
			return;
		}

		int lived = client.getTickCount() - spawn.tick;
		String msg = "Shaman spawn #" + (spawn.slot + 1) + " (index " + npc.getIndex() + ") lived " + lived
			+ " ticks, predicted " + fuse(spawn);
		log.debug(msg);
		if (config.reportFuse())
		{
			client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", msg, null);
		}
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		GameState state = event.getGameState();
		if (state == GameState.LOGIN_SCREEN || state == GameState.HOPPING)
		{
			spawns.clear();
		}
	}

	int ticksLeft(Spawn spawn)
	{
		return fuse(spawn) - (client.getTickCount() - spawn.tick);
	}

	private int fuse(Spawn spawn)
	{
		return config.fuseTicks() + spawn.slot * config.staggerTicks();
	}

	@Value
	static class Spawn
	{
		int tick;
		int slot;
	}

	private static boolean isSpawn(NPC npc)
	{
		int id = npc.getId();
		return id == NpcID.ZEAH_LIZARDSHAMAN_SPAWN || id == NpcID.RAIDS_LIZARDSHAMAN_BLOCKER;
	}

	@Provides
	ShamanSpawnTimerConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(ShamanSpawnTimerConfig.class);
	}
}

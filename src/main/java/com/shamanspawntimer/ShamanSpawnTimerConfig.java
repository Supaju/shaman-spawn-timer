package com.shamanspawntimer;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

@ConfigGroup(ShamanSpawnTimerConfig.GROUP)
public interface ShamanSpawnTimerConfig extends Config
{
	String GROUP = "shaman-spawn-timer";

	@Range(min = 1, max = 50)
	@ConfigItem(
		keyName = "fuseTicks",
		name = "Fuse length (ticks)",
		description = "Game ticks until the first spawn of a set explodes (1 tick = 0.6s)",
		position = 1
	)
	default int fuseTicks()
	{
		// measured in game: a set of 3 explodes at 8, 10 and 12 ticks
		return 8;
	}

	@Range(max = 10)
	@ConfigItem(
		keyName = "staggerTicks",
		name = "Stagger (ticks)",
		description = "Extra ticks each later spawn in the same set lasts",
		position = 2
	)
	default int staggerTicks()
	{
		return 2;
	}

	@ConfigItem(
		keyName = "reportFuse",
		name = "Report fuse length in chat",
		description = "When a spawn disappears, print how many ticks it lived. Use this to measure the fuse.",
		position = 3
	)
	default boolean reportFuse()
	{
		return false;
	}
}

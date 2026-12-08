package com.shamanspawntimer;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class ShamanSpawnTimerPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(ShamanSpawnTimerPlugin.class);
		RuneLite.main(args);
	}
}

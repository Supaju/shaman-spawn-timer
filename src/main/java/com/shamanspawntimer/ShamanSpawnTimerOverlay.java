package com.shamanspawntimer;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.NPC;
import net.runelite.api.Point;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

class ShamanSpawnTimerOverlay extends Overlay
{
	private final ShamanSpawnTimerPlugin plugin;

	@Inject
	ShamanSpawnTimerOverlay(ShamanSpawnTimerPlugin plugin)
	{
		this.plugin = plugin;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		for (Map.Entry<NPC, ShamanSpawnTimerPlugin.Spawn> entry : plugin.getSpawns().entrySet())
		{
			NPC npc = entry.getKey();
			int ticks = Math.max(0, plugin.ticksLeft(entry.getValue()));
			String text = String.format("%.1f", ticks * 0.6);

			Point location = npc.getCanvasTextLocation(graphics, text, npc.getLogicalHeight() + 40);
			if (location != null)
			{
				OverlayUtil.renderTextLocation(graphics, location, text, ticks <= 2 ? Color.RED : Color.WHITE);
			}
		}
		return null;
	}
}

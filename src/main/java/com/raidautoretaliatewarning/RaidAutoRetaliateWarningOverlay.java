package com.raidautoretaliatewarning;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * For a few seconds after the warning starts, flashes the whole game screen
 * and shows the warning text in the middle of it.
 */
class RaidAutoRetaliateWarningOverlay extends Overlay
{
	/**
	 * The screen color is on for this long, then off for this long.
	 */
	static final long FLASH_MILLIS = 500;

	private static final int SHADOW_OFFSET = 2;

	private final Client client;
	private final RaidAutoRetaliateWarningPlugin plugin;
	private final RaidAutoRetaliateWarningConfig config;

	@Inject
	RaidAutoRetaliateWarningOverlay(Client client, RaidAutoRetaliateWarningPlugin plugin, RaidAutoRetaliateWarningConfig config)
	{
		super(plugin);
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		setPriority(PRIORITY_HIGH);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.showOverlay() || !plugin.isWarning())
		{
			return null;
		}

		final long elapsed = now() - plugin.getWarningStartedAt();
		if (elapsed < 0 || elapsed >= config.warningSeconds() * 1000L)
		{
			return null;
		}

		final int width = client.getCanvasWidth();
		final int height = client.getCanvasHeight();

		// Counted from the start, so the screen turns red at once
		final boolean colorOn = !config.flashScreen() || (elapsed / FLASH_MILLIS) % 2 == 0;
		final int opacity = Math.max(0, Math.min(255, config.screenOpacity()));
		if (colorOn && opacity > 0)
		{
			final Color color = config.screenColor();
			graphics.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), opacity));
			graphics.fillRect(0, 0, width, height);
		}

		final String text = config.warningText();
		if (text != null && !text.trim().isEmpty())
		{
			final Font font = baseFont().deriveFont((float) config.textSize());
			graphics.setFont(font);
			final FontMetrics metrics = graphics.getFontMetrics(font);
			final int x = (width - metrics.stringWidth(text)) / 2;
			final int y = (height - metrics.getHeight()) / 2 + metrics.getAscent();

			graphics.setColor(Color.BLACK);
			graphics.drawString(text, x + SHADOW_OFFSET, y + SHADOW_OFFSET);
			graphics.setColor(config.textColor());
			graphics.drawString(text, x, y);
		}

		return new Dimension(width, height);
	}

	Font baseFont()
	{
		return FontManager.getRunescapeBoldFont();
	}

	long now()
	{
		return System.currentTimeMillis();
	}
}

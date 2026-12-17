package com.raidautoretaliatewarning;

import java.awt.Color;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Notification;
import net.runelite.client.config.Range;

@ConfigGroup(RaidAutoRetaliateWarningConfig.GROUP)
public interface RaidAutoRetaliateWarningConfig extends Config
{
	String GROUP = "raidautoretaliatewarning";

	@ConfigSection(
		name = "Raids",
		description = "The raids to warn you in",
		position = 0
	)
	String raidsSection = "raids";

	@ConfigSection(
		name = "Warning",
		description = "How you are warned",
		position = 1
	)
	String warningSection = "warning";

	@ConfigItem(
		keyName = "chambersOfXeric",
		name = "Chambers of Xeric",
		description = "Warn when auto retaliate is on inside Chambers of Xeric",
		position = 0,
		section = raidsSection
	)
	default boolean chambersOfXeric()
	{
		return true;
	}

	@ConfigItem(
		keyName = "theatreOfBlood",
		name = "Theatre of Blood",
		description = "Warn when auto retaliate is on inside Theatre of Blood",
		position = 1,
		section = raidsSection
	)
	default boolean theatreOfBlood()
	{
		return true;
	}

	@ConfigItem(
		keyName = "tombsOfAmascut",
		name = "Tombs of Amascut",
		description = "Warn when auto retaliate is on inside Tombs of Amascut",
		position = 2,
		section = raidsSection
	)
	default boolean tombsOfAmascut()
	{
		return true;
	}

	@ConfigItem(
		keyName = "fracturedArchive",
		name = "The Fractured Archive",
		description = "Warn when auto retaliate is on inside The Fractured Archive",
		position = 3,
		section = raidsSection
	)
	default boolean fracturedArchive()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showOverlay",
		name = "Show on screen",
		description = "Flash the whole screen and show the warning text when you enter a raid with auto retaliate on, or turn it on inside one",
		position = 0,
		section = warningSection
	)
	default boolean showOverlay()
	{
		return true;
	}

	@Range(
		min = 1,
		max = 60
	)
	@ConfigItem(
		keyName = "warningSeconds",
		name = "Warning time",
		description = "How many seconds the screen flashes and the text is shown",
		position = 1,
		section = warningSection
	)
	default int warningSeconds()
	{
		return 5;
	}

	@ConfigItem(
		keyName = "flashScreen",
		name = "Flash the screen",
		description = "Flash the screen color on and off once a second. When off, the color stays on for the whole warning time",
		position = 2,
		section = warningSection
	)
	default boolean flashScreen()
	{
		return true;
	}

	@ConfigItem(
		keyName = "screenColor",
		name = "Screen color",
		description = "The color the screen flashes",
		position = 3,
		section = warningSection
	)
	default Color screenColor()
	{
		return Color.RED;
	}

	@Range(
		min = 0,
		max = 255
	)
	@ConfigItem(
		keyName = "screenOpacity",
		name = "Screen opacity",
		description = "How strong the screen color is, from 0 (invisible) to 255 (solid)",
		position = 4,
		section = warningSection
	)
	default int screenOpacity()
	{
		return 120;
	}

	@ConfigItem(
		keyName = "warningText",
		name = "Warning text",
		description = "The text shown in the middle of the screen. Leave it empty to show no text",
		position = 5,
		section = warningSection
	)
	default String warningText()
	{
		return "Auto Retaliate (On)";
	}

	@ConfigItem(
		keyName = "textColor",
		name = "Text color",
		description = "The color of the warning text",
		position = 6,
		section = warningSection
	)
	default Color textColor()
	{
		// The orange of the game's own text
		return new Color(255, 152, 31);
	}

	@Range(
		min = 12,
		max = 120
	)
	@ConfigItem(
		keyName = "textSize",
		name = "Text size",
		description = "The size of the warning text",
		position = 7,
		section = warningSection
	)
	default int textSize()
	{
		return 36;
	}

	@ConfigItem(
		keyName = "notification",
		name = "Notification",
		description = "Notify you when you enter a raid with auto retaliate on, or turn it on inside one",
		position = 8,
		section = warningSection
	)
	default Notification notification()
	{
		return Notification.ON;
	}
}

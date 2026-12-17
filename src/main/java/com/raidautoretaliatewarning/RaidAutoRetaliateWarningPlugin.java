package com.raidautoretaliatewarning;

import com.google.common.collect.ImmutableSet;
import com.google.inject.Provides;
import java.util.Set;
import javax.inject.Inject;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Player;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.Notifier;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;

@PluginDescriptor(
	name = "Raid Auto Retaliate Warning",
	description = "Warns you when auto retaliate is on inside a raid",
	tags = {"auto", "retaliate", "raid", "warning", "cox", "tob", "toa", "tfa"}
)
public class RaidAutoRetaliateWarningPlugin extends Plugin
{
	/**
	 * Map regions of the Tombs of Amascut rooms, from the Nexus to the Tomb.
	 */
	static final Set<Integer> TOA_REGIONS = ImmutableSet.of(
		14160, 15698, 15700, 14162, 14164, 15186, 15188, 14674, 14676, 15184, 15696, 14672);

	/**
	 * Map regions of The Fractured Archive rooms. The lobby is not part of the raid.
	 */
	static final Set<Integer> TFA_REGIONS = ImmutableSet.of(
		16471, 16214, 16727, 16216, 16728, 16215, 16726, 16472, 16474);

	private static final int AUTO_RETALIATE_ON = 0;
	private static final int COX_INSIDE = 1;
	private static final int TOB_INSIDE = 2;
	private static final int TFA_ALIVE = 0;

	/**
	 * Game ticks a raid has to be detected before it counts, and missing before it stops counting,
	 * so loading between rooms does not make the warning flicker.
	 */
	static final int ENTER_TICKS = 2;
	static final int LEAVE_TICKS = 3;

	@Inject
	private Client client;

	@Inject
	private RaidAutoRetaliateWarningConfig config;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private RaidAutoRetaliateWarningOverlay overlay;

	@Inject
	private Notifier notifier;

	/**
	 * The raid you are in, or null.
	 */
	private Raid currentRaid;

	/**
	 * True while auto retaliate is on inside a raid you have turned the warning on for.
	 * Read by the overlay on the render thread.
	 */
	private volatile boolean warning;

	/**
	 * When the warning last started, in milliseconds. The overlay shows it for a few seconds from then.
	 */
	private volatile long warningStartedAt;

	private Raid pendingRaid;
	private int pendingTicks;

	@Override
	protected void startUp()
	{
		reset();
		overlayManager.add(overlay);
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		reset();
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		final Raid detected = detectRaid();
		if (detected == currentRaid)
		{
			pendingRaid = null;
			pendingTicks = 0;
		}
		else
		{
			if (detected != pendingRaid)
			{
				pendingRaid = detected;
				pendingTicks = 0;
			}
			pendingTicks++;
			if (pendingTicks >= (detected != null ? ENTER_TICKS : LEAVE_TICKS))
			{
				currentRaid = detected;
				pendingRaid = null;
				pendingTicks = 0;
			}
		}
		updateWarning();
	}

	@Subscribe
	public void onVarbitChanged(VarbitChanged event)
	{
		// Show or hide the warning as soon as auto retaliate is switched
		if (event.getVarpId() == VarPlayerID.OPTION_NODEF)
		{
			updateWarning();
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (RaidAutoRetaliateWarningConfig.GROUP.equals(event.getGroup()))
		{
			updateWarning();
		}
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		final GameState state = event.getGameState();
		if (state == GameState.LOGIN_SCREEN || state == GameState.HOPPING || state == GameState.LOGGING_IN)
		{
			reset();
		}
	}

	private void reset()
	{
		currentRaid = null;
		pendingRaid = null;
		pendingTicks = 0;
		warning = false;
	}

	private void updateWarning()
	{
		final boolean active = currentRaid != null
			&& isEnabled(currentRaid)
			&& client.getVarpValue(VarPlayerID.OPTION_NODEF) == AUTO_RETALIATE_ON;

		if (active && !warning)
		{
			warningStartedAt = System.currentTimeMillis();
			sendNotification();
		}
		warning = active;
	}

	void sendNotification()
	{
		notifier.notify(config.notification(), notificationMessage());
	}

	String notificationMessage()
	{
		return "Auto retaliate is on in " + currentRaid.getDisplayName();
	}

	boolean isEnabled(Raid raid)
	{
		switch (raid)
		{
			case CHAMBERS_OF_XERIC:
				return config.chambersOfXeric();
			case THEATRE_OF_BLOOD:
				return config.theatreOfBlood();
			case TOMBS_OF_AMASCUT:
				return config.tombsOfAmascut();
			case FRACTURED_ARCHIVE:
				return config.fracturedArchive();
			default:
				return false;
		}
	}

	/**
	 * The raid you are taking part in right now, or null. Spectators and dead players do not count.
	 */
	Raid detectRaid()
	{
		if (client.getVarbitValue(VarbitID.RAIDS_CLIENT_INDUNGEON) == COX_INSIDE)
		{
			return Raid.CHAMBERS_OF_XERIC;
		}

		if (client.getVarbitValue(VarbitID.TOB_CLIENT_PARTYSTATUS) == TOB_INSIDE)
		{
			return Raid.THEATRE_OF_BLOOD;
		}

		final int region = currentRegion();
		if (TOA_REGIONS.contains(region))
		{
			return Raid.TOMBS_OF_AMASCUT;
		}

		if ((TFA_REGIONS.contains(region) || isTfaHudShown())
			&& client.getVarbitValue(VarbitID.TFA_CLIENT_SPECTATE_MODE) == TFA_ALIVE)
		{
			return Raid.FRACTURED_ARCHIVE;
		}

		return null;
	}

	private boolean isTfaHudShown()
	{
		final Widget hud = client.getWidget(InterfaceID.TfaHud.UNIVERSE);
		return hud != null && !hud.isHidden();
	}

	/**
	 * The map region you are in, using the original region for raid instances.
	 */
	int currentRegion()
	{
		final Player player = client.getLocalPlayer();
		if (player == null)
		{
			return -1;
		}

		final LocalPoint location = player.getLocalLocation();
		if (location == null)
		{
			return -1;
		}

		return WorldPoint.fromLocalInstance(client, location).getRegionID();
	}

	Raid getCurrentRaid()
	{
		return currentRaid;
	}

	boolean isWarning()
	{
		return warning;
	}

	long getWarningStartedAt()
	{
		return warningStartedAt;
	}

	@Provides
	RaidAutoRetaliateWarningConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(RaidAutoRetaliateWarningConfig.class);
	}
}

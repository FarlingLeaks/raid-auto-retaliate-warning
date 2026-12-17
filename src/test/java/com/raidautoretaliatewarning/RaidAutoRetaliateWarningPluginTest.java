package com.raidautoretaliatewarning;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

public class RaidAutoRetaliateWarningPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(RaidAutoRetaliateWarningPlugin.class);
		RuneLite.main(args);
	}
}

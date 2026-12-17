package com.raidautoretaliatewarning;

public enum Raid
{
	CHAMBERS_OF_XERIC("Chambers of Xeric"),
	THEATRE_OF_BLOOD("Theatre of Blood"),
	TOMBS_OF_AMASCUT("Tombs of Amascut"),
	FRACTURED_ARCHIVE("The Fractured Archive");

	private final String displayName;

	Raid(String displayName)
	{
		this.displayName = displayName;
	}

	public String getDisplayName()
	{
		return displayName;
	}
}

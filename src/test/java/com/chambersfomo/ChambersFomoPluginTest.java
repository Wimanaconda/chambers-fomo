package com.chambersfomo;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

/** Starts a development RuneLite client with this plugin loaded. Run with ./gradlew run */
public class ChambersFomoPluginTest
{
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(ChambersFomoPlugin.class);
		RuneLite.main(args);
	}
}

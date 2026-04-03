package com.stamperl.ageoftraders.economy;

import net.minecraft.server.MinecraftServer;

import java.lang.reflect.Method;

public final class AgeOfSiegeAccess {
	private AgeOfSiegeAccess() {
	}

	public static TraderAgeSnapshot getAgeSnapshot(MinecraftServer server) {
		try {
			Class<?> stateClass = Class.forName("com.stamperl.agesofsiege.state.SiegeBaseState");
			Method getMethod = stateClass.getMethod("get", MinecraftServer.class);
			Object state = getMethod.invoke(null, server);
			int ageLevel = (int) stateClass.getMethod("getAgeLevel").invoke(state);
			String ageName = (String) stateClass.getMethod("getAgeName").invoke(state);
			int completedSieges = (int) stateClass.getMethod("getCompletedSieges").invoke(state);
			return new TraderAgeSnapshot(ageLevel, ageName, completedSieges);
		} catch (ReflectiveOperationException exception) {
			return TraderAgeSnapshot.DEFAULT;
		}
	}
}

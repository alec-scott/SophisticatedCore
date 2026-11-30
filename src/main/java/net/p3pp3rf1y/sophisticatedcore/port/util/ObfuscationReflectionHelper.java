package net.p3pp3rf1y.sophisticatedcore.port.util;

import java.lang.reflect.Method;

/** 26.1 is unobfuscated, so this is plain reflection (kept for the NeoForge call shape). */
public final class ObfuscationReflectionHelper {
	private ObfuscationReflectionHelper() {
	}

	public static Method findMethod(Class<?> clazz, String name, Class<?>... parameterTypes) {
		try {
			Method method = clazz.getDeclaredMethod(name, parameterTypes);
			method.setAccessible(true);
			return method;
		} catch (NoSuchMethodException e) {
			throw new IllegalStateException("Unable to find method " + name + " in " + clazz.getName(), e);
		}
	}
}

package com.lukflug.panelstudio.base;

import java.util.function.BooleanSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;

@FunctionalInterface
public interface IBoolean extends BooleanSupplier,Supplier<Boolean>,Predicate<Void> {

	public boolean isOn();

	@Override
	public default boolean getAsBoolean() {
		return isOn();
	}

	@Override
	public default Boolean get() {
		return isOn();
	}

	@Override
	public default boolean test (Void t) {
		return isOn();
	}
}

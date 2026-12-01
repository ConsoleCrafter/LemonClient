package com.lukflug.panelstudio.component;

import com.lukflug.panelstudio.base.IInterface;

public class HorizontalComponent<T extends IComponent> extends ComponentProxy<T> implements IHorizontalComponent {

	protected int width;

	protected int weight;

	public HorizontalComponent (T component, int width, int weight) {
		super(component);
		this.width=width;
		this.weight=weight;
	}

	@Override
	public int getWidth (IInterface inter) {
		return width;
	}

	@Override
	public int getWeight() {
		return weight;
	}
}

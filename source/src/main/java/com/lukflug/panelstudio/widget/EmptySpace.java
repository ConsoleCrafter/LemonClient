package com.lukflug.panelstudio.widget;

import java.util.function.Supplier;

import com.lukflug.panelstudio.base.Context;
import com.lukflug.panelstudio.component.ComponentBase;
import com.lukflug.panelstudio.setting.ILabeled;
import com.lukflug.panelstudio.theme.IEmptySpaceRenderer;

public abstract class EmptySpace<T> extends ComponentBase {

	protected Supplier<Integer> height;

	protected IEmptySpaceRenderer<T> renderer;

	public EmptySpace (ILabeled label, Supplier<Integer> height, IEmptySpaceRenderer<T> renderer) {
		super(label);
		this.height=height;
		this.renderer=renderer;
	}

	@Override
	public void render (Context context) {
		super.getHeight(context);
		renderer.renderSpace(context,isVisible(),getState());
	}

	@Override
	public void releaseFocus() {
	}

	@Override
	protected int getHeight() {
		return height.get();
	}

	protected abstract T getState();
}

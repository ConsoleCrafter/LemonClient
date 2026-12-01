package com.lukflug.panelstudio.widget;

import java.util.function.Supplier;

import com.lukflug.panelstudio.base.Context;
import com.lukflug.panelstudio.component.FocusableComponent;
import com.lukflug.panelstudio.setting.ILabeled;
import com.lukflug.panelstudio.theme.IButtonRenderer;

public class Button<T> extends FocusableComponent {

	protected Supplier<T> state;

	protected IButtonRenderer<T> renderer;

	public Button (ILabeled label, Supplier<T> state, IButtonRenderer<T> renderer) {
		super(label);
		this.renderer=renderer;
		this.state=state;
	}

	@Override
	public void render (Context context) {
		super.render(context);
		renderer.renderButton(context,getTitle(),hasFocus(context),state.get());
	}

	@Override
	protected int getHeight() {
		return renderer.getDefaultHeight();
	}
}

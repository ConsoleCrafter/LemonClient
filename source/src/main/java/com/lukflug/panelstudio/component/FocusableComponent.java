package com.lukflug.panelstudio.component;

import com.lukflug.panelstudio.base.Context;
import com.lukflug.panelstudio.base.IInterface;
import com.lukflug.panelstudio.setting.ILabeled;

public abstract class FocusableComponent extends ComponentBase {

	private boolean focus=false;

	public FocusableComponent (ILabeled label) {
		super(label);
	}

	@Override
	public void handleButton (Context context, int button) {
		super.handleButton(context,button);
		updateFocus(context,button);
	}

	@Override
	public void releaseFocus() {
		focus=false;
	}

	@Override
	public void exit() {
		focus=false;
	}

	public boolean hasFocus (Context context) {
		if (!context.hasFocus()) focus=false;
		return focus;
	}

	protected void updateFocus (Context context, int button) {
		if (context.getInterface().getButton(button)) {
			focus=context.isHovered();
			if (focus) context.requestFocus();
			handleFocus(context,focus&&context.hasFocus());
		}
	}

	protected void handleFocus (Context context, boolean focus) {
	}
}

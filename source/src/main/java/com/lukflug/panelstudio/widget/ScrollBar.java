package com.lukflug.panelstudio.widget;

import com.lukflug.panelstudio.base.Context;
import com.lukflug.panelstudio.base.IInterface;
import com.lukflug.panelstudio.component.FocusableComponent;
import com.lukflug.panelstudio.setting.ILabeled;
import com.lukflug.panelstudio.theme.IScrollBarRenderer;

public abstract class ScrollBar<T> extends FocusableComponent {

	protected boolean horizontal;

	protected boolean attached=false;

	protected IScrollBarRenderer<T> renderer;

	public ScrollBar (ILabeled label, boolean horizontal, IScrollBarRenderer<T> renderer) {
		super(label);
		this.horizontal=horizontal;
		this.renderer=renderer;
	}

	@Override
	public void render (Context context) {
		super.render(context);
		int value=renderer.renderScrollBar(context,hasFocus(context),getState(),horizontal,getContentHeight(),getScrollPosition());
		if (attached) setScrollPosition(value);
		if (!context.getInterface().getButton(IInterface.LBUTTON)) attached=false;
	}

	@Override
	public void handleButton (Context context, int button) {
		super.handleButton(context,button);
		if (button==IInterface.LBUTTON && context.isClicked(button)) attached=true;
	}

	@Override
	public void handleScroll (Context context, int diff) {
		super.handleScroll(context,diff);
		if (context.isHovered()) setScrollPosition(getScrollPosition()+diff);
	}

	@Override
	protected int getHeight() {
		if (horizontal) return renderer.getThickness();
		else return getLength();
	}

	public int getWidth() {
		if (horizontal) return getLength();
		else return renderer.getThickness();
	}

	protected abstract int getLength();

	protected abstract int getContentHeight();

	protected abstract int getScrollPosition();

	protected abstract void setScrollPosition (int position);

	protected abstract T getState();
}

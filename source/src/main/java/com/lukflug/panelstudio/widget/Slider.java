package com.lukflug.panelstudio.widget;

import java.awt.Rectangle;

import com.lukflug.panelstudio.base.Context;
import com.lukflug.panelstudio.base.IInterface;
import com.lukflug.panelstudio.component.FocusableComponent;
import com.lukflug.panelstudio.setting.ILabeled;
import com.lukflug.panelstudio.theme.ISliderRenderer;

public abstract class Slider extends FocusableComponent {

	protected boolean attached=false;

	protected ISliderRenderer renderer;

	public Slider(ILabeled label, ISliderRenderer renderer) {
		super(label);
		this.renderer=renderer;
	}

	@Override
	public void render (Context context) {
		super.render(context);
		if (attached) {
			Rectangle rect=renderer.getSlideArea(context,getTitle(),getDisplayState());
			double value=(context.getInterface().getMouse().x-rect.x)/(double)(rect.width-1);
			if (value<0) value=0;
			else if (value>1) value=1;
			setValue(value);
		}
		if (!context.getInterface().getButton(IInterface.LBUTTON)) {
			attached=false;
		}
		renderer.renderSlider(context,getTitle(),getDisplayState(),hasFocus(context),getValue());
	}

	@Override
	public void handleButton (Context context, int button) {
		super.handleButton(context,button);
		if (button==IInterface.LBUTTON && context.isClicked(button) && renderer.getSlideArea(context,getTitle(),getDisplayState()).contains(context.getInterface().getMouse())) {
			attached=true;
		}
	}

	@Override
	public void exit() {
		super.exit();
		attached=false;
	}

	@Override
	protected int getHeight() {
		return renderer.getDefaultHeight();
	}

	protected abstract double getValue();

	protected abstract void setValue (double value);

	protected abstract String getDisplayState();
}

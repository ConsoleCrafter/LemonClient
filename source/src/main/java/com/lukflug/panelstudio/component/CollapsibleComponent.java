package com.lukflug.panelstudio.component;

import java.awt.Point;

import com.lukflug.panelstudio.base.AnimatedToggleable;
import com.lukflug.panelstudio.base.Animation;
import com.lukflug.panelstudio.base.Context;
import com.lukflug.panelstudio.base.IToggleable;

public abstract class CollapsibleComponent<T extends IComponent> implements IComponentProxy<T> {

	protected AnimatedToggleable toggle;

	public CollapsibleComponent (IToggleable toggle, Animation animation) {
		this.toggle=new AnimatedToggleable(toggle,animation);
	}

	public CollapsibleComponent (AnimatedToggleable toggle) {
		this.toggle=toggle;
	}

	@Override
	public void render (Context context) {
		doOperation(context,subContext->{
			context.getInterface().window(context.getRect());
			getComponent().render(subContext);
			context.getInterface().restore();
		});
	}

	@Override
	public boolean isVisible() {
		return getComponent().isVisible()&&(toggle.getValue()!=0);
	}

	@Override
	public Context getContext (Context context) {
		Context subContext=new Context(context,context.getSize().width,new Point(0,0),true,true);
		getComponent().getHeight(subContext);
		int height=getHeight(subContext.getSize().height);
		int offset=height-subContext.getSize().height;
		context.setHeight(height);
		return new Context(context,context.getSize().width,new Point(0,offset),true,context.isHovered());
	}

	@Override
	public int getHeight (int height) {
		return (int)(toggle.getValue()*height);
	}

	public AnimatedToggleable getToggle() {
		return toggle;
	}
}

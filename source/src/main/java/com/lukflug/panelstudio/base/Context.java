package com.lukflug.panelstudio.base;

import java.awt.Dimension;
import java.awt.Point;
import java.awt.Rectangle;

import com.lukflug.panelstudio.popup.IPopupDisplayer;

public final class Context {

	private final IInterface inter;

	private final Dimension size;

	private final Point position;

	private final boolean focus;

	private final boolean onTop;

	private boolean focusRequested=false;

	private boolean focusOverride=false;

	private Description description=null;

	private IPopupDisplayer popupDisplayer=null;

	public Context (Context context, int width, Point offset, boolean focus, boolean onTop) {
		inter=context.getInterface();
		size=new Dimension(width,0);
		this.position=context.getPos();
		position.translate(offset.x,offset.y);
		this.focus=context.hasFocus()&&focus;
		this.onTop=context.onTop()&&onTop;
		this.popupDisplayer=context.getPopupDisplayer();
	}

	public Context (IInterface inter, int width, Point position, boolean focus, boolean onTop) {
		this.inter=inter;
		size=new Dimension(width,0);
		this.position=new Point(position);
		this.focus=focus;
		this.onTop=onTop;
	}

	public IInterface getInterface() {
		return inter;
	}

	public Dimension getSize() {
		return new Dimension(size);
	}

	public void setHeight (int height) {
		size.height=height;
	}

	public Point getPos() {
		return new Point(position);
	}

	public boolean hasFocus() {
		return focus;
	}

	public boolean onTop() {
		return onTop;
	}

	public void requestFocus() {
		if (!focusOverride) focusRequested=true;
	}

	public void releaseFocus() {
		focusRequested=false;
		focusOverride=true;
	}

	public boolean foucsRequested() {
		return focusRequested && !focusOverride;
	}

	public boolean focusReleased() {
		return focusOverride;
	}

	public boolean isHovered() {
		return new Rectangle(position,size).contains(inter.getMouse()) && onTop;
	}

	public boolean isClicked (int button) {
		return isHovered() && inter.getButton(button);
	}

	public Rectangle getRect() {
		return new Rectangle(position,size);
	}

	public Description getDescription() {
		return description;
	}

	public void setDescription (Description description) {
		this.description=description;
	}

	public IPopupDisplayer getPopupDisplayer() {
		return popupDisplayer;
	}

	public void setPopupDisplayer (IPopupDisplayer popupDisplayer) {
		this.popupDisplayer=popupDisplayer;
	}
}

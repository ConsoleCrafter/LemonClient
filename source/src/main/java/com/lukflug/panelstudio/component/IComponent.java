package com.lukflug.panelstudio.component;

import com.lukflug.panelstudio.base.Context;
import com.lukflug.panelstudio.base.IInterface;

public interface IComponent {

	public String getTitle();

	public void render (Context context);

	public void handleButton (Context context, int button);

	public void handleKey (Context context, int scancode);

	public void handleChar (Context context, char character);

	public void handleScroll (Context context, int diff);

	public void getHeight (Context context);

	public void enter();

	public void exit();

	public void releaseFocus();

	public boolean isVisible();
}

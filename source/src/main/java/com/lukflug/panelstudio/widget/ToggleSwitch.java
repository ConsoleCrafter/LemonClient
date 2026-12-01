package com.lukflug.panelstudio.widget;

import com.lukflug.panelstudio.base.Context;
import com.lukflug.panelstudio.base.IInterface;
import com.lukflug.panelstudio.base.IToggleable;
import com.lukflug.panelstudio.base.SimpleToggleable;
import com.lukflug.panelstudio.component.FocusableComponent;
import com.lukflug.panelstudio.setting.IBooleanSetting;
import com.lukflug.panelstudio.setting.ILabeled;
import com.lukflug.panelstudio.theme.ISwitchRenderer;

public class ToggleSwitch extends FocusableComponent {

	protected IToggleable toggle;

	protected ISwitchRenderer<Boolean> renderer;

	public ToggleSwitch (ILabeled label, IToggleable toggle, ISwitchRenderer<Boolean> renderer) {
		super(label);
		this.toggle=toggle;
		this.renderer=renderer;
		if (this.toggle==null) this.toggle=new SimpleToggleable(false);
	}

	public ToggleSwitch (IBooleanSetting setting, ISwitchRenderer<Boolean> renderer) {
		this(setting,setting,renderer);
	}

	@Override
	public void render (Context context) {
		super.render(context);
		renderer.renderButton(context,getTitle(),hasFocus(context),toggle.isOn());
	}

	@Override
	public void handleButton (Context context, int button) {
		super.handleButton(context,button);
		if (button==IInterface.LBUTTON && context.isClicked(button)) {
			if (renderer.getOnField(context).contains(context.getInterface().getMouse()) && !toggle.isOn()) toggle.toggle();
			else if (renderer.getOffField(context).contains(context.getInterface().getMouse()) && toggle.isOn()) toggle.toggle();
		}
	}

	@Override
	protected int getHeight() {
		return renderer.getDefaultHeight();
	}
}

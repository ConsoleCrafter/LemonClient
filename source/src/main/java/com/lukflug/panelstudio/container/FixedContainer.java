package com.lukflug.panelstudio.container;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;

import com.lukflug.panelstudio.base.Context;
import com.lukflug.panelstudio.base.Description;
import com.lukflug.panelstudio.base.IInterface;
import com.lukflug.panelstudio.base.IToggleable;
import com.lukflug.panelstudio.component.IFixedComponent;
import com.lukflug.panelstudio.config.IConfigList;
import com.lukflug.panelstudio.config.IPanelConfig;
import com.lukflug.panelstudio.popup.IPopup;
import com.lukflug.panelstudio.popup.IPopupDisplayer;
import com.lukflug.panelstudio.popup.IPopupPositioner;
import com.lukflug.panelstudio.setting.ILabeled;
import com.lukflug.panelstudio.theme.IContainerRenderer;

public class FixedContainer extends Container<IFixedComponent> implements IPopupDisplayer {

	protected boolean clip;

	protected List<PopupPair> popups=new ArrayList<PopupPair>();

	public FixedContainer(ILabeled label, IContainerRenderer renderer, boolean clip) {
		super(label, renderer);
		this.clip=clip;
	}

	@Override
	public void displayPopup (IPopup popup, Rectangle rect, IToggleable visible, IPopupPositioner positioner) {
		popups.add(new PopupPair(popup,rect,visible,positioner));
	}

	@Override
	public void render (Context context) {

		context.setHeight(getHeight());

		if (clip) context.getInterface().window(context.getRect());
		if (renderer!=null) renderer.renderBackground(context,context.hasFocus());

		AtomicReference<IFixedComponent> highest=new AtomicReference<IFixedComponent>(null);
		AtomicReference<IFixedComponent> first=new AtomicReference<IFixedComponent>(null);
		doContextlessLoop(component->{
			if (first.get()==null) first.set(component);
			Context subContext=getSubContext(context,component,true,true);
			component.getHeight(subContext);
			if (subContext.isHovered() && highest.get()==null) highest.set(component);
		});

		AtomicBoolean highestReached=new AtomicBoolean(false);
		if (highest.get()==null) highestReached.set(true);
		AtomicReference<IFixedComponent> focusComponent=new AtomicReference<IFixedComponent>(null);
		super.doContextlessLoop(component->{

			if (component==highest.get()) highestReached.set(true);

			Context subContext=getSubContext(context,component,component==first.get(),highestReached.get());
			component.render(subContext);

			if (subContext.focusReleased()) context.releaseFocus();
			else if (subContext.foucsRequested()) {
				focusComponent.set(component);
				context.requestFocus();
			}

			if (subContext.isHovered() && subContext.getDescription()!=null) context.setDescription(new Description(subContext.getDescription(),subContext.getRect()));

			for (PopupPair popup: popups) {
				popup.popup.setPosition(context.getInterface(),popup.rect,subContext.getRect(),popup.positioner);
				if (!popup.visible.isOn()) popup.visible.toggle();
				if (popup.popup instanceof IFixedComponent) focusComponent.set((IFixedComponent)popup.popup);
			}
			popups.clear();
		});

		if (focusComponent.get()!=null) {
			if (removeComponent(focusComponent.get())) addComponent(focusComponent.get());
		}

		if (context.getDescription()==null && label.getDescription()!=null) context.setDescription(new Description(context.getRect(),label.getDescription()));

		if (clip) context.getInterface().restore();
	}

	@Override
	protected void doContextlessLoop (Consumer<IFixedComponent> function) {
		List<ComponentState> components=new ArrayList<ComponentState>();
		for (ComponentState state: this.components) components.add(state);
		for (ComponentState state: components) state.update();
		for (int i=components.size()-1;i>=0;i--) {
			ComponentState state=components.get(i);
			if (state.lastVisible()) function.accept(state.component);
		}
	}

	@Override
	protected void doContextSensitiveLoop (Context context, ContextSensitiveConsumer<IFixedComponent> function) {

		context.setHeight(getHeight());

		AtomicBoolean highest=new AtomicBoolean(true);
		AtomicBoolean first=new AtomicBoolean(true);
		AtomicReference<IFixedComponent> focusComponent=new AtomicReference<IFixedComponent>(null);
		doContextlessLoop(component->{

			Context subContext=getSubContext(context,component,first.get(),highest.get());
			first.set(false);
			function.accept(subContext,component);

			if (subContext.focusReleased()) context.releaseFocus();
			else if (subContext.foucsRequested()) {
				focusComponent.set(component);
				context.requestFocus();
			}

			if (subContext.isHovered()) highest.set(false);

			for (PopupPair popup: popups) {
				popup.popup.setPosition(context.getInterface(),popup.rect,subContext.getRect(),popup.positioner);
				if (!popup.visible.isOn()) popup.visible.toggle();
				if (popup.popup instanceof IFixedComponent) focusComponent.set((IFixedComponent)popup.popup);
			}
			popups.clear();
		});

		if (focusComponent.get()!=null) {
			ComponentState focusState=components.stream().filter(state->state.component==focusComponent.get()).findFirst().orElse(null);
			if (focusState!=null) {
				components.remove(focusState);
				components.add(focusState);
			}
		}
	}

	protected Context getSubContext (Context context, IFixedComponent component, boolean focus, boolean highest) {
		Context subContext=new Context(context,component.getWidth(context.getInterface()),component.getPosition(context.getInterface()),context.hasFocus()&&focus,highest);
		subContext.setPopupDisplayer(this);
		return subContext;
	}

	public void saveConfig (IInterface inter, IConfigList config) {
		config.begin(false);
		for (ComponentState state: components) {
			if (state.component.savesState()) {
				IPanelConfig cf=config.addPanel(state.component.getConfigName());
				if (cf!=null) state.component.saveConfig(inter,cf);
			}
		};
		config.end(false);
	}

	public void loadConfig (IInterface inter, IConfigList config) {
		config.begin(true);
		for (ComponentState state: components) {
			if (state.component.savesState()) {
				IPanelConfig cf=config.getPanel(state.component.getConfigName());
				if (cf!=null) state.component.loadConfig(inter,cf);
			}
		};
		config.end(true);
	}

	protected final class PopupPair {

		public final IPopup popup;

		public final Rectangle rect;

		public final IToggleable visible;

		public final IPopupPositioner positioner;

		public PopupPair (IPopup popup, Rectangle rect, IToggleable visible, IPopupPositioner positioner) {
			this.popup=popup;
			this.rect=rect;
			this.visible=visible;
			this.positioner=positioner;
		}
	}
}

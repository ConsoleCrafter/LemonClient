package com.lukflug.panelstudio.theme;

import java.awt.Color;
import java.awt.Rectangle;

import com.lukflug.panelstudio.base.IInterface;

public interface ITheme {

	public static final int NONE=0;

	public static final int CLOSE=1;

	public static final int MINIMIZE=2;

	public static final int ADD=3;

	public static final int LEFT=4;

	public static final int RIGHT=5;

	public static final int UP=6;

	public static final int DOWN=7;

	public void loadAssets (IInterface inter);

	public IDescriptionRenderer getDescriptionRenderer();

	public IContainerRenderer getContainerRenderer (int logicalLevel, int graphicalLevel, boolean horizontal);

	public <T> IPanelRenderer<T> getPanelRenderer (Class<T> type, int logicalLevel, int graphicalLevel);

	public <T> IScrollBarRenderer<T> getScrollBarRenderer (Class<T> type, int logicalLevel, int graphicalLevel);

	public <T> IEmptySpaceRenderer<T> getEmptySpaceRenderer (Class<T> type, int logicalLevel, int graphicalLevel, boolean container);

	public <T> IButtonRenderer<T> getButtonRenderer (Class<T> type, int logicalLevel, int graphicalLevel, boolean container);

	public IButtonRenderer<Void> getSmallButtonRenderer (int symbol, int logicalLevel, int graphicalLevel, boolean container);

	public IButtonRenderer<String> getKeybindRenderer (int logicalLevel, int graphicalLevel, boolean container);

	public ISliderRenderer getSliderRenderer (int logicalLevel, int graphicalLevel, boolean container);

	public IRadioRenderer getRadioRenderer (int logicalLevel, int graphicalLevel, boolean container);

	public IResizeBorderRenderer getResizeRenderer();

	public ITextFieldRenderer getTextRenderer (boolean embed, int logicalLevel, int graphicalLevel, boolean container);

	public ISwitchRenderer<Boolean> getToggleSwitchRenderer (int logicalLevel, int graphicalLevel, boolean container);

	public ISwitchRenderer<String> getCycleSwitchRenderer (int logicalLevel, int graphicalLevel, boolean container);

	public IColorPickerRenderer getColorPickerRenderer();

	public int getBaseHeight();

	public Color getMainColor (boolean focus, boolean active);

	public Color getBackgroundColor (boolean focus);

	public Color getFontColor (boolean focus);

	public void overrideMainColor (Color color);

	public void restoreMainColor();

	public static Color combineColors (Color main, Color opacity) {
		return new Color(main.getRed(),main.getGreen(),main.getBlue(),opacity.getAlpha());
	}

	public static void drawRect (IInterface inter, Rectangle rect, Color color) {
		inter.fillRect(new Rectangle(rect.x,rect.y,1,rect.height),color,color,color,color);
		inter.fillRect(new Rectangle(rect.x+1,rect.y,rect.width-2,1),color,color,color,color);
		inter.fillRect(new Rectangle(rect.x+rect.width-1,rect.y,1,rect.height),color,color,color,color);
		inter.fillRect(new Rectangle(rect.x+1,rect.y+rect.height-1,rect.width-2,1),color,color,color,color);
	}
}

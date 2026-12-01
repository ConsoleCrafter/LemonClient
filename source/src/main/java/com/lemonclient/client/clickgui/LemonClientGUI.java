package com.lemonclient.client.clickgui;
 import com.lemonclient.api.setting.Setting;
 import com.lemonclient.api.setting.SettingsManager;
 import com.lemonclient.api.setting.values.BooleanSetting;
 import com.lemonclient.api.setting.values.ColorSetting;
 import com.lemonclient.api.setting.values.DoubleSetting;
 import com.lemonclient.api.setting.values.IntegerSetting;
 import com.lemonclient.api.setting.values.ModeSetting;
 import com.lemonclient.api.setting.values.StringSetting;
 import com.lemonclient.api.util.font.FontUtil;
 import com.lemonclient.api.util.render.GSColor;
 import com.lemonclient.client.LemonClient;
 import com.lemonclient.client.module.Category;
 import com.lemonclient.client.module.Module;
 import com.lemonclient.client.module.ModuleManager;
 import com.lemonclient.client.module.modules.gui.ClickGuiModule;
 import com.lemonclient.client.module.modules.gui.ColorMain;
 import com.lukflug.panelstudio.base.Animation;
 import com.lukflug.panelstudio.base.Context;
 import com.lukflug.panelstudio.base.IBoolean;
 import com.lukflug.panelstudio.base.IInterface;
 import com.lukflug.panelstudio.base.IToggleable;
 import com.lukflug.panelstudio.base.SimpleToggleable;
 import com.lukflug.panelstudio.component.IComponent;
 import com.lukflug.panelstudio.component.IFixedComponent;
 import com.lukflug.panelstudio.component.IFixedComponentProxy;
 import com.lukflug.panelstudio.component.IScrollSize;
 import com.lukflug.panelstudio.container.IContainer;
 import com.lukflug.panelstudio.layout.CSGOLayout;
 import com.lukflug.panelstudio.layout.ChildUtil;
 import com.lukflug.panelstudio.layout.ComponentGenerator;
 import com.lukflug.panelstudio.layout.IComponentAdder;
 import com.lukflug.panelstudio.layout.PanelAdder;
 import com.lukflug.panelstudio.mc12.MinecraftGUI;
 import com.lukflug.panelstudio.popup.PopupTuple;
 import com.lukflug.panelstudio.setting.IBooleanSetting;
 import com.lukflug.panelstudio.setting.ICategory;
 import com.lukflug.panelstudio.setting.IColorSetting;
 import com.lukflug.panelstudio.setting.IKeybindSetting;
 import com.lukflug.panelstudio.setting.ILabeled;
 import com.lukflug.panelstudio.setting.IModule;
 import com.lukflug.panelstudio.setting.INumberSetting;
 import com.lukflug.panelstudio.setting.ISetting;
 import com.lukflug.panelstudio.setting.IStringSetting;
 import com.lukflug.panelstudio.setting.Labeled;
 import com.lukflug.panelstudio.theme.ITextFieldRenderer;
 import com.lukflug.panelstudio.theme.ITheme;
 import com.lukflug.panelstudio.theme.ThemeTuple;
 import com.lukflug.panelstudio.widget.ITextFieldKeys;
 import com.lukflug.panelstudio.widget.TextField;
 import java.awt.Color;
 import java.awt.Point;
 import java.awt.Rectangle;
 import java.util.Comparator;
 import java.util.function.BiFunction;
 import java.util.function.IntPredicate;
 import java.util.function.Supplier;
 import java.util.function.UnaryOperator;
 import java.util.stream.Stream;
 import net.minecraft.client.Minecraft;
 import net.minecraft.client.renderer.GlStateManager;
 import net.minecraft.client.renderer.RenderHelper;
 import net.minecraft.item.ItemStack;
 import org.lwjgl.input.Keyboard;
 import org.lwjgl.opengl.GL11;
 import net.minecraft.entity.EntityLivingBase;
 import com.lukflug.panelstudio.theme.IColorScheme;
 import com.lukflug.panelstudio.setting.IClient;
 import com.lukflug.panelstudio.mc12.MinecraftHUDGUI;
 import com.lukflug.panelstudio.hud.HUDGUI;
 import net.minecraft.util.text.TextFormatting;
 import net.minecraft.client.gui.inventory.GuiInventory;
 import java.util.Arrays;
 import com.lukflug.panelstudio.widget.ColorPickerComponent;
 import com.lukflug.panelstudio.setting.IEnumSetting;
 import com.lukflug.panelstudio.popup.PanelPositioner;
 import com.lukflug.panelstudio.popup.MousePositioner;
 import com.lukflug.panelstudio.popup.IPopupPositioner;
 import com.lukflug.panelstudio.popup.CenteredPositioner;
 import com.lukflug.panelstudio.layout.PanelLayout;
 import com.lukflug.panelstudio.layout.IComponentGenerator;
 import com.lukflug.panelstudio.component.IResizable;
 import com.lukflug.panelstudio.base.SettingsAnimation;
 import com.lemonclient.client.module.HUDModule;

 public class LemonClientGUI extends MinecraftHUDGUI {
   public static LemonClientGUI INSTANCE;
   public static final int WIDTH = 100;
   public static final int HEIGHT = 12;
   public static final int FONT_HEIGHT = 9;
   public static final int DISTANCE = 10;

   public LemonClientGUI() {
     INSTANCE = this;

     final ClickGuiModule clickGuiModule = (ClickGuiModule)ModuleManager.getModule(ClickGuiModule.class);
     final ColorMain colorMain = (ColorMain)ModuleManager.getModule(ColorMain.class);

     guiInterface = new MinecraftGUI.GUIInterface(true)
       {
         public void drawString(Point pos, int height, String s, Color c) {
           GlStateManager.func_179094_E();
           GlStateManager.func_179109_b(pos.x, pos.y, 0.0F);
           double scale = height / (FontUtil.getFontHeight(((Boolean)colorMain.customFont.getValue()).booleanValue()) + (((Boolean)colorMain.customFont.getValue()).booleanValue() ? 1 : 0));
           end(false);
           FontUtil.drawStringWithShadow(((Boolean)colorMain.customFont.getValue()).booleanValue(), s, 0, 0, new GSColor(c));
           begin(false);
           GlStateManager.func_179139_a(scale, scale, 1.0D);
           GlStateManager.func_179121_F();
         }

         public int getFontWidth(int height, String s) {
           double scale = height / (FontUtil.getFontHeight(((Boolean)colorMain.customFont.getValue()).booleanValue()) + (((Boolean)colorMain.customFont.getValue()).booleanValue() ? 1 : 0));
           return (int)Math.round(FontUtil.getStringWidth(((Boolean)colorMain.customFont.getValue()).booleanValue(), s) * scale);
         }

         public double getScreenWidth() {
           return super.getScreenWidth();
         }

         public double getScreenHeight() {
           return super.getScreenHeight();
         }

         public String getResourcePrefix() {
           return "lemonclient:gui/";
         }
       };
     this.clearTheme = (ITheme)new Theme(new GSColorScheme("clear", () -> Boolean.valueOf(true)), (Color)colorMain.Title.getValue(), (Color)colorMain.Enabled.getValue(), (Color)colorMain.Disabled.getValue(), (Color)colorMain.Background.getValue(), (Color)colorMain.Font.getValue(), (Color)colorMain.ScrollBar.getValue(), (Color)colorMain.Highlight.getValue(), () -> ((Boolean)clickGuiModule.gradient.getValue()).booleanValue(), 9, 3, 1, ": " + TextFormatting.GRAY);
     this.theme = this.clearTheme;

     client = () -> Arrays.stream(Category.values()).sorted(Comparator.comparing(Enum::toString)).map(category -> new ICategory() {
           public String getDisplayName() {
             return category.name();
           }

           public Stream<IModule> getModules() {
             return ModuleManager.getModulesInCategory(category).stream().map(module -> new IModule() {
                 public String getDisplayName() {
                   return module.getName();
                 }

                 public IToggleable isEnabled() {
                   return new IToggleable() {
                     public boolean isOn() { return module.isEnabled(); }
                     public void toggle() { module.toggle(); }
                   };
                 }

                 public Stream<ISetting<?>> getSettings() {
                   return SettingsManager.getSettingsForModule(module).stream().map(setting -> createSetting(setting));
                 }
               });
           }
         });

     final SimpleToggleable simpleToggleable1 = new SimpleToggleable(false);
     SimpleToggleable simpleToggleable2 = new SimpleToggleable(false)
       {
         public boolean isOn() {
           if (simpleToggleable1.isOn() && super.isOn()) return ((Boolean)clickGuiModule.showHUD.getValue()).booleanValue();
           return super.isOn();
         }
       };
     gui = new HUDGUI((IInterface)guiInterface, this.theme.getDescriptionRenderer(), (IPopupPositioner)new MousePositioner(new Point(10, 10)), (IToggleable)simpleToggleable1, (IToggleable)simpleToggleable2);
     final BiFunction<Context, Integer, Integer> scrollHeight = (context, componentHeight) -> ((String)clickGuiModule.scrolling.getValue()).equals("Screen") ? componentHeight : Integer.valueOf(Math.min(componentHeight.intValue(), Math.max(48, this.field_146295_m - (context.getPos()).y - 12)));

     Supplier<Animation> animation = () -> new SettingsAnimation(() -> clickGuiModule.animationSpeed.getValue(), () -> Long.valueOf(System.currentTimeMillis()));
     PopupTuple popupType = new PopupTuple((IPopupPositioner)new PanelPositioner(new Point(0, 0)), false, new IScrollSize()
         {
           public int getScrollHeight(Context context, int componentHeight) {
             return ((Integer)scrollHeight.apply(context, Integer.valueOf(componentHeight))).intValue();
           }
         });

     for (Module module : ModuleManager.getModules()) {
       if (module instanceof HUDModule) {
         ((HUDModule)module).populate(this.theme);
         gui.addHUDComponent(((HUDModule)module).getComponent(), new IToggleable()
             {
               public boolean isOn() {
                 return module.isEnabled();
               }

               public void toggle() {
                 module.toggle();
               }
             },  animation.get(), this.theme, 2);
       }
     }

     PanelAdder panelAdder1 = new PanelAdder(new IContainer<IFixedComponent>()
         {
           public boolean addComponent(final IFixedComponent component) {
             return LemonClientGUI.gui.addComponent((IFixedComponent)new IFixedComponentProxy<IFixedComponent>()
                 {
                   public void handleScroll(Context context, int diff) {
                     this.getComponent().handleScroll(context, diff);
                     if (((String)clickGuiModule.scrolling.getValue()).equals("Screen")) {
                       Point p = getPosition((IInterface)LemonClientGUI.guiInterface);
                       p.translate(0, -diff);
                       setPosition((IInterface)LemonClientGUI.guiInterface, p);
                     }
                   }

                   public IFixedComponent getComponent() {
                     return component;
                   }
                 });
           }

           public boolean addComponent(final IFixedComponent component, IBoolean visible) {
             return LemonClientGUI.gui.addComponent((IFixedComponent)new IFixedComponentProxy<IFixedComponent>()
                 {
                   public void handleScroll(Context context, int diff) {
                     this.getComponent().handleScroll(context, diff);
                     if (((String)clickGuiModule.scrolling.getValue()).equals("Screen")) {
                       Point p = getPosition((IInterface)LemonClientGUI.guiInterface);
                       p.translate(0, -diff);
                       setPosition((IInterface)LemonClientGUI.guiInterface, p);
                     }
                   }

                   public IFixedComponent getComponent() {
                     return component;
                   }
                 }, visible);
           }

           public boolean removeComponent(IFixedComponent component) {
             return LemonClientGUI.gui.removeComponent(component);
           }
         }, false, () -> !((Boolean)clickGuiModule.csgoLayout.getValue()).booleanValue(), title -> title)
       {
         protected IScrollSize getScrollSize(IResizable size) {
           return new IScrollSize()
             {
               public int getScrollHeight(Context context, int componentHeight) {
                 return ((Integer)scrollHeight.apply(context, Integer.valueOf(componentHeight))).intValue();
               }
             };
         }
       };
     ComponentGenerator componentGenerator = new ComponentGenerator(scancode -> (scancode == 211), character -> (character >= 32), new TextFieldKeys())
       {
         public IComponent getColorComponent(IColorSetting setting, Supplier<Animation> animation, IComponentAdder adder, ThemeTuple theme, int colorLevel, boolean isContainer) {
           return (IComponent)new ColorPickerComponent(setting, theme);
         }

         public IComponent getStringComponent(IStringSetting setting, Supplier<Animation> animation, IComponentAdder adder, ThemeTuple theme, int colorLevel, boolean isContainer) {
           return (IComponent)new TextField(setting, this.keys, 0, (IToggleable)new SimpleToggleable(false), theme.getTextRenderer(false, isContainer))
             {
               public boolean allowCharacter(char character) {
                 return (charFilter.test(character) && character != '');
               }
             };
         }
       };

     PanelLayout panelLayout = new PanelLayout(100, new Point(10, 10), 55, 22, animation, level -> ChildUtil.ChildMode.DOWN, level -> ChildUtil.ChildMode.DOWN, popupType);
     panelLayout.populateGUI((IComponentAdder)panelAdder1, (IComponentGenerator)componentGenerator, client, this.theme);

     PopupTuple colorPopup = new PopupTuple((IPopupPositioner)new CenteredPositioner(() -> new Rectangle(new Point(0, 0), guiInterface.getWindowSize())), true, new IScrollSize() {  });
     PanelAdder panelAdder2 = new PanelAdder((IContainer)gui, true, () -> ((Boolean)clickGuiModule.csgoLayout.getValue()).booleanValue(), title -> title);
     CSGOLayout cSGOLayout = new CSGOLayout((ILabeled)new Labeled("LemonClient", null, () -> true), new Point(100, 100), 480, 100, animation, "Enabled", true, true, 2, ChildUtil.ChildMode.DOWN, colorPopup)
       {
         public int getScrollHeight(Context context, int componentHeight) {
           return 320;
         }

         protected boolean isUpKey(int key) {
           return (key == 200);
         }

         protected boolean isDownKey(int key) {
           return (key == 208);
         }

         protected boolean isLeftKey(int key) {
           return (key == 203);
         }

         protected boolean isRightKey(int key) {
           return (key == 205);
         }
       };
     cSGOLayout.populateGUI((IComponentAdder)panelAdder2, (IComponentGenerator)componentGenerator, client, this.theme);
   }
   public static final int HUD_BORDER = 2; public static IClient client; public static MinecraftGUI.GUIInterface guiInterface; public static HUDGUI gui; private final ITheme theme; private ITheme clearTheme;

   protected HUDGUI getGUI() {
     return gui;
   }

   private ISetting<?> createSetting(final Setting<?> setting) {
     if (setting instanceof BooleanSetting)
       return (ISetting<?>)new IBooleanSetting()
         {
           public String getDisplayName() {
             return setting.getName();
           }

           public IBoolean isVisible() {
             return () -> setting.isVisible();
           }

           public void toggle() {
             ((BooleanSetting)setting).setValue(Boolean.valueOf(!((Boolean)((BooleanSetting)setting).getValue()).booleanValue()));
           }

           public boolean isOn() {
             return ((Boolean)((BooleanSetting)setting).getValue()).booleanValue();
           }

           public Stream<ISetting<?>> getSubSettings() {
             if (setting.getSubSettings().count() == 0L) return null;
             return setting.getSubSettings().map(subSetting -> LemonClientGUI.this.createSetting(subSetting));
           }
         };
     if (setting instanceof IntegerSetting)
       return (ISetting<?>)new INumberSetting()
         {
           public String getDisplayName() {
             return setting.getName();
           }

           public IBoolean isVisible() {
             return () -> setting.isVisible();
           }

           public double getNumber() {
             return ((Integer)((IntegerSetting)setting).getValue()).intValue();
           }

           public void setNumber(double value) {
             ((IntegerSetting)setting).setValue(Integer.valueOf((int)Math.round(value)));
           }

           public double getMaximumValue() {
             return ((IntegerSetting)setting).getMax();
           }

           public double getMinimumValue() {
             return ((IntegerSetting)setting).getMin();
           }

           public int getPrecision() {
             return 0;
           }

           public Stream<ISetting<?>> getSubSettings() {
             if (setting.getSubSettings().count() == 0L) return null;
             return setting.getSubSettings().map(subSetting -> LemonClientGUI.this.createSetting(subSetting));
           }
         };
     if (setting instanceof DoubleSetting)
       return (ISetting<?>)new INumberSetting()
         {
           public String getDisplayName() {
             return setting.getName();
           }

           public IBoolean isVisible() {
             return () -> setting.isVisible();
           }

           public double getNumber() {
             return ((Double)((DoubleSetting)setting).getValue()).doubleValue();
           }

           public void setNumber(double value) {
             ((DoubleSetting)setting).setValue(Double.valueOf(value));
           }

           public double getMaximumValue() {
             return ((DoubleSetting)setting).getMax();
           }

           public double getMinimumValue() {
             return ((DoubleSetting)setting).getMin();
           }

           public int getPrecision() {
             return 2;
           }

           public Stream<ISetting<?>> getSubSettings() {
             if (setting.getSubSettings().count() == 0L) return null;
             return setting.getSubSettings().map(subSetting -> LemonClientGUI.this.createSetting(subSetting));
           }
         };
     if (setting instanceof ModeSetting)
       return (ISetting<?>)new IEnumSetting()
         {
           private final ILabeled[] states = ((ModeSetting)setting).getModes().stream().map(mode -> (ILabeled)new Labeled(mode, null, () -> Boolean.valueOf(true))).toArray(ILabeled[]::new);

           public String getDisplayName() {
             return setting.getName();
           }

           public IBoolean isVisible() {
             return () -> setting.isVisible();
           }

           public void increment() {
             ((ModeSetting)setting).increment();
           }

           public void decrement() {
             ((ModeSetting)setting).decrement();
           }

           public String getValueName() {
             return (String)((ModeSetting)setting).getValue();
           }

           public int getValueIndex() {
             return ((ModeSetting)setting).getModes().indexOf(getValueName());
           }

           public void setValueIndex(int index) {
             ((ModeSetting)setting).setValue(((ModeSetting)setting).getModes().get(index));
           }

           public ILabeled[] getAllowedValues() {
             return this.states;
           }

           public Stream<ISetting<?>> getSubSettings() {
             if (setting.getSubSettings().count() == 0L) return null;
             return setting.getSubSettings().map(subSetting -> LemonClientGUI.this.createSetting(subSetting));
           }
         };
     if (setting instanceof ColorSetting)
       return (ISetting<?>)new IColorSetting()
         {
           public String getDisplayName() {
             return TextFormatting.BOLD + setting.getName();
           }

           public IBoolean isVisible() {
             return () -> setting.isVisible();
           }

           public Color getValue() {
             return (Color)((ColorSetting)setting).getValue();
           }

           public void setValue(Color value) {
             ((ColorSetting)setting).setValue(new GSColor(value));
           }

           public Color getColor() {
             return (Color)((ColorSetting)setting).getColor();
           }

           public boolean getRainbow() {
             return ((ColorSetting)setting).getRainbow();
           }

           public void setRainbow(boolean rainbow) {
             ((ColorSetting)setting).setRainbow(rainbow);
           }

           public boolean hasAlpha() {
             return ((ColorSetting)setting).alphaEnabled();
           }

           public boolean allowsRainbow() {
             return ((ColorSetting)setting).rainbowEnabled();
           }

           public boolean hasHSBModel() {
             return ((String)((ColorMain)ModuleManager.getModule(ColorMain.class)).colorModel.getValue()).equalsIgnoreCase("HSB");
           }

           public Stream<ISetting<?>> getSubSettings() {
             Stream<ISetting<?>> temp = setting.getSubSettings().map(subSetting -> LemonClientGUI.this.createSetting(subSetting));
             return Stream.concat(temp, (Stream)Stream.of(new IBooleanSetting()
                   {
                     public String getDisplayName() {
                       return "Sync Color";
                     }

                     public IBoolean isVisible() {
                       return () -> (setting != ((ColorMain)ModuleManager.getModule(ColorMain.class)).enabledColor);
                     }

                     public void toggle() {
                       ((ColorSetting)setting).setValue(((ColorMain)ModuleManager.getModule(ColorMain.class)).enabledColor.getColor());
                       ((ColorSetting)setting).setRainbow(((ColorMain)ModuleManager.getModule(ColorMain.class)).enabledColor.getRainbow());
                     }

                     public boolean isOn() {
                       return ((ColorMain)ModuleManager.getModule(ColorMain.class)).enabledColor.getColor().equals(((ColorSetting)setting).getColor());
                     }
                   }));
           }
         };
     if (setting instanceof StringSetting) {
       return (ISetting<?>)new IStringSetting()
         {
           public String getValue() {
             return ((StringSetting)setting).getText();
           }

           public void setValue(String string) {
             ((StringSetting)setting).setText(string);
           }

           public String getDisplayName() {
             return setting.getName();
           }
         };
     }
     return new ISetting<Void>()
       {
         public String getDisplayName() {
           return setting.getName();
         }

         public IBoolean isVisible() {
           return () -> setting.isVisible();
         }

         public Void getSettingState() {
           return null;
         }

         public Class<Void> getSettingClass() {
           return Void.class;
         }

         public Stream<ISetting<?>> getSubSettings() {
           if (setting.getSubSettings().count() == 0L) return null;
           return setting.getSubSettings().map(subSetting -> LemonClientGUI.this.createSetting(subSetting));
         }
       };
   }

   public static void renderItem(ItemStack item, Point pos) {
     LemonClient.INSTANCE.gameSenseGUI.getInterface().end(false);
     GlStateManager.func_179098_w();
     GlStateManager.func_179132_a(true);
     GL11.glPushAttrib(524288);
     GL11.glDisable(3089);
     GlStateManager.func_179086_m(256);
     GL11.glPopAttrib();
     GlStateManager.func_179126_j();
     GlStateManager.func_179118_c();
     GlStateManager.func_179094_E();
     (Minecraft.func_71410_x().func_175599_af()).field_77023_b = -150.0F;
     RenderHelper.func_74520_c();
     Minecraft.func_71410_x().func_175599_af().func_180450_b(item, pos.x, pos.y);
     Minecraft.func_71410_x().func_175599_af().func_175030_a((Minecraft.func_71410_x()).field_71466_p, item, pos.x, pos.y);
     RenderHelper.func_74518_a();
     (Minecraft.func_71410_x().func_175599_af()).field_77023_b = 0.0F;
     GlStateManager.func_179121_F();
     GlStateManager.func_179097_i();
     GlStateManager.func_179132_a(false);
     LemonClient.INSTANCE.gameSenseGUI.getInterface().begin(false);
   }

   public static void renderItemTest(ItemStack item, Point pos) {
     GlStateManager.func_179098_w();
     GlStateManager.func_179132_a(true);
     GL11.glPushAttrib(524288);
     GL11.glDisable(3089);
     GlStateManager.func_179086_m(256);
     GL11.glPopAttrib();
     GlStateManager.func_179126_j();
     GlStateManager.func_179118_c();
     GlStateManager.func_179094_E();
     (Minecraft.func_71410_x().func_175599_af()).field_77023_b = -150.0F;
     RenderHelper.func_74520_c();
     Minecraft.func_71410_x().func_175599_af().func_180450_b(item, pos.x, pos.y);
     Minecraft.func_71410_x().func_175599_af().func_175030_a((Minecraft.func_71410_x()).field_71466_p, item, pos.x, pos.y);
     RenderHelper.func_74518_a();
     (Minecraft.func_71410_x().func_175599_af()).field_77023_b = 0.0F;
     GlStateManager.func_179121_F();
     GlStateManager.func_179097_i();
     GlStateManager.func_179132_a(false);
   }

   public static void renderEntity(EntityLivingBase entity, Point pos, int scale) {
     LemonClient.INSTANCE.gameSenseGUI.getInterface().end(false);
     GlStateManager.func_179098_w();
     GlStateManager.func_179132_a(true);
     GL11.glPushAttrib(524288);
     GL11.glDisable(3089);
     GlStateManager.func_179086_m(256);
     GL11.glPopAttrib();
     GlStateManager.func_179126_j();
     GlStateManager.func_179118_c();
     GlStateManager.func_179094_E();
     GlStateManager.func_179131_c(1.0F, 1.0F, 1.0F, 1.0F);
     GuiInventory.func_147046_a(pos.x, pos.y, scale, 28.0F, 60.0F, entity);
     GlStateManager.func_179121_F();
     GlStateManager.func_179097_i();
     GlStateManager.func_179132_a(false);
     LemonClient.INSTANCE.gameSenseGUI.getInterface().begin(false);
   }

   protected MinecraftGUI.GUIInterface getInterface() {
     return guiInterface;
   }

   protected int getScrollSpeed() {
     return ((Integer)((ClickGuiModule)ModuleManager.getModule(ClickGuiModule.class)).scrollSpeed.getValue()).intValue();
   }

   private static final class GSColorScheme
     implements IColorScheme {
     private final String configName;
     private final Supplier<Boolean> isVisible;

     public GSColorScheme(String configName, Supplier<Boolean> isVisible) {
       this.configName = configName;
       this.isVisible = isVisible;
     }

     public void createSetting(ITheme theme, String name, String description, boolean hasAlpha, boolean allowsRainbow, Color color, boolean rainbow) {}

     public Color getColor(String name) {
       return new Color(255, 255, 255);
     }
   }

   public void refresh() {
     ClickGuiModule clickGuiModule = (ClickGuiModule)ModuleManager.getModule(ClickGuiModule.class);
     ColorMain colorMain = (ColorMain)ModuleManager.getModule(ColorMain.class);
     this.clearTheme = (ITheme)new Theme(new GSColorScheme("clear", () -> Boolean.valueOf(true)), (Color)colorMain.Title.getValue(), (Color)colorMain.Enabled.getValue(), (Color)colorMain.Disabled.getValue(), (Color)colorMain.Background.getValue(), (Color)colorMain.Font.getValue(), (Color)colorMain.ScrollBar.getValue(), (Color)colorMain.Highlight.getValue(), () -> ((Boolean)clickGuiModule.gradient.getValue()).booleanValue(), 9, 3, 1, ": " + TextFormatting.GRAY);
   }
 }

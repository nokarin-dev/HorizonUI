package endorh.simpleconfig.core;

import com.brokenedtz.nekoui.NekoUI;
import endorh.simpleconfig.api.SimpleConfig;
import endorh.simpleconfig.api.SimpleConfigGUIManager;
import endorh.simpleconfig.api.SimpleConfigTextUtil;
import endorh.simpleconfig.api.SimpleConfig.Type;
import endorh.simpleconfig.api.ui.icon.SimpleConfigIcons.Buttons;
import endorh.simpleconfig.config.ServerConfig;
import endorh.simpleconfig.config.ClientConfig.OptionsButtonBehaviour;
import endorh.simpleconfig.config.CommonConfig.menu;
import endorh.simpleconfig.config.ServerConfig.permissions;
import endorh.simpleconfig.ui.api.ConfigScreenBuilder;
import endorh.simpleconfig.ui.api.IDialogCapableScreen;
import endorh.simpleconfig.ui.gui.AbstractConfigScreen;
import endorh.simpleconfig.ui.gui.DialogScreen;
import endorh.simpleconfig.ui.gui.InfoDialog;
import endorh.simpleconfig.ui.gui.widget.MultiFunctionImageButton;
import endorh.simpleconfig.ui.gui.widget.MultiFunctionImageButton.ButtonAction;
import endorh.simpleconfig.ui.hotkey.ConfigHotKey;
import endorh.simpleconfig.ui.hotkey.HotKeyListDialog;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.OptionsScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.client.gui.ModListScreen;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@OnlyIn(Dist.CLIENT)
@EventBusSubscriber(
        value = {Dist.CLIENT},
        modid = NekoUI.MOD_ID
)
public final class ConfigGUIManagerImpl implements ConfigGUIManager {
    private static final Logger LOGGER = LogManager.getLogger();
    public static final SimpleConfigGUIManagerImpl INSTANCE = new SimpleConfigGUIManagerImpl();
    private static final String MINECRAFT_MOD_ID = "minecraft";
    private final Map<String, Map<SimpleConfig.Type, SimpleConfigImpl>> modConfigs = Collections.synchronizedMap(new HashMap());
    private final Map<String, AbstractConfigScreen> activeScreens = new HashMap();
    private boolean addButton = false;
    private boolean autoAddedButton = false;
    private Comparator<SimpleConfigImpl> typeOrder = Comparator.comparing(SimpleConfigImpl::getType);
    private ResourceLocation defaultBackground = new ResourceLocation("textures/block/oak_planks.png");
    private int guiSession;
    private final Map<String, Integer> guiSessions = new HashMap();
    private final Map<String, ConfigScreenBuilder.IConfigScreenGUIState> guiStates = new HashMap();
    private Button lastOptionsButton = null;

    private SimpleConfigGUIManagerImpl() {
    }

    @Internal
    public int getGuiSession() {
        return this.guiSession;
    }

    public void setAddButton(boolean add) {
        this.addButton = add;
        this.autoAddedButton = true;
    }

    @Internal
    public boolean hasConfigGUI(String modId) {
        return this.modConfigs.containsKey(modId);
    }

    protected void registerConfig(SimpleConfigImpl config) {
        String modId = config.getModId();
        ModContainer container = config.getModContainer();
        Optional<BiFunction<Minecraft, Screen, Screen>> ext = ConfigScreenHandler.getScreenFactoryFor(container.getModInfo());
        if (!config.isWrapper() || menu.shouldWrapConfig(modId) && (!ext.isPresent() || ext.get() instanceof SimpleConfigGuiFactory || menu.shouldReplaceMenu(modId))) {
            if (!this.autoAddedButton) {
                this.autoAddedButton = this.addButton = true;
            }

            if (!this.modConfigs.containsKey(modId)) {
                ((Map)this.modConfigs.computeIfAbsent(modId, (s) -> {
                    return Collections.synchronizedMap(new HashMap());
                })).put(config.getType(), config);
                container.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class, () -> {
                    return new ConfigScreenHandler.ConfigScreenFactory(new SimpleConfigGuiFactory(modId));
                });
            } else {
                ((Map)this.modConfigs.get(modId)).put(config.getType(), config);
            }

        }
    }

    private void reRegisterMenus() {
        ModList.get().forEachModContainer((modId, container) -> {
            if (this.modConfigs.containsKey(modId)) {
                container.getCustomExtension(ConfigScreenHandler.ConfigScreenFactory.class).ifPresent((f) -> {
                    if (!(f.screenFunction() instanceof SimpleConfigGuiFactory)) {
                        container.registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class, () -> {
                            return new ConfigScreenHandler.ConfigScreenFactory(new SimpleConfigGuiFactory(modId));
                        });
                    }

                });
            }

        });
    }

    public Screen getNoServerDialogScreen(Screen parent) {
        return new DialogScreen(parent, InfoDialog.create(Component.m_237115_("simpleconfig.error.no_server.dialog.title"), SimpleConfigTextUtil.splitTtc("simpleconfig.error.no_server.dialog.body", new Object[0]), (d) -> {
            d.setConfirmText(Component.m_237115_("gui.ok"));
        }));
    }

    public Screen getConfigGUIForHotKey(String modId, IDialogCapableScreen parent, HotKeyListDialog hotKeyDialog, ConfigHotKey hotkey) {
        AbstractConfigScreen screen = (AbstractConfigScreen)this.activeScreens.get(modId);
        Screen parentScreen = (Screen)parent;
        if (screen != null) {
            int prevSession = this.guiSession;
            this.guiSession = (Integer)this.guiSessions.get(modId);
            screen.setEditedConfigHotKey(hotkey, (r) -> {
                screen.setEditedConfigHotKey((ConfigHotKey)null, (Consumer)null);
                Minecraft.m_91087_().m_91152_(parentScreen);
                if (hotKeyDialog != null) {
                    parent.addDialog(hotKeyDialog);
                }

                this.guiSession = prevSession;
            });
            return screen;
        } else {
            Map<SimpleConfig.Type, SimpleConfigImpl> configs = (Map)this.modConfigs.get(modId);
            if (configs != null && !configs.isEmpty()) {
                Minecraft mc = Minecraft.m_91087_();
                boolean hasPermission = mc.f_91074_ != null && ((ServerConfig.ConfigPermission)permissions.permissionFor(mc.f_91074_, modId).getLeft()).canView();
                List<SimpleConfigImpl> orderedConfigs = configs.values().stream().filter((c) -> {
                    return c.getType() != Type.SERVER || hasPermission;
                }).sorted(this.typeOrder).toList();
                if (orderedConfigs.isEmpty()) {
                    return this.getNoServerDialogScreen(parentScreen);
                } else {
                    ConfigScreenBuilder builder = ConfigScreenBuilder.create(modId).setParentScreen(parentScreen).setSavingRunnable(() -> {
                    }).setTitle(Component.m_237110_("simpleconfig.config.title", new Object[]{SimpleConfigImpl.getModNameOrId(modId)})).setDefaultBackgroundTexture(this.defaultBackground).setPreviousGUIState((ConfigScreenBuilder.IConfigScreenGUIState)this.guiStates.get(modId)).setEditedConfigHotKey(hotkey, (r) -> {
                        AbstractConfigScreen removed = (AbstractConfigScreen)this.activeScreens.remove(modId);
                        this.guiStates.put(modId, removed.saveConfigScreenGUIState());
                        this.guiSessions.remove(modId);
                        if (configs.containsKey(Type.COMMON) && !Minecraft.m_91087_().m_91090_() && hasPermission) {
                            (new SimpleConfigNetworkHandler.CSimpleConfigReleaseServerCommonConfigPacket(modId)).send();
                        }

                        Iterator var10 = orderedConfigs.iterator();

                        while(var10.hasNext()) {
                            SimpleConfigImpl c = (SimpleConfigImpl)var10.next();
                            c.removeGUI();
                        }

                        Minecraft.m_91087_().m_91152_(parentScreen);
                        if (hotKeyDialog != null) {
                            parent.addDialog(hotKeyDialog);
                        }

                    });
                    Iterator var12 = orderedConfigs.iterator();

                    while(var12.hasNext()) {
                        SimpleConfigImpl config = (SimpleConfigImpl)var12.next();
                        config.buildGUI(builder, false);
                    }

                    this.guiSessions.put(modId, ++this.guiSession);
                    AbstractConfigScreen gui = builder.build();
                    this.activeScreens.put(modId, gui);
                    Iterator var17 = orderedConfigs.iterator();

                    while(var17.hasNext()) {
                        SimpleConfigImpl config = (SimpleConfigImpl)var17.next();
                        config.setGUI(gui, (ConfigScreenBuilder.IConfigSnapshotHandler)null);
                    }

                    return gui;
                }
            } else {
                throw new IllegalArgumentException("No Simple Config GUI registered for mod id: \"" + modId + "\"");
            }
        }
    }

    public @Nullable Screen getConfigGUI(String modId, Screen parent) {
        Map<SimpleConfig.Type, SimpleConfigImpl> configs = (Map)this.modConfigs.get(modId);
        if (configs != null && !configs.isEmpty()) {
            Minecraft mc = Minecraft.m_91087_();
            boolean hasPermission = mc.f_91074_ != null && ((ServerConfig.ConfigPermission)permissions.permissionFor(mc.f_91074_, modId).getLeft()).canView();
            List<SimpleConfigImpl> orderedConfigs = configs.values().stream().filter((c) -> {
                return c.getType() != Type.SERVER || hasPermission;
            }).sorted(this.typeOrder).toList();
            if (orderedConfigs.isEmpty()) {
                return this.getNoServerDialogScreen(parent);
            } else {
                SimpleConfigSnapshotHandler handler = new SimpleConfigSnapshotHandler(configs);
                ConfigScreenBuilder builder = ConfigScreenBuilder.create(modId).setParentScreen(parent).setSavingRunnable(() -> {
                    Iterator var1 = orderedConfigs.iterator();

                    while(var1.hasNext()) {
                        SimpleConfigImpl c = (SimpleConfigImpl)var1.next();
                        if (c.isDirty()) {
                            c.save();
                        }
                    }

                }).setPreviousGUIState((ConfigScreenBuilder.IConfigScreenGUIState)this.guiStates.get(modId)).setClosingRunnable(() -> {
                    AbstractConfigScreen removed = (AbstractConfigScreen)this.activeScreens.remove(modId);
                    this.guiStates.put(modId, removed.saveConfigScreenGUIState());
                    if (configs.containsKey(Type.COMMON) && !Minecraft.m_91087_().m_91090_() && hasPermission) {
                        (new SimpleConfigNetworkHandler.CSimpleConfigReleaseServerCommonConfigPacket(modId)).send();
                    }

                    Iterator var6 = orderedConfigs.iterator();

                    while(var6.hasNext()) {
                        SimpleConfigImpl c = (SimpleConfigImpl)var6.next();
                        c.removeGUI();
                    }

                }).setTitle(Component.m_237110_("simpleconfig.config.title", new Object[]{SimpleConfigImpl.getModNameOrId(modId)})).setDefaultBackgroundTexture(this.defaultBackground).setSnapshotHandler(handler).setRemoteCommonConfigProvider(handler);
                Iterator var9 = orderedConfigs.iterator();

                while(var9.hasNext()) {
                    SimpleConfigImpl config = (SimpleConfigImpl)var9.next();
                    config.buildGUI(builder, false);
                    if (config.getType() == Type.COMMON && !Minecraft.m_91087_().m_91090_() && hasPermission) {
                        config.buildGUI(builder, true);
                    }
                }

                this.guiSessions.put(modId, ++this.guiSession);
                AbstractConfigScreen gui = builder.build();
                this.activeScreens.put(modId, gui);
                Iterator var13 = orderedConfigs.iterator();

                while(var13.hasNext()) {
                    SimpleConfigImpl config = (SimpleConfigImpl)var13.next();
                    config.setGUI(gui, handler);
                }

                return gui;
            }
        } else {
            throw new IllegalArgumentException("No Simple Config GUI registered for mod id: \"" + modId + "\"");
        }
    }

    public @Nullable Screen getConfigGUI(String modId) {
        return this.getConfigGUI(modId, Minecraft.m_91087_().f_91080_);
    }

    public void showConfigGUI(String modId) {
        Screen screen = this.getConfigGUI(modId);
        if (screen != null) {
            Minecraft.m_91087_().m_91152_(screen);
        }

    }

    public void showConfigGUIForHotKey(String modId, IDialogCapableScreen parent, HotKeyListDialog hotKeyDialog, ConfigHotKey hotKey) {
        Minecraft.m_91087_().m_91152_(this.getConfigGUIForHotKey(modId, parent, hotKeyDialog, hotKey));
    }

    public void showModListGUI() {
        Minecraft mc = Minecraft.m_91087_();
        mc.m_91152_(new ModListScreen(mc.f_91080_));
    }

    public void showConfigHotkeysGUI() {
        Minecraft mc = Minecraft.m_91087_();
        mc.m_91152_(new DialogScreen(mc.f_91080_, new HotKeyListDialog((String)null)));
    }

    public static Optional<Button> getOptionsButton(Screen gui, List<GuiEventListener> widgets, boolean checkDimensions) {
        int x = gui.f_96543_ / 2 - (gui instanceof TitleScreen ? 100 : 102);
        int y = gui instanceof TitleScreen ? gui.f_96544_ / 4 + 48 + 72 + 12 : gui.f_96544_ / 4 + 96 - 16;
        int width = 98;
        Optional<Button> opt = widgets.stream().filter((l) -> {
            return l instanceof Button;
        }).map((l) -> {
            return (Button)l;
        }).filter((b) -> {
            ComponentContents contents = b.m_6035_().m_214077_();
            boolean var10000;
            if (contents instanceof TranslatableContents tc) {
                if ("menu.options".equals(tc.m_237508_())) {
                    var10000 = true;
                    return var10000;
                }
            }

            var10000 = false;
            return var10000;
        }).findFirst().filter((b) -> {
            return !checkDimensions || b.m_252754_() == x && b.m_252907_() == y && b.m_5711_() == width;
        });
        if (opt.isEmpty()) {
            LOGGER.debug("Couldn't find options button in " + gui.getClass().getCanonicalName());
        }

        return opt;
    }

    public static record SimpleConfigGuiFactory(String modId) implements BiFunction<Minecraft, Screen, Screen> {
        public SimpleConfigGuiFactory(String modId) {
            this.modId = modId;
        }

        public Screen apply(Minecraft minecraft, Screen screen) {
            Screen gui = ConfigGUIManagerImpl.INSTANCE.getConfigGUI(this.modId, screen);
            return gui != null ? gui : screen;
        }

        public String modId() {
            return this.modId;
        }
    }

    @EventBusSubscriber(
            value = {Dist.CLIENT},
            bus = Bus.MOD,
            modid = NekoUI.MOD_ID
    )
    private static class ModEventSubscriber {
        private ModEventSubscriber() {
        }

        @SubscribeEvent(
                priority = EventPriority.LOWEST
        )
        public static void onLoadComplete(FMLLoadCompleteEvent event) {
            if (menu.prevent_external_menu_replacement) {
                ConfigGUIManagerImpl var10001 = ConfigGUIManagerImpl.INSTANCE;
                Objects.requireNonNull(var10001);
                event.enqueueWork(var10001::reRegisterMenus);
            }

        }
    }

    @EventBusSubscriber(
            value = {Dist.CLIENT},
            modid = NekoUI.MOD_ID
    )
    private static class EventSubscriber {
        private EventSubscriber() {
        }

        @SubscribeEvent
        public static void onGuiInit(ScreenEvent.Init.Post event) {
            if (SimpleConfigGUIManagerImpl.INSTANCE.addButton && endorh.simpleconfig.config.ClientConfig.menu.add_pause_menu_button || endorh.simpleconfig.config.ClientConfig.menu.options_button_behaviour != OptionsButtonBehaviour.DEFAULT) {
                Screen gui = event.getScreen();
                boolean hasMinecraftOptionsGui = SimpleConfigGUIManagerImpl.INSTANCE.hasConfigGUI("minecraft");
                if (gui instanceof PauseScreen) {
                    if (hasMinecraftOptionsGui) {
                        SimpleConfigGUIManagerImpl.getOptionsButton(gui, event.getListenersList(), false).ifPresent((bx) -> {
                            SimpleConfigGUIManagerImpl.INSTANCE.lastOptionsButton = bx;
                        });
                    }

                    if (SimpleConfigGUIManagerImpl.INSTANCE.addButton && endorh.simpleconfig.config.ClientConfig.menu.add_pause_menu_button) {
                        int w = 20;
                        int h = 20;
                        int x;
                        int y;
                        switch (endorh.simpleconfig.config.ClientConfig.menu.menu_button_position) {
                            case TOP_LEFT_CORNER:
                                x = 8;
                                y = 8;
                                break;
                            case TOP_RIGHT_CORNER:
                                x = gui.f_96543_ - 28;
                                y = 8;
                                break;
                            case BOTTOM_LEFT_CORNER:
                                x = 8;
                                y = gui.f_96544_ - 28;
                                break;
                            case BOTTOM_RIGHT_CORNER:
                                x = gui.f_96543_ - 28;
                                y = gui.f_96544_ - 28;
                                break;
                            case SPLIT_OPTIONS_BUTTON:
                                Optional<Button> opt = SimpleConfigGUIManagerImpl.getOptionsButton(gui, event.getListenersList(), true);
                                if (opt.isPresent()) {
                                    Button options = (Button)opt.get();
                                    options.m_93674_(options.m_5711_() - 20 - 4);
                                    x = gui.f_96543_ / 2 - 102 + 98 - 20;
                                    y = gui.f_96544_ / 4 + 96 - 16;
                                    break;
                                }
                            case LEFT_OF_OPTIONS_BUTTON:
                            default:
                                x = gui.f_96543_ / 2 - 102 - w - 4;
                                y = gui.f_96544_ / 4 + 96 - 16;
                        }

                        Button modOptions = new ImageButton(x, y, w, h, 0, 0, 20, new ResourceLocation("simpleconfig", "textures/gui/simpleconfig/menu.png"), 32, 64, (p) -> {
                            SimpleConfigGUIManagerImpl.INSTANCE.showModListGUI();
                        });
                        event.addListener(modOptions);
                    }
                } else if (gui instanceof TitleScreen && hasMinecraftOptionsGui) {
                    SimpleConfigGUIManagerImpl.getOptionsButton(gui, event.getListenersList(), false).ifPresent((bx) -> {
                        SimpleConfigGUIManagerImpl.INSTANCE.lastOptionsButton = bx;
                    });
                } else if (gui instanceof OptionsScreen) {
                    OptionsScreen os = (OptionsScreen)gui;
                    if (SimpleConfigGUIManagerImpl.INSTANCE.addButton && endorh.simpleconfig.config.ClientConfig.menu.add_options_menu_button && hasMinecraftOptionsGui) {
                        MultiFunctionImageButton b = MultiFunctionImageButton.of(Buttons.GEAR, ButtonAction.of(() -> {
                            Minecraft.m_91087_().m_91152_(SimpleConfigGUIManagerImpl.INSTANCE.getConfigGUI("minecraft", gui));
                        }).tooltip(SimpleConfigTextUtil.splitTtc("simpleconfig.ui.edit_with_simpleconfig", new Object[0])));
                        switch (endorh.simpleconfig.config.ClientConfig.menu.options_menu_button_position) {
                            case TOP_LEFT_CORNER -> b.m_264152_(8, 8);
                            case TOP_RIGHT_CORNER -> b.m_264152_(gui.f_96543_ - b.m_5711_() - 8, 8);
                            case BOTTOM_LEFT_CORNER -> b.m_264152_(8, gui.f_96544_ - b.m_93694_() - 8);
                            case BOTTOM_RIGHT_CORNER -> b.m_264152_(gui.f_96543_ - b.m_5711_() - 8, gui.f_96544_ - b.m_93694_() - 8);
                        }

                        event.addListener(b);
                    }
                }

            }
        }

        @SubscribeEvent
        public static void onButtonClick(ScreenEvent.MouseButtonPressed.Pre event) {
            if (endorh.simpleconfig.config.ClientConfig.menu.options_button_behaviour != OptionsButtonBehaviour.DEFAULT && SimpleConfigGUIManagerImpl.INSTANCE.lastOptionsButton != null) {
                Screen screen = Minecraft.m_91087_().f_91080_;
                if ((screen instanceof PauseScreen || screen instanceof TitleScreen) && SimpleConfigGUIManagerImpl.INSTANCE.lastOptionsButton.m_5953_(event.getMouseX(), event.getMouseY())) {
                    if (endorh.simpleconfig.config.ClientConfig.menu.options_button_behaviour == OptionsButtonBehaviour.MAIN_CLICK) {
                        if (event.getButton() == 1 || Screen.m_96638_()) {
                            return;
                        }
                    } else if (event.getButton() != 1 && !Screen.m_96638_()) {
                        return;
                    }

                    if (SimpleConfigGUIManagerImpl.INSTANCE.hasConfigGUI("minecraft")) {
                        SimpleConfigGUIManagerImpl.INSTANCE.showConfigGUI("minecraft");
                        event.setCanceled(true);
                    }
                }

            }
        }
    }
}

package br.com.mgs.ai.browser.engine;

import java.awt.BorderLayout;
import java.awt.event.KeyEvent;
import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.net.URI;
import java.util.Locale;
import java.util.EnumMap;
import java.util.Map;
import java.util.Vector;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.Set;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import me.friwi.jcefmaven.CefAppBuilder;
import org.cef.CefApp;
import org.cef.CefClient;
import org.cef.browser.CefBrowser;
import org.cef.browser.CefRequestContext;
import org.cef.handler.CefLifeSpanHandlerAdapter;
import org.cef.handler.CefLoadHandlerAdapter;
import org.cef.handler.CefRequestHandlerAdapter;
import org.cef.handler.CefResourceRequestHandlerAdapter;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public final class JcefBrowserEngine implements BrowserEngine {

    public enum ProbeEvent {
        BLOCKED_SUBFRAME,
        BLOCKED_REDIRECT,
        BLOCKED_FILE_SCHEME,
        BLOCKED_INLINE_SCHEME,
        BLOCKED_EXTERNAL_SCHEME,
        POPUP_DENIED,
        DOWNLOAD_DENIED,
        BLOCKED_BACKGROUND_HTTP,
        BLOCKED_WEBSOCKET,
        FILE_DIALOG_DENIED,
        DRAG_CANCELLED,
        CLIPBOARD_PASTE_CANCELLED,
        UNSAFE_SCHEME_OPENED
    }

    private final CefApp cefApp;
    private final CefClient cefClient;
    private final CefBrowser cefBrowser;
    private final JPanel component;
    private final NavigationPolicy policy;
    private final CountDownLatch blockedNavigation = new CountDownLatch(1);
    private final AtomicReference<URI> firstMainFrameUrl = new AtomicReference<>();
    private final CountDownLatch firstMainFrameLoad = new CountDownLatch(1);
    private final Map<ProbeEvent, CountDownLatch> probeEvents = new EnumMap<>(ProbeEvent.class);
    private final Set<ProbeEvent> observedProbeEvents = ConcurrentHashMap.newKeySet();
    private final Map<String, String> mediaPermissionEvidence;

    public JcefBrowserEngine(NavigationPolicy policy) throws Exception {
        this.policy = policy;
        for (ProbeEvent event : ProbeEvent.values()) {
            probeEvents.put(event, new CountDownLatch(1));
        }
        CefAppBuilder builder = new CefAppBuilder();
        builder.setInstallDir(new File("jcef-install"));
        if (Boolean.getBoolean("browser.smoke")) {
            builder.addJcefArgs("--disable-popup-blocking");
        }
        boolean windowless = System.getProperty("os.name", "")
                .toLowerCase(Locale.ROOT).contains("linux");
        builder.getCefSettings().windowless_rendering_enabled = windowless;
        this.cefApp = builder.build();
        this.cefClient = cefApp.createClient();
        cefClient.addRequestHandler(new CefRequestHandlerAdapter() {
            @Override
            public boolean onBeforeBrowse(org.cef.browser.CefBrowser browser,
                                          org.cef.browser.CefFrame frame,
                                          org.cef.network.CefRequest request,
                                          boolean userGesture,
                                          boolean redirect) {
                try {
                    boolean denied = !JcefBrowserEngine.this.policy.allows(URI.create(request.getURL()));
                    if (denied) {
                        System.out.println("JCEF_NAVIGATION_BLOCKED: destino fora da política local.");
                        blockedNavigation.countDown();
                        if (redirect) {
                            observe(ProbeEvent.BLOCKED_REDIRECT);
                        } else if (!frame.isMain()) {
                            observe(ProbeEvent.BLOCKED_SUBFRAME);
                        } else if (!isHttpScheme(request.getURL())) {
                            observe(schemeEvent(request.getURL()));
                        }
                    }
                    return denied;
                } catch (RuntimeException exception) {
                    blockedNavigation.countDown();
                    observe(ProbeEvent.BLOCKED_EXTERNAL_SCHEME);
                    return true;
                }
            }

            @Override
            public boolean onOpenURLFromTab(CefBrowser browser, org.cef.browser.CefFrame frame,
                                            String targetUrl, boolean userGesture) {
                try {
                    boolean denied = !JcefBrowserEngine.this.policy.allows(URI.create(targetUrl));
                    if (denied) {
                        observe(isHttpScheme(targetUrl)
                                ? ProbeEvent.BLOCKED_REDIRECT : schemeEvent(targetUrl));
                    }
                    return denied;
                } catch (RuntimeException exception) {
                    observe(ProbeEvent.BLOCKED_EXTERNAL_SCHEME);
                    return true;
                }
            }

            @Override
            public org.cef.handler.CefResourceRequestHandler getResourceRequestHandler(
                    CefBrowser browser, org.cef.browser.CefFrame frame,
                    org.cef.network.CefRequest request, boolean isNavigation, boolean isDownload,
                    String requestInitiator, org.cef.misc.BoolRef disableDefaultHandling) {
                String address = request.getURL();
                if (isDownload) {
                    observe(ProbeEvent.DOWNLOAD_DENIED);
                    return cancelResource();
                }
                try {
                    URI resource = URI.create(address);
                    if ("ws".equalsIgnoreCase(resource.getScheme())
                            || "wss".equalsIgnoreCase(resource.getScheme())) {
                        observe(ProbeEvent.BLOCKED_WEBSOCKET);
                        return cancelResource();
                    }
                    if (!isHttpScheme(address) || !JcefBrowserEngine.this.policy.allows(resource)) {
                        observe(isHttpScheme(address) ? ProbeEvent.BLOCKED_BACKGROUND_HTTP
                                : schemeEvent(address));
                        return cancelResource();
                    }
                } catch (RuntimeException exception) {
                    observe(ProbeEvent.BLOCKED_BACKGROUND_HTTP);
                    return cancelResource();
                }
                return new CefResourceRequestHandlerAdapter() {
                    @Override
                    public void onProtocolExecution(CefBrowser protocolBrowser,
                                                    org.cef.browser.CefFrame protocolFrame,
                                                    org.cef.network.CefRequest protocolRequest,
                                                    org.cef.misc.BoolRef allowOsExecution) {
                        allowOsExecution.set(false);
                        observe(ProbeEvent.BLOCKED_EXTERNAL_SCHEME);
                    }
                };
            }

            private org.cef.handler.CefResourceRequestHandler cancelResource() {
                return new CefResourceRequestHandlerAdapter() {
                    @Override
                    public boolean onBeforeResourceLoad(CefBrowser browser,
                                                        org.cef.browser.CefFrame frame,
                                                        org.cef.network.CefRequest request) {
                        return true;
                    }

                    @Override
                    public void onProtocolExecution(CefBrowser browser,
                                                    org.cef.browser.CefFrame frame,
                                                    org.cef.network.CefRequest request,
                                                    org.cef.misc.BoolRef allowOsExecution) {
                        allowOsExecution.set(false);
                        observe(ProbeEvent.BLOCKED_EXTERNAL_SCHEME);
                    }
                };
            }
        });
        cefClient.addLifeSpanHandler(new CefLifeSpanHandlerAdapter() {
            @Override
            public boolean onBeforePopup(CefBrowser browser, org.cef.browser.CefFrame frame,
                                         String targetUrl, String targetFrameName) {
                observe(ProbeEvent.POPUP_DENIED);
                return true;
            }
        });
        cefClient.addDialogHandler(new org.cef.handler.CefDialogHandler() {
            @Override
            public boolean onFileDialog(CefBrowser browser,
                                        org.cef.handler.CefDialogHandler.FileDialogMode mode,
                                        String title, String defaultFilePath,
                                        Vector<String> acceptFilters, Vector<String> acceptExtensions,
                                        Vector<String> acceptDescriptions,
                                        org.cef.callback.CefFileDialogCallback callback) {
                observe(ProbeEvent.FILE_DIALOG_DENIED);
                callback.Cancel();
                return true;
            }
        });
        cefClient.addDragHandler((browser, dragData, mask) -> {
            observe(ProbeEvent.DRAG_CANCELLED);
            return true;
        });
        cefClient.addKeyboardHandler(new org.cef.handler.CefKeyboardHandler() {
            @Override
            public boolean onPreKeyEvent(CefBrowser browser,
                                         org.cef.handler.CefKeyboardHandler.CefKeyEvent event,
                                         org.cef.misc.BoolRef isKeyboardShortcut) {
                boolean paste = event.type == org.cef.handler.CefKeyboardHandler.CefKeyEvent.EventType.KEYEVENT_RAWKEYDOWN
                        && (((event.modifiers & 2) != 0 && event.windows_key_code == KeyEvent.VK_V)
                        || ((event.modifiers & 1) != 0 && event.windows_key_code == KeyEvent.VK_INSERT));
                if (paste) {
                    observe(ProbeEvent.CLIPBOARD_PASTE_CANCELLED);
                }
                return paste;
            }

            @Override
            public boolean onKeyEvent(CefBrowser browser,
                                      org.cef.handler.CefKeyboardHandler.CefKeyEvent event) {
                return false;
            }
        });
        cefClient.addLoadHandler(new CefLoadHandlerAdapter() {
            @Override
            public void onLoadStart(CefBrowser browser, org.cef.browser.CefFrame frame,
                                    org.cef.network.CefRequest.TransitionType transitionType) {
                try {
                    URI loaded = URI.create(frame.getURL());
                    if (isLocalOrInlineScheme(loaded)) {
                        observe(ProbeEvent.UNSAFE_SCHEME_OPENED);
                    }
                } catch (RuntimeException ignored) {
                    // A malformed URL is already denied by the navigation policy.
                }
            }

            @Override
            public void onLoadEnd(CefBrowser browser, org.cef.browser.CefFrame frame, int httpStatusCode) {
                if (frame.isMain()) {
                    try {
                        URI loadedUrl = URI.create(browser.getURL());
                        if (policy.allows(loadedUrl)
                                && firstMainFrameUrl.compareAndSet(null, loadedUrl)) {
                            System.out.println("JCEF_MAIN_FRAME_LOADED: página controlada local.");
                            firstMainFrameLoad.countDown();
                        }
                    } catch (RuntimeException ignored) {
                        // Unparseable and non-HTTP browser states are not proof of a loaded test page.
                    }
                }
            }
        });
        this.cefBrowser = cefClient.createBrowser("about:blank", windowless, false);
        if (SwingUtilities.isEventDispatchThread()) {
            this.cefBrowser.createImmediately();
        } else {
            SwingUtilities.invokeAndWait(this.cefBrowser::createImmediately);
        }
        this.mediaPermissionEvidence = configureMediaDenials();
        this.component = createSwingComponent(cefBrowser);
    }

    private static JPanel createSwingComponent(CefBrowser browser)
            throws InvocationTargetException, InterruptedException {
        if (SwingUtilities.isEventDispatchThread()) {
            JPanel panel = new JPanel(new BorderLayout());
            panel.add(browser.getUIComponent(), BorderLayout.CENTER);
            return panel;
        }
        AtomicReference<JPanel> panel = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            JPanel container = new JPanel(new BorderLayout());
            container.add(browser.getUIComponent(), BorderLayout.CENTER);
            panel.set(container);
        });
        return panel.get();
    }

    @Override
    public JPanel component() {
        return component;
    }

    @Override
    public EngineKind kind() {
        return EngineKind.JCEF;
    }

    @Override
    public NavigationResult navigate(URI destination) {
        if (!policy.allows(destination)) {
            return NavigationResult.denied(policy.describe(destination));
        }
        String address = destination.toASCIIString();
        SwingUtilities.invokeLater(() -> cefBrowser.loadURL(address));
        return NavigationResult.allowed("JCEF aceitou o destino pela política local.");
    }

    public URI awaitFirstMainFrameLoad(Duration timeout) throws InterruptedException {
        if (!firstMainFrameLoad.await(timeout.toMillis(), TimeUnit.MILLISECONDS)) {
            throw new IllegalStateException("JCEF não concluiu o carregamento da página local dentro do prazo. URL atual: "
                    + cefBrowser.getURL());
        }
        return firstMainFrameUrl.get();
    }

    public boolean awaitBlockedNavigation(Duration timeout) throws InterruptedException {
        return blockedNavigation.await(timeout.toMillis(), TimeUnit.MILLISECONDS);
    }

    public boolean awaitProbeEvent(ProbeEvent event, Duration timeout) throws InterruptedException {
        return probeEvents.get(event).await(timeout.toMillis(), TimeUnit.MILLISECONDS);
    }

    public boolean observed(ProbeEvent event) {
        return observedProbeEvents.contains(event);
    }

    public Map<String, String> mediaPermissionEvidence() {
        return mediaPermissionEvidence;
    }

    public boolean mediaCapturePreferencesBlocked() {
        return "configured".equals(mediaPermissionEvidence.get("camera"))
                && "configured".equals(mediaPermissionEvidence.get("microphone"));
    }

    public void requestMediaProbe() {
        cefBrowser.executeJavaScript("attemptMedia()", cefBrowser.getURL(), 0);
    }

    private static Map<String, String> configureMediaDenials()
            throws InvocationTargetException, InterruptedException {
        AtomicReference<Map<String, String>> evidence = new AtomicReference<>();
        SwingUtilities.invokeAndWait(() -> {
            CefRequestContext context = CefRequestContext.getGlobalContext();
            Map<String, String> outcomes = new java.util.LinkedHashMap<>();
            Map<String, String> preferences = Map.of(
                    "camera", "profile.default_content_setting_values.media_stream_camera",
                    "microphone", "profile.default_content_setting_values.media_stream_mic",
                    "screen", "profile.default_content_setting_values.display_capture");
            preferences.forEach((resource, preference) -> {
                if (!context.canSetPreference(preference)) {
                    outcomes.put(resource, "unsupported");
                    return;
                }
                String error = context.setPreference(preference, 2);
                outcomes.put(resource, error == null || error.isBlank() ? "configured" : "failed");
            });
            evidence.set(Map.copyOf(outcomes));
        });
        return evidence.get();
    }

    private void observe(ProbeEvent event) {
        observedProbeEvents.add(event);
        probeEvents.get(event).countDown();
    }

    private static boolean isHttpScheme(String address) {
        try {
            String scheme = URI.create(address).getScheme();
            return scheme != null && (scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"));
        } catch (RuntimeException exception) {
            return false;
        }
    }

    private static ProbeEvent schemeEvent(String address) {
        String scheme;
        try {
            scheme = URI.create(address).getScheme();
        } catch (RuntimeException exception) {
            return ProbeEvent.BLOCKED_EXTERNAL_SCHEME;
        }
        if (scheme == null) {
            return ProbeEvent.BLOCKED_EXTERNAL_SCHEME;
        }
        return switch (scheme.toLowerCase(Locale.ROOT)) {
            case "file" -> ProbeEvent.BLOCKED_FILE_SCHEME;
            case "data", "javascript" -> ProbeEvent.BLOCKED_INLINE_SCHEME;
            default -> ProbeEvent.BLOCKED_EXTERNAL_SCHEME;
        };
    }

    private static boolean isLocalOrInlineScheme(URI uri) {
        String scheme = uri.getScheme();
        return scheme != null && (scheme.equalsIgnoreCase("file") || scheme.equalsIgnoreCase("data"));
    }

    public String currentUrl() {
        return cefBrowser.getURL();
    }

    public void focusDownloadControl() {
        cefBrowser.setFocus(true);
        cefBrowser.executeJavaScript("document.querySelector('#download').focus()",
                cefBrowser.getURL(), 0);
    }

    @Override
    public void close() {
        cefApp.dispose();
    }
}

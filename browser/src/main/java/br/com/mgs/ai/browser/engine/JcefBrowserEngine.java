package br.com.mgs.ai.browser.engine;

import java.awt.BorderLayout;
import java.io.File;
import java.lang.reflect.InvocationTargetException;
import java.net.URI;
import java.util.Locale;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import me.friwi.jcefmaven.CefAppBuilder;
import org.cef.CefApp;
import org.cef.CefClient;
import org.cef.browser.CefBrowser;
import org.cef.handler.CefLoadHandlerAdapter;
import org.cef.handler.CefRequestHandlerAdapter;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

public final class JcefBrowserEngine implements BrowserEngine {

    private final CefApp cefApp;
    private final CefClient cefClient;
    private final CefBrowser cefBrowser;
    private final JPanel component;
    private final NavigationPolicy policy;
    private final CountDownLatch blockedNavigation = new CountDownLatch(1);
    private final AtomicReference<URI> firstMainFrameUrl = new AtomicReference<>();
    private final CountDownLatch firstMainFrameLoad = new CountDownLatch(1);

    public JcefBrowserEngine(NavigationPolicy policy) throws Exception {
        this.policy = policy;
        CefAppBuilder builder = new CefAppBuilder();
        builder.setInstallDir(new File("jcef-install"));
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
                    }
                    return denied;
                } catch (RuntimeException exception) {
                    blockedNavigation.countDown();
                    return true;
                }
            }
        });
        cefClient.addLoadHandler(new CefLoadHandlerAdapter() {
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

    public String currentUrl() {
        return cefBrowser.getURL();
    }

    @Override
    public void close() {
        cefApp.dispose();
    }
}

package br.com.mgs.ai.browser.engine;

import java.net.URI;
import javax.swing.JComponent;

public interface BrowserEngine extends AutoCloseable {

    JComponent component();

    EngineKind kind();

    NavigationResult navigate(URI destination);

    @Override
    void close();
}

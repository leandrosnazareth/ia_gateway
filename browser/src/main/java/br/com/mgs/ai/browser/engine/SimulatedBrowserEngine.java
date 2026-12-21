package br.com.mgs.ai.browser.engine;

import java.net.URI;
import javax.swing.JLabel;
import javax.swing.JPanel;

public final class SimulatedBrowserEngine implements BrowserEngine {

    private final NavigationPolicy policy;
    private final JPanel component = new JPanel();
    private final JLabel status = new JLabel("Motor SIMULADO — nenhum Chromium foi iniciado");

    public SimulatedBrowserEngine(NavigationPolicy policy) {
        this.policy = policy;
        component.add(status);
    }

    @Override
    public JPanel component() {
        return component;
    }

    @Override
    public EngineKind kind() {
        return EngineKind.SIMULATED;
    }

    @Override
    public NavigationResult navigate(URI destination) {
        if (!policy.allows(destination)) {
            status.setText("SIMULADO — navegação negada");
            return NavigationResult.denied("Destino fora da política local de teste.");
        }
        status.setText("SIMULADO — navegação permitida: " + destination);
        return NavigationResult.allowed("Permissão simulada; nenhum conteúdo web foi carregado.");
    }

    @Override
    public void close() {
        status.setText("SIMULADO — encerrado");
    }
}

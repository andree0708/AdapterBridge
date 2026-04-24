import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

@SuppressWarnings("serial")
class CentroEntretenimientoFrame extends JFrame {
    private static final Color FONDO = new Color(253, 245, 250);
    private static final Color PANEL = new Color(255, 250, 252);
    private static final Color BOTON = new Color(219, 180, 210);
    private static final Color TEXTO_TITULO = new Color(120, 80, 110);
    private static final Font FUENTE_TITULO = new Font("Segoe UI", Font.PLAIN, 12);
    private static final Font FUENTE_LABEL = new Font("Segoe UI", Font.PLAIN, 11);

    private final JComboBox<String> storageCombo;
    private final JButton connectBtn, disconnectBtn;
    private final DefaultListModel<String> filesModel;
    private final JList<String> filesList;
    private final JComboBox<String> contentTypeCombo, outputDeviceCombo;
    private final JSlider volumeSlider;
    private final JTextArea logArea;
    private final JLabel storageStatusLabel;
    private transient Storage currentStorage;

    public CentroEntretenimientoFrame() {
        setTitle("Centro de entretenimiento — Adapter y Bridge");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(620, 500);
        setLocationRelativeTo(null);
        getContentPane().setBackground(FONDO);

        storageCombo = new JComboBox<>(new String[] { "USB", "Tarjeta SD" });
        connectBtn = new JButton("Conectar");
        disconnectBtn = new JButton("Desconectar");
        filesModel = new DefaultListModel<>();
        filesList = new JList<>(filesModel);
        contentTypeCombo = new JComboBox<>(new String[] { "Música", "Película" });
        outputDeviceCombo = new JComboBox<>(new String[] { "Televisión", "Altavoces", "Auriculares" });
        volumeSlider = new JSlider(0, 100, 60);
        logArea = new JTextArea(8, 40);
        logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 10));
        storageStatusLabel = new JLabel("Sin dispositivo");

        aplicarEstiloBoton(connectBtn);
        aplicarEstiloBoton(disconnectBtn);

        JPanel main = new JPanel(new BorderLayout(12, 12));
        main.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        main.setBackground(FONDO);

        JPanel pAdapter = panelConTitulo("Almacenamiento (Adapter)", PANEL);
        JPanel pAdapterTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        pAdapterTop.setBackground(PANEL);
        pAdapterTop.add(etiqueta("Dispositivo:"));
        pAdapterTop.add(storageCombo);
        pAdapterTop.add(connectBtn);
        pAdapterTop.add(disconnectBtn);
        pAdapterTop.add(storageStatusLabel);
        pAdapter.add(pAdapterTop, BorderLayout.NORTH);
        JPanel pLista = new JPanel(new BorderLayout(4, 4));
        pLista.setBackground(PANEL);
        pLista.add(etiqueta("Archivos:"), BorderLayout.NORTH);
        pLista.add(new JScrollPane(filesList), BorderLayout.CENTER);
        pAdapter.add(pLista, BorderLayout.CENTER);
        main.add(pAdapter, BorderLayout.NORTH);

        JPanel pBridge = panelConTitulo("Reproducción (Bridge)", PANEL);
        JPanel pBridgeOpts = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        pBridgeOpts.setBackground(PANEL);
        pBridgeOpts.add(etiqueta("Contenido:"));
        pBridgeOpts.add(contentTypeCombo);
        pBridgeOpts.add(etiqueta("Salida:"));
        pBridgeOpts.add(outputDeviceCombo);
        pBridgeOpts.add(etiqueta("Volumen:"));
        volumeSlider.setPreferredSize(new Dimension(90, 26));
        pBridgeOpts.add(volumeSlider);
        JButton playBtn = new JButton("Reproducir");
        aplicarEstiloBoton(playBtn);
        pBridgeOpts.add(playBtn);
        pBridge.add(pBridgeOpts, BorderLayout.NORTH);
        main.add(pBridge, BorderLayout.CENTER);

        JPanel pLog = panelConTitulo("Log", PANEL);
        pLog.add(new JScrollPane(logArea), BorderLayout.CENTER);
        main.add(pLog, BorderLayout.SOUTH);

        connectBtn.addActionListener(new ActionListener() { @Override public void actionPerformed(ActionEvent e) { connectStorage(); } });
        disconnectBtn.addActionListener(new ActionListener() { @Override public void actionPerformed(ActionEvent e) { disconnectStorage(); } });
        playBtn.addActionListener(new ActionListener() { @Override public void actionPerformed(ActionEvent e) { playContent(); } });
        add(main);
    }

    private JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(FUENTE_LABEL);
        l.setForeground(TEXTO_TITULO);
        return l;
    }

    private JPanel panelConTitulo(String titulo, Color bg) {
        JPanel p = new JPanel(new BorderLayout(6, 6));
        p.setBackground(bg);
        p.setBorder(BorderFactory.createTitledBorder(BorderFactory.createLineBorder(new Color(230, 210, 225), 1), titulo, 0, 0, FUENTE_TITULO, TEXTO_TITULO));
        return p;
    }

    private void aplicarEstiloBoton(JButton b) {
        b.setBackground(BOTON);
        b.setForeground(Color.WHITE);
        b.setFont(FUENTE_LABEL);
        b.setFocusPainted(false);
    }

    private void log(String message) {
        logArea.append(message + "\n");
        logArea.setCaretPosition(logArea.getDocument().getLength());
    }

    private void connectStorage() {
        int idx = storageCombo.getSelectedIndex();
        if (idx < 0) return;
        String sel = storageCombo.getItemAt(idx);
        if (sel.startsWith("USB")) {
            currentStorage = new UsbAdapter(new Usb());
        } else {
            currentStorage = new SdCardAdapter(new SdCard());
        }
        boolean ok = currentStorage.connect();
        if (ok) {
            storageStatusLabel.setText("Conectado: " + currentStorage.getDeviceInfo());
            List<String> files = currentStorage.getAvailableFiles();
            filesModel.clear();
            for (String f : files) filesModel.addElement(f);
            log("Adapter: dispositivo conectado. " + currentStorage.getDeviceInfo());
            log("Archivos listados: " + files.size());
        } else {
            storageStatusLabel.setText("Error al conectar.");
            currentStorage = null;
            log("Adapter: fallo al conectar.");
        }
    }

    private void disconnectStorage() {
        if (currentStorage != null) {
            currentStorage.disconnect();
            log("Adapter: dispositivo desconectado.");
            storageStatusLabel.setText("Desconectado.");
            filesModel.clear();
            currentStorage = null;
        }
    }

    private void playContent() {
        int ctIdx = contentTypeCombo.getSelectedIndex();
        int outIdx = outputDeviceCombo.getSelectedIndex();
        if (ctIdx < 0 || outIdx < 0) return;
        String contentType = contentTypeCombo.getItemAt(ctIdx);
        String outputName = outputDeviceCombo.getItemAt(outIdx);
        OutputDevice out = null;
        if ("Televisión".equals(outputName)) out = new Television();
        else if ("Altavoces".equals(outputName)) out = new Speaker();
        else if ("Auriculares".equals(outputName)) out = new Headphones();
        if (out == null) return;
        out.setVolume(volumeSlider.getValue());
        Entertainment entertainment = "Música".equals(contentType)
            ? new Music(out, "Track desde almacenamiento", "mp3", 240)
            : new Movie(out, "Película desde almacenamiento", "1080p", 120);
        log("Bridge: " + entertainment.getContentInfo() + " → " + out.getDeviceName());
        entertainment.play();
        log("Bridge: reproducción ejecutada.");
    }
}
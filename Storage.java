import java.util.ArrayList;
import java.util.List;

interface Storage {
    boolean connect();
    List<String> getAvailableFiles();
    String getDeviceInfo();
    void disconnect();
}

class Usb {
    private boolean connected;
    private final String deviceId;
    private final long capacityBytes;
    private long usedBytes;
    private static final String[] LEGACY_USB_FILES = {
        "musica_01.mp3", "musica_02.mp3", "pelicula_aventura.mp4",
        "documento.pdf", "foto_vacaciones.jpg", "podcast_tech.mp3"
    };

    public Usb() {
        this.deviceId = "USB-" + Integer.toHexString(System.identityHashCode(this)).toUpperCase();
        this.capacityBytes = 16L * 1024 * 1024 * 1024;
        this.usedBytes = 8L * 1024 * 1024 * 1024;
        this.connected = false;
    }

    public void connectUsb() {
        if (connected) return;
        usedBytes = usedBytes + (long) (Math.random() * 1024 * 1024);
        if (usedBytes > capacityBytes) usedBytes = capacityBytes - 1024;
        connected = true;
    }

    public List<String> readUsbFiles() {
        List<String> raw = new ArrayList<>();
        if (!connected) return raw;
        for (String f : LEGACY_USB_FILES) raw.add("/usb/vol1/" + f);
        return raw;
    }

    public boolean isConnected() { return connected; }
    public String getDeviceId() { return deviceId; }
    public long getCapacityBytes() { return capacityBytes; }
    public long getUsedBytes() { return usedBytes; }
    public void disconnectUsb() { connected = false; }
}

class UsbAdapter implements Storage {
    private final Usb usbDevice;
    private static final String[] EXTENSIONES_MEDIA = { ".mp3", ".mp4", ".wav", ".mkv", ".avi" };

    public UsbAdapter(Usb usbDevice) { this.usbDevice = usbDevice; }

    @Override
    public boolean connect() {
        if (usbDevice == null) return false;
        usbDevice.connectUsb();
        boolean ok = usbDevice.isConnected();
        if (ok && (usbDevice.getCapacityBytes() - usbDevice.getUsedBytes()) < 1024 * 1024) return false;
        return ok;
    }

    @Override
    public List<String> getAvailableFiles() {
        List<String> raw = usbDevice.readUsbFiles();
        List<String> result = new ArrayList<>();
        for (String path : raw) {
            String nombre = path.substring(path.lastIndexOf('/') + 1);
            String ext = nombre.contains(".") ? nombre.substring(nombre.lastIndexOf('.')).toLowerCase() : "";
            for (String permitida : EXTENSIONES_MEDIA) {
                if (ext.equals(permitida)) { result.add(nombre); break; }
            }
        }
        result.sort(String::compareToIgnoreCase);
        return result;
    }

    @Override
    public String getDeviceInfo() {
        if (!usbDevice.isConnected()) return "Dispositivo USB no conectado.";
        long cap = usbDevice.getCapacityBytes();
        long used = usbDevice.getUsedBytes();
        double freeGB = (cap - used) / (1024.0 * 1024.0 * 1024.0);
        double usedPct = (used * 100.0) / cap;
        return String.format("USB [%s] | Libre: %.2f GB | Usado: %.1f%%", usbDevice.getDeviceId(), freeGB, usedPct);
    }

    @Override
    public void disconnect() { usbDevice.disconnectUsb(); }
}

class SdCard {
    private boolean mounted;
    private final String serialNumber;
    private final long totalSectors;
    private long usedSectors;
    private static final String[] SD_CONTENT = {
        "concierto_live.mp3", "documental_naturaleza.mp4", "audiolibro.mp3",
        "video_familiar.mkv", "playlist_rock.mp3"
    };

    public SdCard() {
        this.serialNumber = "SD-" + (int) (Math.random() * 99999);
        this.totalSectors = 32L * 1024 * 1024;
        this.usedSectors = 12L * 1024 * 1024;
        this.mounted = false;
    }

    public void mountSd() { if (!mounted) mounted = true; }

    public List<String> listSdEntries() {
        List<String> entries = new ArrayList<>();
        if (!mounted) return entries;
        for (String s : SD_CONTENT) entries.add("\\SD\\Media\\" + s);
        return entries;
    }

    public boolean isMounted() { return mounted; }
    public String getSerialNumber() { return serialNumber; }
    public long getTotalSectors() { return totalSectors; }
    public long getUsedSectors() { return usedSectors; }
    public long getFreeBytes() { return (totalSectors - usedSectors) * 512L; }
    public void unmountSd() { mounted = false; }
}

class SdCardAdapter implements Storage {
    private final SdCard sdCard;
    private static final String[] EXTENSIONES_MEDIA = { ".mp3", ".mp4", ".wav", ".mkv", ".avi" };

    public SdCardAdapter(SdCard sdCard) { this.sdCard = sdCard; }

    @Override
    public boolean connect() {
        if (sdCard == null) return false;
        sdCard.mountSd();
        return sdCard.isMounted() && sdCard.getFreeBytes() >= 1024 * 1024;
    }

    @Override
    public List<String> getAvailableFiles() {
        List<String> raw = sdCard.listSdEntries();
        List<String> result = new ArrayList<>();
        for (String path : raw) {
            String name = path.replace("\\", "/");
            String fileName = name.substring(name.lastIndexOf('/') + 1);
            String ext = fileName.contains(".") ? fileName.substring(fileName.lastIndexOf('.')).toLowerCase() : "";
            for (String extPerm : EXTENSIONES_MEDIA) {
                if (ext.equals(extPerm)) { result.add(fileName); break; }
            }
        }
        result.sort(String::compareToIgnoreCase);
        return result;
    }

    @Override
    public String getDeviceInfo() {
        if (!sdCard.isMounted()) return "Tarjeta SD no montada.";
        long free = sdCard.getFreeBytes();
        long totalBytes = sdCard.getTotalSectors() * 512L;
        double freeGB = free / (1024.0 * 1024.0 * 1024.0);
        double usedPct = ((totalBytes - free) * 100.0) / totalBytes;
        return String.format("SD [%s] | Libre: %.2f GB | Usado: %.1f%%", sdCard.getSerialNumber(), freeGB, usedPct);
    }

    @Override
    public void disconnect() { sdCard.unmountSd(); }
}
interface OutputDevice {
    void display(String contentType, String metadata);
    void setVolume(int level);
    String getDeviceName();
}

class Television implements OutputDevice {
    private int volume = 70;

    @Override
    public void display(String contentType, String metadata) {
        String modo = "movie".equalsIgnoreCase(contentType) ? "Video" : "Audio";
        System.out.println("[Televisión] " + modo + " | " + metadata + " | Vol: " + volume + "%");
    }

    @Override
    public void setVolume(int level) { volume = Math.max(0, Math.min(100, level)); }

    @Override
    public String getDeviceName() { return "Televisión"; }
}

class Speaker implements OutputDevice {
    private int volume = 50;

    @Override
    public void display(String contentType, String metadata) {
        System.out.println("[Altavoces] " + metadata + " | Vol: " + volume + "%");
    }

    @Override
    public void setVolume(int level) { volume = Math.max(0, Math.min(100, level)); }

    @Override
    public String getDeviceName() { return "Altavoces"; }
}

class Headphones implements OutputDevice {
    private int volume = 60;

    @Override
    public void display(String contentType, String metadata) {
        System.out.println("[Auriculares] " + metadata + " | Vol: " + volume + "%");
    }

    @Override
    public void setVolume(int level) { volume = Math.max(0, Math.min(100, level)); }

    @Override
    public String getDeviceName() { return "Auriculares"; }
}
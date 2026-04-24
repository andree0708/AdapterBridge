interface Entertainment {
    void play();
    String getContentInfo();
}

class Music implements Entertainment {
    private final OutputDevice outputDevice;
    private final String trackName;
    private final String format;
    private final int durationSeconds;

    public Music(OutputDevice outputDevice, String trackName, String format, int durationSeconds) {
        this.outputDevice = outputDevice;
        this.trackName = trackName != null && !trackName.isEmpty() ? trackName : "Sin título";
        this.format = format != null && !format.isEmpty() ? format : "mp3";
        this.durationSeconds = durationSeconds > 0 ? durationSeconds : 180;
    }

    @Override
    public void play() {
        String[] soportados = { "mp3", "wav", "flac", "aac" };
        String fmt = format.toLowerCase();
        for (String s : soportados) {
            if (fmt.equals(s)) {
                String metadata = String.format("%s | %s | %d s", trackName, format, durationSeconds);
                outputDevice.display("music", metadata);
                return;
            }
        }
    }

    @Override
    public String getContentInfo() { return "Música: " + trackName + " (" + format + ", " + durationSeconds + " s)"; }
}

class Movie implements Entertainment {
    private final OutputDevice outputDevice;
    private final String title;
    private final String resolution;
    private final int durationMinutes;

    public Movie(OutputDevice outputDevice, String title, String resolution, int durationMinutes) {
        this.outputDevice = outputDevice;
        this.title = title != null && !title.isEmpty() ? title : "Sin título";
        this.resolution = resolution != null && !resolution.isEmpty() ? resolution : "1080p";
        this.durationMinutes = durationMinutes > 0 ? durationMinutes : 90;
    }

    @Override
    public void play() {
        String[] resoluciones = { "720p", "1080p", "4k", "480p" };
        String res = resolution.toLowerCase();
        for (String r : resoluciones) {
            if (res.equals(r)) {
                String metadata = String.format("%s | %s | %d min", title, resolution, durationMinutes);
                outputDevice.display("movie", metadata);
                return;
            }
        }
    }

    @Override
    public String getContentInfo() { return "Película: " + title + " (" + resolution + ", " + durationMinutes + " min)"; }
}
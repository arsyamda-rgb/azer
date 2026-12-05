package dev.zenova.one.media;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.zenova.one.ZenovaOne;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

/**
 * Reads/controls the system "now playing" session through Windows' GlobalSystemMediaTransportControls
 * (the same API behind the Windows media overlay). Implemented with a PowerShell bridge so no native
 * code or extra dependency is needed. Windows only; on other OSes it stays inactive.
 * No audio is streamed by this mod.
 */
public final class MediaSession {
    public record State(boolean active, String title, String artist, String album, boolean playing,
                        double positionSec, double durationSec, long sampledAtMs) {
        public static final State NONE = new State(false, "", "", "", false, 0, 0, 0);

        /** Position extrapolated since the last poll while playing. */
        public double livePosition() {
            if (!playing) return positionSec;
            double p = positionSec + (System.currentTimeMillis() - sampledAtMs) / 1000.0;
            return durationSec > 0 ? Math.min(p, durationSec) : p;
        }
    }

    private static final String HEADER = """
        [Console]::OutputEncoding = [System.Text.Encoding]::UTF8
        Add-Type -AssemblyName System.Runtime.WindowsRuntime
        $asTask = ([System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object { $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1' })[0]
        Function Await($op, $type) { $t = $asTask.MakeGenericMethod($type).Invoke($null, @($op)); $t.Wait(-1) | Out-Null; $t.Result }
        [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager, Windows.Media.Control, ContentType=WindowsRuntime] | Out-Null
        $mgr = Await ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager]::RequestAsync()) ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager])
        """;

    private static final String POLL = HEADER + """
        while ($true) {
          try {
            $s = $mgr.GetCurrentSession()
            if ($s -eq $null) { Write-Output '{"active":false}' }
            else {
              $p = Await ($s.TryGetMediaPropertiesAsync()) ([Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties])
              $t = $s.GetTimelineProperties()
              $i = $s.GetPlaybackInfo()
              @{ active = $true; title = $p.Title; artist = $p.Artist; album = $p.AlbumTitle;
                 status = [string]$i.PlaybackStatus; pos = $t.Position.TotalSeconds;
                 dur = ($t.EndTime - $t.StartTime).TotalSeconds } | ConvertTo-Json -Compress | Write-Output
            }
          } catch { Write-Output '{"active":false}' }
          Start-Sleep -Milliseconds 1000
        }
        """;

    private static volatile State state = State.NONE;
    private static volatile boolean running;
    private static Process pollProcess;

    public static State state() { return state; }
    public static boolean supported() { return System.getProperty("os.name", "").toLowerCase().contains("win"); }

    public static void start() {
        if (!supported() || running) return;
        running = true;
        Thread t = new Thread(MediaSession::pollLoop, "Zenova-MediaSession");
        t.setDaemon(true);
        t.start();
    }

    public static void stop() {
        running = false;
        if (pollProcess != null) pollProcess.destroy();
    }

    private static ProcessBuilder powershell(String script) {
        String enc = Base64.getEncoder().encodeToString(script.getBytes(StandardCharsets.UTF_16LE));
        return new ProcessBuilder("powershell.exe", "-NoLogo", "-NoProfile", "-NonInteractive",
                "-ExecutionPolicy", "Bypass", "-EncodedCommand", enc).redirectErrorStream(true);
    }

    private static void pollLoop() {
        try {
            pollProcess = powershell(POLL).start();
            try (BufferedReader r = new BufferedReader(new InputStreamReader(pollProcess.getInputStream(), StandardCharsets.UTF_8))) {
                String line;
                while (running && (line = r.readLine()) != null) {
                    line = line.trim();
                    if (!line.startsWith("{")) continue;
                    try { state = parse(JsonParser.parseString(line).getAsJsonObject()); }
                    catch (Exception ignored) { }
                }
            }
        } catch (Exception e) {
            ZenovaOne.LOGGER.warn("Media session bridge unavailable: {}", e.toString());
        } finally {
            state = State.NONE;
            running = false;
        }
    }

    private static State parse(JsonObject o) {
        if (!o.has("active") || !o.get("active").getAsBoolean()) return State.NONE;
        double dur = o.has("dur") && !o.get("dur").isJsonNull() ? o.get("dur").getAsDouble() : 0;
        double pos = o.has("pos") && !o.get("pos").isJsonNull() ? o.get("pos").getAsDouble() : 0;
        return new State(true, str(o, "title"), str(o, "artist"), str(o, "album"),
                "Playing".equalsIgnoreCase(str(o, "status")), pos, Math.max(dur, 0), System.currentTimeMillis());
    }

    private static String str(JsonObject o, String k) {
        return o.has(k) && !o.get(k).isJsonNull() ? o.get(k).getAsString() : "";
    }

    private static void command(String method) {
        if (!supported()) return;
        Thread t = new Thread(() -> {
            try {
                String script = HEADER + "$s = $mgr.GetCurrentSession(); if ($s -ne $null) { Await ($s." + method + "()) ([bool]) | Out-Null }";
                Process p = powershell(script).start();
                p.getInputStream().transferTo(java.io.OutputStream.nullOutputStream());
                p.waitFor();
            } catch (Exception e) {
                ZenovaOne.LOGGER.warn("Media command {} failed: {}", method, e.toString());
            }
        }, "Zenova-MediaCmd");
        t.setDaemon(true);
        t.start();
    }

    public static void togglePlayPause() { command("TryTogglePlayPauseAsync"); }
    public static void next() { command("TrySkipNextAsync"); }
    public static void previous() { command("TrySkipPreviousAsync"); }
}

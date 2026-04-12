package net.ppekkungz.waypointwarp.client.ui;

public class ClientWaypoint {

    public final String name;

    public double fromX, fromY, fromZ;
    public double toX, toY, toZ;

    public float toYaw, toPitch;
    public double radius;

    public String fromDim;
    public String toDim;

    public String particleId;
    public String summonEntityId;
    public String soundId;
    public float soundVolume;
    public float soundPitch;
    public double summonDy;

    public ClientWaypoint(
            String name,
            double fromX, double fromY, double fromZ,
            double toX,   double toY,   double toZ,
            float toYaw,  float toPitch,
            double radius,
            String fromDim,  String toDim,
            String particleId, String summonEntityId,
            String soundId, float soundVolume, float soundPitch,
            double summonDy
    ) {
        this.name        = name;
        this.fromX = fromX; this.fromY = fromY; this.fromZ = fromZ;
        this.toX   = toX;   this.toY   = toY;   this.toZ   = toZ;
        this.toYaw = toYaw; this.toPitch = toPitch;
        this.radius      = radius;
        this.fromDim     = fromDim != null ? fromDim : "";
        this.toDim       = toDim   != null ? toDim   : "";
        this.particleId      = particleId      != null ? particleId      : "";
        this.summonEntityId  = summonEntityId  != null ? summonEntityId  : "";
        this.soundId         = soundId         != null ? soundId         : "";
        this.soundVolume = soundVolume;
        this.soundPitch  = soundPitch;
        this.summonDy    = summonDy;
    }

    public String fmtFrom() {
        return "%.1f, %.1f, %.1f".formatted(fromX, fromY, fromZ);
    }

    public String fmtTo() {
        return "%.1f, %.1f, %.1f".formatted(toX, toY, toZ);
    }
}
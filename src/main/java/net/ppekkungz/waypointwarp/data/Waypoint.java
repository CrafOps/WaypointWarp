package net.ppekkungz.waypointwarp.data;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public class Waypoint {

    private final String name;

    private Vec3d pos1;
    private Vec3d pos2;

    private double radius;

    private String particleId;
    private String summonEntityId;
    private double summonDy;

    // DIMENSIONS
    private Identifier fromDimension;
    private Identifier toDimension;

    // SOUND
    private String soundId;
    private float soundVolume;
    private float soundPitch;

    private float toYaw;
    private float toPitch;

    // =====================================================
    // CONSTRUCTOR (FULL)
    // =====================================================
    public Waypoint(
            String name,
            Vec3d pos1,
            Vec3d pos2,
            double radius,
            String particleId,
            String summonEntityId,
            double summonDy,
            Identifier fromDimension,
            Identifier toDimension,
            String soundId,
            float soundVolume,
            float soundPitch,
            float toYaw,
            float toPitch
    ) {
        this.name = name;
        this.pos1 = pos1;
        this.pos2 = pos2;
        this.radius = Math.max(0.1, radius); // prevent invalid radius

        this.particleId = particleId;
        this.summonEntityId = summonEntityId;
        this.summonDy = summonDy;

        this.fromDimension = fromDimension;
        this.toDimension = toDimension;

        this.soundId = soundId;
        this.soundVolume = soundVolume;
        this.soundPitch = soundPitch;

        this.toYaw = toYaw;
        this.toPitch = toPitch;
    }

    // =====================================================
    // GETTERS
    // =====================================================
    public String getName() { return name; }
    public Vec3d getPos1() { return pos1; }
    public Vec3d getPos2() { return pos2; }
    public double getRadius() { return radius; }

    public String getParticleId() { return particleId; }
    public String getSummonEntityId() { return summonEntityId; }
    public double getSummonDy() { return summonDy; }

    public Identifier getFromDimension() { return fromDimension; }
    public Identifier getToDimension() { return toDimension; }

    public String getSoundId() { return soundId; }
    public float getSoundVolume() { return soundVolume; }
    public float getSoundPitch() { return soundPitch; }

    public float getToYaw() { return toYaw; }
    public float getToPitch() { return toPitch; }

    public void setToYaw(float yaw) { this.toYaw = yaw; }
    public void setToPitch(float pitch) { this.toPitch = pitch; }

    // =====================================================
    // SETTERS
    // =====================================================
    public void setPos1(Vec3d pos) { this.pos1 = pos; }
    public void setPos2(Vec3d pos) { this.pos2 = pos; }
    public void setRadius(double radius) { this.radius = Math.max(0.1, radius); }

    public void setParticleId(String id) { this.particleId = id; }
    public void setSummonEntityId(String id) { this.summonEntityId = id; }
    public void setSummonDy(double dy) { this.summonDy = dy; }

    public void setFromDimension(Identifier id) { this.fromDimension = id; }
    public void setToDimension(Identifier id) { this.toDimension = id; }

    public void setSoundId(String id) { this.soundId = id; }
    public void setSoundVolume(float v) { this.soundVolume = v; }
    public void setSoundPitch(float p) { this.soundPitch = p; }

    // =====================================================
    // RANGE CHECK
    // =====================================================
    public boolean isInRange(Vec3d playerPos) {
        return playerPos != null
                && pos1 != null
                && playerPos.distanceTo(pos1) <= radius;
    }

    // =====================================================
    // SAVE TO NBT
    // =====================================================
    public NbtCompound toNbt() {
        NbtCompound nbt = new NbtCompound();

        nbt.putString("name", name);

        nbt.putDouble("pos1x", pos1.x);
        nbt.putDouble("pos1y", pos1.y);
        nbt.putDouble("pos1z", pos1.z);

        nbt.putDouble("pos2x", pos2.x);
        nbt.putDouble("pos2y", pos2.y);
        nbt.putDouble("pos2z", pos2.z);

        nbt.putFloat("toYaw", toYaw);
        nbt.putFloat("toPitch", toPitch);

        nbt.putDouble("radius", radius);

        if (particleId != null) nbt.putString("particleId", particleId);
        if (summonEntityId != null) nbt.putString("summonEntityId", summonEntityId);

        nbt.putDouble("summonDy", summonDy);

        if (fromDimension != null) nbt.putString("fromDimension", fromDimension.toString());
        if (toDimension != null) nbt.putString("toDimension", toDimension.toString());

        if (soundId != null) {
            nbt.putString("soundId", soundId);
            nbt.putFloat("soundVolume", soundVolume);
            nbt.putFloat("soundPitch", soundPitch);
        }

        return nbt;
    }

    // =====================================================
    // LOAD FROM NBT
    // =====================================================
    public static Waypoint fromNbt(NbtCompound nbt) {

        String name = nbt.getString("name");

        Vec3d p1 = new Vec3d(
                nbt.getDouble("pos1x"),
                nbt.getDouble("pos1y"),
                nbt.getDouble("pos1z")
        );

        Vec3d p2 = new Vec3d(
                nbt.getDouble("pos2x"),
                nbt.getDouble("pos2y"),
                nbt.getDouble("pos2z")
        );

        float yaw = nbt.getFloat("toYaw");
        float pitch = nbt.getFloat("toPitch");

        double radius = nbt.getDouble("radius");

        String particle = nbt.contains("particleId") ? nbt.getString("particleId") : null;
        String summonId = nbt.contains("summonEntityId") ? nbt.getString("summonEntityId") : null;

        double summonDy = nbt.contains("summonDy") ? nbt.getDouble("summonDy") : 0;

        Identifier fromDim = nbt.contains("fromDimension") ? new Identifier(nbt.getString("fromDimension")) : null;
        Identifier toDim = nbt.contains("toDimension") ? new Identifier(nbt.getString("toDimension")) : null;

        String soundId = nbt.contains("soundId") ? nbt.getString("soundId") : null;
        float volume = nbt.contains("soundVolume") ? nbt.getFloat("soundVolume") : 1.0f;
        float pitchVal = nbt.contains("soundPitch") ? nbt.getFloat("soundPitch") : 1.0f;

        return new Waypoint(
                name,
                p1,
                p2,
                radius,
                particle,
                summonId,
                summonDy,
                fromDim,
                toDim,
                soundId,
                volume,
                pitchVal,
                yaw,
                pitch
        );
    }
}

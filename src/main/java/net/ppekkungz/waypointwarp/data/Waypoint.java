package net.ppekkungz.waypointwarp.data;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.Vec3d;

public class Waypoint {

    private final String name;

    private Vec3d pos1;
    private Vec3d pos2;

    private double radius;

    private String particleId;        // stored as string identifier
    private String summonEntityId;    // stored as string identifier
    private double summonDy;          // summon height offset


    public Waypoint(
            String name,
            Vec3d pos1,
            Vec3d pos2,
            double radius,
            String particleId,
            String summonEntityId,
            double summonDy
    ) {
        this.name = name;
        this.pos1 = pos1;
        this.pos2 = pos2;
        this.radius = radius;
        this.particleId = particleId;
        this.summonEntityId = summonEntityId;
        this.summonDy = summonDy;
    }


    // =====================================================
    // GETTERS
    // =====================================================

    public String getName() {
        return name;
    }

    public Vec3d getPos1() {
        return pos1;
    }

    public Vec3d getPos2() {
        return pos2;
    }

    public double getRadius() {
        return radius;
    }

    public String getParticleId() {
        return particleId;
    }

    public String getSummonEntityId() {
        return summonEntityId;
    }

    public double getSummonDy() {
        return summonDy;
    }


    // =====================================================
    // SETTERS (added for /waypoint edit)
    // =====================================================

    public void setPos1(Vec3d pos) {
        this.pos1 = pos;
    }

    public void setPos2(Vec3d pos) {
        this.pos2 = pos;
    }

    public void setRadius(double radius) {
        this.radius = radius;
    }

    public void setParticleId(String id) {
        this.particleId = id;
    }

    public void setSummonEntityId(String id) {
        this.summonEntityId = id;
    }

    public void setSummonDy(double dy) {
        this.summonDy = dy;
    }


    // =====================================================
    // CHECK RANGE
    // =====================================================

    public boolean isInRange(Vec3d playerPos) {
        return playerPos.distanceTo(pos1) <= radius;
    }


    // =====================================================
    // NBT SAVE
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

        nbt.putDouble("radius", radius);

        if (particleId != null) nbt.putString("particleId", particleId);
        if (summonEntityId != null) nbt.putString("summonEntityId", summonEntityId);

        nbt.putDouble("summonDy", summonDy);

        return nbt;
    }


    // =====================================================
    // NBT LOAD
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

        double radius = nbt.getDouble("radius");

        String particle = nbt.contains("particleId") ? nbt.getString("particleId") : null;
        String summonId = nbt.contains("summonEntityId") ? nbt.getString("summonEntityId") : null;

        double summonDy = nbt.contains("summonDy") ? nbt.getDouble("summonDy") : 0;

        return new Waypoint(name, p1, p2, radius, particle, summonId, summonDy);
    }
}

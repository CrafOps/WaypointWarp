package net.ppekkungz.waypointwarp.client.ui;

import net.minecraft.network.PacketByteBuf;

public class ClientWaypoint {

    public String name;

    public double pos1x, pos1y, pos1z;
    public double pos2x, pos2y, pos2z;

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

    public boolean enabled; //Todo: ฟิลด์สถานะเปิด/ปิดฝั่ง client

    public static ClientWaypoint read(PacketByteBuf buf) {
        ClientWaypoint wp = new ClientWaypoint();

        wp.name = buf.readString();

        wp.pos1x = buf.readDouble();
        wp.pos1y = buf.readDouble();
        wp.pos1z = buf.readDouble();

        wp.pos2x = buf.readDouble();
        wp.pos2y = buf.readDouble();
        wp.pos2z = buf.readDouble();

        wp.toYaw = buf.readFloat();
        wp.toPitch = buf.readFloat();
        wp.radius = buf.readDouble();

        wp.fromDim = buf.readString();
        wp.toDim = buf.readString();
        wp.particleId = buf.readString();
        wp.summonEntityId = buf.readString();
        wp.soundId = buf.readString();
        wp.soundVolume = buf.readFloat();
        wp.soundPitch = buf.readFloat();
        wp.summonDy = buf.readDouble();

        wp.enabled = buf.readBoolean(); //Todo: อ่านสถานะเปิด/ปิดที่ server ส่งมา

        return wp;
    }
}
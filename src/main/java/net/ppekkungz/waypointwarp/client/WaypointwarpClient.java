package net.ppekkungz.waypointwarp.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.ppekkungz.waypointwarp.Waypointwarp;
import net.ppekkungz.waypointwarp.client.ui.ClientWaypoint;
import net.ppekkungz.waypointwarp.client.ui.screen.WaypointListScreen;
import net.ppekkungz.waypointwarp.network.WaypointGuiPackets;

import java.util.ArrayList;
import java.util.List;

@Environment(EnvType.CLIENT)
public class WaypointwarpClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        Waypointwarp.LOGGER.info("Waypointwarp Client Initialized");

        ClientPlayNetworking.registerGlobalReceiver(WaypointGuiPackets.OPEN_WAYPOINT_GUI,
                (client, handler, buf, responseSender) -> {

                    // อ่านข้อมูล waypoints ทั้งหมดจาก packet
                    int count = buf.readInt();
                    List<ClientWaypoint> waypoints = new ArrayList<>(count);

                    for (int i = 0; i < count; i++) {
                        String name = buf.readString();

                        double fromX = buf.readDouble();
                        double fromY = buf.readDouble();
                        double fromZ = buf.readDouble();

                        double toX = buf.readDouble();
                        double toY = buf.readDouble();
                        double toZ = buf.readDouble();

                        float toYaw = buf.readFloat();
                        float toPitch = buf.readFloat();
                        double radius = buf.readDouble();

                        String fromDim = buf.readString();
                        String toDim = buf.readString();
                        String particleId = buf.readString();
                        String summonId = buf.readString();
                        String soundId = buf.readString();
                        float soundVolume = buf.readFloat();
                        float soundPitch = buf.readFloat();
                        double summonDy = buf.readDouble();

                        waypoints.add(new ClientWaypoint(
                                name,
                                fromX, fromY, fromZ,
                                toX, toY, toZ,
                                toYaw, toPitch,
                                radius,
                                fromDim, toDim,
                                particleId, summonId,
                                soundId, soundVolume, soundPitch,
                                summonDy
                        ));
                    }

                    // เปิด GUI บน main thread
                    client.execute(() ->
                            client.setScreen(new WaypointListScreen(waypoints)));
                });
    }
}

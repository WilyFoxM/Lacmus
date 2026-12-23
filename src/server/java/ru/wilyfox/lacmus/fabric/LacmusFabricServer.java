package ru.wilyfox.lacmus.fabric;

import net.fabricmc.api.DedicatedServerModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerTickRateManager;
import net.minecraft.server.level.ServerPlayer;
import ru.wilyfox.lacmus.core.ServerTickLog;
import ru.wilyfox.lacmus.net.ServerReportPayload;

/** Reports completed ticks to clients listening on the Lacmus channel. */
public final class LacmusFabricServer implements DedicatedServerModInitializer {
  private static final long REPORT_EVERY_NANOS = 1_000_000_000L;

  private final ServerTickLog log = new ServerTickLog();
  private long lastReport;

  @Override
  public void onInitializeServer() {
    PayloadTypeRegistry.clientboundPlay()
        .register(ServerReportPayload.TYPE, ServerReportPayload.CODEC);
    ServerLifecycleEvents.SERVER_STARTED.register(
        server -> {
          log.clear();
          lastReport = System.nanoTime();
        });
    ServerTickEvents.END_SERVER_TICK.register(this::onTickEnd);
  }

  private void onTickEnd(MinecraftServer server) {
    // At the tail of tickServer, vanilla has already timed this tick, excluding the idle wait.
    long now = System.nanoTime();
    long[] durations = server.getTickTimesNanos();
    log.tick(now, durations[server.getTickCount() % durations.length]);
    if (now - lastReport < REPORT_EVERY_NANOS) {
      return;
    }
    lastReport = now;
    ServerTickRateManager ticks = server.tickRateManager();
    ServerReportPayload payload =
        new ServerReportPayload(log.report(now, ticks.tickrate(), ticks.isFrozen()).encode());
    for (ServerPlayer player : server.getPlayerList().getPlayers()) {
      if (ServerPlayNetworking.canSend(player, ServerReportPayload.TYPE)) {
        ServerPlayNetworking.send(player, payload);
      }
    }
  }
}

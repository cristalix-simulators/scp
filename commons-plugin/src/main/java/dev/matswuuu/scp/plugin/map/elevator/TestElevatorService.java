package dev.matswuuu.scp.plugin.map.elevator;

import org.springframework.stereotype.Service;

@Service
//@Command(aliases = "ele")
public class TestElevatorService {
//
//    Map<Player, PlayerData> asdf = new HashMap<>();
//
//    public static final Function<Double, Double> EASE_OUT_CUBIC = (x) -> {
//        return 1 - Math.pow(1 - x, 3);
//    };
//
//    @BukkitSync
//    @Scheduled(fixedRate = 50)
//    public void teleport() {
//        var distance = 10;
//
//        var current = System.currentTimeMillis();
//
//        for (var e : asdf.entrySet()) {
//            var player = e.getKey();
//            var data = e.getValue();
//
////            var progress = data.getProgress() + 0.01;
//            var currentDuration = current - data.getStartTime();
//            var progress = Math.min(currentDuration / data.getDuration(), 1);
//            data.setProgress(progress);
//
//            var y = distance * EASE_OUT_CUBIC.apply(progress);
//
//            var currentLocation = player.getLocation();
//            var startLocation = data.getStartLocation();
//            startLocation.setX(currentLocation.getX());
//            startLocation.setZ(currentLocation.getZ());
//            startLocation.setYaw(currentLocation.getYaw());
//            startLocation.setPitch(currentLocation.getPitch());
//
//            var newLocation = startLocation.clone().add(0, y, 0);
////            player.teleport(newLocation);
//
//            System.out.println(EASE_OUT_CUBIC.apply(progress));
//
//            var playerVelocity = player.getVelocity();
//            player.setVelocity(new Vector(playerVelocity.getX(), y / 100D, playerVelocity.getZ()));
//
//            // Reset floating counter
//            PlayerUtil.getConnection(player).C = 0;
//        }
//
//        asdf.entrySet().removeIf(e -> e.getValue().getProgress() >= 1);
//    }
//
//    @CommandHandler
//    public void a(@Sender Player player) {
//        // Check for fly
//        PlayerUtil.getConnection(player).B = false;
////        player.setAllowFlight(true);
////        player.setFlying(true);
//
//        asdf.put(player, new PlayerData(player.getLocation()));
//    }
//
//    @FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
//    @Data
//    public static class PlayerData {
//
//        long startTime = System.currentTimeMillis();
//        double duration = 5_000;
//        Location startLocation;
//
//        @NonFinal
//        double progress;
//
//    }

}

package dev.matswuuu.scp.map.elevator;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.mojang.authlib.GameProfile;
import dev.matswuuu.message.MessageService;
import dev.matswuuu.scp.Bean;
import dev.matswuuu.scp.SCPi18n;
import dev.matswuuu.scp.map.FakeBlock3dRender;
import dev.matswuuu.scp.map.WorldButton;
import dev.matswuuu.scp.map.elevator.payload.ElevatorControlMenuOpenPayload;
import dev.matswuuu.scp.map.elevator.payload.ElevatorUpdatePayload;
import dev.matswuuu.scp.map.elevator.payload.ElevatorsSpawnPayload;
import dev.matswuuu.scp.map.elevator.payload.PlayerSelectElevatorFloorPayload;
import dev.matswuuu.scp.util.BlockUtil;
import dev.matswuuu.scp.util.SCPChannel;
import dev.xdark.clientapi.entity.EntityPlayer;
import dev.xdark.clientapi.entity.EntityProvider;
import dev.xdark.clientapi.entity.PlayerModelPart;
import dev.xdark.clientapi.event.chat.ChatSend;
import dev.xdark.clientapi.event.render.EntitiesRenderPost;
import dev.xdark.clientapi.event.render.EntityRender;
import dev.xdark.clientapi.event.render.OrientCamera;
import dev.xdark.clientapi.opengl.GlStateManager;
import gg.cristalix.enginex.Enginex;
import gg.cristalix.enginex.animation.Animation;
import gg.cristalix.enginex.color.palette.ButtonColor;
import gg.cristalix.enginex.color.palette.Palette;
import gg.cristalix.enginex.element.Container;
import gg.cristalix.enginex.element.Text;
import gg.cristalix.enginex.element.button.Button;
import gg.cristalix.enginex.element.carved.CarvedRectangle;
import gg.cristalix.enginex.element.layout.LayoutPriority;
import gg.cristalix.enginex.element.layout.type.GridLayout;
import gg.cristalix.enginex.element.layout.type.HorizontalLayout;
import gg.cristalix.enginex.element.layout.type.VerticalLayout;
import gg.cristalix.enginex.element.screen.type.GuiScreenResize;
import gg.cristalix.enginex.event.element.ButtonLeftActionEvent;
import gg.cristalix.enginex.math.MutableV3;
import gg.cristalix.enginex.math.Relative;
import gg.cristalix.enginex.math.V3;
import gg.cristalix.enginex.render.context.type.WorldContext;
import gg.cristalix.i18n.I18n;
import lombok.AccessLevel;
import lombok.experimental.FieldDefaults;
import lombok.val;
import lombok.var;

import java.util.*;

@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class ElevatorService implements Bean {

    Map<String, Elevator> elevatorMap = new HashMap<>();

    public Elevator getElevator(String elevatorId) {
        return elevatorMap.get(elevatorId);
    }

    public void addElevator(Elevator elevator) {
        elevatorMap.put(elevator.getId(), elevator);
    }

    private WorldButton spawnControlButton(ElevatorsSpawnPayload.ControlButton payload) {
        val pos = BlockUtil.v3(payload.getPos());
        val rotation = payload.getRotation();
        val button = new WorldButton(SCPi18n.SCP_MAP_ELEVATOR_CHOOSE_FLOOR);
        button.setPos(pos, rotation);

        WorldContext.add(button);
        return button;
    }

    @Override
    public void init() {
        MessageService.registerListener(
                ElevatorsSpawnPayload.class, SCPChannel.SPAWN_ELEVATORS,
                payload -> {
                    for (val elevatorDTO : payload.getElevators()) {
                        val floors = new ArrayList<ElevatorFloor>();
                        for (val floorDTO : elevatorDTO.getFloors()) {
                            val callButton = floorDTO.getCallButton();
                            val pos = BlockUtil.v3(callButton.getPos()).add(0, 0.5, 0);
                            val rotation = callButton.getRotation();

                            val controlButton = spawnControlButton(floorDTO.getControlButton());
                            val floor = new ElevatorFloor(controlButton);
                            floor.setPos(pos, rotation);
                            WorldContext.add(floor);

                            floors.add(floor);
                        }

                        val elevator = new Elevator(elevatorDTO.getId(), floors);
                        addElevator(elevator);
                    }
                }
        );
        MessageService.registerListener(
                ElevatorControlMenuOpenPayload.class, SCPChannel.OPEN_ELEVATOR_MENU,
                payload -> {
                    val maxFloor = payload.getMaxFloor();
                    val currentFloor = payload.getCurrentFloor();

                    val layout = new HorizontalLayout();
                    val screen = new GuiScreenResize<>(layout);

                    for (var i = 0; i < maxFloor; i++) {
                        val button = new Button(String.valueOf(i + 1))
                                .setButtonColor(ButtonColor.BLUE)
                                .setActive(i != currentFloor);
                        val floorIndex = i;
                        button.registerEvent(ButtonLeftActionEvent.class, event -> {
                            screen.close();
                            MessageService.get().sendJson(SCPChannel.ELEVATOR_MENU_SELECT_TARGET, new PlayerSelectElevatorFloorPayload(floorIndex));
                        });

                        layout.addChild(button);
                    }

                    screen.open();
                }
        );
        MessageService.registerListener(
                ElevatorUpdatePayload.class, SCPChannel.ELEVATOR_UPDATE,
                payload -> {
                    val id = payload.getId();
                    val currentFloor = payload.getCurrentFloor();
                    val targetFloor = payload.getTargetFloor();
                    val elevator = getElevator(id);
                    if (elevator == null) return;
                    elevator.update(currentFloor, targetFloor);
                }
        );
    }

    //    V3 cameraOffset = new V3();
//    V3 cameraPos = new V3();
//    double cameraZoomAnimation;
//    boolean working;
//
//    private GridLayout getElevatorFloor(int columns, int rows) {
//        val layout = new GridLayout(LayoutPriority.HORIZONTAL, columns, rows, 16)
//                .setOrigin(new V3(0.5, 0.5, 0.5))
//                .setRotation(new V3(90, 0, 0));
//        for (var i = 0; i < columns * rows; i++) {
//            val itemRender = new FakeBlock3dRender();
//            layout.addChild(itemRender);
//        }
//
//        return layout;
//    }
//
//    public static EntityPlayer spawnFakePlayer(EntityPlayer parent) {
//        val world = Enginex.getWorld();
//        val entity = (EntityPlayer) Enginex.getClientApi().entityProvider().newEntity(
//                EntityProvider.PLAYER, world);
//        world.spawnEntity(entity);
//
//        val playerId = parent.getUniqueID();
//        val clientConnection = Enginex.getClientConnection();
//        val parentProfile = clientConnection.getPlayerInfo(playerId).getGameProfile();
//        val gameProfile = new GameProfile(playerId, "");
//        gameProfile.getProperties().putAll(parentProfile.getProperties());
//
//        entity.setEntityId((int) (Math.random() * Integer.MAX_VALUE));
//        entity.setUniqueId(playerId);
//        entity.setGameProfile(gameProfile);
//        entity.setCustomNameTag(" ");
//        entity.setWearing(PlayerModelPart.CAPE);
//        entity.setWearing(PlayerModelPart.HAT);
//        entity.setWearing(PlayerModelPart.JACKET);
//        entity.setWearing(PlayerModelPart.LEFT_PANTS_LEG);
//        entity.setWearing(PlayerModelPart.LEFT_SLEEVE);
//        entity.setWearing(PlayerModelPart.RIGHT_PANTS_LEG);
//        entity.setWearing(PlayerModelPart.RIGHT_SLEEVE);
//
//        val p13nProvider = Enginex.getClientApi().p13nProvider();
//        val models = p13nProvider.getPlayerModels(parent.getUniqueID());
//        for (val modelId : models) {
//            p13nProvider.enableModel(entity, modelId);
//        }
//
//        return entity;
//    }

//    @Override
//    public void initialize() {
//        val button = new ElevatorButton();
//        button.setPos(new V3(83, 112.5, 53), 270);
//        WorldContext.add(button);
//
//        Enginex.registerEvent(ChatSend.class, event -> {
//            if (event.getMessage().equals("s")) {
//                val mid = new V3(85, 110, 55);
//
//                val columns = 3;
//                val rows = 3;
//                val floorLayout = getElevatorFloor(columns, rows)
//                        .setPos(mid.add(0.5));
//
//                val distance = 5;
//                val playerPos = new V3(1, 0, 1);
//
//                working = true;
//                cameraOffset = new V3(0, 1.7, columns * rows / 6D);
//                val initialPos = floorLayout.getPos();
//                WorldContext.add(floorLayout);
//                val initialFow = Enginex.getGameSettings().getFov();
//                val fakePlayer = spawnFakePlayer(Enginex.getPlayer());
//
//                Animation.play(new Container(), "play", 0.5, (e, progress) -> this.cameraZoomAnimation = Math.min(1, 0.3 + progress));
//                Animation.play(floorLayout, "move", 8, (e, progress) -> {
//                            val y = initialPos.getY() + distance * progress;
//                            floorLayout.setPosY(y);
//
//                            fakePlayer.teleport(playerPos.getX(), y + 0.5, playerPos.getZ());
//                            cameraPos = new V3(mid.getX() + 0.5, y + 3, mid.getZ() + 0.5);
//                        })
//                        .playAfter(new Container(), "play", 0.5, (e, progress) -> this.cameraZoomAnimation = 1 - progress)
//                        .onComplete(e -> {
//                            working = false;
//                            WorldContext.remove(floorLayout);
//                            Enginex.getGameSettings().setFov(initialFow);
//                            fakePlayer.teleport(0, -100, 0);
//                            Enginex.getWorld().removeEntity(fakePlayer);
//                        });
//            }
//        });
//    }
//
//    @Override
//    public void registerEvents(EventManager eventManager) {
//        Enginex.registerEvent(OrientCamera.class, event -> {
//            if (working) {
//                event.setCancelled(true);
//                setupCamera();
//            }
//        });
//        Enginex.registerEvent(EntityRender.class, (event) -> {
//            if (working) {
//                val entity = event.getEntity();
//                val player = Enginex.getPlayer();
//                if (player == entity) {
//                    player.setPitch(0);
//                    player.setRenderYawOffset(0);
//                    player.setRotationYawHead(0);
//                    player.setPrevRenderYawOffset(0);
//                }
//            }
//        });
//        Enginex.registerEvent(EntitiesRenderPost.class, (event) -> {
//            if (working) {
//                val player = Enginex.getPlayer();
//                player.setPitch(0);
//                player.setYaw(-180);
//            }
//        });
//    }
//
//    private static MutableV3 rotate(V3 v3, double yaw, double pitch, double roll) {
//        yaw = Math.toRadians(yaw);
//        pitch = Math.toRadians(pitch);
//        roll = Math.toRadians(roll);
//        double cosa = Math.cos(roll);
//        double sina = Math.sin(roll);
//        double cosb = Math.cos(yaw);
//        double sinb = Math.sin(yaw);
//        double cosc = Math.cos(pitch);
//        double sinc = Math.sin(pitch);
//        double Axx = cosa * cosb;
//        double Axy = cosa * sinb * sinc - sina * cosc;
//        double Axz = cosa * sinb * cosc + sina * sinc;
//        double Ayx = sina * cosb;
//        double Ayy = sina * sinb * sinc + cosa * cosc;
//        double Ayz = sina * sinb * cosc - cosa * sinc;
//        double Azx = -sinb;
//        double Azy = cosb * sinc;
//        double Azz = cosb * cosc;
//        double x = v3.getX();
//        double y = v3.getY();
//        double z = v3.getZ();
//        return new MutableV3(Axx * x + Axy * y + Axz * z, Ayx * x + Ayy * y + Ayz * z, Azx * x + Azy * y + Azz * z);
//    }
//
//    private void setupCamera() {
//        val pos1 = new V3(0, 1, 0);
//        val cameraYaw = 0;
//        val pitch = 25;
//        val cameraOffset = rotate(this.cameraOffset, -cameraYaw, -pitch, 0);
//
//        val angleX = Math.atan2(
//                cameraOffset.getY() - pos1.getY(),
//                pos1.clone().setY(0).distance(cameraOffset.clone().setY(0))
//        ) * (180 / Math.PI);
//        cameraOffset.multiply(cameraZoomAnimation);
//
//        GlStateManager.rotate((float) angleX, 1, 0, 0);
//        GlStateManager.rotate(0, 0, 1, 0);
//        GlStateManager.translate(-cameraOffset.getX(), -cameraOffset.getY(), -cameraOffset.getZ());
//
//        val settings = Enginex.getGameSettings();
//        settings.setThirdPersonView(1);
//        settings.setFov(70);
//
//        val playerPos = settings.getInterpolatedPlayerPos();
//        GlStateManager.translate(playerPos.getX(), playerPos.getY(), playerPos.getZ());
//        GlStateManager.translate(-cameraPos.getX(), -cameraPos.getY(), -cameraPos.getZ());
//    }

}

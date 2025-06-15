package dev.matswuuu.scp.lobby;

import dev.matswuuu.sprukkit.listener.event.annotations.GenericEventHandler;
import dev.matswuuu.sprukkit.mongodb.GamePlayerService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import net.minecraft.server.v1_12_R1.LoginListener;
import org.bukkit.ChatColor;
import org.bukkit.attribute.Attribute;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerPostJoinEvent;
import org.springframework.stereotype.Component;
import sun.misc.Unsafe;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class J {

    GamePlayerService gamePlayerService;

    static {
        try (var newAuthenticatorPool = Executors.newVirtualThreadPerTaskExecutor()) {
            Field unsafeField = Unsafe.class.getDeclaredField("theUnsafe");
            unsafeField.setAccessible(true);
            Unsafe unsafe = (Unsafe) unsafeField.get(null);

            Field field = LoginListener.class.getDeclaredField("authenticatorPool");
            field.setAccessible(true);

            Object base = unsafe.staticFieldBase(field);
            long offset = unsafe.staticFieldOffset(field);
            unsafe.putObject(base, offset, newAuthenticatorPool);

            System.out.println(newAuthenticatorPool);


//            var field = LoginListener.class.getDeclaredField("authenticatorPool");
//            field.setAccessible(true);
//
//            var unsafe = UnsafeUtils.getUnsafe();
//            var staticFieldBase = unsafe.staticFieldBase(field);
//            var staticFieldOffset = unsafe.staticFieldOffset(field);
//            unsafe.putObject(staticFieldBase, staticFieldOffset, newAuthenticatorPool);
//
//
//            System.out.println(LoginListener.class.getDeclaredField("authenticatorPool").get(null));

        } catch (Exception e) {
            throw new RuntimeException("Could not override authenticator pool", e);
        }
    }

    public static boolean isVirtualExecutor(ExecutorService executor) {
        try {
            // Submit a task and get its thread
            Future<Thread> future = executor.submit(Thread::currentThread);
            Thread thread = future.get();

            return thread.isVirtual();
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @GenericEventHandler(priority = EventPriority.MONITOR)
    public void on(PlayerPostJoinEvent event) {

        System.out.println(LoginListener.authenticatorPool);
        System.out.println(isVirtualExecutor(LoginListener.authenticatorPool));
        System.out.println(isVirtualExecutor(LoginListener.authenticatorPool));
        System.out.println(isVirtualExecutor(LoginListener.authenticatorPool));
        System.out.println(isVirtualExecutor(LoginListener.authenticatorPool));

        System.out.println(gamePlayerService.getGamePlayer(event.getPlayer().getUniqueId()));
        System.out.println(gamePlayerService.getGamePlayer(event.getPlayer().getUniqueId()));
        System.out.println(gamePlayerService.getGamePlayer(event.getPlayer().getUniqueId()));
        System.out.println(gamePlayerService.getGamePlayer(event.getPlayer().getUniqueId()));
        System.out.println(gamePlayerService.getGamePlayer(event.getPlayer().getUniqueId()));
        System.out.println(gamePlayerService.getGamePlayer(event.getPlayer().getUniqueId()));
        System.out.println(gamePlayerService.getGamePlayer(event.getPlayer().getUniqueId()));

        var player = event.getPlayer();
        player.sendMessage(ChatColor.RED + "Привет! На данный момент SCP находится на стадии переписывания и обновления");
        player.sendMessage(ChatColor.RED + "К сожалению, запустить прошлый не представляется возможным");
        player.sendMessage(ChatColor.RED + "На этом сервере переодически будут выходить переписанные или бета механики");
        player.sendMessage("Следить на новостями можно в " + ChatColor.GREEN + "https://discord.gg/pMTgX5Sjur");
    }

}

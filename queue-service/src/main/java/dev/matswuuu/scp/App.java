package dev.matswuuu.scp;

import dev.matswuuu.scp.queue.QueueService;
import dev.matswuuu.scp.queue.QueueServiceImpl;
import ru.cristalix.core.CoreApi;
import ru.cristalix.core.EventBus;
import ru.cristalix.core.microservice.MicroServicePlatform;
import ru.cristalix.core.microservice.MicroserviceBootstrap;
import ru.cristalix.core.multiarena.IMultiArenaService;
import ru.cristalix.core.multiarena.MultiArenaService;
import ru.cristalix.core.network.ISocketClient;
import ru.cristalix.core.realm.IRealmService;
import ru.cristalix.core.realm.RealmService;
import ru.cristalix.core.transfer.ITransferService;
import ru.cristalix.core.transfer.TransferService;

public class App {

    public static final String NAMESPACE = System.getenv("SCP_NAMESPACE");

    private CoreApi coreApi;

    public void init() {
        this.coreApi = CoreApi.get();

        MicroServicePlatform platform = new MicroServicePlatform(1);
        MicroserviceBootstrap.bootstrap(platform);
        ISocketClient socketClient = coreApi.getSocketClient();
        EventBus<Class<?>> eventBus = coreApi.bus();
        RealmService realmService = new RealmService(eventBus, socketClient);
        coreApi.registerService(IRealmService.class, realmService);
        TransferService transferService = new TransferService(socketClient);
        coreApi.registerService(ITransferService.class, transferService);
        MultiArenaService multiArenaService = new MultiArenaService(socketClient);
        coreApi.registerService(IMultiArenaService.class, multiArenaService);

        QueueServiceImpl queueService = new QueueServiceImpl(
                socketClient, realmService, transferService, multiArenaService);
        queueService.init();
    }

    public void destroy() {
        coreApi.stop();
    }

}

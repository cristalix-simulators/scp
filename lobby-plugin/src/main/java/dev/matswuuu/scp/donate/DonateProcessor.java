package dev.matswuuu.scp.donate;

import dev.matswuuu.scp.player.data.SCPGamePlayer;

public interface DonateProcessor<T extends SCPGamePlayer, V> {

    boolean process(T gamePlayer, PurchaseData<V> purchaseData);

}

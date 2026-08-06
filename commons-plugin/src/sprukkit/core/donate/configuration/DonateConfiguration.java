package dev.matswuuu.sprukkit.core.donate.configuration;

import dev.matswuuu.sprukkit.core.DiscountFunction;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.coupons.ICouponsService;

import java.util.HashMap;
import java.util.Map;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class DonateConfiguration {

    Map<String, DonateItemProperties> items = new HashMap<>();
    double globalDiscount;

//    @Bean
//    public DiscountProvider discountProvider(ICouponsService couponsService) {
//        return player -> couponsService.getDiscount(player.getUniqueId()) / 100D + globalDiscount;
//    }

    /**
     * @return 1st arg - player ID, 2nd arg - original price,
     * result - price with applied discount
     */
    public DiscountFunction discountFunction(ICouponsService couponsService) {
        return (playerId, _, originalPrice) -> {
            var discount = couponsService.getDiscount(playerId) / 100D + globalDiscount;
            return (int) (originalPrice * (1 - discount));
        };
    }

}

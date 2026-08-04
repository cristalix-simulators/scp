package dev.matswuuu.sprukkit.core.donate.configuration;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.validation.annotation.Validated;
import ru.cristalix.core.invoice.TransactionCategory;

import java.util.Map;

@Validated
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Data
public class DonateItemProperties {

    @NotNull
    TransactionCategory category;
    @NotBlank
    String invoiceDescription;
    @NotBlank
    String humanDescription;
    boolean allowBonuses = true;
    /**
     * Key - количество предмета, value - цена
      */
    @NotNull
    Map<Integer, Integer> price;

    public int getPrice(int amount) {
        return price.get(amount);
    }

}

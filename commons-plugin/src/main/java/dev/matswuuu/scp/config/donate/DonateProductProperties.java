package dev.matswuuu.scp.config.donate;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import ru.cristalix.core.invoice.TransactionCategory;

import java.util.Map;

@Data
public class DonateProductProperties {

    @NotBlank
    private String id;
    @NotEmpty
    private Map<@Min(1) Integer, @Min(1) @Max(20_000) Integer> price;
    @NotNull
    private TransactionCategory category;
    private boolean allowBonuses = true;
    @NotBlank
    private String humanDescription;

    private boolean isSingle() {
        return price.size() == 1;
    }

    private void validateCount(int count) {
        if (!price.containsKey(count)) {
            throw new IllegalStateException("count " + count + " is invalid");
        }
    }

    public int getPrice(int count) {
        validateCount(count);
        return price.get(count);
    }

    public String getDescription(int count) {
        validateCount(count);
        return isSingle() ? id : id + "-" + count;
    }

    public String getHumanDescription(int count) {
        validateCount(count);
        return isSingle() ? humanDescription : humanDescription + " x" + count;
    }

}

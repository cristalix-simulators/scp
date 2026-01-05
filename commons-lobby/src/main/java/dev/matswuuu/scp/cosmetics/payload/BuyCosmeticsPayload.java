package dev.matswuuu.scp.cosmetics.payload;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
@AllArgsConstructor
@NoArgsConstructor
public class BuyCosmeticsPayload {

    String itemName;
    String currency;

}

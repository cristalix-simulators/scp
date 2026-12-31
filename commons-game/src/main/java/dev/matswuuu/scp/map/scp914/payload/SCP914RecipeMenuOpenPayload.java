package dev.matswuuu.scp.map.scp914.payload;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class SCP914RecipeMenuOpenPayload {

    private UUID structureId;

}

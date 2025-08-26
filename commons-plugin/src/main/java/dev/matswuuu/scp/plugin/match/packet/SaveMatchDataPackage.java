package dev.matswuuu.scp.plugin.match.packet;

import dev.matswuuu.scp.plugin.match.MatchData;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.network.CorePackage;

@Getter
@FieldDefaults(makeFinal = true, level = AccessLevel.PRIVATE)
@RequiredArgsConstructor
public class SaveMatchDataPackage extends CorePackage {

    MatchData matchData;

}

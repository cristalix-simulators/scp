package dev.matswuuu.scp.plugin.match.packet;

import dev.matswuuu.scp.plugin.match.MatchData;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import ru.cristalix.core.network.CorePackage;

import java.util.Set;

@Setter
@Getter
@FieldDefaults(level = AccessLevel.PRIVATE)
public class GetActiveMatchesPackage extends CorePackage {

    Set<MatchData> matches;

}

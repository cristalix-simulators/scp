package dev.matswuuu.sprukkit.group.converter;

import dev.matswuuu.sprukkit.permission.configuration.NullGroup;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.jetbrains.annotations.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Lazy;
import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import ru.cristalix.core.permissions.IGroup;
import ru.cristalix.core.permissions.IPermissionService;

import java.util.Map;

@Component
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor(onConstructor_ = { @Lazy, @Autowired })
public class StringToGroupConverter implements Converter<String, IGroup> {

    IPermissionService permissionService;
    @Qualifier("groupsReadableNames")
    Map<String, String> groupsReadableNames;

    @Override
    public IGroup convert(@NotNull String source) {
        return source.equals(NullGroup.NAME) ?
                NullGroup.INSTANCE :
                permissionService.getGroup(groupsReadableNames.get(source));
    }

}

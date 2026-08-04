package dev.matswuuu.sprukkit.group.permission;

import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.FieldDefaults;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.DependsOn;
import ru.cristalix.core.permissions.DonateGroups;
import ru.cristalix.core.permissions.IGroup;
import ru.cristalix.core.permissions.StaffGroups;

import java.util.*;

@DependsOn("stringToGroupConverter")
//@ConfigurationProperties("sprukkit.permission")
@Configuration("oldPermissionsConfiguration")
@Setter
@FieldDefaults(level = AccessLevel.PRIVATE)
@SuppressWarnings("deprecation")
public class PermissionConfiguration {

    Map<IGroup, Set<String>> staffMap = new HashMap<>();
    Map<IGroup, Set<String>> donateMap  = new HashMap<>();
    Set<UUID> operators = new HashSet<>();
    Set<UUID> localStaff = new HashSet<>();

    private void merge(Map<IGroup, Set<String>> map, IGroup group) {
        map.merge(group, group.getPermissions(), (prev, cur) -> {
            prev.addAll(cur);
            return prev;
        });
    }

    @Bean
    public Map<IGroup, Set<String>> staffPermissions() {
        merge(staffMap, StaffGroups.PLAYER);
        merge(staffMap, StaffGroups.YOUTUBE);
        merge(staffMap, StaffGroups.TESTER);
        merge(staffMap, StaffGroups.BUILDER);
        merge(staffMap, StaffGroups.SR_BUILDER);
        merge(staffMap, StaffGroups.CUR_BUILDER);
        merge(staffMap, StaffGroups.HELPER);
        merge(staffMap, StaffGroups.MODERATOR);
        merge(staffMap, StaffGroups.GRAND_MODERATOR);
        merge(staffMap, StaffGroups.CURATOR);
        merge(staffMap, StaffGroups.ADMIN);
        merge(staffMap, StaffGroups.DEVELOPER);
        merge(staffMap, StaffGroups.OWNER);
        merge(staffMap, StaffGroups.LOCAL_STAFF);
        return staffMap;
    }

    @Bean
    public Map<IGroup, Set<String>> donatePermissions() {
        merge(donateMap, DonateGroups.NO);
        merge(donateMap, DonateGroups.IRON);
        merge(donateMap, DonateGroups.VIP);
        merge(donateMap, DonateGroups.VIP_PLUS);
        merge(donateMap, DonateGroups.GOLD);
        merge(donateMap, DonateGroups.PREMIUM);
        merge(donateMap, DonateGroups.PREMIUM_PLUS);
        merge(donateMap, DonateGroups.DIAMOND);
        merge(donateMap, DonateGroups.MVP);
        merge(donateMap, DonateGroups.MVP_PLUS);
        merge(donateMap, DonateGroups.EMERALD);
        merge(donateMap, DonateGroups.SPONSOR);
        merge(donateMap, DonateGroups.HE_TOPT);
        merge(donateMap, DonateGroups.GOD);
        return donateMap;
    }

    @Bean
    public Set<UUID> operators() {
        return operators;
    }

    @Bean
    public Set<UUID> localStaff() {
        return localStaff;
    }

}
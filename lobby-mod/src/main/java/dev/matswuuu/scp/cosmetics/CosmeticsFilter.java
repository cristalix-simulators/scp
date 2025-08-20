package dev.matswuuu.scp.cosmetics;

import dev.matswuuu.scp.SCPi18n;
import org.checkerframework.checker.units.qual.C;

import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public interface CosmeticsFilter {

    CosmeticsFilter PRICE = new CosmeticsFilter() {

        @Override
        public String getName() {
            return SCPi18n.SCP_LOBBY_COSMETICS_SORT_PRICE;
        }

        @Override
        public List<CosmeticsItem> filter(List<CosmeticsItem> items) {
            return items.stream()
                    .sorted(Comparator.comparingInt(item -> item.getPriceMap().values().stream().mapToInt(v -> v).sum()))
                    .collect(Collectors.toList());
        }

    };
    CosmeticsFilter RARITY = new CosmeticsFilter() {

        @Override
        public String getName() {
            return SCPi18n.SCP_LOBBY_COSMETICS_SORT_RARITY;
        }

        @Override
        public List<CosmeticsItem> filter(List<CosmeticsItem> items) {
            return items.stream()
                    .sorted(Comparator.comparingInt(item -> item.getRarity().ordinal()))
                    .collect(Collectors.toList());
        }

    };

    List<CosmeticsFilter> FILTERS = Arrays.asList(PRICE, RARITY);


    String getName();

    List<CosmeticsItem> filter(List<CosmeticsItem> items);

}

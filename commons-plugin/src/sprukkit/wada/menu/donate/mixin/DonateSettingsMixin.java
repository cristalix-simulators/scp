package dev.matswuuu.sprukkit.wada.menu.donate.mixin;

import com.fasterxml.jackson.annotation.JsonSetter;
import dev.matswuuu.wada.menu.donate.data.BannerData;
import dev.matswuuu.wada.menu.donate.data.Currency;
import dev.matswuuu.wada.menu.donate.data.DonateCategoryData;
import dev.matswuuu.wada.menu.donate.data.DonateSettings;
import dev.matswuuu.wada.menu.donate.data.item.SpecialItemData;
import org.springframework.boot.jackson.JsonMixin;

import java.util.List;

@JsonMixin(DonateSettings.class)
public abstract class DonateSettingsMixin {

    @JsonSetter("currencies")
    abstract public DonateSettings setCurrencies(List<Currency> currencies);

    @JsonSetter("banners")
    abstract public DonateSettings setBanners(List<BannerData> banners);

    @JsonSetter("categories")
    abstract public DonateSettings setCategories(List<DonateCategoryData> categories);

    @JsonSetter("special")
    abstract public DonateSettings setSpecial(List<SpecialItemData> special);

}
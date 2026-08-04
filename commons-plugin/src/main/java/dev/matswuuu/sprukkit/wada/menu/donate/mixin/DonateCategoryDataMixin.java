package dev.matswuuu.sprukkit.wada.menu.donate.mixin;

import com.fasterxml.jackson.annotation.JsonSetter;
import dev.matswuuu.wada.menu.donate.data.DonateCategoryData;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import org.springframework.boot.jackson.JsonMixin;

import java.util.List;

@JsonMixin(DonateCategoryData.class)
public abstract class DonateCategoryDataMixin {

    @JsonSetter("items")
    abstract public DonateItemData setItems(List<DonateItemData> items);

}

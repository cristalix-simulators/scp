package dev.matswuuu.sprukkit.wada.menu.donate.mixin;

import com.fasterxml.jackson.annotation.JsonSetter;
import dev.matswuuu.wada.menu.donate.data.ContentItem;
import dev.matswuuu.wada.menu.donate.data.TagData;
import dev.matswuuu.wada.menu.donate.data.amount.ItemAmount;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.data.price.ItemPrice;
import org.springframework.boot.jackson.JsonMixin;

import java.util.List;
import java.util.Set;

@JsonMixin(DonateItemData.class)
public abstract class DonateItemDataMixin {

    @JsonSetter("tags")
    abstract public DonateItemData setTags(List<TagData> tags);

    @JsonSetter("content")
    abstract public DonateItemData setContent(List<ContentItem> content);

    @JsonSetter("amount")
    abstract public DonateItemData setAmount(ItemAmount amount);

    @JsonSetter("price")
    abstract public DonateItemData setPrice(ItemPrice price);

    @JsonSetter("gift")
    abstract public DonateItemData setGift(Set<String> gift);

}

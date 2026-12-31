package dev.matswuuu.scp.jackson;

import dev.matswuuu.config.json.StringArrayToStringDeserializer;
import dev.matswuuu.config.wada.addons.donate.mixin.*;
import dev.matswuuu.config.wada.color.ColorDeserializer;
import dev.matswuuu.message.serializer.json.ItemStackJsonSerializer;
import dev.matswuuu.scp.AppModule;
import dev.matswuuu.scp.core.realm.RealmIdDeserializer;
import dev.matswuuu.scp.cosmetics.configuration.CosmeticsProperties;
import dev.matswuuu.scp.jackson.deserializer.VectorDeserializer;
import dev.matswuuu.scp.jackson.serializer.VectorSerializer;
import dev.matswuuu.scp.cosmetics.CosmeticsPropertiesMixin;
import dev.matswuuu.wada.menu.donate.data.DonateCategoryData;
import dev.matswuuu.wada.menu.donate.data.DonateSettings;
import dev.matswuuu.wada.menu.donate.data.amount.ItemAmount;
import dev.matswuuu.wada.menu.donate.data.item.DonateItemData;
import dev.matswuuu.wada.menu.donate.data.price.ItemPrice;
import gg.cristalix.wada.color.Color;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;
import ru.cristalix.core.realm.RealmId;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.introspect.JacksonAnnotationIntrospector;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.module.SimpleModule;

import java.util.function.Consumer;

public class ObjectMapperModule implements AppModule {

    private JsonMapper.Builder builder = JsonMapper.builder();

    public ObjectMapperModule() {
        configure(b -> {
            b.disable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES);

            SimpleModule module = new SimpleModule();
            module.setSerializerModifier(new BackingFieldSerializerModifier());
            module.addSerializer(ItemStack.class, new ItemStackJsonSerializer());
            module.addSerializer(Vector.class, new VectorSerializer());
            module.addDeserializer(String.class, new StringArrayToStringDeserializer());
            module.addDeserializer(RealmId.class, new RealmIdDeserializer());
            module.addDeserializer(Color.class, new ColorDeserializer());
            module.addDeserializer(Vector.class, new VectorDeserializer());
            b.addModule(module);

            b.addMixIn(CosmeticsProperties.class, CosmeticsPropertiesMixin.class);

            b.addMixIn(ItemAmount.class, ItemAmountMixin.class);
            b.addMixIn(ItemPrice.class, ItemPriceMixin.class);
            b.addMixIn(DonateItemData.class, DonateItemDataMixin.class);
            b.addMixIn(DonateCategoryData.class, DonateCategoryDataMixin.class);
            b.addMixIn(DonateSettings.class, DonateSettingsMixin.class);
        });
    }

    public ObjectMapperModule configure(Consumer<JsonMapper.Builder> configurer) {
        if (builder == null) {
            throw new IllegalStateException("json mapper is already initialized");
        }
        configurer.accept(builder);
        return this;
    }

    public JsonMapper buildMapper() {
        JsonMapper jsonMapper = builder.build();
        builder = null;
        return jsonMapper;
    }

}

package dev.matswuuu.scp.cosmetics.persistence;

import dev.matswuuu.scp.cosmetics.CosmeticsType;
import dev.matswuuu.scp.cosmetics.data.CosmeticsData;
import lombok.Data;

import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Data
public class CosmeticsDocument {

    private Set<String> purchased = new HashSet<>();
    private Map<CosmeticsType, String> selected = new EnumMap<>(CosmeticsType.class);

    public static CosmeticsDocument from(CosmeticsData cosmeticsData) {
        CosmeticsDocument document = new CosmeticsDocument();
        document.setPurchased(cosmeticsData.getPurchased());
        document.setSelected(cosmeticsData.getSelected());
        return document;
    }

    public static CosmeticsData to(CosmeticsDocument document) {
        CosmeticsData data = new CosmeticsData();
        data.setPurchased(new HashSet<>(document.getPurchased()));
        data.setSelected(new EnumMap<>(document.getSelected()));
        return data;
    }

}

package dev.matswuuu.scp.role.reborn.configuration;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;

import java.time.Duration;
import java.util.Map;
import java.util.SequencedMap;

@Data
public class RebornConfig {

    /**
     * Периодичность респавна группировок
     */
    private Duration waveTime;
    /**
     * Промежуток между телепортацией после возрождения и
     */
    private Duration teleportWaitTime;
    /**
     * Время бессмертия, которое дается после непосредственного возрождения
     */
    private Duration invulnerabilityTime;
    /**
     * Время, которое возродившиеся не будут видеть противоположную группировку
     */
    private Duration visibilityWaitTime;
    private int maxWave;
    /**
     * Минимальный шанс для возрождения каждой группировки, если
     * хотя бы один ее член жив
     */
    private double minPercent;
    private Map<String, Double> basePercent;
    /**
     * key - название группировки
     * value - мапа, где ключ - название роли, значение - процент, на который
     * повышается шанс возрождения при убийстве
     */
    private Map<String, Map<String, Double>> rolePercent;
    /**
     * key - название роли, value - процент, на который повышается шанс
     * возрождения если связана роль
     */
    private Map<String, Map<String, Double>> tiedPercent;
    /**
     * key - название роли, value - процент, на который повышается шанс
     * возрождения, если связанный игрок переродился в другую группировку
     */
    private Map<String, Map<String, Double>> tiedEscapedPercent;

    /**
     * Процент, на который уменьшается шанс возрождения появившийся группировки
     */
    private Map<String, Double> rebornFee;

    // MTF
    /**
     * Количество урона, которое пропорционально {@link RebornConfig#getScpDamagePercent()}
     */
    private int scpDamage;
    /**
     * Процент, на который повышается шанс возрождения MTF за каждый
     * {@link RebornConfig#getScpDamage()} нанесенный урон
     */
    private double scpDamagePercent;

    // Chaos
    /**
     * Минимальное время, которое игрок D-класса должен провести в офисах,
     * чтобы получить +{@link RebornConfig#getOfficeReachPercent()}
     */
    private Duration officeStayTime;
    private double officeReachPercent;
    /**
     * При достижении улицы игроком D-класса, процент возрождения хаоса повышается
     * на {@link RebornConfig#getStreetReachPercent()}
     */
    private double streetReachPercent;

    /**
     * key - название роли, value - количество ролей
     */
    private SequencedMap<String, Integer> mtfRebornWave;
    /**
     * key - название роли, value - количество ролей
     */
    private SequencedMap<String, Integer> chaosRebornWave;

}

package dev.matswuuu.scp.game.role.reborn.configuration;

import lombok.AccessLevel;
import lombok.Data;
import lombok.experimental.FieldDefaults;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;
import java.util.Map;
import java.util.SequencedMap;

@ConfigurationProperties("scp.reborn")
@Configuration
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class RebornConfiguration {

    /**
     * Периодичность респавна группировок
     */
    Duration waveTime;
    /**
     * Промежуток между телепортацией после возрождения и
     */
    Duration teleportWaitTime;
    /**
     * Время бессмертия, которое дается после непосредственного возрождения
     */
    Duration invulnerabilityTime;
    /**
     * Время, которое возродившиеся не будут видеть противоположную группировку
     */
    Duration visibilityWaitTime;
    int maxWave;
    /**
     * Минимальный шанс для возрождения каждой группировки, если
     * хотя бы один ее член жив
     */
    double minPercent;
    Map<String, Double> basePercent;
    /**
     * key - название группировки
     * value - мапа, где ключ - название роли, значение - процент, на который
     * повышается шанс возрождения при убийстве
     */
    Map<String, Map<String, Double>> rolePercent;
    /**
     * key - название роли, value - процент, на который повышается шанс
     * возрождения если связана роль
     */
    Map<String, Map<String, Double>> tiedPercent;
    /**
     * key - название роли, value - процент, на который повышается шанс
     * возрождения, если связанный игрок переродился в другую группировку
     */
    Map<String, Map<String, Double>> tiedEscapedPercent;

    /**
     * Процент, на который уменьшается шанс возрождения появившийся группировки
     */
    Map<String, Double> rebornFee;

    // MTF
    /**
     * Количество урона, которое пропорционально {@link RebornConfiguration#getScpDamagePercent()}
     */
    int scpDamage;
    /**
     * Процент, на который повышается шанс возрождения MTF за каждый
     * {@link RebornConfiguration#getScpDamage()} нанесенный урон
     */
    double scpDamagePercent;

    // Chaos
    /**
     * Минимальное время, которое игрок D-класса должен провести в офисах,
     * чтобы получить +{@link RebornConfiguration#getOfficeReachPercent()}
     */
    Duration officeStayTime;
    double officeReachPercent;
    /**
     * При достижении улицы игроком D-класса, процент возрождения хаоса повышается
     * на {@link RebornConfiguration#getStreetReachPercent()}
     */
    double streetReachPercent;

    /**
     * key - название роли, value - количество ролей
     */
    SequencedMap<String, Integer> mtfRebornWave;
    /**
     * key - название роли, value - количество ролей
     */
    SequencedMap<String, Integer> chaosRebornWave;

}

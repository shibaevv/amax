package au.com.totemsoft.amax.model;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.hibernate.annotations.NaturalId;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import au.com.totemsoft.amax.tool.BeanUtils;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "series_data_key")
public class ExposureKeyEvent implements AbstractEvent<Long> {

    /** ignore @Transient transient properties */
    public static final String[] IGNORE = {"context", "ruleId", "inputType", "exclude", "seriesData", "children"};

    private static final String SEPARATOR = ".";
    private static final String SEPARATOR_REGEX = "\\.";
    //private static final String PATTERN = "{1}.{2}.{3}.{4}.{5}.{6}.{7}.{8}.{9}";

    @EqualsAndHashCode.Include
    @JsonProperty
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "key_id")
    private Long id;

    @JsonProperty
    @Column(name = "key_type", nullable = false)
    private String type;

    @JsonProperty
    @NaturalId(mutable = true)
    @Column(name = "key_name")
    private String name;

    @JsonProperty
    @Column(name = "currency_code", nullable = false)
    private String currency;

    // from RuleInputEvent
    @JsonProperty
    @Column(name="input_type")
    //@Transient
    private Integer inputType;

    @JsonProperty
    @Column(name = "output_key_id", nullable = true)
    private Long outputExposureKeyId;

    @JsonProperty
    @Transient
    private Long ruleId;

    // transient
    @JsonIgnore
    @Transient
    private boolean exclude;

    @JsonProperty
    @Transient
    private SeriesDataEvent seriesData;

    @JsonProperty
    @Transient
    private List<ExposureKeyEvent> children;

    @JsonProperty
    @Transient
    private Context context;

    @JsonIgnore
    @Transient
    public boolean isWildcard() {
        return ExposureKeyTypeEnum.isWildcard(type);
    }
    @JsonIgnore
    @Transient
    public boolean isTemplate() {
        return ExposureKeyTypeEnum.isTemplate(type);
    }

    public String entityName() {
        return name.substring(0, name.indexOf(SEPARATOR));
    }

    public String[] tagNames() {
        return name.split(SEPARATOR_REGEX);
    }

    public boolean containTag(int idx, String tag) {
        return tag.equals(tagNames()[idx]);
    }

    @JsonIgnore
    @Transient
    public boolean isInput() {
        return RuleParamTypeEnum.isInput(inputType) || RuleParamTypeEnum.isInputGenerated(inputType);
    }
    @JsonIgnore
    @Transient
    public boolean isInputGenerated() {
        return RuleParamTypeEnum.isInputGenerated(inputType);
    }
    @JsonIgnore
    @Transient
    public boolean isOutput() {
        return RuleParamTypeEnum.isOutput(inputType) || RuleParamTypeEnum.isOutputGenerated(inputType);
    }
    @JsonIgnore
    @Transient
    public boolean isOutputGenerated() {
        return RuleParamTypeEnum.isOutputGenerated(inputType);
    }

    /**
     *
     */
    public static class ExposureKeyEventComparator implements Comparator<ExposureKeyEvent> {
        private static ExposureKeyEventComparator instance = new ExposureKeyEventComparator(false);
        public static ExposureKeyEventComparator getInstance() {return instance;}
        private static ExposureKeyEventComparator instanceReverse = new ExposureKeyEventComparator(true);
        public static ExposureKeyEventComparator getInstanceReverse() {return instanceReverse;}
        private final boolean reverse;
        private ExposureKeyEventComparator(boolean reverse) {this.reverse = reverse;}
        public int compare(ExposureKeyEvent ek1, ExposureKeyEvent ek2) {
            BigDecimal a = ek1 == null || ek1.seriesData == null ? null : ek1.seriesData.getExposure();
            BigDecimal b = ek2 == null || ek2.seriesData == null ? null : ek2.seriesData.getExposure();
            return BeanUtils.compare(a, b) * (reverse ? -1 : 1);
        }
    }

}
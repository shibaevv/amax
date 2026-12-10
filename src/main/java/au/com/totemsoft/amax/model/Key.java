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
public class Key implements AbstractEvent<Long> {

    /** ignore @Transient transient properties */
    public static final String[] IGNORE = {"context", "paramType", "exclude", "seriesData", "children"};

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

//    //@Size(min = 2)
//    @ManyToMany(fetch = FetchType.LAZY)
//    @JoinTable(name = "key_tag",
//        joinColumns = @JoinColumn(name = "key_id", referencedColumnName = "key_id"),
//        inverseJoinColumns = @JoinColumn(name = "tag_id", referencedColumnName = "tag_id"))
//    private List<Tag> tags;

    @JsonProperty
    @NaturalId(mutable = true)
    @Column(name = "key_alias")
    private String alias;

    // from RuleInputEvent
    @JsonProperty
    @Transient
    private Integer paramType;

    // transient
    @JsonIgnore
    @Transient
    private boolean exclude;

    @JsonProperty
    @Transient
    private SeriesDataEvent seriesData;

    @JsonProperty
    @Transient
    private List<Key> children;

    @ToString.Exclude
    @JsonProperty
    @Transient
    private Context context;

    @JsonIgnore
    @Transient
    public boolean isWildcard() {
        return KeyTypeEnum.isWildcard(type);
    }
    @JsonIgnore
    @Transient
    public boolean isTemplate() {
        return KeyTypeEnum.isTemplate(type);
    }

    public String[] tagNames() {
        return alias.split(SEPARATOR_REGEX);
    }

    public boolean containTag(int idx, String tag) {
        return tag.equals(tagNames()[idx]);
    }

    @JsonIgnore
    @Transient
    public boolean isInput() {
        return RuleParamTypeEnum.isInput(paramType) || RuleParamTypeEnum.isInputGenerated(paramType);
    }
    @JsonIgnore
    @Transient
    public boolean isInputGenerated() {
        return RuleParamTypeEnum.isInputGenerated(paramType);
    }
    @JsonIgnore
    @Transient
    public boolean isOutput() {
        return RuleParamTypeEnum.isOutput(paramType) || RuleParamTypeEnum.isOutputGenerated(paramType);
    }
    @JsonIgnore
    @Transient
    public boolean isOutputGenerated() {
        return RuleParamTypeEnum.isOutputGenerated(paramType);
    }

    /**
     *
     */
    public static class KeyComparator implements Comparator<Key> {
        private static KeyComparator instance = new KeyComparator(false);
        public static KeyComparator getInstance() {return instance;}
        private static KeyComparator instanceReverse = new KeyComparator(true);
        public static KeyComparator getInstanceReverse() {return instanceReverse;}
        private final boolean reverse;
        private KeyComparator(boolean reverse) {this.reverse = reverse;}
        public int compare(Key k1, Key k2) {
            BigDecimal a = k1 == null || k1.seriesData == null ? null : k1.seriesData.getExposure();
            BigDecimal b = k2 == null || k2.seriesData == null ? null : k2.seriesData.getExposure();
            return BeanUtils.compareTo(a, b) * (reverse ? -1 : 1);
        }
    }

}
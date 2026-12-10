package au.com.totemsoft.amax.model;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.Date;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.hibernate.annotations.NaturalId;

import com.fasterxml.jackson.annotation.JsonProperty;

import au.com.totemsoft.amax.tool.BeanUtils;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "series_data")
public class SeriesDataEvent implements AbstractEvent<Long> {

    /** ignore @Transient transient properties */
    public static final String[] IGNORE = {"context"};

    @EqualsAndHashCode.Include
    @JsonProperty
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "series_data_id")
    private Long id;

    @NaturalId
    @JsonProperty
    @Column(name = "key_id", nullable = false)
    private long keyId;

    @NaturalId
    @JsonProperty
    @Column(name = "series_data_date", nullable = false)
    private Date date;

    @JsonProperty
    @Column(name = "series_data_value", nullable = false)
    private BigDecimal exposure;

    @JsonProperty
    @Column(name = "currency_base", nullable = false)
    //@NotBlank
    private String baseCurrency;

    @JsonProperty
    @Column(name = "currency_code", nullable = false)
    private String currency;

    @ToString.Exclude
    @JsonProperty
    @Transient
    private Context context;

    /**
     *
     */
    public static class SerieDataEventComparator implements Comparator<SeriesDataEvent> {
        private static SerieDataEventComparator instance = new SerieDataEventComparator(false);
        public static SerieDataEventComparator getInstance() {return instance;}
        private static SerieDataEventComparator instanceReverse = new SerieDataEventComparator(true);
        public static SerieDataEventComparator getInstanceReverse() {return instanceReverse;}
        private final boolean reverse;
        private SerieDataEventComparator(boolean reverse) {this.reverse = reverse;}
        public int compare(SeriesDataEvent sd1, SeriesDataEvent sd2) {
            return BeanUtils.compareTo(sd1 == null ? null : sd1.exposure, sd2 == null ? null : sd2.exposure) * (reverse ? -1 : 1);
        }
    }

}

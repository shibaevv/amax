package au.com.totemsoft.amax.model;

import java.util.Collection;
import java.util.Collections;
import java.util.List;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import javax.persistence.Transient;

import org.apache.commons.collections4.CollectionUtils;

import com.fasterxml.jackson.annotation.JsonProperty;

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
@Table(name = "amax_rule")
public class RuleEvent implements AbstractEvent<Long> {

    /** ignore @Transient transient properties */
    public static final String[] IGNORE = {"context", "key"};

    @EqualsAndHashCode.Include
    @JsonProperty
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @JsonProperty
    @Column(name = "expression")
    private String expression;

    @JsonProperty
    @OneToMany(mappedBy = "ruleId", fetch = FetchType.EAGER)
    private List<RuleInputEvent> inputs;

    @ToString.Exclude
    @JsonProperty
    @Transient
    private Context context;

    // TODO: improve wrapper
    @JsonProperty
    @Transient
    private Key key;

    public Collection<RuleInputEvent> inputs(final Boolean generated) {
        return inputs == null ? Collections.emptyList() : CollectionUtils.select(inputs, event ->
            event.isInput() || (!Boolean.FALSE.equals(generated) && event.isInputGenerated())
        );
    }

    public Collection<RuleInputEvent> outputs(final Boolean generated) {
        return inputs == null ? Collections.emptyList() : CollectionUtils.select(inputs, event ->
            event.isOutput() || (!Boolean.FALSE.equals(generated) && event.isOutputGenerated())
        );
    }

}

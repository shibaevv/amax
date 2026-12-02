package au.com.totemsoft.amax.model;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.Table;
import javax.persistence.Transient;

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
@Table(name = "amax_rule_input")
public class RuleInputEvent implements AbstractEvent<Long> {

    /** ignore @Transient transient properties */
    public static final String[] IGNORE = {"context"};

    @EqualsAndHashCode.Include
    @JsonProperty
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "name")
    @JsonProperty
    private String name;

    @Column(name = "rule_id")
    @JsonProperty
    private long ruleId;

    @Column(name = "key_id", nullable = true)
    @JsonProperty
    private Long keyId;

    @Column(name = "output_key_id", nullable = true)
    @JsonProperty
    private Long outputExposureKeyId;

    @Column(name="param_type_id")
    @JsonProperty
    private int paramType;

    @Transient
    public boolean isInput() {
        return RuleParamTypeEnum.isInput(paramType);
    }
    @Transient
    public boolean isInputGenerated() {
        return RuleParamTypeEnum.isInputGenerated(paramType);
    }
    @Transient
    public boolean isOutput() {
        return RuleParamTypeEnum.isOutput(paramType);
    }
    @Transient
    public boolean isOutputGenerated() {
        return RuleParamTypeEnum.isOutputGenerated(paramType);
    }

}

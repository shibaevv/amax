package au.com.totemsoft.amax.model;

import java.io.Serializable;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class Pair<T1 extends Serializable, T2> {

    @EqualsAndHashCode.Include
    @JsonProperty
    private T1 key;

    @JsonProperty
    private T2 value;

}

package au.com.totemsoft.amax.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonInclude.Include;

import au.com.totemsoft.amax.IBase;
import lombok.AccessLevel;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@SuperBuilder
@JsonInclude(Include.NON_NULL)
public abstract class AbstractEvent<T> implements IBase<T> {

    /** ignore @Transient transient properties */
    protected static final String[] IGNORE = {"context", "ruleId"};

}

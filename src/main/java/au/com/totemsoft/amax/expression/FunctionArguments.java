package au.com.totemsoft.amax.expression;

import java.lang.reflect.Method;

import au.com.totemsoft.amax.model.Key;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class FunctionArguments {

    private final Method function;
    private final Key[] arguments;

}

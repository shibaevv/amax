package au.com.totemsoft.amax.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum RuleParamTypeEnum {

    RULE_INPUT(1, "IN", "Rule Input"),
    RULE_OUTPUT(2, "OUT", "Rule Output"),
    RULE_GENERATED_INPUT(10, "G_IN", "Rule Generated Input"),
    RULE_GENERATED_OUTPUT(20, "G_OUT", "Rule Generated Output"),
    ;

    private final int type;
    private final String code;
    private final String description;

    /**
     * Helper method(s)
     * @return
     */
    public static boolean isInput(int type) {
        return RULE_INPUT.type == type;
    }
    public static boolean isOutput(int type) {
        return RULE_OUTPUT.type == type;
    }
    public static boolean isInputGenerated(int type) {
        return RULE_GENERATED_INPUT.type == type;
    }
    public static boolean isOutputGenerated(int type) {
        return RULE_GENERATED_OUTPUT.type == type;
    }

    public static RuleParamTypeEnum valueOf(int type) {
        for (RuleParamTypeEnum item : values()) {
            if (item.type == type) {
                return item;
            }
        }
        throw new IllegalArgumentException("Unknown type #" + type);
    }

}

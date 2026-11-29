package au.com.totemsoft.amax.model;

import org.apache.commons.lang3.StringUtils;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ExposureKeyTypeEnum {

    RAW("R"),
    AGGREGATED("A"),
    TEMPLATE("T"),
    WILDCARD("W"),
    ;

    private final String type;

    public String getName() {
        return name();
    }

    public String getDescription() {
        return StringUtils.capitalize(name().toLowerCase());
    }

    /**
     * CXF JAXRS checks for static fromString(String s) method, so types with no valueOf(String) factory methods can also be dealt with
     * @param s
     * @return
     */
    public static ExposureKeyTypeEnum fromString(String s) {
        if (StringUtils.isNotBlank(s)) {
            final boolean exposureKeyType = s.length() == 1;
            for (ExposureKeyTypeEnum item : values()) {
                if (exposureKeyType) {
                    if (item.getType().equals(s)) {
                        return item;
                    }
                } else {
                    if (item.name().equals(s)) {
                        return item;
                    }
                }
            }
        }
        return null;
    }

    /**
     * Helper method(s)
     * @return
     */
    public static boolean isRaw(String type) {
        return RAW.getType().equals(type);
    }
    public static boolean isAggregated(String type) {
        return AGGREGATED.getType().equals(type);
    }
    public static boolean isTemplate(String type) {
        return TEMPLATE.getType().equals(type);
    }
    public static boolean isWildcard(String type) {
        return WILDCARD.getType().equals(type);
    }

}

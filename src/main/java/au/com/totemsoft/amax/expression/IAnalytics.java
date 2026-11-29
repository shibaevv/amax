package au.com.totemsoft.amax.expression;

public interface IAnalytics {

    String getName();

    int getPriority();

    /**
     * <p>Some examples:
     * <pre>
     *     3 + 4
     *     name.firstName
     * </pre>
     * @return the raw expression string to parse
     */
    String getExpression();

}

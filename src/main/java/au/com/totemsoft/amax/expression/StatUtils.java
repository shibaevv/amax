package au.com.totemsoft.amax.expression;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.apache.commons.math3.util.FastMath;

/**
 * StatUtils provides static methods for computing statistics based on data stored in BigDecimal[] arrays.
 */
public final class StatUtils {

    private StatUtils() {
        super();
    }

    /**
     * percent user defined function
     * @param v1
     * @param v2
     * @return
     */
    public static BigDecimal percent(BigDecimal v1, BigDecimal v2) {
        return v1 == null || v2 == null || v2.signum() == 0 ? null :
            v1.movePointRight(2).divide(v2, 4, RoundingMode.HALF_UP);
    }
    public static BigDecimal absPercent(BigDecimal v1, BigDecimal v2) {
        return v1 == null || v2 == null || v2.signum() == 0 ? null :
            v1.movePointRight(2).divide(v2, 4, RoundingMode.HALF_UP).abs();
    }

    /**
     * absMove user defined function
     * @param v1
     * @param v2
     * @return
     */
    public static BigDecimal absMove(final BigDecimal v1, final BigDecimal v2) {
        return v1 == null || v2 == null || v1.signum() == 0 ? null :
            v1.subtract(v2);
    }

    /**
     * absMovePercent user defined function
     * @param v1
     * @param v2
     * @return
     */
    public static BigDecimal absMovePercent(final BigDecimal v1, final BigDecimal v2) {
        return percent(absMove(v1, v2), v1);
    }

    private static int scale(final BigDecimal... values) {
        int scale = 0;
        for (BigDecimal value : values) {
            if (value != null && scale < value.scale()) {
                scale = value.scale();
            }
        }
        return scale;
    }

    public static BigDecimal avg(final BigDecimal... values) {
        //return org.apache.commons.math3.stat.StatUtils.mean(values);
        BigDecimal sum = sum(values);
        int scale = scale(values);
        return sum.divide(new BigDecimal(values.length), scale, RoundingMode.HALF_UP);
    }

    public static BigDecimal divide(final BigDecimal v1, final BigDecimal v2) {
        int scale = scale(v1, v2);
        return v1.divide(v2, scale, RoundingMode.HALF_UP);
    }

    public static BigDecimal min(final BigDecimal... values) {
        BigDecimal result = null;
        for (BigDecimal value : values) {
            if (result == null || result.compareTo(value) > 0) {
                result = value;
            }
        }
        return result;
    }

    public static BigDecimal max(final BigDecimal... values) {
        BigDecimal result = null;
        for (BigDecimal value : values) {
            if (result == null || result.compareTo(value) < 0) {
                result = value;
            }
        }
        return result;
    }

    public static BigDecimal multiply(final BigDecimal... values) {
        BigDecimal product = null;
        for (BigDecimal value : values) {
            if (value == null) {
                continue; // TODO: check for null or throw error ???
            }
            if (product == null) {
                product = value;
            }
            else {
                product = product.multiply(value); // TODO: check for null or throw error
            }
        }
        return product;
    }

    public static BigDecimal subtract(final BigDecimal... values) {
        BigDecimal result = null;
        for (BigDecimal value : values) {
            if (value == null) {
                continue; // TODO: check for null or throw error ???
            }
            if (result == null) {
                result = value;
            }
            else {
                result = result.subtract(value); // TODO: check for null or throw error
            }
        }
        return result;
    }

    public static BigDecimal sum(final BigDecimal... values) {
        BigDecimal result = null;
        for (BigDecimal value : values) {
            if (value == null) {
                continue; // TODO: check for null or throw error ???
            }
            if (result == null) {
                result = value;
            }
            else {
                result = result.add(value); // TODO: check for null or throw error
            }
        }
        return result;
    }

    public static BigDecimal sqrt(final BigDecimal value) {
        return multiply(value, value);
    }

    /**
     * Natural logarithm.
     */
    public static BigDecimal log(final BigDecimal value) {
        return BigDecimal.valueOf(FastMath.log(value.doubleValue()));
    }

    /**
     * Compute the base 10 logarithm.
     */
    public static BigDecimal log10(final BigDecimal value) {
        return BigDecimal.valueOf(FastMath.log10(value.doubleValue()));
    }

}

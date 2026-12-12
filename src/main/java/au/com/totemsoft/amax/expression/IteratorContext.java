package au.com.totemsoft.amax.expression;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

import org.springframework.stereotype.Component;

import au.com.totemsoft.amax.ServiceException;
import au.com.totemsoft.amax.model.Key;
import au.com.totemsoft.amax.model.SeriesDataEvent;
import au.com.totemsoft.amax.model.Tag;
import lombok.extern.log4j.Log4j2;

@Component
@Log4j2
public class IteratorContext {

    /**
     * registering user defined functions
     */
    static final Method
        itr, itrSum, itrMultiply
        ;
    static {
        try {
            itr         = IteratorContext.class.getDeclaredMethod("itr",         Key[].class, FunctionArguments.class);
            itrSum      = IteratorContext.class.getDeclaredMethod("itrSum",      Key[].class);
            itrMultiply = IteratorContext.class.getDeclaredMethod("itrMultiply", Key[].class);
        }
        catch (NoSuchMethodException e) {
            throw new SecurityException(e.getMessage(), e);
        }
    }

    /**
     * #ITR( #TMPL( #T1 ), #SUM( #INCL( #W2 ) ) )
     * @param arguments - eg {Key, Key[], Key}
     * @param functionArguments - eg {Method, Key[]}
     * @return
     */
    public static Object[] itr(final Key[] arguments, final FunctionArguments functionArguments) {
        // find tagTypeId to iterate over
        log.info("itr::functionArguments={}", functionArguments);
        Key[] eks = TemplateContext.incl(arguments);
        log.info("itr::keys={}", eks);
        int idx = findWildcardTagIndex(eks);
        log.info("itr::idx={}", idx);
        List<String> tags = findWildcardTags(eks, idx);
        log.info("itr::tags={}", tags);
        //
        Method f = functionArguments.getFunction();
        List<Key> fArguments = new ArrayList<>();
        TemplateContext.incl(fArguments, functionArguments.getArguments());
        log.info("itr::fArguments={}", fArguments);
        //
        List<Object> result = new ArrayList<>();
        for (String tag : tags) {
            Long outputKeyId = null;
            List<Key> tagEks = new ArrayList<>();
            List<BigDecimal> tagValues = new ArrayList<>();
            for (Iterator<Key> iter = fArguments.iterator(); iter.hasNext(); ) {
                Key key = iter.next();
                if (key.containTag(idx, tag)) {
                    outputKeyId = key.getId();
                    tagEks.add(key);
                    tagValues.add(key.getSeriesData().getExposure());
                    iter.remove();
                }
            }
            log.info("itr::tagValues={}, tagEks={}", tagValues, tagEks);
            try {
                log.info("itr::f={}", f);

                Object fResult = f.invoke(null, tagEks);
                //final Object fResult = expressionUtils.evaluate(evaluationContext, expression, tagEks, Object.class);

                log.info("itr::f={}, fResult={}", f, fResult);
                BigDecimal exposure = (BigDecimal) fResult;
                if (outputKeyId != null) {
                    SeriesDataEvent outputSd = SeriesDataEvent.builder()
                        .keyId(outputKeyId)
                        //.date(outputEk.getContext().getDate())
                        //.currency(outputEk.getCurrency())
//                        .context(context)
                        .build();
                    outputSd.setExposure(exposure);
                    result.add(outputSd);
                }
                else {
                    result.add(exposure);
                }
            } catch (Exception e) {
                throw new ServiceException(e);
            }
        }
        return result.toArray();
    }

    public static Object itrSum(final Key... arguments) {
        final BigDecimal[] v = Arrays.stream(arguments)
                .filter(k -> k.getSeriesData() != null)
                .map(k -> k.getSeriesData().getExposure())
                .toArray(BigDecimal[]::new);
        log.info("itrSum::arguments={}", v);
        return new FunctionArguments(ExpressionUtils.sum, arguments);
    }

    public static Object itrMultiply(final Key... arguments) {
        final BigDecimal[] v = Arrays.stream(arguments)
                .filter(k -> k.getSeriesData() != null)
                .map(k -> k.getSeriesData().getExposure())
                .toArray(BigDecimal[]::new);
        log.info("itrSum::arguments={}", v);
        return new FunctionArguments(ExpressionUtils.multiply, arguments);
    }

    private static int findWildcardTagIndex(Key[] eks) {
        for (Key ek : eks) {
            if (ek.isWildcard() || ek.isTemplate()) {
                int idx = 0;
                for (String tagName : ek.tagNames()) {
                    if (Tag.WILDCARD_TAG.equals(tagName)) {
                        return idx;
                    }
                    idx++;
                }
                throw new ServiceException("No wildcard found in " + ek);
            }
        }
        throw new ServiceException("No wildcard found in " + Arrays.asList(eks));
    }

    private static List<String> findWildcardTags(Key[] eks, int idx) {
        List<String> result = new ArrayList<>();
        for (Key ek : eks) {
            if (!ek.isWildcard() || ek.isTemplate()) {
                result.add(ek.tagNames()[idx]);
            }
        }
        return result;
    }

}

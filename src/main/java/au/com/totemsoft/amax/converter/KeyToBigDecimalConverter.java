package au.com.totemsoft.amax.converter;

import java.math.BigDecimal;

import org.springframework.core.convert.converter.Converter;

import au.com.totemsoft.amax.model.Key;
import au.com.totemsoft.amax.model.SeriesDataEvent;

public class KeyToBigDecimalConverter implements Converter<Key, BigDecimal> {

    @Override
    public BigDecimal convert(Key source) {
        SeriesDataEvent dependent = source.getSeriesData();
        return dependent == null ? null : dependent.getExposure();
    }

}

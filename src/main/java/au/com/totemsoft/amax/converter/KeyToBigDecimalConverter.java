package au.com.totemsoft.amax.converter;

import java.math.BigDecimal;

import org.springframework.core.convert.converter.Converter;

import au.com.totemsoft.amax.model.Key;
import au.com.totemsoft.amax.model.SeriesDataEvent;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class KeyToBigDecimalConverter implements Converter<Key, BigDecimal> {

    @Override
    public BigDecimal convert(Key source) {
        log.info("convert {}", source);
        SeriesDataEvent sd = source.getSeriesData();
        return sd == null ? null : sd.getExposure();
    }

}

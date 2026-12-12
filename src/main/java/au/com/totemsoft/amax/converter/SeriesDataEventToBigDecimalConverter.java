package au.com.totemsoft.amax.converter;

import java.math.BigDecimal;

import org.springframework.core.convert.converter.Converter;

import au.com.totemsoft.amax.model.SeriesDataEvent;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class SeriesDataEventToBigDecimalConverter implements Converter<SeriesDataEvent, BigDecimal> {

    @Override
    public BigDecimal convert(SeriesDataEvent source) {
        log.info("convert {}", source);
        return source.getExposure();
    }

}

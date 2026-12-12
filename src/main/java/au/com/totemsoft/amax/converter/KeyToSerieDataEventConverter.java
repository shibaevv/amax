package au.com.totemsoft.amax.converter;

import org.springframework.core.convert.converter.Converter;

import au.com.totemsoft.amax.model.Key;
import au.com.totemsoft.amax.model.SeriesDataEvent;
import lombok.extern.log4j.Log4j2;

@Log4j2
public class KeyToSerieDataEventConverter implements Converter<Key, SeriesDataEvent> {

    @Override
    public SeriesDataEvent convert(Key source) {
        log.info("convert {}", source);
        return source.getSeriesData();
    }

}

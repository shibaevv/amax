package au.com.totemsoft.amax.tool;

import org.springframework.stereotype.Component;

import au.com.totemsoft.amax.model.SeriesDataEvent;

@Component
public class SeriesDataDisruptor extends AbstractDisruptor<SeriesDataEvent> {

    public SeriesDataDisruptor() {
        super(SeriesDataEvent::new);
    }

}

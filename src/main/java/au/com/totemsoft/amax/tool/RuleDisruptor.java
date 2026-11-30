package au.com.totemsoft.amax.tool;

import org.springframework.stereotype.Component;

import au.com.totemsoft.amax.model.RuleEvent;

@Component
public class RuleDisruptor extends AbstractDisruptor<RuleEvent> {

    public RuleDisruptor() {
        super(RuleEvent::new);
    }

}

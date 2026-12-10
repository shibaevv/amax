package au.com.totemsoft.amax.tool;

import org.springframework.stereotype.Component;

import au.com.totemsoft.amax.model.Key;

@Component
public class KeyDisruptor extends AbstractDisruptor<Key> {

    public KeyDisruptor() {
        super(Key::new);
    }

}

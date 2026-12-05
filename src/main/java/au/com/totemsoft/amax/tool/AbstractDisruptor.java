package au.com.totemsoft.amax.tool;

import java.util.concurrent.ThreadFactory;

import com.lmax.disruptor.EventFactory;
import com.lmax.disruptor.WaitStrategy;
import com.lmax.disruptor.dsl.Disruptor;
import com.lmax.disruptor.dsl.ProducerType;
import com.lmax.disruptor.util.DaemonThreadFactory;

import au.com.totemsoft.amax.model.AbstractEvent;

public abstract class AbstractDisruptor<T extends AbstractEvent<?>> extends Disruptor<T> {

    // Specify the size of the ring buffer, must be power of 2.
    private static final int BUFFER_SIZE = 256 * 1024;

    private static final ThreadFactory THREAD_FACTORY = DaemonThreadFactory.INSTANCE;

    protected AbstractDisruptor(EventFactory<T> eventFactory, ProducerType producerType, WaitStrategy waitStrategy) {
        super(eventFactory, BUFFER_SIZE, THREAD_FACTORY, producerType, waitStrategy);
    }

    protected AbstractDisruptor(EventFactory<T> eventFactory) {
        super(eventFactory, BUFFER_SIZE, THREAD_FACTORY/*, ProducerType.MULTI, new BlockingWaitStrategy()*/);
    }

}

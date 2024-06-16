package org.ning.waitStrategy;

import org.ning.MySequence;

import java.util.List;

/**
 * 消费者在队列为空，需要阻塞等待生产者生产新的事件。等待的策略可以有很多，比如无限循环的自旋，基于条件变量的阻塞/唤醒等。
 * disruptor的等待策略抽象出了两个方法，
 *          1.一个是被消费者调用，用于阻塞等待的方法waitFor（类似jdk Condition的await）；
 *          2.另一个是被生产者在publish发布时调用的方法signalWhenBlocking，用于唤醒可能阻塞于waitFor的消费者（类似jdk Condition的signal）
 */
public interface MyWaitStrategy {

    /**
     * 类似jdk Condition的await，如果不满足条件就会阻塞在该方法内，不返回
     * */
    long waitFor(long currentConsumeSequence, MySequence currentProducerSequence, List<MySequence> dependentSequencesList) throws InterruptedException;

    /**
     * 类似jdk Condition的signal，唤醒waitFor阻塞在该等待策略对象上的消费者线程
     * */
    void signalWhenBlocking();
}

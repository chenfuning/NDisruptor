package org.ning;

public interface MyWorkHandler<T> {
    /**
     * 消费者消费事件
     * @param event 事件对象本身
     * */
    void consume(T event);
}

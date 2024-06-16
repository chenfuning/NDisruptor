package org.ning;

import org.ning.waitStrategy.MyWaitStrategy;

import java.util.List;

/**
 *
 */
public class MyRingBuffer<T> {
    // 对象数组
    private final T[] elementList;
    // 生产者序列器
    private final MySingleProducerSequencer mySingleProducerSequencer;
    private final int ringBufferSize;
    private final int mask;
    public MyRingBuffer(MySingleProducerSequencer mySingleProducerSequencer, MyEventFactory<T> myEventFactory) {
        int bufferSize = mySingleProducerSequencer.getRingBufferSize();
        if (Integer.bitCount(bufferSize) != 1) {
            // ringBufferSize需要是2的倍数，类似hashMap，求余数时效率更高
            throw new IllegalArgumentException("bufferSize must be a power of 2");
        }

        this.mySingleProducerSequencer = mySingleProducerSequencer;
        this.ringBufferSize = bufferSize;
        this.elementList = (T[]) new Object[bufferSize];
        // 回环掩码
        this.mask = ringBufferSize-1;

        // 预填充事件对象（后续生产者/消费者都只会更新事件对象，不会发生插入、删除等操作，避免GC）
        for(int i=0; i<this.elementList.length; i++){
            this.elementList[i] = myEventFactory.newInstance();
        }
    }

    public T get(long sequence){
        // 由于ringBuffer的长度是2次幂，mask为2次幂-1，因此可以将求余运算优化为位运算
        int index = (int) (sequence & mask);
        return elementList[index];
    }

    public long next(){
        return this.mySingleProducerSequencer.next();
    }

    public long next(int n){
        return this.mySingleProducerSequencer.next(n);
    }

    public void publish(Long index){
        this.mySingleProducerSequencer.publish(index);
    }

    public MySequenceBarrier newBarrier() {
        return this.mySingleProducerSequencer.newBarrier();
    }

    public MySequenceBarrier newBarrier(MySequence... dependenceSequences) {
        return this.mySingleProducerSequencer.newBarrier(dependenceSequences);
    }

    public static <E> MyRingBuffer<E> createSingleProducer(MyEventFactory<E> factory, int bufferSize, MyWaitStrategy waitStrategy) {
        MySingleProducerSequencer sequencer = new MySingleProducerSequencer(bufferSize, waitStrategy);
        return new MyRingBuffer<>(sequencer,factory);
    }

    public void addGatingConsumerSequenceList(MySequence consumerSequence){
        this.mySingleProducerSequencer.addGatingConsumerSequenceList(consumerSequence);
    }

    public void addGatingConsumerSequenceList(MySequence... consumerSequences){
        this.mySingleProducerSequencer.addGatingConsumerSequenceList(consumerSequences);
    }

    public MySequence getCurrentProducerSequence(){
        return this.mySingleProducerSequencer.getCurrentProducerSequence();
    }

}

//package org.ning;
//
//import org.ning.waitStrategy.MyBlockingWaitStrategy;
//import org.ning.waitStrategy.MyWaitStrategy;
//
//public class demo {
//
//    public static void main(String[] args) {
//        // 环形队列容量为16（2的4次方）
//        int ringBufferSize = 16;
//
//        // 创建环形队列
//        MyRingBuffer<OrderEventModel> myRingBuffer = MyRingBuffer.createSingleProducer(
//                new OrderEventProducer(), ringBufferSize, new MyBlockingWaitStrategy());
//
//        // 获得ringBuffer的序列屏障（v1版本的序列屏障内只维护生产者的序列）
//        MySequenceBarrier mySequenceBarrier = myRingBuffer.newBarrier();
//        // 基于序列屏障，创建消费者
//        MyBatchEventProcessor<OrderEventModel> eventProcessor =
//                new MyBatchEventProcessor<>(myRingBuffer, new OrderEventHandler(), mySequenceBarrier);
//
//        // RingBuffer设置消费者的序列，用于控制生产速度
//        MySequence consumeSequence = eventProcessor.getCurrentConsumeSequence();
//        myRingBuffer.setConsumerSequence(consumeSequence);
//
//        // 启动消费者线程
//        new Thread(eventProcessor).start();
//
//        // 生产者发布100个事件
//        for(int i=0; i<100; i++) {
//            long nextIndex = myRingBuffer.next();
//            OrderEventModel orderEvent = myRingBuffer.get(nextIndex);
//            orderEvent.setMessage("message-"+i);
//            orderEvent.setPrice(i * 10);
//            System.out.println("生产者发布事件：" + orderEvent);
//            myRingBuffer.publish(nextIndex);
//        }
//    }
//}
//
///**
// * 订单事件对象
// */
//class OrderEventModel {
//
//    private String message;
//    private int price;
//
//    public String getMessage() {
//        return message;
//    }
//
//    public void setMessage(String message) {
//        this.message = message;
//    }
//
//    public int getPrice() {
//        return price;
//    }
//
//    public void setPrice(int price) {
//        this.price = price;
//    }
//}
//
///**
// * 订单事件工厂
// */
//class OrderEventProducer implements MyEventFactory<OrderEventModel> {
//    @Override
//    public OrderEventModel newInstance() {
//        return new OrderEventModel();
//    }
//}
//
///**
// * 订单事件处理器
// */
//class OrderEventHandler implements MyEventHandler<OrderEventModel> {
//    @Override
//    public void consume(OrderEventModel event, long sequence, boolean endOfBatch) {
//        System.out.println("消费者消费事件" + event + " sequence=" + sequence + " endOfBatch=" + endOfBatch);
//    }
//}

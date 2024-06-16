//package org.ning;
//
//import org.ning.waitStrategy.MyBlockingWaitStrategy;
//
//import java.util.HashSet;
//
//public class demo2 {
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
//        // ================================== 基于生产者序列屏障，创建消费者A
//        MyBatchEventProcessor<OrderEventModel> eventProcessorA =
//                new MyBatchEventProcessor<>(myRingBuffer, new OrderEventHandler("consumerA"), mySequenceBarrier);
//        MySequence consumeSequenceA = eventProcessorA.getCurrentConsumeSequence();
//        // RingBuffer监听消费者A的序列
//        myRingBuffer.addGatingConsumerSequenceList(consumeSequenceA);
//        // ================================== 基于生产者序列屏障，创建消费者B
//        MyBatchEventProcessor<OrderEventModel> eventProcessorB =
//                new MyBatchEventProcessor<>(myRingBuffer, new OrderEventHandler("consumerB"), mySequenceBarrier);
//        MySequence consumeSequenceB = eventProcessorB.getCurrentConsumeSequence();
//        // RingBuffer监听消费者B的序列
//        myRingBuffer.addGatingConsumerSequenceList(consumeSequenceB);
//
//        // ================================== 消费者C依赖上游的消费者A，B，通过消费者A、B的序列号创建序列屏障（构成消费的顺序依赖）
//        MySequenceBarrier mySequenceBarrierC = myRingBuffer.newBarrier(consumeSequenceA,consumeSequenceB);
//        // 基于序列屏障，创建消费者C
//        MyBatchEventProcessor<OrderEventModel> eventProcessorC =
//                new MyBatchEventProcessor<>(myRingBuffer, new OrderEventHandler("consumerC"), mySequenceBarrierC);
//        MySequence consumeSequenceC = eventProcessorC.getCurrentConsumeSequence();
//        // RingBuffer监听消费者C的序列
//        myRingBuffer.addGatingConsumerSequenceList(consumeSequenceC);
//
//        // ================================== 消费者E依赖上游的消费者C，通过消费者C的序列号创建序列屏障（构成消费的顺序依赖）
//        MySequenceBarrier mySequenceBarrierE = myRingBuffer.newBarrier(consumeSequenceC);
//        // 基于序列屏障，创建消费者E
//        MyBatchEventProcessor<OrderEventModel> eventProcessorE =
//                new MyBatchEventProcessor<>(myRingBuffer, new OrderEventHandler("consumerE"), mySequenceBarrierE);
//        MySequence consumeSequenceE = eventProcessorE.getCurrentConsumeSequence();
//        // RingBuffer监听消费者E的序列
//        myRingBuffer.addGatingConsumerSequenceList(consumeSequenceE);
//
//        // ================================== 消费者D依赖上游的消费者A,B，通过消费者A、B的序列号创建序列屏障（构成消费的顺序依赖）
//        MySequenceBarrier mySequenceBarrierD = myRingBuffer.newBarrier(consumeSequenceA,consumeSequenceB);
//        // 基于序列屏障，创建消费者D
//        MyBatchEventProcessor<OrderEventModel> eventProcessorD =
//                new MyBatchEventProcessor<>(myRingBuffer, new OrderEventHandler("consumerD"), mySequenceBarrierD);
//        MySequence consumeSequenceD = eventProcessorD.getCurrentConsumeSequence();
//        // RingBuffer监听消费者D的序列
//        myRingBuffer.addGatingConsumerSequenceList(consumeSequenceD);
//
//        // ================================== 消费者F依赖上游的消费者D，通过消费者D的序列号创建序列屏障（构成消费的顺序依赖）
//        MySequenceBarrier mySequenceBarrierF = myRingBuffer.newBarrier(consumeSequenceD);
//        // 基于序列屏障，创建消费者F
//        MyBatchEventProcessor<OrderEventModel> eventProcessorF =
//                new MyBatchEventProcessor<>(myRingBuffer, new OrderEventHandler("consumerF"), mySequenceBarrierF);
//        MySequence consumeSequenceF = eventProcessorF.getCurrentConsumeSequence();
//        // RingBuffer监听消费者F的序列
//        myRingBuffer.addGatingConsumerSequenceList(consumeSequenceF);
//
//        // ================================== 消费者G依赖上游的消费者D，通过消费者D的序列号创建序列屏障（构成消费的顺序依赖）
//        MySequenceBarrier mySequenceBarrierG = myRingBuffer.newBarrier(consumeSequenceD);
//        // 基于序列屏障，创建消费者G
//        MyBatchEventProcessor<OrderEventModel> eventProcessorG =
//                new MyBatchEventProcessor<>(myRingBuffer, new OrderEventHandler("consumerG"), mySequenceBarrierG);
//        MySequence consumeSequenceG = eventProcessorG.getCurrentConsumeSequence();
//        // RingBuffer监听消费者G的序列
//        myRingBuffer.addGatingConsumerSequenceList(consumeSequenceG);
//        // 启动消费者线程
//        new Thread(eventProcessorA).start();
//        new Thread(eventProcessorB).start();
//        new Thread(eventProcessorC).start();
//        new Thread(eventProcessorD).start();
//        new Thread(eventProcessorE).start();
//        new Thread(eventProcessorF).start();
//        new Thread(eventProcessorG).start();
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
//    private String consumerName;
//
//    private Integer productCount;
//
//    private HashSet<String> uniqueSet;
//
//    public OrderEventHandler(String consumerName) {
//        this.consumerName = consumerName;
//    }
//
//    public OrderEventHandler(String consumerName, Integer productCount) {
//        this.consumerName = consumerName;
//        this.productCount = productCount;
//        this.uniqueSet = new HashSet<>();
//    }
//
//    @Override
//    public void consume(OrderEventModel event, long sequence, boolean endOfBatch) {
//        if (uniqueSet != null){
//            boolean notAlreadyExist = uniqueSet.add(event.getMessage());
//            if(!notAlreadyExist){
//                System.out.println(consumerName + " 重复消费者消费事件" + event + " sequence=" + sequence + " endOfBatch=" + endOfBatch + "!!!!!!");
//            }
//        }
//        System.out.println(consumerName + " 消费者消费事件" + event + " sequence=" + sequence + " endOfBatch=" + endOfBatch);
//    }
//
//}

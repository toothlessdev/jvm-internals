package jvm.multithreading;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;

public class LockRaceCounterSolutionDemo {
    interface Counter {
        int getCount();
        void increase();
    }

    static class PlainCounter implements Counter {
        private int count;

        @Override
        public int getCount() {
            return this.count;
        }

        @Override
        public void increase() {
            this.count++;   
        }    
    }

    static class SynchronizedCounter implements Counter{
        private int count;

        @Override
        public synchronized int getCount() {
            return this.count;
        }

        /*
            메서드에 synchronized 를 붙이면
            this 객체의 monitored lock 을 사용
            
            Monitored Lock
            - race 가 없으면 객체 header 에 CAS 로 lock 표시
            - race 가 있으면 가벼운 spin lock 으로 Thread.State.BLOCKED
         */
        @Override
        public synchronized void increase() {
            this.count++;
        }
    }

    static class LockCounter implements Counter {
        private final ReentrantLock lock = new ReentrantLock();
        private int count;

        @Override
        public int getCount() {
            lock.lock();
            try { 
                return count;
            } finally { 
                lock.unlock(); 
            }
        }

        @Override
        public void increase() {
            lock.lock();
            try {
                count++;
            } finally {
                lock.unlock();
            }
        }
    }

     static class AtomicCounter implements Counter {
        private final AtomicInteger count = new AtomicInteger();

        @Override
        public int getCount() {
            return count.get();
        }

        @Override
        public void increase() {
            count.incrementAndGet();
        }
     }

     static void run(String name, Counter counter) throws InterruptedException {
        Runnable job = () -> {
            for(int i = 0; i < 100_000; i++) {
                counter.increase();
            }
        };
        Thread thread1 = new Thread(job);
        Thread thread2 = new Thread(job);

        thread1.start();
        thread2.start();

        thread1.join();
        thread2.join();

        System.out.println(name + ": " + counter.getCount());
     }

    public static void main(String[] args) throws Exception {
        run("Plain Counter", new PlainCounter());
        run("Sync Counter", new SynchronizedCounter());
        run("Lock Counter", new LockCounter());
        run("Atomic Counter", new AtomicCounter());
    }
}
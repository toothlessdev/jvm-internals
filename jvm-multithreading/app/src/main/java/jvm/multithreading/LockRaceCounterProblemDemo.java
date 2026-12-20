package jvm.multithreading;

public class LockRaceCounterProblemDemo {
    static class Counter {
        private int count = 0;

        public Counter(int count) {
            this.count = count;
        }

        public int getCount() {
            return this.count;
        }

        public void increase() {
            count++;
        }
    } 

    public static void main(String[] args) throws InterruptedException {
        // Counter 객체는 HEAP 에 저장되어서 여러 스레드가 공유함
        Counter counter = new Counter(0);

        Runnable job = () -> {
            for(int i = 0; i < 100_000 ; i++) {
                counter.increase();
            }
            // Runnable 이 끝나면 Thread.State.TERMINATED 로 전이
        };


        Thread t1 = new Thread(job);
        Thread t2 = new Thread(job);

        t1.start();
        t2.start();
        // MainThread 는 Thread.State.RUNNABLE 상태

        // thread.join()
        // : 호출부 (main) 에서 해당 thread 의 Thread.State.TERMINATED 로 전이될때까지 기다림 WAITING
        t1.join();
        t2.join();

        System.out.println("counter: " + counter.getCount());
    }
}

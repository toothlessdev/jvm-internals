package jvm.multithreading;

/*
synchronized 는 JVM 내부의 Monitor Lock 을 사용
- race 가 없으면 가벼운 락으로 처리 (객체 헤더에 CAS 로 lock 표시)
- race 가 있으면 spin lock 으로 Thread.State.BLOCKED (synchronized lock 을 얻으려고 기다리는 상태)

참고 : WAITING 은 누군가 깨워주길 기다리는 상태 (wait, join, park 를 호출했을때)
*/

public class LockSynchronizedDemo {
    static int count = 0;
    
    private static final Object lock = new Object();

    public static void main(String[] args) throws Exception {
        Thread thread = new Thread(() -> {
            synchronized(lock) {
                count++;
            }
        });

        // main() 이 락 선점
        synchronized (lock) {
            System.out.println("(1) : " + thread.getState());

            thread.start();
            Thread.sleep(100);
            
            System.out.println("(2) : " + thread.getState());
        }
        thread.join();
        
        System.out.println("(3) : " + thread.getState());
        System.out.println("count: " + count);
    }
}

package jvm.multithreading;

import java.util.concurrent.locks.ReentrantLock;

/*
JVM 메모리 구조

<스레드마다 별도 영역에 저장>
- PC Register : 실행중인 JVM 명령어의 위치
- Stack  : 메서드 호출, 지역변수
- Native Method Stack : Java 가 아닌 C/C++ 로 짠 코드 호출스택 (jni)

<스레드끼리 공유할 수 있는 영역>
- Heap   : new 로 만든 실제 객체와 필드
- Method : 클래스 정보, static 변수

*/

public class LockReentrantDemo {
    static int count = 0;

    /*
    Re + entrant
    이미 락을 가진 스레드가 같은 락에 다시 들어올 수 있음
    => lock 을 두번 잡으면 내부 카운트가 올라가고 unlock 도 그만큼 해야 완전히 풀림
    */
    static final ReentrantLock lock = new ReentrantLock(
        /* 
            fair : 가장오래된 스레드 부터 FIFO
            (default) nonfair : 락이 풀리는 순간 새로 들어온 스레드가 줄서온 스레드 보다 락을 먼저 낚아챌수 있음. 대기순서 무시
            => OS 스케줄러가 바뀌는건 아니고 락 대기열에서 누구를 먼저 깨울지만 달라짐      
        */
    );

    public static void main(String[] args) throws Exception {
        lock.lock();

        Thread thread = new Thread(() -> {
            lock.lock();
            try {
                count++;
            } finally {
                lock.unlock();
            }
        });

        System.out.println("(1) : " + thread.getState());
        thread.start();

        Thread.sleep(100); 
        // Interrupted Exception : sleep, wait, join 으로 멈춰있는동안 다른 스레드가 interrupt 호출시 발생

        System.out.println("(2) : " + thread.getState());
        // Thread.State.WAITING 
        // : Reentrant Lock 은 락을 못 얻은 경우 LockSupport.park 로 스레드 cpu 를 쓰지 않고 재움
        //   락이 풀리면 LockSupport.unpark 로 대기열 맨 앞 스레드를 깨움 (spin x)
        //   (vs synchronized : race 가 없으면 가벼운 락으로 빨리 처리하고 경쟁이 생기면 jvm 이 스핀하며 기다리다가 안풀리면 스레드를 깨움)
        
        lock.unlock();

        thread.join();
        System.out.println("(3) : " + thread.getState());
        System.out.println("count : " + count);
    }
}

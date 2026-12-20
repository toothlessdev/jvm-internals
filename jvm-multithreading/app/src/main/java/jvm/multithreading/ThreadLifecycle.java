package jvm.multithreading;

public class ThreadLifecycle {
    public static void main(String args[]) throws Exception{
        Runnable job = () -> {
            System.out.println(Thread.currentThread().getState());
            // Thread.State.RUNNABLE (자기 자신이 실행 중일 때 찍으면 항상 RUNNABLE)

            System.out.println("start executing job...");
            try {
                Thread.sleep(300); // TIMED_WAITING
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.out.println("finished executing job...");
        };

        Thread thread = new Thread(job);
        System.out.println(thread.getState()); // Thread.State.NEW

        thread.start(); // Thread.State.RUNNABLE

        System.out.println(thread.getState()); // RUNNABLE (또는 곧바로 TIMED_WAITING)

        Thread.sleep(50);
        System.out.println(thread.getState()); // TIMED_WAITING (job 안의 sleep(300) 중)

        // main 의 WAITING 은 main 스스로 찍을 수 없으므로 관찰자 스레드가 대신 찍는다
        Thread mainThread = Thread.currentThread();
        Thread observer = new Thread(() -> {
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            System.out.println("main : " + mainThread.getState()); // WAITING (join 중)
        });
        observer.start();

        thread.join(); // 이 동안 main 은 WAITING
        System.out.println(thread.getState()); // TERMINATED

    }
}

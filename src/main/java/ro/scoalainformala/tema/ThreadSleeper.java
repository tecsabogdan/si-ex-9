package ro.scoalainformala.tema;

public class ThreadSleeper implements Sleeper {

    @Override
    public void sleepSeconds(int seconds) {
        try {
            Thread.sleep(seconds * 1000L);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
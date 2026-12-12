package lab;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Guarded block with wait()/notifyAll() (syllabus: inter-thread communication,
 * producer-consumer coordination, correct monitor usage).
 */
public class BoundedBuffer<T> {

    private final Queue<T> queue = new LinkedList<>();
    private final int capacity;

    public BoundedBuffer(int capacity) {
        this.capacity = capacity;
    }

    public synchronized void put(T item) throws InterruptedException {
        while (queue.size() == capacity) {
            wait();                 // buffer full: producer waits
        }
        queue.add(item);
        notifyAll();                // wake the consumer
    }

    public synchronized T take() throws InterruptedException {
        while (queue.isEmpty()) {
            wait();                 // buffer empty: consumer waits
        }
        T item = queue.poll();
        notifyAll();                // wake the producer
        return item;
    }
}

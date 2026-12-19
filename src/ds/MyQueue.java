package ds;

public class MyQueue<T> {
    private Object[] a;
    private int head = 0;
    private int size = 0;

    public MyQueue() { this(8); }

    public MyQueue(int capacity) {
        a = new Object[Math.max(1, capacity)];
    }

    public void enqueue(T x) {
        if (size == a.length) grow();
        a[(head + size) % a.length] = x;
        size++;
    }

    public T dequeue() {
        if (size == 0) return null;
        T x = peek();
        a[head] = null;              
        head = (head + 1) % a.length;
        size--;
        return x;
    }

    @SuppressWarnings("unchecked")
    public T peek() {
        return size == 0 ? null : (T) a[head];
    }

    public boolean isEmpty() { return size == 0; }

    public int size() { return size; }

    private void grow() {
        Object[] b = new Object[a.length * 2];
        for (int i = 0; i < size; i++) b[i] = a[(head + i) % a.length];
        a = b;
        head = 0;
    }
}

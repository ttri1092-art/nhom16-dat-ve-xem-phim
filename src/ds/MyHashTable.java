package ds;

public class MyHashTable<K, V> {

    private Node<K, V>[] table;
    private int size;
    private int capacity = 16;

    @SuppressWarnings("unchecked")
    public MyHashTable() {
        table = (Node<K, V>[]) new Node[capacity];
        size = 0;
    }
    private int hash(K key) {
        String str = key.toString();
        int hash = 0;

        for (int i = 0; i < str.length(); i++) {
            hash = 31 * hash + str.charAt(i);
        }

        return Math.floorMod(hash, capacity);
    }
    public void put(K key, V value) {
        int index = hash(key);
        Node<K, V> current = table[index];

        while (current != null) {
            if (current.key.equals(key)) {
                current.value = value;
                return;
            }
            current = current.next;
        }
        Node<K, V> newNode = new Node<>(key, value);
        newNode.next = table[index];
        table[index] = newNode;
        size++;

        if ((double) size / capacity > 0.75) {
            rehash();
        }
    }
    public V get(K key) {
        int index = hash(key);
        Node<K, V> current = table[index];

        while (current != null) {
            if (current.key.equals(key)) {
                return current.value;
            }
            current = current.next;
        }

        return null;
    }
    public V remove(K key) {
        int index = hash(key);
        Node<K, V> current = table[index];
        Node<K, V> previous = null;

        while (current != null) {
            if (current.key.equals(key)) {
                if (previous == null) {
                    table[index] = current.next;
                } else {
                    previous.next = current.next;
                }

                size--;
                return current.value;
            }

            previous = current;
            current = current.next;
        }

        return null;
    }
    public boolean containsKey(K key) {
        return get(key) != null;
    }
    public int size() {
        return size;
    }
    @SuppressWarnings("unchecked")
    private void rehash() {
        Node<K, V>[] oldTable = table;

        capacity *= 2;
        table = (Node<K, V>[]) new Node[capacity];

        for (Node<K, V> head : oldTable) {
            while (head != null) {
                Node<K, V> next = head.next;

                int index = hash(head.key);
                head.next = table[index];
                table[index] = head;

                head = next;
            }
        }
    }
}

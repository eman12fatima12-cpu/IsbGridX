package dsa;
public class HashTableChaining {
    private static class Node {
        String key;
        int value;
        Node next;

        Node(String key, int value) {
            this.key = key;
            this.value = value;
            this.next = null;
        }
    }

    private Node[] buckets;
    private int capacity;
    private int size;
    private int collisions;

    public HashTableChaining(int capacity) {
        this.capacity = capacity;
        this.buckets = new Node[capacity];
        this.size = 0;
        this.collisions = 0;
    }

    // Custom hash function for strings (polynomial rolling hash)
    private int hash(String key) {
        long hashVal = 0;
        long p = 31;
        for (int i = 0; i < key.length(); i++) {
            hashVal = (hashVal * p + key.charAt(i)) % capacity;
        }
        return (int) Math.abs(hashVal);
    }

    public void insert(String key, int value) {
        int idx = hash(key);
        Node head = buckets[idx];
        Node curr = head;
        while (curr != null) {
            if (curr.key.equalsIgnoreCase(key)) {
                curr.value = value;
                return;
            }
            curr = curr.next;
        }
        if (head != null) {
            collisions++;
        }
        Node newNode = new Node(key, value);
        newNode.next = head;
        buckets[idx] = newNode;
        size++;
    }

    public Integer get(String key) {
        int idx = hash(key);
        Node curr = buckets[idx];
        while (curr != null) {
            if (curr.key.equalsIgnoreCase(key)) {
                return curr.value;
            }
            curr = curr.next;
        }
        return null;
    }

    public boolean remove(String key) {
        int idx = hash(key);
        Node curr = buckets[idx];
        Node prev = null;
        while (curr != null) {
            if (curr.key.equalsIgnoreCase(key)) {
                if (prev == null) {
                    buckets[idx] = curr.next;
                } else {
                    prev.next = curr.next;
                }
                size--;
                return true;
            }
            prev = curr;
            curr = curr.next;
        }
        return false;
    }

    public double getLoadFactor() {
        return (double) size / capacity;
    }

    public void display() {
        System.out.println("\n--- Hash Table (Separate Chaining) ---");
        for (int i = 0; i < capacity; i++) {
            System.out.print("Bucket[" + i + "]: ");
            Node curr = buckets[i];
            if (curr == null) {
                System.out.println("EMPTY");
            } else {
                while (curr != null) {
                    System.out.print("[" + curr.key + " -> idx " + curr.value + "]");
                    if (curr.next != null) System.out.print(" -> ");
                    curr = curr.next;
                }
                System.out.println();
            }
        }
        System.out.println("Total Entries: " + size);
        System.out.println("Total Collisions: " + collisions);
        System.out.printf("Load Factor: %.2f%n", getLoadFactor());
    }
}
package dsa;
import java.util.ArrayList;

public class MinHeap {
    public static class HeapNode {
        int vertex;
        int parent;
        double key;

        public HeapNode(int vertex, int parent, double key) {
            this.vertex = vertex;
            this.parent = parent;
            this.key = key;
        }
    }

    private ArrayList<HeapNode> heap;

    public MinHeap() {
        heap = new ArrayList<>();
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    public void push(HeapNode node) {
        heap.add(node);
        siftUp(heap.size() - 1);
    }

    public HeapNode pop() {
        if (heap.isEmpty()) return null;
        HeapNode min = heap.get(0);
        HeapNode last = heap.remove(heap.size() - 1);
        if (!heap.isEmpty()) {
            heap.set(0, last);
            siftDown(0);
        }
        return min;
    }

    private void siftUp(int i) {
        while (i > 0) {
            int p = (i - 1) / 2;
            if (heap.get(i).key < heap.get(p).key) {
                swap(i, p);
                i = p;
            } else {
                break;
            }
        }
    }

    private void siftDown(int i) {
        int n = heap.size();
        while (true) {
            int left = 2 * i + 1;
            int right = 2 * i + 2;
            int smallest = i;
            if (left < n && heap.get(left).key < heap.get(smallest).key) smallest = left;
            if (right < n && heap.get(right).key < heap.get(smallest).key) smallest = right;
            if (smallest != i) {
                swap(i, smallest);
                i = smallest;
            } else {
                break;
            }
        }
    }

    private void swap(int i, int j) {
        HeapNode temp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, temp);
    }
}
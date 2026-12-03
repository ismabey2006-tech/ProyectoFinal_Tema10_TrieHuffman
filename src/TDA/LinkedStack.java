package TDA;

public class LinkedStack<E> implements Stack<E> {
    private SingleLinkedList<E> stack = new SingleLinkedList<>();
    public LinkedStack() {}

    @Override
    public int size() {
        return stack.size();
    }

    @Override
    public boolean isEmpty() {
        return stack.isEmpty();
    }

    @Override
    public void push(E e) {
        stack.addFirst(e);
    }

    @Override
    public E top() {
        return stack.first();
    }

    @Override
    public E pop() {
        return stack.removeFirst();
    }
}

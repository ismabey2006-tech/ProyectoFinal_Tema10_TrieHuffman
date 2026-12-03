package TDA;

import java.util.Iterator;

public class LinkedListIterator<T> implements Iterator<T> {
    Node<T> current;

    public LinkedListIterator(SingleLinkedList<T> list) {
        current = getHead(list);
    }

    @Override
    public boolean hasNext() {
        return current != null;
    }

    @Override
    public T next() {
        T element = current.getElement();
        current = current.getNext();
        return element;
    }

    @SuppressWarnings("unchecked")
    private Node<T> getHead(SingleLinkedList<T> list) {
        try {
            java.lang.reflect.Field field = SingleLinkedList.class.getDeclaredField("head");
            field.setAccessible(true);
            return (Node<T>) field.get(list);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }
        return null;
    }
}

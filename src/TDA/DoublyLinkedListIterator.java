package TDA;

import java.util.Iterator;

public class DoublyLinkedListIterator<E> implements Iterator<E> {
    BiNode<E> current;

    public DoublyLinkedListIterator(DoublyLinkedList<E> list) {
        current = getHead(list).getNext();
    }

    @Override
    public boolean hasNext() {
        return current != null && current.getElement() != null;
    }

    @Override
    public E next() {
        E element = current.getElement();
        current = current.getNext();
        return element;
    }

    @SuppressWarnings("unchecked")
    private BiNode<E> getHead(DoublyLinkedList<E> list) {
        try {
            java.lang.reflect.Field field = DoublyLinkedList.class.getDeclaredField("header");
            field.setAccessible(true);
            return (BiNode<E>) field.get(list);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }
        return null;
    }
}

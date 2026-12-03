package TDA;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class SinglyLinkedList<E> implements Iterable<E> {
private static class Node<E> {
private E element;
private Node<E> next;

        public Node(E e, Node<E> n) {
            element = e;
            next = n;
        }

        public E getElement() { return element; }
        public Node<E> getNext() { return next; }
        public void setNext(Node<E> n) { next = n; }
    }

    private Node<E> head = null;
    private Node<E> tail = null;
    private int size = 0;

    public SinglyLinkedList() { }

    public int size() { return size; }
    public boolean isEmpty() { return size == 0; }

    public E first() {
        if (isEmpty()) return null;
        return head.getElement();
    }

    public E last() {
        if (isEmpty()) return null;
        return tail.getElement();
    }

    public void addFirst(E e) {
        head = new Node<>(e, head);
        if (size == 0)
            tail = head;
        size++;
    }

    public void addLast(E e) {
        Node<E> newest = new Node<>(e, null);
        if (isEmpty())
            head = newest;
        else
            tail.setNext(newest);
        tail = newest;
        size++;
    }

    public E removeFirst() {
        if (isEmpty()) return null;
        E answer = head.getElement();
        head = head.getNext();
        size--;
        if (size == 0)
            tail = null;
        return answer;
    }

    /**
     * Recorre del primero al ultimo sin retirar elementos.
     * No modificar la estructura mientras se utiliza el iterador.
     */
    @Override
    public Iterator<E> iterator() {
        return new ListIterator();
    }

    // Cada iterador conserva su propia posicion en la lista.
    private class ListIterator implements Iterator<E> {
        private Node<E> actual = head;

        @Override
        public boolean hasNext() {
            return actual != null;
        }

        @Override
        public E next() {
            if (!hasNext()) {
                throw new NoSuchElementException("No quedan elementos");
            }
            E elemento = actual.getElement();
            actual = actual.getNext();
            return elemento;
        }

        @Override
        public void remove() {
            throw new UnsupportedOperationException("El iterador solo permite recorrer");
        }
    }
}

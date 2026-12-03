package TDA;

import java.util.Iterator;
import java.util.NoSuchElementException;

public class LinkedPositionalList<E> implements PositionalList<E> {

    private NodeGraph<E> header;
    private NodeGraph<E> trailer;
    private int size = 0;

    public LinkedPositionalList() {
        header = new NodeGraph<>(null, null, null);
        trailer = new NodeGraph<>(null, header, null);
        header.setNext(trailer);
    }

    @Override
    public Position<E> first() {
        if (isEmpty()) return null;
        return position(header.getNext());
    }

    @Override
    public Position<E> last() {
        if (isEmpty()) return null;
        return position(trailer.getPrevious());
    }

    @Override
    public Position<E> before(Position<E> p) throws IllegalStateException {
        NodeGraph<E> node = validate(p);
        return position(node.getPrevious());
    }

    @Override
    public Position<E> after(Position<E> p) throws IllegalStateException {
        NodeGraph<E> node = validate(p);
        return position(node.getNext());
    }

    private Position<E> addBetween(E element, NodeGraph<E> predecessor, NodeGraph<E> successor) {
        NodeGraph<E> newest = new NodeGraph<>(element, predecessor, successor);
        predecessor.setNext(newest);
        successor.setPrevious(newest);
        size++;
        return newest;
    }

    @Override
    public Position<E> addFirst(E element) {
        return this.addBetween(element, header, header.getNext());
    }

    @Override
    public Position<E> addLast(E element) {
        return this.addBetween(element, trailer.getPrevious(), trailer);
    }

    @Override
    public Position<E> addBefore(Position<E> position, E element) throws IllegalStateException {
        NodeGraph<E> node = validate(position);
        return this.addBetween(element, node.getPrevious(), node);
    }

    @Override
    public Position<E> addAfter(Position<E> position, E element) throws IllegalStateException {
        NodeGraph<E> node = validate(position);
        return this.addBetween(element, node, node.getNext());
    }

    @Override
    public E set(Position<E> position, E element) throws IllegalStateException {
        NodeGraph<E> node = validate(position);
        E removed = node.getElement();
        node.setElement(element);
        return removed;
    }

    @Override
    public E remove(Position<E> position) throws IllegalArgumentException {
        NodeGraph<E> node = validate(position);
        if (node == null) throw new IllegalArgumentException("Invalid position");

        NodeGraph<E> predecessorNode = node.getPrevious();
        NodeGraph<E> sucessorNode = node.getNext();
        predecessorNode.setNext(sucessorNode);
        sucessorNode.setPrevious(predecessorNode);

        size--;

        E element = node.getElement();

        node.setElement(null);
        node.setPrevious(null);
        node.setNext(null);

        return element;
    }

    @Override
    public int size() {
        return this.size;
    }

    @Override
    public boolean isEmpty() {
        return this.size == 0;
    }

    private NodeGraph<E> validate(Position<E> position) throws IllegalStateException {
        if (!(position instanceof NodeGraph)) {
            throw new IllegalStateException("Invalid position");
        }

        NodeGraph<E> node = (NodeGraph<E>) position;

        if (node.getNext() == null) {
            throw new IllegalStateException("'position' is no longer in the list");
        }

        return node;
    }

    private Position<E> position(NodeGraph<E> node) {
        if (node == header || node == trailer) {
            return null;
        }

        return node;
    }

    private static class NodeGraph<E> implements Position<E> {

        private E element;
        private NodeGraph<E> previous;
        private NodeGraph<E> next;

        public NodeGraph(E element, NodeGraph<E> previous, NodeGraph<E> next) {
            this.element = element;
            this.previous = previous;
            this.next = next;
        }

        @Override
        public E getElement() throws IllegalStateException {
            if (next == null) {
            throw new IllegalStateException("Position no longer valid");
            }

            return this.element;
        }

        public void setElement(E element) {
            this.element = element;
        }

        public NodeGraph<E> getPrevious() {
            return previous;
        }

        public void setPrevious(NodeGraph<E> previous) {
            this.previous = previous;
        }

        public NodeGraph<E> getNext() {
            return next;
        }

        public void setNext(NodeGraph<E> next) {
            this.next = next;
        }
    }

    private class PositionIterator implements Iterator<Position<E>> {

        private Position<E> cursor = first();
        private Position<E> recent = null;

        @Override
        public boolean hasNext() {
            return cursor != null;
        }

        @Override
        public Position<E> next() {
            if (cursor == null) {
            throw new NoSuchElementException("Nothing to get");
            }

            recent = cursor;
            cursor = after(cursor);
            return recent;
        }

        @Override
        public void remove() {
            if (recent == null) {
            throw new IllegalStateException("Nothing to remove");
            }

            LinkedPositionalList.this.remove(recent);
            recent = null;
        }
    }

    private class PositionIterable implements Iterable<Position<E>> {

        @Override
        public Iterator<Position<E>> iterator() {
            return new PositionIterator();
        }
    }

    @Override
    public Iterable<Position<E>> positions() {
        return new PositionIterable();
    }

    private class ElementIterator implements Iterator<E> {
        private Position<E> cursor = first();
        private Position<E> recent = null;

        @Override
        public boolean hasNext() {
            return cursor != null;
        }

        @Override
        public E next() {
            if (!hasNext())
                throw new NoSuchElementException();
            recent = cursor;
            cursor = after(cursor);
            return recent.getElement();
        }

        @Override
        public void remove() {
            if (recent == null)
                throw new IllegalStateException();
            LinkedPositionalList.this.remove(recent);
            recent = null;
        }
    }

    @Override
    public Iterator<E> iterator() {
        return new ElementIterator();
    }

    public static void insertSort(PositionalList<Integer> list) {
        Position<Integer> marker = list.first();
        while (marker != list.last()) {
            Position<Integer> pivot = list.after(marker);

            if (marker.getElement() < pivot.getElement()) {
            marker = pivot;
            } else {
            Position<Integer> walk = marker;

            while (walk != list.first() && list.before(walk).getElement() > pivot.getElement()) {
                walk = list.before(walk);
            }

            list.remove(pivot);
            list.addBefore(walk, pivot.getElement());
            }
        }
    }
}

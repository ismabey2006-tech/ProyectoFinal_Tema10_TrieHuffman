package TDA;

public class DoublyLinkedList<E> {
    // private static class BiNode<E> {
    //     private E element;
    //     private BiNode<E> prev;
    //     private BiNode<E> next;
    //     public BiNode(E e, BiNode<E> p, BiNode<E> n) {
    //         element = e;
    //         prev = p;
    //         next = n;
    //     }
    //     public E getElement(){
    //         return element;
    //     }
    //     public BiNode<E> getPrevious(){
    //         return prev;
    //     }
    //     public BiNode<E> getNext(){
    //         return next;
    //     }
    //     public void setPrevious(BiNode<E> p){
    //         prev = p;
    //     }
    //     public void setNext(BiNode<E> n){
    //         next = n;
    //     }
    // }
    private BiNode<E> header;
    private BiNode<E> trailer;
    private int size = 0;
    public DoublyLinkedList() {
        header = new BiNode<>(null,null,null);
        trailer = new BiNode<>(null, header, null);
        header.setNext(trailer);
        trailer.setPrevious(header);
    }
    public int getSize() {
        return size;
    }
    
    public int size() {
        return size;
    }
    public boolean isEmpty() {
        return size == 0;
    }
    public E first() {
        if(isEmpty()) return null;
        return header.getNext().getElement();
    }
    public E last() {
        if(isEmpty()) return null;
        return trailer.getPrevious().getElement();
    }
    public void addFirst(E e) {
        addBetween(e, header, header.getNext());
    }
    public void addLast(E e) {
        addBetween(e, trailer.getPrevious(), trailer);
    }
    public E removeFirst(){
        if(isEmpty()) return null;
        return remove(header.getNext());
    }
    public E removeLast(){
        if(isEmpty()) return null;
        return remove(trailer.getPrevious());
    }
    public void addBetween(E e, BiNode<E> predecessor, BiNode<E> successor) {
        BiNode<E> newest = new BiNode<>(e, predecessor, successor);
        predecessor.setNext(newest);
        successor.setPrevious(newest);
        size++;
    }

    public BiNode<E> find(E e) {
        BiNode<E> node = header;
        while(node.getNext() != trailer && !e.equals(node.getElement()))
            node = node.getNext();
        return node;
    }

    public E remove(BiNode<E> node) {
        BiNode<E> predecessor = node.getPrevious();
        BiNode<E> successor = node.getNext();
        predecessor.setNext(successor);
        successor.setPrevious(predecessor);
        size--;
        return node.getElement();
    }
}
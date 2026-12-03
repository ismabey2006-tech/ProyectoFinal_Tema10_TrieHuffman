package TDA;

/*
Implementacion del TDA SingleLinkedList del libro Michael T. Goodrich, Roberto Tamassia, Michael H. Goldwasser. Data Structures and
Algorithms in Java, 6th Edition. ISBN: 978-1-118-77133-4. Wiley, 2014.
*/

public class SingleLinkedList <E>{
    // private static class Node<E>{
    //     private E element;
    //     private Node<E> next;
    //     public Node(E e, Node<E> n){
    //         element = e;
    //         next = n;
    //     }
    //     public E getElement(){
    //         return element;
    //     }
    //     public Node<E> getNext(){
    //         return next;
    //     }
    //     public void setNext(Node<E> n) {
    //         next = n;
    //     }
    // }
    private Node<E> head = null;
    private Node<E> tail = null;
    private int size = 0;
    public SingleLinkedList(){}
    public int size(){
        return size;
    }
    public boolean isEmpty(){
        return size == 0;
    }
    public E first(){
        if(isEmpty()) return null;
        return head.getElement();
    }
    public E last(){
        if(isEmpty()) return null;
        return tail.getElement();
    }
    public void addFirst(E e){
        head = new Node<>(e, head);
        if(size == 0)
            tail = head;
        size++;
    }
    public void addLast(E e){
        Node<E> newest = new Node<>(e, null);
        if(isEmpty())
            head = newest;
        else
            tail.setNext(newest);
        tail = newest;
        size++;
    }
    public E removeFirst(){
        if(isEmpty()) return null;
        E answer = head.getElement();
        head = head.getNext();
        size--;
        if(size == 0)
            tail = null;
        return answer;
    }
}

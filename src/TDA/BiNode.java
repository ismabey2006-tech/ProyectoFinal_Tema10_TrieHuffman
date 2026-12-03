package TDA;

public class BiNode<E> {
    private E element;
    private BiNode<E> prev;
    private BiNode<E> next;
    public BiNode(E e, BiNode<E> p, BiNode<E> n) {
        element = e;
        prev = p;
        next = n;
    }
    public E getElement(){
        return element;
    }
    public BiNode<E> getPrevious(){
        return prev;
    }
    public BiNode<E> getNext(){
        return next;
    }
    public void setPrevious(BiNode<E> p){
        prev = p;
    }
    public void setNext(BiNode<E> n){
        next = n;
    }
}

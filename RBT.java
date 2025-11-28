
import java.awt.Color;

public class RBT<T extends Comparable<T>> {
    public Nodo<T> root;
    public int size;
    public RBT() {
        this.root = null;
        this.size = 0;
    }

       public void insert(T elemento) {
        Nodo<T> z = new Nodo<>(elemento);
        z.color = Color.RED;
        z.left = z.right = null;
        Nodo<T> y = null;
        Nodo<T> x = root;
        while (x != null){
            y = x;
            if (z.elemento.compareTo(x.elemento)< 0){
                x = x.left;
            } else {
                x = x.right;
            }
        }
        z.parent = y;
        if (y == null){
            root = z;
        } else if (z.elemento.compareTo(y.elemento) < 0){
            y.left = z;
        } else {
            y.right = z;
        }
        // arreglar violaciones de color
        insertFixup(z);

        // raíz debe ser NEGRA
        if (root != null) root.color = Color.GRAY;
        size++;
    }
    
    private void insertFixup(Nodo<T> z) {
        while (z.parent != null && z.parent.parent != null && Color.RED.equals(z.parent.color)) {
            if (z.parent == z.parent.parent.left) {
                Nodo<T> y = z.parent.parent.right;
                if (y != null && Color.RED.equals(y.color)) {
                    z.parent.color = Color.GRAY;
                    y.color = Color.GRAY;
                    z.parent.parent.color = Color.RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.right) {
                        z = z.parent;
                        rotateLeft(z);
                    }
                    z.parent.color = Color.GRAY;
                    if (z.parent.parent != null) {
                        z.parent.parent.color = Color.RED;
                        rotateRight(z.parent.parent);
                    }
                }
            } else {
                // caso simétrico
                Nodo<T> y = z.parent.parent.left;
                if (y != null && Color.RED.equals(y.color)) {
                    z.parent.color = Color.GRAY;
                    y.color = Color.GRAY;
                    z.parent.parent.color = Color.RED;
                    z = z.parent.parent;
                } else {
                    if (z == z.parent.left) {
                        z = z.parent;
                        rotateRight(z);
                    }
                    z.parent.color = Color.GRAY;
                    if (z.parent.parent != null) {
                        z.parent.parent.color = Color.RED;
                        rotateLeft(z.parent.parent);
                    }
                }
            }
        }
        if (root != null) root.color = Color.GRAY;
    }

    public void rotateLeft(Nodo<T> x){
        if (x == null) return;
        Nodo<T> y = x.right;
        if (y == null) return;
        x.right = y.left;
        if (y.left != null) {
            y.left.parent = x;
        }
        y.parent = x.parent;
        if (x.parent == null) {
            root = y;
        } else if (x == x.parent.left) {
            x.parent.left = y;
        } else {
            x.parent.right = y;
        }
        y.left = x;
        x.parent = y;
    }

    public void rotateRight(Nodo<T> y){
        if (y == null) return;
        Nodo<T> x = y.left;
        if (x == null) return;
        y.left = x.right;
        if (x.right != null) {
            x.right.parent = y;
        }
        x.parent = y.parent;
        if (y.parent == null) {
            root = x;
        } else if (y == y.parent.right) {
            y.parent.right = x;
        } else {
            y.parent.left = x;
        }
        x.right = y;
        y.parent = x;
    }

    private Nodo<T> buscarRecursivo(Nodo<T> nodo, T elemento){
        if (nodo == null) {
            return null;
        }
        if (elemento.compareTo(nodo.elemento) == 0) {
            return nodo;
        }
        if (elemento.compareTo(nodo.elemento) < 0) {
            return buscarRecursivo(nodo.left, elemento);
        }
        return buscarRecursivo(nodo.right, elemento);
    }

        private Nodo<T> minimoRecursivo(Nodo<T> nodo) {
        if (nodo.left == null) {
            return nodo;
        }
        return minimoRecursivo(nodo.left);
    }

        private void transplant(Nodo<T> u, Nodo<T> v) {
        if (u.parent == null) {
            root = v;
        } else if (u == u.parent.left) {
            u.parent.left = v;
        } else {
            u.parent.right = v;
        }
        if (v != null) v.parent = u.parent;
    }

    public boolean delete(T elemento) {
        Nodo<T> z = buscarRecursivo(root, elemento);
        if (z == null) return false;

        Nodo<T> y = z;
        Color yOriginalColor = y.color;
        Nodo<T> x = null;
        Nodo<T> xParent = null;

        if (z.left == null) {
            x = z.right;
            xParent = z.parent;
            transplant(z, z.right);
        } else if (z.right == null) {
            x = z.left;
            xParent = z.parent;
            transplant(z, z.left);
        } else {
            y = minimoRecursivo(z.right);
            yOriginalColor = y.color;
            x = y.right;
            if (y.parent == z) {
                xParent = y;
            } else {
                transplant(y, y.right);
                xParent = y.parent;
                y.right = z.right;
                if (y.right != null) y.right.parent = y;
            }
            transplant(z, y);
            y.left = z.left;
            if (y.left != null) y.left.parent = y;
            y.color = z.color;
        }

        if (Color.GRAY.equals(yOriginalColor)) {
            deleteFixup(x, xParent);
        }

        size = Math.max(0, size - 1);
        if (root != null) root.color = Color.GRAY;
        return true;
    }

    private void deleteFixup(Nodo<T> x, Nodo<T> xParent) {
        while ((x != root) && (x == null || Color.GRAY.equals(x.color))) {
            Nodo<T> w;
            if (xParent != null && xParent.left == x) {
                w = xParent.right;
                if (w != null && Color.RED.equals(w.color)) {
                    w.color = Color.GRAY;
                    xParent.color = Color.RED;
                    rotateLeft(xParent);
                    w = xParent.right;
                }
                if ((w == null) ||
                    ((w.left == null || Color.GRAY.equals(w.left.color)) &&
                     (w.right == null || Color.GRAY.equals(w.right.color)))) {
                    if (w != null) w.color = Color.RED;
                    x = xParent;
                    xParent = xParent.parent;
                } else {
                    if (w.right == null || Color.GRAY.equals(w.right.color)) {
                        if (w.left != null) w.left.color = Color.GRAY;
                        if (w != null) w.color = Color.RED;
                        rotateRight(w);
                        w = (xParent != null) ? xParent.right : null;
                    }
                    if (w != null) w.color = xParent != null ? xParent.color : Color.GRAY;
                    if (xParent != null) xParent.color = Color.GRAY;
                    if (w != null && w.right != null) w.right.color = Color.GRAY;
                    if (xParent != null) rotateLeft(xParent);
                    x = root;
                    xParent = null;
                }
            } else {
                w = (xParent != null) ? xParent.left : null;
                if (w != null && Color.RED.equals(w.color)) {
                    w.color = Color.GRAY;
                    if (xParent != null) xParent.color = Color.RED;
                    if (xParent != null) rotateRight(xParent);
                    w = (xParent != null) ? xParent.left : null;
                }
                if ((w == null) ||
                    ((w.left == null || Color.GRAY.equals(w.left.color)) &&
                     (w.right == null || Color.GRAY.equals(w.right.color)))) {
                    if (w != null) w.color = Color.RED;
                    x = xParent;
                    xParent = xParent != null ? xParent.parent : null;
                } else {
                    if (w.left == null || Color.GRAY.equals(w.left.color)) {
                        if (w.right != null) w.right.color = Color.GRAY;
                        if (w != null) w.color = Color.RED;
                        rotateLeft(w);
                        w = (xParent != null) ? xParent.left : null;
                    }
                    if (w != null) w.color = xParent != null ? xParent.color : Color.GRAY;
                    if (xParent != null) xParent.color = Color.GRAY;
                    if (w != null && w.left != null) w.left.color = Color.GRAY;
                    if (xParent != null) rotateRight(xParent);
                    x = root;
                    xParent = null;
                }
            }
        }
        if (x != null) x.color = Color.GRAY;
    }

    public void inOrder(){
        if(root==null){
            System.out.println("El arbol esta vacio");
            return;
        }
        inOrderRecursivo(root);
    }

    public void inOrderRecursivo(Nodo<T> nodo){
        if(nodo.left != null){
            inOrderRecursivo(nodo.left);
        }
        System.out.println(nodo.elemento);
        if(nodo.right != null){
            inOrderRecursivo(nodo.right);
        }
    }
}
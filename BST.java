/**
 * Generic Binary Search Tree (the class BST from the lectures, with a generic key).
 * Keys are compared ONLY with compareTo.
 */
public class BST<K extends Comparable<K>, T> implements IBST<K, T> {

    private BSTNode<K, T> root;
    private BSTNode<K, T> current;
    private int size; // number of keys, updated by insert and removeKey

    public BST() {
        root = null;
        current = null;
        size = 0;
    }

    // O(1)
    public boolean empty() {
        return root == null;
    }

    // O(1): no traversal, we return the counter
    public int size() {
        return size;
    }

    // O(1)
    public T retrieve() {
        return current.data;
    }

    // O(h): go left or right until the key is found or we fall off the tree
    public boolean findKey(K key) {
        BSTNode<K, T> p = root;
        while (p != null) {
            int c = key.compareTo(p.key);
            if (c == 0) {
                current = p;
                return true;
            } else if (c < 0) {
                p = p.left;
            } else {
                p = p.right;
            }
        }
        return false;
    }

    // O(h): walk down to the empty place, remembering the parent
    public boolean insert(K key, T data) {
        if (root == null) {
            root = new BSTNode<K, T>(key, data);
            current = root;
            size++;
            return true;
        }
        BSTNode<K, T> p = root;
        BSTNode<K, T> parent = null;
        int c = 0;
        while (p != null) {
            c = key.compareTo(p.key);
            if (c == 0) {
                return false; // key already exists (for TimeSlot: overlap)
            }
            parent = p;
            if (c < 0) {
                p = p.left;
            } else {
                p = p.right;
            }
        }
        BSTNode<K, T> node = new BSTNode<K, T>(key, data);
        if (c < 0) {
            parent.left = node;
        } else {
            parent.right = node;
        }
        current = node;
        size++;
        return true;
    }

    // O(h)
    public boolean removeKey(K key) {
        if (!contains(key)) {
            return false;
        }
        root = removeAux(key, root);
        size--;
        current = root;
        return true;
    }

    // Removes key from the subtree p and returns the new root of that subtree.
    private BSTNode<K, T> removeAux(K key, BSTNode<K, T> p) {
        int c = key.compareTo(p.key);
        if (c < 0) {
            p.left = removeAux(key, p.left);
        } else if (c > 0) {
            p.right = removeAux(key, p.right);
        } else {
            // Case 3: two children -> copy the smallest key of the right subtree, then delete it
            if (p.left != null && p.right != null) {
                BSTNode<K, T> q = p.right;
                while (q.left != null) {
                    q = q.left;
                }
                p.key = q.key;
                p.data = q.data;
                p.right = removeAux(q.key, p.right);
            } else if (p.left == null) {
                return p.right; // Case 1 or 2: zero or one child
            } else {
                return p.left;
            }
        }
        return p;
    }

    // Search that does not change current. O(h)
    private boolean contains(K key) {
        BSTNode<K, T> p = root;
        while (p != null) {
            int c = key.compareTo(p.key);
            if (c == 0) {
                return true;
            } else if (c < 0) {
                p = p.left;
            } else {
                p = p.right;
            }
        }
        return false;
    }

    // O(n): left, node, right
    public LinkedList<T> inOrder() {
        LinkedList<T> result = new LinkedList<T>();
        inOrderAux(root, result);
        return result;
    }

    private void inOrderAux(BSTNode<K, T> p, LinkedList<T> result) {
        if (p == null) {
            return;
        }
        inOrderAux(p.left, result);
        result.insertLast(p.data);
        inOrderAux(p.right, result);
    }

    // O(h + k): enter a subtree only if it can contain keys in [low, high]
    public LinkedList<T> rangeSearch(K low, K high) {
        LinkedList<T> result = new LinkedList<T>();
        rangeAux(root, low, high, result);
        return result;
    }

    private void rangeAux(BSTNode<K, T> p, K low, K high, LinkedList<T> result) {
        if (p == null) {
            return;
        }
        if (low.compareTo(p.key) < 0) {               // smaller keys may still be >= low
            rangeAux(p.left, low, high, result);
        }
        if (low.compareTo(p.key) <= 0 && high.compareTo(p.key) >= 0) {
            result.insertLast(p.data);
        }
        if (high.compareTo(p.key) > 0) {              // bigger keys may still be <= high
            rangeAux(p.right, low, high, result);
        }
    }

    // O(n): visits every node
    public int height() {
        return heightAux(root);
    }

    private int heightAux(BSTNode<K, T> p) {
        if (p == null) {
            return 0;
        }
        int hl = heightAux(p.left);
        int hr = heightAux(p.right);
        if (hl > hr) {
            return hl + 1;
        }
        return hr + 1;
    }

    // O(h): same path as findKey, but counts the visited nodes
    public int nbKeyComp(K key) {
        int count = 0;
        BSTNode<K, T> p = root;
        while (p != null) {
            count++;
            int c = key.compareTo(p.key);
            if (c == 0) {
                return count;
            } else if (c < 0) {
                p = p.left;
            } else {
                p = p.right;
            }
        }
        return count;
    }
}

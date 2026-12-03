// Academic project developed jointly by two students.

/**
 * FibonacciHeap
 *
 * An implementation of Fibonacci heap over positive integers.
 *
 */
public class FibonacciHeap
{
	private int c;//the given c
	public HeapNode min;//minimum node
	private int links;//the amount of the total links
	private int cuts;//the amount of the total cuts
	private int heapSize;//the amount of nodes in the tree
	private int heapNumTrees;//the amount of the roots
	
	/**
	 *
	 * Constructor to initialize an empty heap.
	 * pre: c >= 2.
	 *
	 */
	public FibonacciHeap(int c)
	{
		this.c = c;
		this.min = null;
		this.links = 0;
		this.cuts = 0;
		this.heapSize = 0;
		this.heapNumTrees = 0;
	}

	/**
	 * 
	 * pre: key > 0
	 *
	 * Insert (key,info) into the heap and return the newly generated HeapNode.
	 *
	 */
	public HeapNode insert(int key, String info) 
	{    
		HeapNode node_to_insert = new HeapNode(key,info);
		//if there isn't a root - we need to add it
		if (min == null) {
			min = node_to_insert;
	        node_to_insert.next = node_to_insert;
	        node_to_insert.prev = node_to_insert;
		//else - link this node to the list of roots
		}else {
			node_to_insert.next = min;
			node_to_insert.prev = min.prev;
	        min.prev.next = node_to_insert;
	        min.prev = node_to_insert;
	        //updating the new minimum
	        if (key < min.key) {
	            min = node_to_insert;
	        }
		}
		this.heapSize += 1;
		this.heapNumTrees += 1;
		
		return node_to_insert;
	}

	/**
	 * 
	 * Return the minimal HeapNode, null if empty.
	 *
	 */
	public HeapNode findMin()
	{
		return this.min;
	}

	/**
	 * 
	 * Delete the minimal item.
	 * Return the number of links.
	 *
	 */
	public int deleteMin() {
	    if (min == null) return 0;

	    HeapNode min_node = min;
	    int[] linkCounter = new int[1];

	    HeapNode child = min_node.child;
	    if (child != null) {
	        HeapNode start = child;
	        do {
	            HeapNode next = child.next;
	            child.parent = null;
	            insertAfter(min, child);
	            heapNumTrees++;
	            child = next;
	        } while (child != start);
	    }

	    if (min_node.next == min_node) {
	        min = null;
	    } else {
	        min_node.prev.next = min_node.next;
	        min_node.next.prev = min_node.prev;
	        min = min_node.next;
	        consolidate(linkCounter);
	    }

	    this.heapSize--;
        this.heapNumTrees--;
	    return linkCounter[0];
	}



	/**
	 * 
	 * pre: 0<diff<x.key
	 * 
	 * Decrease the key of x by diff and fix the heap.
	 * Return the number of cuts.
	 * 
	 */
	public int decreaseKey(HeapNode x, int diff) 
	{    
		int first_cuts = this.cuts;
		x.key -= diff;
		if (x.parent != null) {
		    cascadingCut(x);
		}
	    if (x.key < min.key) {
	        min = x;
	    }
		return this.cuts-first_cuts;
		
	}

	/**
	 * 
	 * Delete the x from the heap.
	 * Return the number of links.
	 *
	 */
	public int delete(HeapNode x) 
	{   
	    if (x != min) {
	        int gap = x.key - min.key + 1;
	        decreaseKey(x, gap);
	    }
		return deleteMin();
	}


	/**
	 * 
	 * Return the total number of links.
	 * 
	 */
	public int totalLinks()
	{
		return this.links;
	}


	/**
	 * 
	 * Return the total number of cuts.
	 * 
	 */
	public int totalCuts()
	{
		return this.cuts;
	}


	/**
	 * 
	 * Meld the heap with heap2
	 *
	 */
	public void meld(FibonacciHeap heap2) {
	    if (heap2 == null || heap2.min == null) {
	        return; 
	    }

	    if (this.min == null) {
	        this.min = heap2.min;
	    } else {

	        mergeRootLists(this.min, heap2.min);

	        if (heap2.min.key < this.min.key) {
	            this.min = heap2.min;
	        }
	    }

	    this.heapSize += heap2.heapSize;
	    this.heapNumTrees += heap2.heapNumTrees;
	    this.cuts += heap2.cuts;
	    this.links += heap2.links;

	    heap2.min = null;
	}


	/**
	 * 
	 * Return the number of elements in the heap
	 *   
	 */
	public int size()
	{
		return this.heapSize;
	}


	/**
	 * 
	 * Return the number of trees in the heap.
	 * 
	 */
	public int numTrees()
	{
		return this.heapNumTrees;
	}


	/**
	 * 
	 * Reorganizes the roots
	 * 
	 */
	private void consolidate(int[] linkCounter) {
	    java.util.ArrayList<HeapNode> B = toBuckets(min, linkCounter);
	    min = fromBuckets(B);
	}

	
	/**
	 * Merges root list trees into unique ranks using linking.
	 * Returns an array B where B[i] holds one tree of rank i.
	 */
	public java.util.ArrayList<HeapNode> toBuckets(HeapNode x, int[] linkCounter) {
	    int maxRankEstimate = (int) (Math.log(this.heapSize) / Math.log((1 + Math.sqrt(5)) / 2)) + 1;
	    java.util.ArrayList<HeapNode> B = new java.util.ArrayList<>();

	    for (int i = 0; i <= maxRankEstimate; i++) {
	        B.add(null);
	    }

	    HeapNode start = x;
	    HeapNode curr = x;
	    do {
	        HeapNode next = curr.next;
	        curr.prev = curr.next = curr;
	        int d = curr.rank;

	        while (d >= B.size()) {
	            B.add(null);
	        }

	        while (B.get(d) != null) {
	            HeapNode y = B.get(d);
	            if (curr.key > y.key) {
	                HeapNode temp = curr;
	                curr = y;
	                y = temp;
	            }
	            link(y, curr, linkCounter);
	            B.set(d, null);
	            d++;
	            while (d >= B.size()) {
	                B.add(null);
	            }
	        }

	        B.set(d, curr);
	        curr = next;
	    } while (curr != start);

	    return B;
	}

	
	/**
	 * Builds a new root list from array B and returns the node with the smallest key.
	 */
	private HeapNode fromBuckets(java.util.ArrayList<HeapNode> B) {
	    HeapNode min = null;

	    for (HeapNode node : B) {
	        if (node != null) {
	            if (min == null) {
	                min = node;
	                min.next = min.prev = min;
	            } else {
	                insertAfter(min, node);
	                if (node.key < min.key) {
	                    min = node;
	                }
	            }
	        }
	    }

	    return min;
	}

	
	/**
	 * Makes the tree with the larger key a child of the smaller.
	 * Increments the parent's rank and returns it.
	 */
	public HeapNode link(HeapNode a, HeapNode b, int[] counter) {
	    if (b.key < a.key) {
	        HeapNode temp = a;
	        a = b;
	        b = temp;
	    }

	    if (b.next != null && b.prev != null) {
	        b.prev.next = b.next;
	        b.next.prev = b.prev;
	    }

	    b.parent = a;

	    if (a.child == null) {
	        a.child = b;
	        b.next = b;
	        b.prev = b;
	    } else {
	        HeapNode c = a.child;
	        b.next = c;
	        b.prev = c.prev;
	        c.prev.next = b;
	        c.prev = b;
	    }

	    a.rank++;

	    this.links++;
	    counter[0]++;
	    this.heapNumTrees--;
	    return a;
	}
	
	/**
	 * Inserts newNode after target in a circular doubly linked list.
	 */
	public void insertAfter(HeapNode target, HeapNode newNode) {
	    newNode.next = target.next;
	    newNode.prev = target;

	    target.next.prev = newNode;
	    target.next = newNode;
	}
	
	/**
	 * Cuts node x from its parent y and adds it to the root list.
	 */
	private void cut(HeapNode x, HeapNode y) {
	    x.parent = null;
	    x.marked = 0; 

	    y.rank--;

	    if (x.next == x) {
	        y.child = null;
	    } else {
	        if (y.child == x) {
	            y.child = x.next;
	        }
	        x.prev.next = x.next;
	        x.next.prev = x.prev;
	    }
 
	    x.next = x;
	    x.prev = x;
	    insertAfter(min, x);
	    heapNumTrees++;

	    y.marked++; 

	    this.cuts++; 
	}
	
	/**
	 * Performs a cascading cut on node x and its ancestors if needed.
	 */
	private void cascadingCut(HeapNode x) {
	    HeapNode y = x.parent;

	    cut(x, y);

	    if (y.parent != null) {
	        if (y.marked < c - 1) {
	            y.marked++; 
	        } else {
	            cascadingCut(y); 
	        }
	    }
	}
	
	/**
	 * Merges the root lists of two heaps into a single circular list.
	 */
	private void mergeRootLists(HeapNode a, HeapNode b) {
	    HeapNode aNext = a.next;
	    HeapNode bPrev = b.prev;

	    a.next = b;
	    b.prev = a;

	    aNext.prev = bPrev;
	    bPrev.next = aNext;
	}


	/**
	 * Class implementing a node in a Fibonacci Heap.
	 *  
	 */
	public static class HeapNode{
		public int key;
		public String info;
		public HeapNode child;
		public HeapNode next;
		public HeapNode prev;
		public HeapNode parent;
		public int rank;
		public int marked;//counts the amount of times sons of this node were cut from him
		
		public HeapNode(int key, String info)
		{
			this.key = key;
			this.info = info;
			this.child = null;
			this.next = null;
			this.prev = null;
			this.parent = null;
			this.rank = 0;
			this.marked = 0;
		}
		
	}
}

# Fibonacci Heap

A Java implementation of a generalized Fibonacci heap over positive integer keys, developed as a joint academic project in a data structures course.

## Features

- Insertion, minimum lookup, deletion and decrease-key
- Melding two heaps
- Circular doubly linked root and child lists
- Rank-based consolidation and cascading cuts
- Configurable parameter `c` (at least 2)
- Counters for links, cuts, elements and trees

## Build

Requires a Java Development Kit (JDK).

```sh
javac FibonacciHeap.java
```

The class is a data structure library and does not include a standalone main method.

## Status

Coursework implementation; correctness and performance have not been independently validated.

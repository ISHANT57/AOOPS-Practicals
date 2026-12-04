# AOOPS Practicals

My lab practicals for the Advanced Object-Oriented Programming course, in Java.

![Java](https://img.shields.io/badge/java-17%2B-orange)

## What it is

Coursework: one folder per lab assignment, each a small set of plain Java classes plus a driver/test class
with a `main` method. The labs build on each other: graph traversal with BFS, a DFS travel planner,
a Snakes and Ladders solver, then segment trees with generics. The two assignment briefs are included as PDFs.

## Contents

| Path | Lab | What's inside |
|---|---|---|
| [`Lab Assignment 1.docx.pdf`](Lab%20Assignment%201.docx.pdf) | Brief | Lab 1 assignment: BFS using queues |
| [`Lab Assignment 2.pdf`](Lab%20Assignment%202.pdf) | Brief | Lab 2 assignment: World Travel Planner (DFS with a stack, immutable classes) |
| [`Lab1_202410101200059/`](Lab1_202410101200059) | 1. BFS using queues | `Graph` with a private adjacency list (`ArrayList<ArrayList<Integer>>`), `addEdge`, instance `bfs()` and input validation; `BFSTest` runs connected, single-vertex, disconnected and complete graphs plus invalid-vertex cases. Has its own [Readme](Lab1_202410101200059/Readme.md) |
| [`Lab2_202410101200059/`](Lab2_202410101200059) | 2. World Travel Planner | **Work in progress.** `City` (name, country, timezone, getters, `hashCode`, `toString`); `TravelGraph.addCities` / `findPath` and `Driver` are still empty stubs |
| [`Lab3_202410101200059/`](Lab3_202410101200059) | 3. Snakes and Ladders | Board model with validation and stream-based analysis (best ladder, worst snake, dangerous squares); `BFSSolver` finds the minimum number of dice rolls and the path; `GameSimulator` plays a multiplayer game with lambda event listeners (`BiConsumer<GameEvent, String>`) and `Optional` winner; `Main` drives it all |
| [`Lab4_202410101200059/segment_tree/`](Lab4_202410101200059/segment_tree) | 4. Segment trees | `SegmentTree_Array` (array-based range sum), `RangeSumST` (list-based, size padded to a power of two), `GenericRangeST<T extends Number>` (pluggable `BinaryOperator` merge: sum, product, min, max, gcd; `update2` takes a `UnaryOperator`); each has a test class |

## Tech

Java (standard library only). Built and run with JDK 21; Lab 3 uses streams with `Stream.toList()`
(Java 16+), `Optional` and lambdas, so use Java 17 or newer. No build tool: compile with `javac`.

## How to run

From the repo root (output goes to a temporary `out/` folder, which is git-ignored):

```bash
# Lab 1 (no package)
javac -d out/lab1 Lab1_202410101200059/*.java && java -cp out/lab1 BFSTest

# Lab 3 (package Lab3_202410101200059)
javac -encoding UTF-8 -d out/lab3 Lab3_202410101200059/*.java && java -cp out/lab3 Lab3_202410101200059.Main

# Lab 4, generic segment tree (package Lab4_202410101200059.segment_tree)
javac -d out/lab4 Lab4_202410101200059/segment_tree/GenericRangeST.java Lab4_202410101200059/segment_tree/TestGenericRangeST.java
java -cp out/lab4 Lab4_202410101200059.segment_tree.TestGenericRangeST

# Lab 4, other segment trees (no package)
javac -d out/lab4b Lab4_202410101200059/segment_tree/{RangeSumST,RangeSumTest,SegmentTree_Array,SegmentTreeTest}.java
java -cp out/lab4b RangeSumTest
java -cp out/lab4b SegmentTreeTest
```

Lab 2 compiles but has no runnable driver yet.

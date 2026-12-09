# Biogas Feedstock Collection Network

This is a Java console-based system for planning the collection of farm waste for a biogas plant. It manages farm records, the road network to the biogas hub, collection requests, and sorting records for reports.

Student: Risath Athsara Wijethunga (23598151) - COMP1002 Data Structures and Algorithms

## Requirements

- Java JDK 17 or later
- Terminal or Command Prompt
- No external libraries required

## Compile and Run

All Java files are in this one folder. Run the commands from this folder, because the programs read `data/` and write `sample_output/`.

Compile all Java files:

```bash
javac *.java
```

Run the main program (interactive menu for all four modules):

```bash
java InteractiveMenu
```

## Modules

| Module | Description |
|---|---|
| Module 1 | Graph of farms and roads using an adjacency list, BFS, DFS cycle detection, and Dijkstra |
| Module 2 | Farm lookup by FarmID using a hash table with separate chaining |
| Module 3 | Collection request scheduling using a max heap |
| Module 4 | Sorting and benchmarking collection records (100 to 10,000 records) using merge sort and quick sort |

## CSV Files

The program loads data from the `data/` folder:

| File | Data Stored |
|---|---|
| `dataset.csv` | 92 farm records (ID, name, species, latitude, longitude, address, status) |
| `network_edges.csv` | 179 roads: two locations, straight-line km, and travel time in minutes |
| `collection_requests.csv` | 25 collection requests: request ID, farm ID, estimated tonnes |
| `farm_dataset_raw_wa.csv` | The provided WA export, unchanged |

The hub is called `HUB` and is placed in the Kwinana Industrial Area.

## Main Files

| File | Purpose |
|---|---|
| `InteractiveMenu.java` | Starts the program and shows the menus |
| `DataLoader.java` | Loads the CSV files, builds the hash table and the graph |
| `Graph.java`, `Edge.java`, `ShortestPaths.java` | Locations, roads, BFS, DFS, and shortest paths |
| `HashTable.java`, `HashNode.java`, `FarmRecord.java` | Stores and checks farm records |
| `MaxHeap.java`, `CollectionRequest.java`, `CollectionScheduler.java` | Collection requests, priority heap, and scheduling |
| `Sorts.java` | Contains merge sort and quick sort |
| `TestHarness1.java` to `TestHarness4.java` | Test harnesses for each module |
| `sample_output/` | Saved output of every test harness, sorted records, and benchmark CSV |
| `technical_report.pdf` | The technical report |

## Run Tests

After compiling, run:

```bash
java TestHarness1
java TestHarness2
java TestHarness3
java TestHarness4
```

## Notes

- Bad input is rejected with a message and never stops the program.
- Each file has a short header comment, and each method has a short comment (purpose, imports, exports, pre and post conditions).
- Priority is `P = F / ((T + 30) / 60)`, where F is the tonnes to collect and T is the travel time in minutes.
- Farms marked Closed have no roads, so they cannot be reached from the hub.
- The road network, travel times, and feedstock amounts are made up for this exercise. They are not real measurements.
- Benchmark times change a little from run to run. The comparison counts stay the same.

## Academic Note

The project uses manually implemented data structures and algorithms, including arrays, linked graph nodes, a chaining hash table, heap operations, merge sort, and quick sort. Only `Scanner`, `Random`, and file readers and writers are used from the Java library.

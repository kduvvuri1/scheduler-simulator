# Adaptive Process Scheduler Simulator

Hey there! This is a Java-based tool I built to simulate how operating systems schedule processes. It runs three scheduling algorithms—First-Come, First-Served (FCFS), Shortest Job First (SJF), and Round Robin (RR)—and even has a cool comparison mode to see how they stack up. It reads process data from a file, shows text-based Gantt charts, and calculates waiting and turnaround times. I made it a bit unique by adding a comparison mode that runs all algorithms on the same input and shows their metrics side by side.

## Features
- Implements **FCFS**, **SJF**, and **Round Robin** scheduling algorithms.
- Reads process data from `input/processes.txt`.
- Shows text-based Gantt charts for process execution order.
- Calculates **Waiting Time (WT)**, **Turnaround Time (TAT)**, and averages for each algorithm.
- Comparison mode to analyze all algorithms at once.

## How to Run
1. Make sure you have Java (JDK 8 or later) installed.
2. Open the project in VSCode or a terminal in the `src/` folder.
3. Compile: `javac Scheduler.java Process.java`
4. Run: `java Scheduler`
5. Enter the path to the input file (e.g., `input/processes.txt`).
6. Choose an algorithm (1 for FCFS, 2 for SJF, 3 for RR, 4 for Compare All, 5 to exit).
7. For RR, enter a time quantum (e.g., 2).

## Input File Format
The input file (`input/processes.txt`) should look like this:
<img width="1780" height="426" alt="os1" src="https://github.com/user-attachments/assets/0737a403-86c9-4736-9172-52c71c6f440b" />


## Sample Results
### First-Come, First-Served (FCFS)
Processes run in the order they arrive. Simple, but long processes can make others wait.

<img width="384" height="400" alt="os2" src="https://github.com/user-attachments/assets/9019f831-3f89-44df-aa11-93618b1c578f" />


### Shortest Job First (SJF)
Picks the shortest process available to minimize waiting time. Non-preemptive, so once a process starts, it finishes.

<img width="362" height="412" alt="os3" src="https://github.com/user-attachments/assets/b8df116b-a7d6-44fb-a978-a1ad3bf2258c" />


### Round Robin (RR, Quantum = 2)
Gives each process a 2-unit time slice, cycling through them. Fair, but more context switching.

<img width="658" height="460" alt="os4" src="https://github.com/user-attachments/assets/ac8ef2ac-347d-4b8b-9b61-68a918273c85" />


### Comparison Mode
Runs all three algorithms and shows their outputs together. SJF had the lowest average waiting time (3.75), FCFS was predictable but slower (4.75), and RR was fair but had higher waiting times (6.5) due to switching.

<img width="688" height="1384" alt="os5" src="https://github.com/user-attachments/assets/1e8bdab3-5821-44c3-a34c-2a6bfb961876" />


## Performance Analysis
- **SJF** is best for minimizing waiting time (3.75), but long processes might wait longer.
- **FCFS** is straightforward but can lead to higher waiting times (4.75) if a long process comes first.
- **RR** ensures fairness (no starvation), but its waiting time (6.5) depends on the quantum size.
- Choose SJF for efficiency, RR for fairness, or FCFS for simplicity, depending on your system’s needs.

## Notes
- Built for my OS class project (Fall 2025, Kartikeya Duvvuri).
- Uses Java, no fancy software needed; Just a text editor and JDK.
- Check `output/sample_output.txt` for full results and `report/project_report.pdf` for details.

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Scanner;

public class Scheduler {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Welcome to Adaptive Process Scheduler Simulator!");
        System.out.print("Enter the path to the processes file (e.g., input/processes.txt): ");
        String filePath = scanner.nextLine();
        List<Process> processes = readProcesses(filePath);

        if (processes.isEmpty()) {
            System.out.println("No processes loaded. Exiting.");
            return;
        }

        while (true) {
            System.out.println("\nChoose scheduling algorithm:");
            System.out.println("1. First-Come, First-Served (FCFS)");
            System.out.println("2. Shortest Job First (SJF)");
            System.out.println("3. Round Robin (RR)");
            System.out.println("4. Compare All Algorithms");
            System.out.println("5. Exit");
            int choice = scanner.nextInt();

            if (choice == 5) break;

            List<Process> procCopy = copyProcesses(processes);
            switch (choice) {
                case 1:
                    fcfs(procCopy);
                    break;
                case 2:
                    sjf(procCopy);
                    break;
                case 3:
                    System.out.print("Enter time quantum for RR: ");
                    int quantum = scanner.nextInt();
                    roundRobin(procCopy, quantum);
                    break;
                case 4:
                    compareAll(processes);
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
        scanner.close();
    }

    private static List<Process> readProcesses(String filePath) {
        List<Process> processes = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line = br.readLine(); // Skip header
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(" ");
                int pid = Integer.parseInt(parts[0]);
                int arrival = Integer.parseInt(parts[1]);
                int burst = Integer.parseInt(parts[2]);
                int priority = Integer.parseInt(parts[3]);
                processes.add(new Process(pid, arrival, burst, priority));
            }
        } catch (IOException e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
        return processes;
    }

    private static List<Process> copyProcesses(List<Process> original) {
        List<Process> copy = new ArrayList<>();
        for (Process p : original) {
            copy.add(new Process(p.pid, p.arrivalTime, p.burstTime, p.priority));
        }
        return copy;
    }

    private static void fcfs(List<Process> processes) {
        System.out.println("\nFCFS Scheduling:");
        Collections.sort(processes, (p1, p2) -> p1.arrivalTime - p2.arrivalTime);
        simulateAndPrint(processes, false, 0);
    }

    private static void sjf(List<Process> processes) {
        System.out.println("\nSJF Scheduling:");
        Collections.sort(processes, (p1, p2) -> p1.arrivalTime - p2.arrivalTime);
        simulateSJF(processes);
    }

    private static void roundRobin(List<Process> processes, int quantum) {
        System.out.println("\nRound Robin Scheduling (Quantum: " + quantum + "):");
        Collections.sort(processes, (p1, p2) -> p1.arrivalTime - p2.arrivalTime);
        simulateAndPrint(processes, true, quantum);
    }

    private static void simulateAndPrint(List<Process> processes, boolean isRR, int quantum) {
        int currentTime = 0;
        StringBuilder gantt = new StringBuilder();
        List<Integer> times = new ArrayList<>();
        times.add(0);

        if (isRR) {
            Queue<Process> queue = new LinkedList<>();
            int i = 0;
            while (!allDone(processes)) {
                while (i < processes.size() && processes.get(i).arrivalTime <= currentTime) {
                    queue.add(processes.get(i));
                    i++;
                }
                if (queue.isEmpty()) {
                    currentTime++;
                    continue;
                }
                Process p = queue.poll();
                int execTime = Math.min(quantum, p.remainingTime);
                gantt.append("| P").append(p.pid).append(" ");
                currentTime += execTime;
                times.add(currentTime);
                p.remainingTime -= execTime;
                if (p.remainingTime > 0) {
                    queue.add(p);
                } else {
                    p.turnaroundTime = currentTime - p.arrivalTime;
                    p.waitingTime = p.turnaroundTime - p.burstTime;
                }
            }
        } else { // FCFS
            for (Process p : processes) {
                if (currentTime < p.arrivalTime) currentTime = p.arrivalTime;
                gantt.append("| P").append(p.pid).append(" ");
                currentTime += p.burstTime;
                times.add(currentTime);
                p.turnaroundTime = currentTime - p.arrivalTime;
                p.waitingTime = p.turnaroundTime - p.burstTime;
            }
        }

        printGantt(gantt.toString(), times);
        printMetrics(processes);
    }

    private static void simulateSJF(List<Process> processes) {
        System.out.println("\nSJF Scheduling:");
        int currentTime = 0;
        StringBuilder gantt = new StringBuilder();
        List<Integer> times = new ArrayList<>();
        times.add(0);
        List<Process> ready = new ArrayList<>();
        int completed = 0;
        int i = 0;
        int n = processes.size();

        while (completed < n) {
            while (i < n && processes.get(i).arrivalTime <= currentTime) {
                ready.add(processes.get(i));
                i++;
            }
            
            if (ready.isEmpty()) {
                currentTime++;
                continue;
            }
            
            Collections.sort(ready, (p1, p2) -> p1.remainingTime - p2.remainingTime);
            
            Process p = ready.remove(0);
            
            gantt.append("| P").append(p.pid).append(" ");
            currentTime += p.remainingTime;
            times.add(currentTime);
            
            p.turnaroundTime = currentTime - p.arrivalTime;
            p.waitingTime = p.turnaroundTime - p.burstTime;
            p.remainingTime = 0;
            completed++;
            
            int finalCurrentTime = currentTime;
            ready.removeIf(proc -> proc.remainingTime == 0);
            
            while (i < n && processes.get(i).arrivalTime <= finalCurrentTime) {
                ready.add(processes.get(i));
                i++;
            }
        }

        printGantt(gantt.toString(), times);
        printMetrics(processes);
    }

    private static boolean allDone(List<Process> processes) {
        for (Process p : processes) {
            if (p.remainingTime > 0) return false;
        }
        return true;
    }

    private static void printGantt(String gantt, List<Integer> times) {
        System.out.println(gantt + "|");
        for (int t : times) {
            System.out.print(t + " ");
        }
        System.out.println();
    }

    private static void printMetrics(List<Process> processes) {
        double totalWT = 0, totalTAT = 0;
        System.out.println("\nPID\tWT\tTAT");
        for (Process p : processes) {
            System.out.println(p.pid + "\t" + p.waitingTime + "\t" + p.turnaroundTime);
            totalWT += p.waitingTime;
            totalTAT += p.turnaroundTime;
        }
        System.out.println("Average WT: " + (totalWT / processes.size()));
        System.out.println("Average TAT: " + (totalTAT / processes.size()));
    }

    private static void compareAll(List<Process> original) {
        System.out.println("\nComparison Mode:");
        List<Process> fcfsCopy = copyProcesses(original);
        fcfs(fcfsCopy);

        List<Process> sjfCopy = copyProcesses(original);
        sjf(sjfCopy);

        List<Process> rrCopy = copyProcesses(original);
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter time quantum for RR in comparison: ");
        int quantum = scanner.nextInt();
        roundRobin(rrCopy, quantum);
    }
}
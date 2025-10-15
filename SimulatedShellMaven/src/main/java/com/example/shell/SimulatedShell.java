package com.example.shell;

import java.io.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * SimulatedShell.java
 * A simulated shell in Java demonstrating process management, command parsing, and job control.
 * It does not execute real OS commands, instead simulates built-in Unix-like commands.
 */
public class SimulatedShell {
    private static final Scanner scanner = new Scanner(System.in);
    private static final Map<Integer, SimulatedProcess> jobs = Collections.synchronizedMap(new LinkedHashMap<>());
    private static final AtomicInteger pidCounter = new AtomicInteger(1000);
    private static String currentDirectory = "/";
    private static boolean running = true;

    public static void main(String[] args) {
        System.out.println("Welcome to the Simulated Shell (Java Edition)");
        System.out.println("Type 'help' for available commands. Type 'exit' to quit.");
        while (running) {
            System.out.print("shell:" + currentDirectory + " > ");
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) continue;
            executeCommand(input);
        }
    }

    private static void executeCommand(String input) {
        String[] parts = input.split("\s+");
        String cmd = parts[0];
        switch (cmd) {
            case "help": printHelp(); break;
            case "pwd": System.out.println(currentDirectory); break;
            case "cd": changeDirectory(parts); break;
            case "echo": echoCommand(parts); break;
            case "clear": clearScreen(); break;
            case "ls": listDirectory(); break;
            case "mkdir": makeDirectory(parts); break;
            case "rmdir": removeDirectory(parts); break;
            case "touch": touchFile(parts); break;
            case "rm": removeFile(parts); break;
            case "jobs": listJobs(); break;
            case "kill": killJob(parts); break;
            case "exit": running = false; System.out.println("Exiting shell..."); break;
            default:
                if (input.endsWith("&")) runBackgroundCommand(input.substring(0, input.length() - 1).trim());
                else simulateProcess(input);
        }
    }

    private static void printHelp() {
        System.out.println("Built-in commands:");
        System.out.println("cd, pwd, echo, clear, ls, mkdir, rmdir, touch, rm, kill, jobs, exit");
        System.out.println("Append '&' to run a command in background.");
    }

    private static void changeDirectory(String[] parts) {
        if (parts.length < 2) { System.out.println("Usage: cd [directory]"); return; }
        String dir = parts[1];
        currentDirectory = dir.equals("..") ? "/" : dir;
        System.out.println("Changed directory to " + currentDirectory);
    }

    private static void echoCommand(String[] parts) {
        if (parts.length > 1) System.out.println(String.join(" ", Arrays.copyOfRange(parts, 1, parts.length)));
        else System.out.println();
    }

    private static void clearScreen() { for (int i = 0; i < 20; i++) System.out.println(); }

    private static void listDirectory() {
        System.out.println("Simulated directory contents:");
        System.out.println("file1.txt  file2.txt  folder1/  folder2/");
    }

    private static void makeDirectory(String[] parts) {
        if (parts.length < 2) { System.out.println("Usage: mkdir [directory]"); return; }
        System.out.println("Directory created: " + parts[1]);
    }

    private static void removeDirectory(String[] parts) {
        if (parts.length < 2) { System.out.println("Usage: rmdir [directory]"); return; }
        System.out.println("Directory removed: " + parts[1]);
    }

    private static void touchFile(String[] parts) {
        if (parts.length < 2) { System.out.println("Usage: touch [filename]"); return; }
        System.out.println("File created or updated: " + parts[1]);
    }

    private static void removeFile(String[] parts) {
        if (parts.length < 2) { System.out.println("Usage: rm [filename]"); return; }
        System.out.println("File removed: " + parts[1]);
    }

    private static void simulateProcess(String cmd) {
        int pid = pidCounter.incrementAndGet();
        SimulatedProcess process = new SimulatedProcess(pid, cmd, false);
        jobs.put(pid, process);
        process.start();
        try {
            process.join();
            jobs.remove(pid);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    private static void runBackgroundCommand(String cmd) {
        int pid = pidCounter.incrementAndGet();
        SimulatedProcess process = new SimulatedProcess(pid, cmd, true);
        jobs.put(pid, process);
        process.start();
        System.out.println("[" + pid + "] " + cmd + " started in background.");
    }

    private static void listJobs() {
        if (jobs.isEmpty()) { System.out.println("No background jobs running."); return; }
        for (SimulatedProcess p : jobs.values()) {
            if (p.isBackground()) System.out.println("[" + p.getPid() + "] " + p.getCommand() + " (" + p.getState() + ")");
        }
    }

    private static void killJob(String[] parts) {
        if (parts.length < 2) { System.out.println("Usage: kill [pid]"); return; }
        try {
            int pid = Integer.parseInt(parts[1]);
            SimulatedProcess p = jobs.remove(pid);
            if (p != null) { p.interrupt(); System.out.println("Process [" + pid + "] terminated."); }
            else System.out.println("Error: PID not found.");
        } catch (NumberFormatException e) { System.out.println("Invalid PID format."); }
    }
}

class SimulatedProcess extends Thread {
    private final int pid;
    private final String command;
    private final boolean background;

    SimulatedProcess(int pid, String command, boolean background) {
        this.pid = pid; this.command = command; this.background = background;
    }

    public int getPid() { return pid; }
    public String getCommand() { return command; }
    public boolean isBackground() { return background; }

    public void run() {
        try {
            for (int i = 0; i < 3; i++) {
                Thread.sleep(1000);
                if (!background) System.out.println("Process [" + pid + "] executing: " + command + " (" + (i + 1) + "/3)");
            }
            System.out.println("Process [" + pid + "] finished: " + command);
        } catch (InterruptedException e) {
            System.out.println("Process [" + pid + "] was interrupted.");
        }
    }
}

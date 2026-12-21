import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        LockerRoom room = readLockers(scanner);
        if (room == null) {
            scanner.close();
            return;
        }
        System.out.println(room.getStatus());

        while (scanner.hasNextLine()) {
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }

            String[] words = line.split("\\s+");
            String command = words[0];

            if (command.equals("exit")) {
                break;
            } else if (command.equals("put")) {
                if (words.length != 3) {
                    System.out.println("Error: usage: put <name> <bagSize>");
                    continue;
                }
                try {
                    String name = words[1];
                    int bagSize = Integer.parseInt(words[2]);
                    Student student = new Student(name, bagSize);
                    Locker assigned = room.put(student);
                    System.out.println(student.getName() + " -> locker " + assigned.getNumber() + " (" + assigned.getSize() + " l)");
                } catch (NumberFormatException e) {
                    System.out.println("Error: bag size must be an integer");
                } catch (IllegalArgumentException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            } else if (command.equals("take")) {
                if (words.length != 2) {
                    System.out.println("Error: usage: take <name>");
                    continue;
                }
                try {
                    String name = words[1];
                    Locker freed = room.take(name);
                    System.out.println(name + " took the bag from locker " + freed.getNumber());
                } catch (IllegalArgumentException e) {
                    System.out.println("Error: " + e.getMessage());
                }
            } else if (command.equals("where")) {
                if (words.length != 2) {
                    System.out.println("Error: usage: where <name>");
                    continue;
                }
                String name = words[1];
                Locker found = room.findLocker(name);
                if (found == null) {
                    System.out.println("Error: " + name + " has no locker");
                } else {
                    System.out.println(name + ": locker " + found.getNumber());
                }
            } else if (command.equals("status")) {
                System.out.println(room.getStatus());
            } else if (command.equals("report")) {
                System.out.println(room.getReport());
            } else if (command.equals("day")) {
                if (words.length != 2) {
                    System.out.println("Error: usage: day <6-digit barcode>");
                    continue;
                }
                runOwnDay(words[1]);
            } else {
                System.out.println("Error: unknown command");
            }
        }

        scanner.close();
    }

    private static LockerRoom readLockers(Scanner scanner) {
        while (scanner.hasNextLine()) {
            String countLine = scanner.nextLine().trim();
            if (countLine.isEmpty()) {
                continue;
            }

            int n;
            try {
                n = Integer.parseInt(countLine);
            } catch (NumberFormatException e) {
                System.out.println("Error: number of lockers must be an integer");
                continue;
            }

            if (n < 1) {
                System.out.println("Error: number of lockers must be at least 1");
                continue;
            }

            if (!scanner.hasNextLine()) {
                return null;
            }
            String sizesLine = scanner.nextLine().trim();
            String[] parts = sizesLine.split("\\s+");
            if (parts.length != n) {
                System.out.println("Error: expected " + n + " locker sizes");
                continue;
            }

            try {
                LockerRoom room = new LockerRoom(n);
                for (int i = 0; i < n; i++) {
                    int size = Integer.parseInt(parts[i]);
                    room.addLocker(size);
                }
                return room;
            } catch (NumberFormatException e) {
                System.out.println("Error: locker size must be an integer");
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        return null;
    }

    public static void runOwnDay(String barcode) {
        if (barcode == null || barcode.length() != 6) {
            System.out.println("Error: barcode must have 6 digits");
            return;
        }

        int[] bagSizes = new int[6];
        for (int i = 0; i < 6; i++) {
            char c = barcode.charAt(i);
            if (c < '0' || c > '9') {
                System.out.println("Error: barcode must contain only digits");
                return;
            }
            int d = c - '0';
            bagSizes[i] = (d + 1) * 5;
        }

        LockerRoom room = new LockerRoom(6);
        int[] defaultLockers = {10, 20, 20, 30, 50, 80};
        for (int i = 0; i < defaultLockers.length; i++) {
            room.addLocker(defaultLockers[i]);
        }

        for (int i = 0; i < 6; i++) {
            String name = "S" + (i + 1);
            try {
                Locker l = room.put(new Student(name, bagSizes[i]));
                System.out.println(name + " (bag " + bagSizes[i] + " l) -> locker " + l.getNumber() + " (" + l.getSize() + " l)");
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        String[] leaving = {"S2", "S5"};
        for (int i = 0; i < leaving.length; i++) {
            try {
                Locker l = room.take(leaving[i]);
                System.out.println(leaving[i] + " took the bag from locker " + l.getNumber());
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        String[] extraNames = {"S7", "S8"};
        int[] extraBags = {40, 15};
        for (int i = 0; i < extraNames.length; i++) {
            try {
                Locker l = room.put(new Student(extraNames[i], extraBags[i]));
                System.out.println(extraNames[i] + " (bag " + extraBags[i] + " l) -> locker " + l.getNumber() + " (" + l.getSize() + " l)");
            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }

        System.out.println(room.getReport());
    }
}

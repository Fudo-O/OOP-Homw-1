public class Tests {
    private static int passed = 0;
    private static int total = 0;

    public static void main(String[] args) {
        LockerRoom room = createDefaultRoom();

        check(1, "put Aliya 15", "Aliya -> locker 2 (20 l)", tryPut(room, "Aliya", 15));

        check(2, "put Erlan 20", "Erlan -> locker 3 (20 l)", tryPut(room, "Erlan", 20));

        check(3, "put Dana 1", "Dana -> locker 1 (10 l)", tryPut(room, "Dana", 1));

        check(4, "where Dana", "Dana: locker 1", tryWhere(room, "Dana"));

        check(5, "put Timur 120", "Error: a bag must have 1-100 l", tryPut(room, "Timur", 120));

        check(6, "put Timur 0", "Error: a bag must have 1-100 l", tryPut(room, "Timur", 0));

        check(7, "put Aliya 5", "Error: Aliya already has a locker", tryPut(room, "Aliya", 5));

        check(8, "put Max 90", "Error: no free locker for Max", tryPut(room, "Max", 90));

        check(9, "take Aliya", "Aliya took the bag from locker 2", tryTake(room, "Aliya"));

        check(10, "take Bob", "Error: Bob has no locker", tryTake(room, "Bob"));

        check(11, "addLocker 0", "Error: a locker size must be 1-100", tryAddLocker(0));

        LockerRoom bigRoom = new LockerRoom(1);
        bigRoom.addLocker(100);
        check(12, "put Giant 100", "Giant -> locker 1 (100 l)", tryPut(bigRoom, "Giant", 100));

        System.out.println("\nPassed: " + passed + " / " + total);

        System.out.println("\n--- Task 4 verification (example barcode 230789) ---");
        Main.runOwnDay("230789");
    }

    private static LockerRoom createDefaultRoom() {
        LockerRoom room = new LockerRoom(6);
        int[] sizes = {10, 20, 20, 30, 50, 80};
        for (int i = 0; i < sizes.length; i++) {
            room.addLocker(sizes[i]);
        }
        return room;
    }

    private static String tryPut(LockerRoom room, String name, int bagSize) {
        try {
            Locker l = room.put(new Student(name, bagSize));
            return name + " -> locker " + l.getNumber() + " (" + l.getSize() + " l)";
        } catch (IllegalArgumentException e) {
            return "Error: " + e.getMessage();
        }
    }

    private static String tryTake(LockerRoom room, String name) {
        try {
            Locker l = room.take(name);
            return name + " took the bag from locker " + l.getNumber();
        } catch (IllegalArgumentException e) {
            return "Error: " + e.getMessage();
        }
    }

    private static String tryWhere(LockerRoom room, String name) {
        Locker l = room.findLocker(name);
        if (l == null) {
            return "Error: " + name + " has no locker";
        }
        return name + ": locker " + l.getNumber();
    }

    private static String tryAddLocker(int size) {
        try {
            LockerRoom r = new LockerRoom(1);
            r.addLocker(size);
            return "Added";
        } catch (IllegalArgumentException e) {
            return "Error: " + e.getMessage();
        }
    }

    private static void check(int id, String input, String expected, String actual) {
        total++;
        String status = expected.equals(actual) ? "PASS" : "FAIL";
        if (status.equals("PASS")) {
            passed++;
        }
        System.out.println("#" + id + " | " + input + " | Expected: " + expected + " | Actual: " + actual + " | " + status);
    }
}

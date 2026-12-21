public class LockerRoom {
    private Locker[] lockers;
    private int count;

    public LockerRoom(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("capacity must be at least 1");
        }
        this.lockers = new Locker[capacity];
        this.count = 0;
    }

    public void addLocker(int size) {
        if (count >= lockers.length) {
            throw new IllegalArgumentException("locker room is full");
        }
        Locker locker = new Locker(count + 1, size);
        lockers[count] = locker;
        count++;
    }

    public Locker put(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("student cannot be null");
        }
        if (findLocker(student.getName()) != null) {
            throw new IllegalArgumentException(student.getName() + " already has a locker");
        }

        Locker bestLocker = null;
        for (int i = 0; i < count; i++) {
            Locker current = lockers[i];
            if (current.isFree() && current.getSize() >= student.getBagSize()) {
                if (bestLocker == null) {
                    bestLocker = current;
                } else if (current.getSize() < bestLocker.getSize()) {
                    bestLocker = current;
                } else if (current.getSize() == bestLocker.getSize() && current.getNumber() < bestLocker.getNumber()) {
                    bestLocker = current;
                }
            }
        }

        if (bestLocker == null) {
            throw new IllegalArgumentException("no free locker for " + student.getName());
        }

        bestLocker.put(student);
        return bestLocker;
    }

    public Locker take(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("student name cannot be empty");
        }
        Locker locker = findLocker(name.trim());
        if (locker == null) {
            throw new IllegalArgumentException(name.trim() + " has no locker");
        }
        locker.take();
        return locker;
    }

    public Locker findLocker(String name) {
        if (name == null) {
            return null;
        }
        for (int i = 0; i < count; i++) {
            if (!lockers[i].isFree() && lockers[i].getOwner().getName().equals(name)) {
                return lockers[i];
            }
        }
        return null;
    }

    public int getCount() {
        return count;
    }

    public String getStatus() {
        String result = "";
        for (int i = 0; i < count; i++) {
            Locker l = lockers[i];
            if (l.isFree()) {
                result += "Locker " + l.getNumber() + " (" + l.getSize() + " l): free";
            } else {
                Student s = l.getOwner();
                result += "Locker " + l.getNumber() + " (" + l.getSize() + " l): "
                        + s.getName() + ", bag " + s.getBagSize() + " l";
            }
            if (i < count - 1) {
                result += "\n";
            }
        }
        return result;
    }

    public String getReport() {
        String result = "";
        int occupiedCount = 0;
        int freeVolume = 0;
        int occupiedVolume = 0;
        int bagsVolume = 0;
        int emptyInOccupied = 0;

        for (int i = 0; i < count; i++) {
            Locker l = lockers[i];
            if (l.isFree()) {
                result += "Locker " + l.getNumber() + " (" + l.getSize() + " l): free\n";
                freeVolume += l.getSize();
            } else {
                Student s = l.getOwner();
                int empty = l.getEmptySpace();
                result += "Locker " + l.getNumber() + " (" + l.getSize() + " l): "
                        + s.getName() + ", bag " + s.getBagSize() + " l, empty " + empty + " l\n";
                occupiedCount++;
                occupiedVolume += l.getSize();
                bagsVolume += s.getBagSize();
                emptyInOccupied += empty;
            }
        }

        result += "Occupied lockers: " + occupiedCount + " of " + count + "\n";
        result += "Free volume: " + freeVolume + " l\n";
        result += "Occupied volume: " + occupiedVolume + " l (bags " + bagsVolume + " l, empty " + emptyInOccupied + " l)";
        return result;
    }
}

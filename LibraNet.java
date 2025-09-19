import java.util.Map;
import java.util.HashMap;

public class LibraNet {

    // custom exception for library errors
    public static class LibraryException extends Exception {
        public LibraryException(String message) {
            super(message);
        }
    }

    // base class for all library items
    public static abstract class LibraryItem {
        protected int itemId;
        protected String title;
        protected String author;
        protected boolean isAvailable;

        public LibraryItem(int itemId, String title, String author) {
            this.itemId = itemId;
            this.title = title;
            this.author = author;
            this.isAvailable = true;  // items start as available in beginning
        }

        public void borrow() throws LibraryException {
            if (!isAvailable) {
                throw new LibraryException("This item is already borrowed.");
            }
            isAvailable = false;
        }

        public void returnItem() {
            isAvailable = true;
        }

        public boolean isAvailable() {
            return isAvailable;
        }

        public int getItemId() {
            return itemId;
        }

        public abstract String getDetails();
    }

    // book class, with page count
    public static class Book extends LibraryItem {
        private int pageCount;

        public Book(int itemId, String title, String author, int pageCount) {
            super(itemId, title, author);
            this.pageCount = pageCount;
        }

        public int getPageCount() {
            return pageCount;
        }

        @Override
        public String getDetails() {
            return "Book: " + title + " by " + author + ", Pages: " + pageCount;
        }
    }

    // playable interface for audiobooks
    public interface Playable {
        void play();
        void stop();
        void restart();
    }

    // audiobook class implementing Playable
    public static class Audiobook extends LibraryItem implements Playable {
        private int playbackDuration; // duration in minutes

        public Audiobook(int itemId, String title, String author, int playbackDuration) {
            super(itemId, title, author);
            this.playbackDuration = playbackDuration;
        }

        @Override
        public void play() {
            System.out.println("Playing audiobook: " + title);
        }

        @Override
        public void stop() {
            System.out.println("Stopped audiobook: " + title);
        }

        @Override
        public void restart() {
            System.out.println("Restarted audiobook: " + title);
        }

        public int getPlaybackDuration() {
            return playbackDuration;
        }

        @Override
        public String getDetails() {
            return "Audiobook: " + title + " by " + author + ", Duration: " + playbackDuration + " mins";
        }
    }

    // EMagazine class with issue number and archive method
    public static class EMagazine extends LibraryItem {
        private int issueNumber;

        public EMagazine(int itemId, String title, String author, int issueNumber) {
            super(itemId, title, author);
            this.issueNumber = issueNumber;
        }

        public void archiveIssue() {
            System.out.println("Archiving E-Magazine: Issue #" + issueNumber);
        }

        public int getIssueNumber() {
            return issueNumber;
        }

        @Override
        public String getDetails() {
            return "E-Magazine: " + title + ", Issue: #" + issueNumber;
        }
    }

    // FineManager keeps track of fines per item
    public static class FineManager {
        private Map<Integer, Integer> fineMap = new HashMap<>();
        private final int finePerDay = 10;

        public void calculateFine(int itemId, int overdueDays) {
            fineMap.put(itemId, overdueDays * finePerDay);
        }

        public int getFine(int itemId) {
            return fineMap.getOrDefault(itemId, 0);
        }

        public void clearFine(int itemId) {
            fineMap.remove(itemId);
        }
    }

    // Simple parser to get borrowing duration in days from string like "3 days"
    public static class DurationParser {
        public static int parseDuration(String duration) throws LibraryException {
            try {
                duration = duration.trim().toLowerCase();
                if (duration.endsWith("d")) {
                    return Integer.parseInt(duration.replace("d", ""));
                } else if (duration.contains("day")) {
                    return Integer.parseInt(duration.split(" ")[0]);
                } else {
                    throw new LibraryException("Invalid duration format");
                }
            } catch (Exception e) {
                throw new LibraryException("Error parsing duration: " + duration);
            }
        }
    }

    // main function
    public static void main(String[] args) {
        try {
            Book book = new Book(1, "Atomic Habits", "James Clear", 320);
            Audiobook audio = new Audiobook(2, "Becoming", "Michelle Obama", 450);
            EMagazine mag = new EMagazine(3, "Tech Today", "Various", 45);

            book.borrow();
            audio.borrow();

            System.out.println(book.getDetails());
            System.out.println(audio.getDetails());

            audio.play();
            audio.stop();
            audio.restart();

            FineManager fineManager = new FineManager();
            int days = DurationParser.parseDuration("3 days");
            fineManager.calculateFine(book.getItemId(), days);
            System.out.println("Fine for Book: Rs " + fineManager.getFine(book.getItemId()));

            mag.archiveIssue();
            book.returnItem();

        } catch (LibraryException e) {
            System.err.println("Library error: " + e.getMessage());
        }
    }
}

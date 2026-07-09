import common.*;
import client.LibraryClient;

public class TestConnection {
    public static void main(String[] args) throws Exception {
        System.out.println("Connecting to server...");
        LibraryClient client = new LibraryClient("localhost", 8888);
        client.connect();
        System.out.println("Connected! Testing searchAll...");
        Response resp = client.searchAllWithResponse();
        System.out.println("Response: success=" + resp.isSuccess() + ", message=" + resp.getMessage());
        if (resp.getData() != null) {
            java.util.List<Book> books = (java.util.List<Book>) resp.getData();
            System.out.println("Books found: " + books.size());
            for (Book b : books) {
                System.out.println("  - " + b.getId() + ": " + b.getBookname());
            }
        }
        client.close();
        System.out.println("Done.");
    }
}

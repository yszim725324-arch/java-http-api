package example;

public class ServerMain {
    public static void main(String[] args) throws Exception {
        int port = args.length == 0 ? 8080 : Integer.parseInt(args[0]);
        StudentServer server = new StudentServer(port);
        Runtime.getRuntime().addShutdownHook(new Thread(server::close));
        System.out.println("Listening on " + server.baseUri());
        Thread.currentThread().join();
    }
}

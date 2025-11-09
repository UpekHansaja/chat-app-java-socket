import java.io.IOException;
import java.net.ServerSocket;

public class Server {

    public static void main(String[] args) {

        try {
            
            ServerSocket serverSocket = new ServerSocket(8000);
            System.out.println("Server is listening on port 8000");

        } catch (IOException e) {
            e.printStackTrace();
        }

    }

}
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class Server {

    private static List<Handler> clients = new ArrayList<>();

    public static void main(String[] args) {

        try {

            ServerSocket serverSocket = new ServerSocket(8000);
            System.out.println("Server is listening on port 8000");

            while (true) {
                // Accept incoming client connections
                Socket socket = serverSocket.accept();
                System.out.println("Client connected... " + socket.getInetAddress().getAddress());

                Handler handler = new Handler(socket);
                clients.add(handler);
                
                new Thread(handler).start();

            }

        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    static void boradcast(String message, Handler handler) {

        for (Handler client : clients) {
            if (client != handler) {
                client.sendMessage(handler.getClientName() + " : " + message);
            }
        }

    }

}

class Handler implements Runnable {

    private BufferedReader bufferedReader;
    private PrintWriter printWriter;
    private String clientName;
    private Socket socket;

    public Handler(Socket socket) {
        this.socket = socket;
    }

    public String getClientName() {
        return clientName;
    }

    public void sendMessage(String message) {
        printWriter.println(message);
    }

    @Override
    public void run() {

        try {

            bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            printWriter = new PrintWriter(new OutputStreamWriter(socket.getOutputStream()), true);

            printWriter.println("Hello..! What is your name?");
            clientName = bufferedReader.readLine();

            printWriter.println(clientName + " Connected...");

            // boradcast
            Server.boradcast("has joined the chat.", this);

            String message;
            while ((message = bufferedReader.readLine()) != null) {
                Server.boradcast(message, this);
            }

            Server.boradcast("has left the chat.", this);

            bufferedReader.close();
            printWriter.close();
            socket.close();

        } catch (IOException e) {
            e.printStackTrace();
        }

    }

}
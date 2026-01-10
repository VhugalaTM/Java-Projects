import java.io.*;
import java.net.*;

class a{
    public static void main(String [] args){
        //define port number
        int port = 7000;

        //Start the server
        try{
            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("Server running waiting for client connection..."+port);

            //Client connection
            Socket clientSocket = serverSocket.accept();
            System.out.println("Client connected: "+clientSocket.getInetAddress());

            //Create input and output streams
            BufferedReader in=new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            PrintWriter out=new PrintWriter(clientSocket.getOutputStream(), true);

            //Read client request
            String clientRequest = in.readLine();
            System.out.println("Client request received: "+clientRequest);

            //Sending confirmation message
            String confirmation="Server has received your request";
            out.println(confirmation);

            //Close connection
            in.close();
            out.close();
            clientSocket.close();


        }catch(IOException e){
            System.out.print("Server error: "+e.getMessage());
            e.printStackTrace();
        }
    }
}
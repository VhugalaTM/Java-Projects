import java.io.*;
import java.net.*;
import java.util.Scanner;

class d{
    public static void main(String [] args){
        //Server details
        String hostname="localhost";
        int port=7000;

        try{
            Scanner input=new Scanner(System.in);
            System.out.print("Enter message: ");
            String userInput=input.nextLine();

            //Connect server
            try{
                Socket socket = new Socket(hostname, port);
                System.out.println("Connected to the server: "+socket.getInetAddress());

                //Create input and output streams
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);

                //Send request to server
                out.println(userInput);
                System.out.println("Request sent: "+userInput);

                //Read the response
                String serverResponse=in.readLine();
                System.out.println("Server response: "+serverResponse);

                //Close connection
                in.close();
                out.close();

            }catch(UnknownHostException e){
                System.out.println("Server not found");
            }
        }catch(IOException e){
            System.out.println("invalid");
        }
    }
}
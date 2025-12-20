package Armory.util;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class SocketWrapper {
    private Socket socket;
    private ObjectOutputStream oos;
    private ObjectInputStream ois;

    public SocketWrapper(String s, int port) throws IOException { // used by the client
        this.socket = new Socket(s, port);
        oos = new ObjectOutputStream(socket.getOutputStream());
        ois = new ObjectInputStream(socket.getInputStream());
    }

    public SocketWrapper(Socket s) throws IOException { // used by the server
        this.socket = s;
        oos = new ObjectOutputStream(socket.getOutputStream());
        ois = new ObjectInputStream(socket.getInputStream());
    }

    /**
     * Reads an object from the input stream.
     * @return the deserialized object
     * @throws IOException if an I/O error occurs
     * @throws ClassNotFoundException if the class of the serialized object cannot be found
     */
    public Object read() throws IOException, ClassNotFoundException {
        return ois.readObject();
    }

    /**
     * Writes an object to the output stream.
     * @param o the object to write, must implement Serializable
     * @throws IOException if an I/O error occurs or the object is not serializable
     */
    public void write(Object o) throws IOException {
        oos.writeObject(o);
    }

    /**
     * Closes the input/output streams and the underlying socket.
     * @throws IOException if an I/O error occurs during closing
     */
    public void closeConnection() throws IOException {
        ois.close();
        oos.close();
        //socket.close(); // Close the socket to release resources
    }
}
package vsue.rmi;

import java.io.*;

public class VSObjectConnection {

    public VSConnection connection;

    public VSObjectConnection(VSConnection connection) {
        this.connection = connection;
    }

    public void sendObject(Serializable object) throws IOException {
        ByteArrayOutputStream byteOut = new ByteArrayOutputStream();
        ObjectOutputStream objectOut = null;

        try {
            objectOut = new ObjectOutputStream(byteOut);
            objectOut.writeObject(object);
            objectOut.flush();
            byte[] byteObject = byteOut.toByteArray();
            connection.sendChunk(byteObject);
        } finally {
            byteOut.close();
        }
    }

    public Serializable receiveObject() throws IOException, ClassNotFoundException {
        byte[] byteObject = connection.receiveChunk();
        ByteArrayInputStream byteIn = new ByteArrayInputStream(byteObject);
        ObjectInput objectIn = null;
        Serializable object = null;
        try {
            objectIn = new ObjectInputStream(byteIn);
            object = (Serializable) objectIn.readObject();
        } finally {
            if (objectIn != null)
                objectIn.close();
        }

        return object;
    }


    public void close() throws IOException {
        connection.close();
    }
}

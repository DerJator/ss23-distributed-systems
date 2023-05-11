package vsue.rmi;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.net.Socket;

public class VSConnection {

    private OutputStream out;
    private InputStream in;
    private final int BUFFER_SIZE = 1024;
    private Socket socket;

    public VSConnection(Socket socket) throws IOException {
        this.socket = socket;
        this.out = socket.getOutputStream();
        this.in = socket.getInputStream();
    }

    public void sendChunk(byte[] chunk) throws IOException {
        out.write(chunk); //TODO: send size in the beginning to specify separation of different chunks (Important for parallel writes)
        out.flush();
    }

    public byte[] receiveChunk() throws IOException {
        ByteBuffer oldBuffer = ByteBuffer.allocate(0);
        ByteBuffer newBuffer;
        byte[] buffer = new byte[BUFFER_SIZE];
        int size, oldSize;

        while ((size = in.read(buffer)) != -1) { //TODO: send size in the beginning to specify separation of different chunks
            oldSize = oldBuffer.capacity();
            newBuffer = ByteBuffer.allocate(oldSize + size);
            newBuffer.put(oldBuffer);
            newBuffer.put(buffer, oldSize, size);
            oldBuffer = newBuffer;
            if(size < BUFFER_SIZE) break;
        }

        return oldBuffer.array();
    }

    public void close() throws IOException {
        // Close the socket and its input/output streams
        socket.close();
        in.close();
        out.close();
    }

}

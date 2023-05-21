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
        ByteBuffer b = ByteBuffer.allocate(4);
        b.putInt(chunk.length);
        out.write(b.array());
        out.write(chunk);
        out.flush();
    }

    public byte[] receiveChunk() throws IOException {
        byte[] sizeBuffer = new byte[4];
        if (in.read(sizeBuffer) != 4) {
            System.err.println("VSConnection: the first four bytes should always tell the length of the package");
        }
        int dataSize = ByteBuffer.wrap(sizeBuffer).getInt();
        byte[] dataBuffer = new byte[dataSize];
        if (in.read(dataBuffer) != dataSize) {
            System.err.println("VSConnection: the read data is shorter than expected");
        }
        return dataBuffer;
    }

    public void close() throws IOException {
        // Close the socket and its input/output streams
        socket.close();
        in.close();
        out.close();
    }

}

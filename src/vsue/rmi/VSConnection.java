package vsue.rmi;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;

public class VSConnection {

    private final OutputStream out;
    private final InputStream in;
    private final int BUFFER_SIZE = 1024;

    public VSConnection(OutputStream out, InputStream in){
        this.out = out;
        this.in = in;
    }

    public void sendChunk(byte[] chunk) throws IOException {
        out.write(chunk);
    }

    public byte[] receiveChunk() throws IOException{
        ByteBuffer oldBuffer = ByteBuffer.allocate(0);
        ByteBuffer newBuffer;
        byte[] buffer = new byte[BUFFER_SIZE];
        int size, oldSize;

        while ((size = in.read(buffer)) != -1) {
            oldSize = oldBuffer.capacity();
            newBuffer = ByteBuffer.allocate(oldSize + size);
            newBuffer.put(oldBuffer);
            newBuffer.put(buffer, oldSize, size);
            oldBuffer = newBuffer;
        }

        return oldBuffer.array();
    }

}

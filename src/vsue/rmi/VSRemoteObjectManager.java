package vsue.rmi;

import java.lang.reflect.Proxy;
import java.rmi.Remote;
import java.util.HashMap;

public class VSRemoteObjectManager {

    private static VSRemoteObjectManager instance = null;

    private final String host;
    private final int port;
    private int currentObjID = Integer.MIN_VALUE;
    private final HashMap<Integer, Remote> objectMapping = new HashMap<>();


    private VSRemoteObjectManager(String host, int port){
        System.out.println("Private constructor called");
        this.host = host;
        this.port = port;
    }

    /* Is public so that IP and port can be specified */
    public static void initSingleton(String initHost, int initPort){
        if(instance == null)
            instance = new VSRemoteObjectManager(initHost, initPort);
        else
            System.err.println("Singleton has already been initialized");
    }

    public static VSRemoteObjectManager getInstance(){
        if(instance == null) {
            System.err.println("No instance! Use 'initSingleton(ip, port)' to initialize the instance first.");
            return null;
        }
        return instance;
    }

    // The generated proxy needs to be put in a registry which VSAuctionServer needs to implement
    public synchronized Remote exportObject(Remote object){
        // Create InvocationHandler
        // objectId = Method.toGenericString
        VSRemoteReference reference = new VSRemoteReference(host, port, currentObjID);
        VSInvocationHandler handler = new VSInvocationHandler(reference);
        // Return proxy for 'object'
        ClassLoader ldr = ClassLoader.getSystemClassLoader();
        Class<?>[] intfs = new Class[]{ object.getClass() };
        Remote proxy = (Remote) Proxy.newProxyInstance(ldr, intfs, handler);
        objectMapping.put(currentObjID, object);
        currentObjID++;

        return proxy;
    }
    public Object invokeMethod(int objectID , String genericMethodName , Object[] args){
        return null;
    }
}

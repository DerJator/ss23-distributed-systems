package vsue.rmi;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.rmi.Remote;
import java.util.Arrays;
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

    // TODO: The generated proxy needs to be put in a registry which VSAuctionServer needs to implement
    public synchronized Remote exportObject(Remote object){
        // Create InvocationHandler
        VSRemoteReference reference = new VSRemoteReference(host, port, currentObjID);
        VSInvocationHandler handler = new VSInvocationHandler(reference);
        // Return proxy for 'object'
        ClassLoader ldr = ClassLoader.getSystemClassLoader();
        Class<?>[] intfs = object.getClass().getInterfaces();
        Remote proxy = (Remote) Proxy.newProxyInstance(ldr, intfs, handler);
        objectMapping.put(currentObjID, object); // Save the mapping from ID ot local object
        currentObjID++;

        return proxy;
    }


    public Object invokeMethod(int objectID , String genericMethodName , Object[] args) throws Throwable {
        Object o = objectMapping.get(objectID);
        if(o == null)
            throw new VSAuctionException("The object mapping did not find a suitable object for the given ID");
        Method method = findObjectMethod(o, genericMethodName);
        return method.invoke(o, args);
    }


    private Method findObjectMethod(Object obj, String methodName) throws VSAuctionException {
        Class<?> c = obj.getClass();
        do {
            for(Class<?> intf: c.getInterfaces()) {
                for(Method m: intf.getMethods()){
                    System.out.printf("Is %s == %s?\n", m.toGenericString(), methodName);
                    if(methodName.equals(m.toGenericString())) return m;
                }
            }
        } while((c = c.getSuperclass()) != null);

        throw new VSAuctionException("No method found for the given generic method name:" + methodName);
    }
}

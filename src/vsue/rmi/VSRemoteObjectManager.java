package vsue.rmi;

import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;

public class VSRemoteObjectManager {

    private static VSRemoteObjectManager instance = null;

    private final String host;
    private final int port;
    private int currentObjID = Integer.MIN_VALUE;
    private final HashMap<Integer, Remote> objectMapping = new HashMap<>();
    private final HashMap<Remote, Object> proxyMapping = new HashMap<>();


    private VSRemoteObjectManager(String host, int port){
        System.out.println("Private constructor called");
        this.host = host;
        this.port = port;
    }

    /* Is public so that IP and port can be specified */
    public synchronized static void initSingleton(String initHost, int initPort){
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

    // The generated proxy needs to be put in a registry which VSAuctionServer implements
    public synchronized Remote exportObject(Remote object){ // TODO: This action should start the server, Singleton
        // Create InvocationHandler
        VSRemoteReference reference = new VSRemoteReference(host, port, currentObjID);
        VSInvocationHandler handler = new VSInvocationHandler(reference);

        // Collect interfaces from object
        ArrayList<Class<?>> intfList = new ArrayList<>(); // Use array for dynamic size
        Class<?> c = object.getClass();
        do {
            intfList.addAll(Arrays.asList(c.getInterfaces())); // Only pass interfaces which are Remote (e.g. AdminInterface should not be accessed by Client
        } while((c = c.getSuperclass()) != null);
        Class<?>[] intfs = intfList.toArray(new Class<?>[0]); // Convert ArrayList to array

        ClassLoader ldr = ClassLoader.getSystemClassLoader();
        Remote proxy = (Remote) Proxy.newProxyInstance(ldr, intfs, handler);
        objectMapping.put(currentObjID, object); // Save the mapping from ID to local object
        currentObjID++;

        proxyMapping.put(object, proxy);
        return proxy;
    }


    /* Invoke a method with given arguments on the object corresponding to the given ID */
    public Object invokeMethod(int objectID , String genericMethodName , Object[] args) throws Throwable {
        Object o = objectMapping.get(objectID);
        if(o == null)
            throw new RemoteException("The object mapping did not find a suitable object for the given ID");
        Method method = findObjectMethod(o, genericMethodName);
        Object result = method.invoke(o, args);

        return checkForProxy(result);
    }


    /* Find object method from generic name in object's interfaces */
    private Method findObjectMethod(Object obj, String methodName) throws RemoteException {
        Class<?> c = obj.getClass();
        do {
            for(Class<?> intf: c.getInterfaces()) {
                for(Method m: intf.getMethods()){
                    if(methodName.equals(m.toGenericString())) return m;
                }
            }
        } while((c = c.getSuperclass()) != null);

        throw new RemoteException("No method found for the given generic method name:" + methodName);
    }


    // If object has proxy, return proxy else the object
    public Object checkForProxy(Object keyObject) {
        return proxyMapping.getOrDefault(keyObject, keyObject);
    }
}

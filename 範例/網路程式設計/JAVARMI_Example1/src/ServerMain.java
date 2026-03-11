import java.net.InetAddress;
import java.net.ServerSocket;
import java.rmi.AlreadyBoundException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.rmi.server.RMIServerSocketFactory;


class CustomServerSocketFactory implements RMIServerSocketFactory {
    private String bindAddress;

    public CustomServerSocketFactory(String bindAddress) {
        this.bindAddress = bindAddress;
    }

    @Override
    public ServerSocket createServerSocket(int port) throws java.io.IOException {
        return new ServerSocket(port, 0, InetAddress.getByName(bindAddress));
    }
}


public class ServerMain {

   public static final String UNIQUE_BINDING_NAME = "server.calculator"; 

   public static void main(String[] args) throws RemoteException, AlreadyBoundException, InterruptedException {
	   
	   String specificIp = "localhost"; // your server's IP address
       int port = 1111;
	   
	   RMIServerSocketFactory ssf = new CustomServerSocketFactory(specificIp);  // get your IP address       

       final RemoteCalculationServer server = new RemoteCalculationServer();

       // Use the Registry Class to name and register the remote object you provide.
       //final Registry registry = LocateRegistry.createRegistry(2732);
       final Registry registry = LocateRegistry.createRegistry(port, null, ssf);        

       //Enable it to receive remote invocations from clients, so that it can handle remote calls from clients.
       Remote stub = UnicastRemoteObject.exportObject(server, 0);
       registry.bind(UNIQUE_BINDING_NAME, stub); // binding a string with a remote object

       Thread.sleep(Integer.MAX_VALUE);

   }
}
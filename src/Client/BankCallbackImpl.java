package Client;


import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import javax.swing.JOptionPane;

public class BankCallbackImpl extends UnicastRemoteObject implements BankCallback {
    public BankCallbackImpl() throws RemoteException { super(); }

    public void notifyTransfer(String message) throws RemoteException {
        JOptionPane.showMessageDialog(null, message, "Thông báo chuyển khoản", JOptionPane.INFORMATION_MESSAGE);
    }
}

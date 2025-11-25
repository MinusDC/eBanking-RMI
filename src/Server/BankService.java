package Server;


import Client.BankCallback;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

public interface BankService extends Remote {
    boolean login(String accountNumber) throws RemoteException;
    double getBalance(String accountNumber) throws RemoteException;
    boolean deposit(String accountNumber, double amount) throws RemoteException;
    boolean withdraw(String accountNumber, double amount) throws RemoteException;
    boolean transfer(String fromAcc, String toAcc, double amount) throws RemoteException;

    // Đăng ký callback
    void registerCallback(String accountNumber, BankCallback callback) throws RemoteException;
}


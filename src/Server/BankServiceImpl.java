package Server;


import Client.BankCallback;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.io.*;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;

public class BankServiceImpl extends UnicastRemoteObject implements BankService {
    private Map<String, Account> accounts = new HashMap<>();
    private Map<String, BankCallback> callbacks = new HashMap<>();
    private final String FILE = "src/Server/accounts.json";

    public BankServiceImpl() throws RemoteException {
        super();
        loadAccounts();
    }

    private void loadAccounts() {
        try (Reader reader = new FileReader(FILE)) {
            Gson gson = new Gson();
            List<Account> list = gson.fromJson(reader, new TypeToken<List<Account>>(){}.getType());
            for (Account acc : list)
                accounts.put(acc.getAccountNumber(), acc);
        } catch (Exception e) {
            System.out.println("Không thể đọc file accounts.json");
        }
    }

    private void saveAccounts() {
        try (Writer writer = new FileWriter(FILE)) {
            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            gson.toJson(accounts.values(), writer);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public boolean login(String acc) { return accounts.containsKey(acc); }
    public double getBalance(String acc) { return accounts.get(acc).getBalance(); }

    public boolean deposit(String acc, double amt) {
        if (amt <= 0) return false;
        accounts.get(acc).deposit(amt);
        saveAccounts();
        return true;
    }

    public boolean withdraw(String acc, double amt) {
        boolean ok = accounts.get(acc).withdraw(amt);
        if (ok) saveAccounts();
        return ok;
    }

    public boolean transfer(String from, String to, double amt) throws RemoteException {
        if (!accounts.containsKey(to)) return false;
        if (!withdraw(from, amt)) return false;
        deposit(to, amt);

        // Callback cho người nhận
        BankCallback cb = callbacks.get(to);
        if (cb != null) cb.notifyTransfer("Bạn vừa nhận được " + amt + " từ tài khoản " + from);

        return true;
    }

    public void registerCallback(String acc, BankCallback cb) {
        callbacks.put(acc, cb);
    }
}

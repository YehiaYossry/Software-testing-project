package bank;

// Provided by the instructor (term project PDF). Kept EXACTLY as given:
// only the "package bank;" line above was added so Maven can compile it.
// Do not "fix" this class: its gaps (e.g. deposit is allowed while
// Suspended, setStatus accepts any string) are part of what you test,
// and the mutation-testing tasks mutate this exact code.

public class Account {

 private double balance;

 private String status; // "Verified", "Suspended", "Closed"



 public Account(double initialBalance, String initialStatus) {

     this.balance = initialBalance;

     this.status = initialStatus;

 }



 public boolean deposit(double amount) {

     if (status.equals("Closed") || amount <= 0) return false;

     balance += amount;

     return true;

 }



 public boolean withdraw(double amount) {

     if (status.equals("Closed") || status.equals("Suspended")) return false;

     if (amount > balance) return false;

     balance -= amount;

     return true;

 }



 public double getBalance() {

     return balance;
    }



    public void setStatus(String status) {

        this.status = status;

    }

}

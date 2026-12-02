package shared;

public class CashPayment extends Payment{
    public CashPayment(double amount) throws InvalidPaymentException{
        super(amount);
    }

    //----------------Methods----------------//
    @Override
    public boolean processPayment() throws InvalidPaymentException {
        if(getAmount() <= 0){
            throw new InvalidPaymentException("Invalid cash payment amount.");
        }
        markPaid();
        return true;
    }

    @Override
    public String getPaymentMethodName() { return "Cash"; }
}
